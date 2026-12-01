const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "mohamed_super_admin";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("public_profiles").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("content_items").where("status", "==", "published").get()
  );
  await assertFails(unauthDb.collection("challenges").get());
});

test("PII Isolation: Alice can read/write own private user doc; Bob cannot read it", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      phone: "01012345678",
      parentPhone: "01198765432",
      age: 17,
      governorate: "Cairo",
      area: "Nasr City",
      schoolName: "El-Nasr Secondary",
      emailVerified: true,
      notifyLessons: true,
      notifyExams: true,
      notifyReminders: true,
      notifySocial: true,
      themeMode: "system",
      languageCode: "ar",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ phone: "01000000000" })
  );
});

test("Public profiles: valid create/update, ghost field rejection, and filtered list query", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      quantumId: "QTM-482910",
      username: "alice_eg27",
      fullName: "Alice Hassan",
      trackId: "medicine",
      specializationId: "physics",
      xp: 120,
      coins: 50,
      streakDays: 3,
      level: 2,
      completedLessonsCount: 4,
      completedExamsCount: 1,
      studyMinutes: 95,
      profileVisibility: "public",
      allowFriendRequests: true,
      allowMessages: true,
      allowSearch: true,
      allowChallengeInvites: true,
      accountStatus: "active",
      badges: ["first_lesson"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost field / @DocumentId 'id' injection
  await assertFails(
    bobDb.collection("public_profiles").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      quantumId: "QTM-111222",
      username: "bob_eg27",
      fullName: "Bob Adel",
      trackId: "engineering",
      specializationId: "chemistry",
      xp: 0,
      coins: 0,
      streakDays: 0,
      level: 1,
      completedLessonsCount: 0,
      completedExamsCount: 0,
      studyMinutes: 0,
      profileVisibility: "public",
      allowFriendRequests: true,
      allowMessages: true,
      allowSearch: true,
      allowChallengeInvites: true,
      accountStatus: "active",
      badges: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      xp: 180,
      coins: 70,
      updatedAt: pastDate(1000),
    })
  );

  // Cannot self-mutate accountStatus
  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      accountStatus: "suspended",
      updatedAt: pastDate(500),
    })
  );

  // Filtered query matching rule succeeds; unfiltered fails
  await assertSucceeds(
    bobDb
      .collection("public_profiles")
      .where("accountStatus", "==", "active")
      .where("allowSearch", "==", true)
      .get()
  );
  await assertFails(bobDb.collection("public_profiles").get());
});

test("RBAC & Email Spoofing: Super Admin manages config/content; spoofed email & students denied", async () => {
  const superAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "mohamedalaa19790@gmail.com",
      email_verified: true,
    })
    .firestore();

  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "mohamedalaa19790@gmail.com",
      email_verified: false,
    })
    .firestore();

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  // Spoofed unverified email rejected
  await assertFails(
    spoofedDb.collection("app_config").doc("global").set({
      maxBetaUsers: 10,
      registeredUsersCount: 0,
      maintenanceMode: false,
      creatorName: "Mohamed",
      announcementText: "Welcome",
      privacyPolicyText: "Privacy",
      termsOfServiceText: "Terms",
      updatedAt: now,
    })
  );

  // Verified Super Admin succeeds
  await assertSucceeds(
    superAdminDb.collection("app_config").doc("global").set({
      maxBetaUsers: 10,
      registeredUsersCount: 0,
      maintenanceMode: false,
      creatorName: "Mohamed",
      announcementText: "Welcome to Quantum 2027",
      privacyPolicyText: "Student data stays private.",
      termsOfServiceText: "Free educational access.",
      updatedAt: now,
    })
  );

  // Super Admin publishes content
  await assertSucceeds(
    superAdminDb.collection("content_items").doc("lesson_1").set({
      trackId: "medicine",
      subjectId: "physics",
      unitTitle: "Unit 1: Waves",
      lessonTitle: "Oscillatory Motion",
      topicTitle: "Simple Harmonic Motion",
      title: "Oscillatory Motion Explained",
      description: "Comprehensive lesson",
      contentType: "video",
      difficulty: "medium",
      status: "published",
      mediaUrl: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
      bodyText: "Detailed physics notes.",
      durationSeconds: 420,
      pageCount: 0,
      authorId: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student cannot write content, can list published content with filter
  await assertFails(
    aliceDb.collection("content_items").doc("lesson_2").set({
      trackId: "medicine",
      subjectId: "physics",
      unitTitle: "Unit 1",
      lessonTitle: "Lesson 2",
      topicTitle: "Topic",
      title: "Unauthorized",
      description: "Desc",
      contentType: "summary",
      difficulty: "easy",
      status: "published",
      mediaUrl: "",
      bodyText: "Notes",
      durationSeconds: 0,
      pageCount: 1,
      authorId: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("content_items").where("status", "==", "published").get()
  );
  await assertFails(aliceDb.collection("content_items").get());
});

test("Exam attempts: terminal state locking prevents re-submitting after submitted", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();
  const attemptRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("exam_attempts")
    .doc("att_1");

  await assertSucceeds(
    attemptRef.set({
      userId: ALICE_UID,
      examId: "exam_arabic_1",
      subjectId: "arabic",
      title: "Arabic Grammar Midterm",
      difficulty: "medium",
      examType: "mcq",
      status: "submitted",
      score: 85,
      correctCount: 17,
      totalQuestions: 20,
      elapsedSeconds: 540,
      wrongQuestionIds: ["q3", "q9", "q14"],
      answers: { q1: 0, q2: 1 },
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    attemptRef.update({
      score: 100,
      updatedAt: pastDate(1000),
    })
  );
});

test("Challenges & Friend Requests: room code validation and recipient-only accept", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("challenges").doc("chal_1").set({
      roomCode: "QTM-4821",
      hostUid: ALICE_UID,
      subjectId: "history",
      subjectName: "History",
      difficulty: "medium",
      teamSize: 2,
      mode: "private",
      status: "waiting",
      rewardCoins: 20,
      participantUids: [ALICE_UID],
      teamAScore: 0,
      teamBScore: 0,
      participants: {
        [ALICE_UID]: { name: "Alice", team: "A", score: 0 },
      },
      questions: [
        {
          question: "Sample question?",
          options: ["A", "B", "C", "D"],
          correctIndex: 0,
        },
      ],
      currentQuestionIndex: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("challenges").where("status", "==", "waiting").get()
  );

  // Friend request flow
  const reqRef = aliceDb.collection("friend_requests").doc("req_1");
  await assertSucceeds(
    reqRef.set({
      fromUid: ALICE_UID,
      toUid: BOB_UID,
      fromName: "Alice",
      fromQuantumId: "QTM-482910",
      toName: "Bob",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  // Sender cannot accept own request; recipient Bob can
  await assertFails(
    reqRef.update({ status: "accepted", updatedAt: pastDate(500) })
  );
  await assertSucceeds(
    bobDb.collection("friend_requests").doc("req_1").update({
      status: "accepted",
      updatedAt: pastDate(500),
    })
  );
});
