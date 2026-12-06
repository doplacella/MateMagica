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

test("Unauthenticated user: cannot read or write any user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("students").doc("s1").set({
      name: "Leo",
      grade: 3,
      avatarId: "owl",
      stars: 10,
      xp: 100,
      streakDays: 1,
      lastStudyDate: "2026-12-06",
      unlockedStickers: [],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserAccount: owner can create and update valid account; cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Famiglia Rossi",
      darkMode: "SYSTEM",
      largeText: false,
      reminderEnabled: true,
      reminderHour: 17,
      reminderMinute: 30,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      darkMode: "DARK",
      largeText: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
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

  // Bob cannot read or write Alice's account
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));
});

test("Students subcollection: owner create/list/update succeeds; invalid grade & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("student_1").set({
      name: "Sofia",
      grade: 4,
      avatarId: "gufetto",
      stars: 25,
      xp: 240,
      streakDays: 3,
      lastStudyDate: "2026-12-06",
      unlockedStickers: ["star_wand"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("student_1").update({
      stars: 40,
      xp: 310,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId 'id' field in payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("student_2").set({
      id: "student_2",
      name: "Marco",
      grade: 2,
      avatarId: "gufetto",
      stars: 0,
      xp: 0,
      streakDays: 0,
      lastStudyDate: "",
      unlockedStickers: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid grade (e.g. 9)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("student_bad").set({
      name: "Marco",
      grade: 9,
      avatarId: "gufetto",
      stars: 0,
      xp: 0,
      streakDays: 0,
      lastStudyDate: "",
      unlockedStickers: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").doc("student_1").get());
});

test("Attempts & Badges subcollections: owner writes/queries succeed; future timestamp & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").set({
      studentId: "student_1",
      topicId: "fractions",
      activityType: "TEST",
      title: "Verifica Frazioni",
      score: 90,
      correctCount: 9,
      totalCount: 10,
      starsEarned: 15,
      durationSeconds: 120,
      recordedAtMillis: Date.now() - 4000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );

  // Tampered future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_future").set({
      studentId: "student_1",
      topicId: "fractions",
      activityType: "TEST",
      title: "Verifica Futuro",
      score: 100,
      correctCount: 10,
      totalCount: 10,
      starsEarned: 20,
      durationSeconds: 10,
      recordedAtMillis: Date.now(),
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("badges").doc("student_1_first_step").set({
      studentId: "student_1",
      badgeId: "first_step",
      unlockedAtMillis: Date.now() - 2000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("attempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("badges").get());
});
