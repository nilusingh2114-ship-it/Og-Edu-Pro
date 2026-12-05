const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_101";
const BOB_UID = "bob_student_202";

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

test("Unauthenticated user cannot read or write any NextPrep collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("enrollments").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("studyNotes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("plannerTasks").get());

  const past = new Date(Date.now() - 2000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      targetExam: "JEE",
      streakDays: 0,
      totalXp: 0,
      dailyGoalMinutes: 120,
      studiedMinutesToday: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserProfile: owner create/update succeeds; cross-user, ghost fields, and future timestamp fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      targetExam: "JEE",
      streakDays: 1,
      totalXp: 50,
      dailyGoalMinutes: 180,
      studiedMinutesToday: 30,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 120,
      studiedMinutesToday: 60,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      targetExam: "NEET",
      streakDays: 0,
      totalXp: 0,
      dailyGoalMinutes: 120,
      studiedMinutesToday: 0,
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      targetExam: "NEET",
      streakDays: 0,
      totalXp: 0,
      dailyGoalMinutes: 120,
      studiedMinutesToday: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      totalXp: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("BatchEnrollment: owner create, partial progress update, and list succeed; cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("pw_arjuna_jee").set({
      userId: ALICE_UID,
      batchId: "pw_arjuna_jee",
      batchTitle: "Arjuna JEE 2026",
      platformTrack: "PW",
      completedLectureIds: ["lec_phy_1"],
      bookmarkedLectureIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("pw_arjuna_jee").update({
      completedLectureIds: ["lec_phy_1", "lec_phy_2"],
      bookmarkedLectureIds: ["lec_phy_2"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );

  // Reject mismatched batchId vs docId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("pw_lakshya_jee").set({
      userId: ALICE_UID,
      batchId: "wrong_id",
      batchTitle: "Lakshya JEE",
      platformTrack: "PW",
      completedLectureIds: [],
      bookmarkedLectureIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user list and read blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("enrollments").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("pw_arjuna_jee").get()
  );
});

test("StudyNote: owner CRUD works; @DocumentId id injection & cross-user access rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyNotes").doc("note_1").set({
      userId: ALICE_UID,
      batchId: "nt_aarambh_10",
      subject: "Science",
      title: "Ohm's Law Key Formula",
      content: "V = I * R at constant temperature. Slope of V-I graph gives resistance.",
      tag: "FORMULA",
      resolved: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyNotes").doc("note_1").update({
      resolved: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject redundant id field (matches @DocumentId invariant)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyNotes").doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      batchId: "nt_aarambh_10",
      subject: "Maths",
      title: "Quadratic Formula",
      content: "x = (-b +/- sqrt(b^2 - 4ac)) / 2a",
      tag: "FORMULA",
      resolved: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("studyNotes").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("studyNotes").doc("note_1").delete());
});

test("TestAttempt: create succeeds and updates are immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("att_1").set({
      userId: ALICE_UID,
      testId: "test_kinematics_1",
      testTitle: "Kinematics Ranker DPP Test",
      subject: "Physics",
      score: 16,
      maxScore: 20,
      correctCount: 4,
      wrongCount: 0,
      skippedCount: 1,
      durationSeconds: 245,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Immutable score record: update rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("att_1").update({
      score: 20,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("PlannerTask: owner create, toggle completed, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plannerTasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Solve Rotational Motion DPP-03",
      subject: "Physics",
      targetMinutes: 45,
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plannerTasks").doc("task_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plannerTasks").doc("task_1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("plannerTasks").doc("task_1").delete());
});
