const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write user registration or visited stops", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "वरद मानवेलीकर",
      email: "varad@example.com",
      mobileNumber: "9876543210",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("visited_stops").get()
  );
});

test("Authenticated owner can create and partially update own MemberRegistration", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "वरद मानवेलीकर",
      email: "varad@example.com",
      mobileNumber: "9876543210",
      sevaInterest: "परिक्रमा सेवा",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "वरद अ. मानवेलीकर",
      mobileNumber: "9123456789",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid 9-digit mobileNumber
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mobileNumber: "123456789",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner can manage visited_stops subcollection safely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty list query must succeed without undefined resource.data errors
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("visited_stops").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("visited_stops").doc("stop_1").set({
      userId: ALICE_UID,
      stopNumber: 1,
      stopName: "अहिल्यानगर (दिल्ली गेट) — आरंभस्थान",
      visited: true,
      personalNote: "सकाळी महाआरती दर्शन",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("visited_stops").doc("stop_1").update({
      visited: false,
      personalNote: "प्रस्थान तयारी",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-range stopNumber (18 > 17)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("visited_stops").doc("stop_18").set({
      userId: ALICE_UID,
      stopNumber: 18,
      stopName: "Invalid Stop",
      visited: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future tampered timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("visited_stops").doc("stop_2").set({
      userId: ALICE_UID,
      stopNumber: 2,
      stopName: "छत्रपती संभाजीनगर",
      visited: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation prevents Bob from accessing or modifying Alice's data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "वरद मानवेलीकर",
      email: "varad@example.com",
      mobileNumber: "9876543210",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("visited_stops").get()
  );
});
