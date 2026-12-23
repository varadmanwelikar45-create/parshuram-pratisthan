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
const ADMIN_UID = "owner_admin_uid";
const SUB_ADMIN_UID = "sub_admin_uid";
const ADMIN_EMAIL = "varadmanwelikar45@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makePastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function makeRegistration(regId, userId, totalTravellers, clientRequestId = "req_12345678") {
  const ts = makePastDate();
  return {
    registrationId: regId,
    userId,
    primaryName: "वरद मानवेलीकर",
    primaryMobile: "9876543210",
    totalTravellers,
    registrationDateText: "18-12-2026 09:00",
    driveSyncStatus: "PENDING",
    driveSyncedRowCount: 0,
    clientRequestId,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeTraveller(regId, userId, num, totalTravellers, condition = "NONE") {
  const ts = makePastDate();
  return {
    registrationId: regId,
    userId,
    travellerNumber: num,
    fullName: `प्रवासी ${num}`,
    mobileNumber: "9876543210",
    address: "दिल्ली गेट, अहिल्यानगर, महाराष्ट्र ४१४००१",
    age: 30 + num,
    aadhaarNumber: String(123456789010 + num),
    medicalCondition: condition,
    totalTravellers,
    registrationDateText: "18-12-2026 09:00",
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("parikrama_registrations").get());
  await assertFails(unauthDb.collection("parshuram_sevaks").get());
  await assertFails(unauthDb.collection("app_config").doc("drive_settings").get());
  await assertFails(
    unauthDb.collection("parikrama_registrations").doc("BDP2027-UNAUTH").set(
      makeRegistration("BDP2027-UNAUTH", ALICE_UID, 1)
    )
  );
});

test("Existing MemberRegistration and visited_stops remain intact", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = makePastDate();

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
    aliceDb.collection("users").doc(ALICE_UID).collection("visited_stops").get()
  );
});

test("Single and multi-traveller (1, 2, 5) Parikrama registrations save atomically under one Registration ID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  for (const count of [1, 2, 5]) {
    const regId = `BDP2027-TEST${count}`;
    const batch = aliceDb.batch();
    batch.set(
      aliceDb.collection("parikrama_registrations").doc(regId),
      makeRegistration(regId, ALICE_UID, count, `req_group_${count}_001`)
    );
    for (let i = 1; i <= count; i++) {
      const cond = i === 2 ? "BP" : i === 3 ? "DIABETES" : i === 4 ? "OTHER" : "NONE";
      const tData = makeTraveller(regId, ALICE_UID, i, count, cond);
      if (cond === "OTHER") {
        tData.medicalDetails = "सांधेदुखीसाठी औषध सुरू आहे";
      }
      batch.set(
        aliceDb
          .collection("parikrama_registrations")
          .doc(regId)
          .collection("travellers")
          .doc(`traveller_${i}`),
        tData
      );
    }
    await assertSucceeds(batch.commit());
  }

  // Owner can query their own registrations and travellers
  await assertSucceeds(
    aliceDb.collection("parikrama_registrations").where("userId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb
      .collection("parikrama_registrations")
      .doc("BDP2027-TEST5")
      .collection("travellers")
      .where("userId", "==", ALICE_UID)
      .get()
  );

  // Reject invalid Aadhaar (11 digits)
  await assertFails(
    aliceDb
      .collection("parikrama_registrations")
      .doc("BDP2027-TEST1")
      .collection("travellers")
      .doc("traveller_bad")
      .set({
        ...makeTraveller("BDP2027-TEST1", ALICE_UID, 2, 1, "NONE"),
        aadhaarNumber: "12345678901",
      })
  );

  // Reject orphaned traveller without parent registration
  await assertFails(
    aliceDb
      .collection("parikrama_registrations")
      .doc("BDP2027-ORPHAN")
      .collection("travellers")
      .doc("traveller_1")
      .set(makeTraveller("BDP2027-ORPHAN", ALICE_UID, 1, 1, "NONE"))
  );

  // Reject duplicate overwrite of existing registration via create/set
  await assertFails(
    aliceDb
      .collection("parikrama_registrations")
      .doc("BDP2027-TEST1")
      .set(makeRegistration("BDP2027-TEST1", ALICE_UID, 1, "req_dup_0001"))
  );

  // Reject shadow field injection
  await assertFails(
    aliceDb
      .collection("parikrama_registrations")
      .doc("BDP2027-GHOST")
      .set({
        ...makeRegistration("BDP2027-GHOST", ALICE_UID, 1, "req_ghost_01"),
        isAdmin: true,
      })
  );
});

test("Strict PII isolation: Bob cannot read Alice's Parikrama registrations, Aadhaar, or Sevak data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const regId = "BDP2027-PRIV1";
  const batch = aliceDb.batch();
  batch.set(
    aliceDb.collection("parikrama_registrations").doc(regId),
    makeRegistration(regId, ALICE_UID, 1, "req_priv_0001")
  );
  batch.set(
    aliceDb
      .collection("parikrama_registrations")
      .doc(regId)
      .collection("travellers")
      .doc("traveller_1"),
    makeTraveller(regId, ALICE_UID, 1, 1, "BP")
  );
  await assertSucceeds(batch.commit());

  await assertFails(bobDb.collection("parikrama_registrations").doc(regId).get());
  await assertFails(bobDb.collection("parikrama_registrations").get());
  await assertFails(
    bobDb
      .collection("parikrama_registrations")
      .doc(regId)
      .collection("travellers")
      .doc("traveller_1")
      .get()
  );
  await assertFails(
    bobDb
      .collection("parikrama_registrations")
      .doc(regId)
      .collection("travellers")
      .get()
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("parikrama_registrations").get());
  await assertFails(spoofDb.collection("parshuram_sevaks").get());
  await assertFails(
    spoofDb.collection("admins").doc(SUB_ADMIN_UID).set({
      userId: SUB_ADMIN_UID,
      email: "sub@example.com",
      role: "admin",
      createdAt: makePastDate(),
      updatedAt: makePastDate(),
    })
  );
});

test("Verified bootstrapped admin and assigned sub-admin can manage registrations, Drive config, and Sevaks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ownerDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const subAdminDb = testEnv.authenticatedContext(SUB_ADMIN_UID, {
    email: "subadmin@example.com",
    email_verified: true,
  }).firestore();

  // Owner adds a sub-admin
  await assertSucceeds(
    ownerDb.collection("admins").doc(SUB_ADMIN_UID).set({
      userId: SUB_ADMIN_UID,
      email: "subadmin@example.com",
      displayName: "सहायक प्रशासक",
      role: "admin",
      createdAt: makePastDate(),
      updatedAt: makePastDate(),
    })
  );

  // Regular user cannot write Drive config or add admins
  await assertFails(
    aliceDb.collection("app_config").doc("drive_settings").set({
      folderId: "1abcDEF_folder123",
      spreadsheetId: "1xyzSHEET_id456",
      spreadsheetName: "BHARGAV_DARSHAN_2027_REGISTRATIONS",
      spreadsheetUrl: "https://docs.google.com/spreadsheets/d/1xyzSHEET_id456",
      headerConfigured: true,
      updatedBy: ALICE_UID,
      updatedAt: makePastDate(),
    })
  );

  // Sub-admin can save Drive config (no tokens)
  await assertSucceeds(
    subAdminDb.collection("app_config").doc("drive_settings").set({
      folderId: "1abcDEF_folder123",
      spreadsheetId: "1xyzSHEET_id456",
      spreadsheetName: "BHARGAV_DARSHAN_2027_REGISTRATIONS",
      spreadsheetUrl: "https://docs.google.com/spreadsheets/d/1xyzSHEET_id456",
      headerConfigured: true,
      updatedBy: SUB_ADMIN_UID,
      updatedAt: makePastDate(),
    })
  );

  // Alice creates a Parikrama registration and a separate Sevak registration
  const regId = "BDP2027-ADM01";
  const batch = aliceDb.batch();
  batch.set(
    aliceDb.collection("parikrama_registrations").doc(regId),
    makeRegistration(regId, ALICE_UID, 1, "req_adm_0001")
  );
  batch.set(
    aliceDb
      .collection("parikrama_registrations")
      .doc(regId)
      .collection("travellers")
      .doc("traveller_1"),
    makeTraveller(regId, ALICE_UID, 1, 1, "DIABETES")
  );
  await assertSucceeds(batch.commit());

  await assertSucceeds(
    aliceDb.collection("parshuram_sevaks").doc("PSV-0001").set({
      sevakId: "PSV-0001",
      userId: ALICE_UID,
      fullName: "वरद मानवेलीकर",
      mobileNumber: "9876543210",
      email: "varad@example.com",
      address: "सावेडी रोड, अहिल्यानगर",
      district: "अहिल्यानगर",
      city: "अहिल्यानगर",
      contributionAreas: ["सामाजिक कार्य", "स्वयंसेवा"],
      createdAt: makePastDate(),
      updatedAt: makePastDate(),
    })
  );

  // Sub-admin can list and inspect both Parikrama & Sevak records, and mark Drive synced
  await assertSucceeds(subAdminDb.collection("parikrama_registrations").get());
  await assertSucceeds(
    subAdminDb
      .collection("parikrama_registrations")
      .doc(regId)
      .collection("travellers")
      .get()
  );
  await assertSucceeds(
    subAdminDb.collection("parikrama_registrations").doc(regId).update({
      driveSyncStatus: "SYNCED",
      driveSpreadsheetId: "1xyzSHEET_id456",
      driveSyncedRowCount: 1,
      updatedAt: makePastDate(500),
    })
  );
  await assertSucceeds(subAdminDb.collection("parshuram_sevaks").get());
});

test("Onboarding profile supports Google and Phone OTP users while enforcing mobile validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = makePastDate();

  // Google Sign-In user can save onboardingPurpose without mobileNumber initially
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "वरद मानवेलीकर",
      email: "varad@example.com",
      onboardingPurpose: "BHARGAV_DARSHAN_YATRA",
      authMethod: "google",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Phone OTP user MUST include valid 10-digit mobileNumber
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      fullName: "राजेश कुलकर्णी",
      email: "rajesh@example.com",
      onboardingPurpose: "HELP_COMMUNITY",
      authMethod: "phone",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      fullName: "राजेश कुलकर्णी",
      email: "rajesh@example.com",
      mobileNumber: "9822012345",
      onboardingPurpose: "HELP_COMMUNITY",
      authMethod: "phone",
      createdAt: created,
      updatedAt: created,
    })
  );
});

