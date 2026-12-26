const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_shanto";
const OWNER_EMAIL = "hasansaw.c@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function makeUserPayload(uid, role = "USER", overrides = {}) {
  const ts = pastDate(10000);
  return {
    userId: uid,
    uniqueUserId: "SP-123456",
    displayName: "Party Star",
    bio: "SHANTO PARTY member",
    photoUrl: "",
    role,
    coins: 10000,
    vipLevel: 1,
    vipFrame: "GOLD_PULSE",
    agencyId: "",
    blocked: false,
    privacyHideOnline: false,
    privacyAllowDm: true,
    lastDailyClaimDay: "",
    followersCount: 0,
    followingCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").where("blocked", "==", false).get());
  await assertFails(unauth.collection("rooms").where("status", "==", "LIVE").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
});

test("New user signup grants exactly 10,000 coins, VIP 1, and blocks self-assigned ADMIN role", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  // Cannot self-assign SUPER_ADMIN or ADMIN
  await assertFails(alice.collection("users").doc(ALICE_UID + "_bad").set(makeUserPayload(ALICE_UID + "_bad", "ADMIN")));
  // Cannot mint extra starting coins
  await assertFails(alice.collection("users").doc(BOB_UID).set(makeUserPayload(BOB_UID, "USER", { coins: 99999 })));
  // Cannot include forbidden @DocumentId `id` field
  await assertFails(alice.collection("users").doc("extra_id").set(makeUserPayload("extra_id", "USER", { id: "extra_id" })));
});

test("Daily login bonus (+1000 coins) works once per day and blocks arbitrary inflation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));

  // Valid daily claim
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      coins: 11000,
      lastDailyClaimDay: "2026-12-26",
      updatedAt: pastDate(1000),
    })
  );

  // Reject duplicate same-day claim
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      coins: 12000,
      lastDailyClaimDay: "2026-12-26",
      updatedAt: pastDate(500),
    })
  );

  // Reject arbitrary role escalation by user
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "SUPER_ADMIN",
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp spoofing
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "Future Star",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Private email PII isolation blocks cross-user reads and list queries", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);
  await assertSucceeds(
    alice.collection("users_private").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users_private").doc(ALICE_UID).get());
  await assertFails(bob.collection("users_private").doc(ALICE_UID).get());
  await assertFails(bob.collection("users_private").get());
});

test("Only verified Owner email can appoint another SUPER_ADMIN", async () => {
  const spoofedOwner = testEnv
    .authenticatedContext(BOB_UID, { email: OWNER_EMAIL, email_verified: false })
    .firestore();
  const realOwner = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const ts = pastDate(5000);
  const superAdminDoc = {
    userId: ADMIN_UID,
    role: "SUPER_ADMIN",
    displayName: "Co-Admin",
    appointedBy: OWNER_UID,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(spoofedOwner.collection("admins").doc(ADMIN_UID).set(superAdminDoc));
  await assertSucceeds(realOwner.collection("admins").doc(ADMIN_UID).set(superAdminDoc));
});

test("Live party rooms, room messages, and private chat enforce query alignment and participant checks", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const outsider = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const ts = pastDate(8000);

  await assertSucceeds(
    alice.collection("rooms").doc("room_1").set({
      title: "Dhaka DJ Party",
      category: "DJ",
      hostId: ALICE_UID,
      hostName: "Alice",
      vipOnly: false,
      youtubeVideoId: "jfKfPfyJRdk",
      activeListeners: 1,
      status: "LIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bob.collection("rooms").where("status", "==", "LIVE").get());
  await assertFails(bob.collection("rooms").get());

  // Room message
  await assertSucceeds(
    bob.collection("rooms").doc("room_1").collection("messages").doc("msg_1").set({
      senderId: BOB_UID,
      senderName: "Bob",
      senderVip: 1,
      text: "Hello party!",
      kind: "CHAT",
      createdAt: ts,
    })
  );

  // Private chat isolated to participants
  const chatId = `${ALICE_UID}_${BOB_UID}`;
  await assertSucceeds(
    alice.collection("chats").doc(chatId).set({
      participants: [ALICE_UID, BOB_UID],
      participantNames: ["Alice", "Bob"],
      lastMessage: "Hi Bob",
      lastSenderId: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bob.collection("chats").where("participants", "array-contains", BOB_UID).get());
  await assertFails(outsider.collection("chats").doc(chatId).get());
});

test("Role applications enforce owner approval for SUPER_ADMIN and backend role check for ADMIN", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const owner = testEnv
    .authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    alice.collection("role_applications").doc("app_1").set({
      applicantId: ALICE_UID,
      applicantName: "Alice",
      applicantUniqueId: "SP-111222",
      requestedRole: "SUPER_ADMIN",
      region: "Dhaka",
      experience: "5 years community lead",
      motivation: "Grow SHANTO PARTY safely",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Applicant cannot self-approve
  await assertFails(
    alice.collection("role_applications").doc("app_1").update({
      status: "APPROVED",
      reviewedBy: ALICE_UID,
      reviewNote: "self",
      updatedAt: pastDate(1000),
    })
  );

  // Owner can approve
  await assertSucceeds(
    owner.collection("role_applications").doc("app_1").update({
      status: "APPROVED",
      reviewedBy: OWNER_UID,
      reviewNote: "Verified by owner",
      updatedAt: pastDate(1000),
    })
  );
});
