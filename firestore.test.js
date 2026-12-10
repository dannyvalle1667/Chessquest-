const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function buildProfilePayload(uid, now) {
  return {
    userId: uid,
    displayName: "Alex",
    xp: 120,
    streakDays: 2,
    puzzlesSolved: 3,
    lessonsCompleted: 4,
    aiWins: 1,
    aiGamesPlayed: 2,
    currentTier: "EXPLORER",
    boardTheme: "WOOD",
    soundHintsEnabled: true,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(buildProfilePayload(ALICE_UID, new Date(Date.now() - 1000)))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("dailyCompletions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("gateProgress").get()
  );
});

test("UserProfile: owner create, partial update, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 200,
      lessonsCompleted: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 300,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 250,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const created = new Date(Date.now() - 10000);
    await adminDb.collection("users").doc(ALICE_UID).set(buildProfilePayload(ALICE_UID, created));
    await adminDb.collection("users").doc(ALICE_UID).collection("dailyCompletions").doc("2026-12-10").set({
      userId: ALICE_UID,
      dateKey: "2026-12-10",
      scenarioId: "daily_l1_a",
      level: 1,
      movesRequired: 1,
      stars: 3,
      solved: true,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("dailyCompletions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("gateProgress").get());
});

test("Subcollections: DailyCompletions and GateProgress CRUD & bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("dailyCompletions").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("gateProgress").get());

  // Valid daily completion (1-5 moves, level 1-5)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyCompletions").doc("2026-12-10").set({
      userId: ALICE_UID,
      dateKey: "2026-12-10",
      scenarioId: "daily_l3_a",
      level: 3,
      movesRequired: 3,
      stars: 3,
      solved: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject out-of-range movesRequired > 5
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyCompletions").doc("2026-12-11").set({
      userId: ALICE_UID,
      dateKey: "2026-12-11",
      scenarioId: "daily_l6_a",
      level: 5,
      movesRequired: 6,
      stars: 3,
      solved: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid gate progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gateProgress").doc("gate_level_1").set({
      userId: ALICE_UID,
      gateId: "gate_level_1",
      level: 1,
      passed: true,
      botId: "bot_pip",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gateProgress").doc("gate_level_1").update({
      passed: true,
      botId: "bot_pip",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
