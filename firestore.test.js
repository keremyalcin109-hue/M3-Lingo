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

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Kerem",
    learnerRole: "Kaşif",
    nativeLanguageCode: "tr",
    activeTrackId: "english",
    skillLevel: "Başlangıç",
    dailyGoalXp: 50,
    learningMotivation: "Kişisel Gelişim",
    streakDays: 1,
    totalXp: 25,
    todayXp: 25,
    hearts: 5,
    gems: 120,
    lastActiveDayEpoch: 20800,
    onboardingCompleted: true,
    mascotShape: "COOKIE",
    mascotColor: "EMERALD",
    gradeLevel: "5. Sınıf",
    cydProgram: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validTrackPayload(uid, trackId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    trackId,
    trackTitle: "İngilizce",
    trackEmoji: "🇬🇧",
    category: "LANGUAGE",
    completedLessonIds: ["english_l1"],
    xpEarned: 25,
    customLanguage: false,
    lastStudiedAt: Date.now(),
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validStreakPostPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    authorUid: uid,
    authorName: "Kerem",
    authorAvatarEmoji: "🇬🇧",
    streakDays: 5,
    totalXp: 250,
    trackTitle: "İngilizce",
    trackBadge: "Hızlı Kaşif",
    message: "5 günlük M3-Lingo serimi tamamladım!",
    kudosCount: 0,
    visibility: "public",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("streak_posts").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("streak_posts").doc("post_1").set(validStreakPostPayload(ALICE_UID)));
});

test("Owner can create & update their profile; cross-user and shadow fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));

  // Partial update preserving createdAt succeeds (including mascot customization, gradeLevel, and cydProgram)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      streakDays: 2,
      totalXp: 55,
      mascotShape: "HEART",
      mascotColor: "MIDNIGHT",
      gradeLevel: "6. Sınıf",
      cydProgram: true,
      secondaryTrackId: "german",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mascotShape: "FLOWER",
      mascotColor: "CORAL",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Invalid mascot shape and invalid cydProgram type fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mascotShape: "INVALID_SHAPE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      cydProgram: "yes",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ streakDays: 99, updatedAt: new Date(Date.now() - 500) }));

  // Shadow Update (ghost field) fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Tampered future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalXp: 100,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("User-scoped tracks subcollection allows owner CRUD and denies cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tracks").doc("english").set(validTrackPayload(ALICE_UID, "english"))
  );

  // Unfiltered list on own subcollection succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tracks").get());

  // Partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tracks").doc("english").update({
      completedLessonIds: ["english_l1", "english_l2"],
      xpEarned: 60,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tracks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tracks").doc("english").get());
});

test("Streak posts enforce filtered list queries, author integrity, and bounded kudos increments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Create with non-zero initial kudosCount or spoofed authorUid fails
  await assertFails(aliceDb.collection("streak_posts").doc("post_bad").set(validStreakPostPayload(ALICE_UID, { kudosCount: 10 })));
  await assertFails(aliceDb.collection("streak_posts").doc("post_spoof").set(validStreakPostPayload(BOB_UID)));

  // Valid create succeeds
  await assertSucceeds(aliceDb.collection("streak_posts").doc("post_1").set(validStreakPostPayload(ALICE_UID)));

  // Filtered query matching rule succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("streak_posts").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("streak_posts").get());

  // Bob can increment kudos by +1 and record liked_posts, but cannot jump kudos by +50 or edit Alice's message
  await assertSucceeds(
    bobDb.collection("streak_posts").doc("post_1").update({
      kudosCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("liked_posts").doc("post_1").set({
      userId: BOB_UID,
      postId: "post_1",
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("streak_posts").doc("post_1").update({
      kudosCount: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("streak_posts").doc("post_1").update({
      message: "Hijacked!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Only author can delete
  await assertFails(bobDb.collection("streak_posts").doc("post_1").delete());
  await assertSucceeds(aliceDb.collection("streak_posts").doc("post_1").delete());
});

test("Teachers can manage classrooms and students can join & update their own progress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("classrooms").doc("M3A7K2").set({
      classCode: "M3A7K2",
      teacherUid: ALICE_UID,
      teacherName: "Ayşe Öğretmen",
      className: "5-A ÇYD İngilizce",
      gradeLevel: "5. Sınıf",
      cydProgram: true,
      primaryTrackId: "english",
      secondaryTrackId: "german",
      dailyTargetXp: 50,
      announcement: "Bu hafta 2 ders tamamlayalım!",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student (Bob) can look up classroom by code and join, but cannot edit classroom or list all classrooms
  await assertSucceeds(bobDb.collection("classrooms").doc("M3A7K2").get());
  await assertFails(bobDb.collection("classrooms").where("teacherUid", "==", ALICE_UID).get());
  await assertFails(
    bobDb.collection("classrooms").doc("M3A7K2").update({
      announcement: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    bobDb.collection("classrooms").doc("M3A7K2").collection("students").doc(BOB_UID).set({
      studentUid: BOB_UID,
      studentName: "Kerem",
      totalXp: 50,
      todayXp: 25,
      streakDays: 2,
      activeTrackId: "english",
      completedLessonsCount: 2,
      joinedAt: now,
      updatedAt: now,
    })
  );

  // Teacher (Alice) can list students in her classroom
  await assertSucceeds(aliceDb.collection("classrooms").doc("M3A7K2").collection("students").get());
});
