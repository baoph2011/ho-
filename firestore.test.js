const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("forum_posts").where("visibility", "==", "public").get());
  await assertFails(
    unauthDb.collection("forum_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      visibility: "public",
      topicTag: "Cấu tạo nguyên tử",
      title: "Hỏi về cấu hình e",
      content: "Tại sao Cr có cấu hình 3d5 4s1?",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserProfile: owner create/update succeeds; cross-user, list, and shadow fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Nguyễn Minh Anh",
      xp: 0,
      quizzesCompleted: 0,
      totalQuestionsAnswered: 0,
      totalCorrectAnswers: 0,
      topicsCompleted: 0,
      streakDays: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 120,
      quizzesCompleted: 2,
      totalQuestionsAnswered: 10,
      totalCorrectAnswers: 8,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject list on users root
  await assertFails(aliceDb.collection("users").get());

  // Reject cross-user read & update
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      xp: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation and shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("TopicProgress & QuizAttempts: owner subcollections allow valid writes and reject cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topic_progress").doc("atomic_structure").set({
      topicId: "atomic_structure",
      theoryRead: true,
      equationsStudied: 3,
      exercisesCompleted: 2,
      quizBestScore: 90,
      quizAttempts: 1,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topic_progress").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("att_1").set({
      topicId: "atomic_structure",
      topicTitle: "Cấu tạo nguyên tử",
      difficulty: "HARD",
      score: 4,
      totalQuestions: 5,
      xpEarned: 140,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get()
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("topic_progress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get());

  // Invalid score > totalQuestions denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("att_bad").set({
      topicId: "atomic_structure",
      topicTitle: "Cấu tạo nguyên tử",
      difficulty: "EASY",
      score: 10,
      totalQuestions: 5,
      xpEarned: 100,
      createdAt: past,
    })
  );
});

test("Leaderboard: filtered public query succeeds; unfiltered query and cross-user write fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);

  // Owner can check non-existent leaderboard doc before creating it; other users cannot
  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      visibility: "public",
      displayName: "Nguyễn Minh Anh",
      xp: 250,
      quizzesCompleted: 3,
      topicsCompleted: 2,
      updatedAt: past,
    })
  );

  // Filtered query matching allow list succeeds
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "public").get()
  );

  // Unfiltered query rejected
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard score
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      xp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("ForumPosts & Replies: public query alignment, parent existence check, and owner-only edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Minh Anh",
      visibility: "public",
      topicTag: "Phản ứng oxi hóa - khử",
      title: "Mẹo cân bằng FeS2 + HNO3",
      content: "Mọi người cho mình hỏi cách xác định số oxi hóa của Fe và S trong FeS2 nhanh nhất ạ?",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered query succeeds for Bob
  await assertSucceeds(
    bobDb.collection("forum_posts").where("visibility", "==", "public").get()
  );

  // Unfiltered list fails
  await assertFails(bobDb.collection("forum_posts").get());

  // Bob cannot edit or delete Alice's post
  await assertFails(
    bobDb.collection("forum_posts").doc("post_1").update({
      title: "Edited by Bob",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("forum_posts").doc("post_1").delete());

  // Bob can reply to existing post
  await assertSucceeds(
    bobDb.collection("forum_posts").doc("post_1").collection("replies").doc("rep_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Hoàng Nam",
      visibility: "public",
      content: "Bạn coi cả phân tử FeS2 có tổng số oxi hóa bằng 0 rồi tính chung cả cụm FeS2 -> Fe+3 + 2S+6 nhường 15e nhé!",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered replies list succeeds
  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("post_1").collection("replies").where("visibility", "==", "public").get()
  );

  // Orphaned reply to non-existent post fails
  await assertFails(
    bobDb.collection("forum_posts").doc("non_existent_post").collection("replies").doc("rep_2").set({
      postId: "non_existent_post",
      authorId: BOB_UID,
      authorName: "Hoàng Nam",
      visibility: "public",
      content: "Orphan reply",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});
