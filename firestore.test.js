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
const CHARLIE_UID = "charlie_789";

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

test("Unauthenticated users cannot read or write users, conversations, or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("conversations").get());
  await assertFails(
    unauthDb.collection("conversations").doc("conv_1").set({
      conversationType: "DIRECT",
      title: "Anon Chat",
      createdBy: ALICE_UID,
      memberIds: [ALICE_UID],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile isolation and Kotlin UserRepository payload validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@metro.edu",
      displayName: "Alice Rivera",
      university: "State Metro University",
      department: "Computer Science",
      interests: ["Coding", "Study"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner read succeeds; cross-user PII read fails
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Tampering userId or future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc("alice_future").set({
      userId: ALICE_UID,
      displayName: "Future User",
      university: "Metro Univ",
      department: "CS",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: ts,
    })
  );
});

test("Direct and Study/Social Group conversations enforce membership & query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Alice creates a Study Group conversation with Bob
  await assertSucceeds(
    aliceDb.collection("conversations").doc("grp_study_1").set({
      conversationType: "STUDY_GROUP",
      title: "CS 300L Study Squad",
      description: "Algorithms prep",
      topic: "Distributed Systems",
      institution: "State Metro University",
      department: "Computer Science",
      createdBy: ALICE_UID,
      memberIds: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      lastMessage: "Created study group",
      lastMessageSenderId: ALICE_UID,
      lastMessageSenderName: "Alice",
      lastMessageStatus: "SENT",
      lastMessageReadBy: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered memberIds query succeeds for Bob; unfiltered query fails; Charlie (non-member) fails
  await assertSucceeds(
    bobDb.collection("conversations").where("memberIds", "array-contains", BOB_UID).get()
  );
  await assertFails(bobDb.collection("conversations").get());
  await assertFails(charlieDb.collection("conversations").doc("grp_study_1").get());
});

test("Real-time messaging and read receipts enforce participant boundaries and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("conversations").doc("dm_alice_bob").set({
      conversationType: "DIRECT",
      title: "Bob",
      createdBy: ALICE_UID,
      memberIds: [ALICE_UID, BOB_UID],
      memberNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      lastMessage: "Hey!",
      lastMessageSenderId: ALICE_UID,
      lastMessageSenderName: "Alice",
      lastMessageStatus: "SENT",
      lastMessageReadBy: [ALICE_UID],
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // Alice sends a message inside /conversations/dm_alice_bob/messages
  await assertSucceeds(
    aliceDb.collection("conversations").doc("dm_alice_bob").collection("messages").doc("msg_1").set({
      conversationId: "dm_alice_bob",
      senderId: ALICE_UID,
      senderName: "Alice",
      senderAvatarKey: "avatar_1",
      text: "Ready for the campus study sprint?",
      memberIds: [ALICE_UID, BOB_UID],
      deliveryStatus: "SENT",
      readBy: [ALICE_UID],
      readByNames: ["Alice"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob reads messages with aligned array-contains query
  await assertSucceeds(
    bobDb
      .collection("conversations")
      .doc("dm_alice_bob")
      .collection("messages")
      .where("memberIds", "array-contains", BOB_UID)
      .get()
  );

  // Bob marks Alice's message as READ (read receipt)
  await assertSucceeds(
    bobDb.collection("conversations").doc("dm_alice_bob").collection("messages").doc("msg_1").update({
      readBy: [ALICE_UID, BOB_UID],
      readByNames: ["Alice", "Bob"],
      deliveryStatus: "READ",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob updates parent conversation read receipt state
  await assertSucceeds(
    bobDb.collection("conversations").doc("dm_alice_bob").update({
      lastMessageReadBy: [ALICE_UID, BOB_UID],
      lastMessageStatus: "READ",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot tamper with Alice's message text while marking read
  await assertFails(
    bobDb.collection("conversations").doc("dm_alice_bob").collection("messages").doc("msg_1").update({
      text: "Tampered text",
      readBy: [ALICE_UID, BOB_UID],
      deliveryStatus: "READ",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-member Charlie cannot read or write messages
  await assertFails(
    charlieDb.collection("conversations").doc("dm_alice_bob").collection("messages").doc("msg_1").get()
  );
  await assertFails(
    charlieDb.collection("conversations").doc("dm_alice_bob").collection("messages").doc("msg_2").set({
      conversationId: "dm_alice_bob",
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      text: "Intruder",
      memberIds: [ALICE_UID, BOB_UID, CHARLIE_UID],
      deliveryStatus: "SENT",
      readBy: [CHARLIE_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
