const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "demo-no-project";
const DATABASE_ID = "ai-studio-android-youcan1-3ca8c309-dfc6-44d1-a398-a55aea91b3d1";
const ALICE = "alice_uid_01";
const BOB = "bob_uid_02";
const OWNER_UID = "owner_uid_03";
const TRAINER_UID = "trainer_uid_04";
const CLIENT_UID = "client_uid_05";

let testEnv;

function nowDate() {
  return new Date(Date.now() - 5000);
}

function futureDate(hours = 24) {
  return new Date(Date.now() + hours * 3600 * 1000);
}

function pastDate(hours = 2) {
  return new Date(Date.now() - hours * 3600 * 1000);
}

function validProfile(uid) {
  const ts = nowDate();
  return {
    userId: uid,
    displayName: "Lokesh",
    goal: "BUILD_MUSCLE",
    experienceLevel: "INTERMEDIATE",
    unitSystem: "METRIC",
    themeMode: "DARK",
    heightCm: 174.0,
    currentWeightKg: 72.0,
    targetWeightKg: 70.0,
    dailyCalorieGoal: 2250,
    proteinGoalG: 150,
    carbsGoalG: 240,
    fatGoalG: 70,
    onboardingCompleted: true,
    notificationsEnabled: true,
    gender: "MALE",
    ageRange: "25-34",
    equipment: ["Full Gym"],
    trainingDaysPerWeek: 4,
    sessionMinutes: 45,
    dietaryPreference: "High Protein",
    language: "English",
    preferredPortal: "CLIENT",
    lastActiveWorkspace: "CLIENT",
    lastActiveOrgId: "",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTrainerProfile(uid, status = "VERIFICATION_PENDING") {
  const ts = nowDate();
  return {
    userId: uid,
    displayName: "Coach Arjun",
    bio: "Strength & hypertrophy specialist.",
    yearsExperience: 6,
    specializations: ["Strength & Hypertrophy", "Powerlifting"],
    qualifications: "CSCS",
    certifications: "ACE CPT",
    languages: ["English", "Tamil"],
    availability: "Mon-Sat 6am-8pm",
    practiceMode: "INDEPENDENT",
    verificationStatus: status,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validOrg(ownerUid) {
  const ts = nowDate();
  return {
    name: "Ironhouse Strength Club",
    businessCategory: "Strength & Conditioning",
    country: "India",
    currency: "INR",
    timeZone: "Asia/Kolkata",
    primaryAddress: "14 Anna Nagar, Chennai",
    contactEmail: "owner@ironhouse.fit",
    contactPhone: "+91 9876543210",
    firstBranchName: "Anna Nagar HQ",
    operatingHours: "05:30 AM - 10:00 PM",
    facilities: ["Free Weights", "Power Racks"],
    ownerUserId: ownerUid,
    setupCompletedSteps: ["business_profile", "first_branch"],
    attendanceMethod: "QR Check-in",
    accountingTaxLabel: "GST 18%",
    crmDefaultStage: "NEW",
    commChannels: ["In-App Inbox"],
    wizardCompleted: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validMembership(uid, orgId, role, token = "") {
  const ts = nowDate();
  return {
    userId: uid,
    orgId,
    orgName: "Ironhouse Strength Club",
    role,
    branchName: "Anna Nagar HQ",
    status: "ACTIVE",
    displayName: "Member",
    email: "member@forge.fit",
    invitationToken: token,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validInvitation(token, orgId, issuerUid, intendedRole, expiresAt = futureDate(24)) {
  const ts = nowDate();
  return {
    token,
    orgId,
    orgName: "Ironhouse Strength Club",
    intendedRole,
    branchScope: "Anna Nagar HQ",
    recipientEmail: "coach@forge.fit",
    issuerUserId: issuerUid,
    status: "PENDING",
    acceptedByUserId: "",
    expiresAt,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

test("denies all unauthenticated reads and writes across portals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("users").doc(ALICE).get());
  await assertFails(unauthDb.collection("trainerProfiles").doc(TRAINER_UID).get());
  await assertFails(unauthDb.collection("organizations").doc("org_1").get());
  await assertFails(unauthDb.collection("invitations").doc("FRG-AAAA-BBBB-CCCC").get());
  await assertFails(unauthDb.collection("conversations").doc("conv_1").get());
});

test("user profile CRUD with extended fields works; cross-user & listing denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE).set(validProfile(ALICE)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      displayName: "Lokesh M",
      lastActiveWorkspace: "CLIENT",
      updatedAt: nowDate(),
    })
  );
});

test("trainer cannot self-approve to APPROVED; valid VERIFICATION_PENDING succeeds", async () => {
  const trainerDb = testEnv.authenticatedContext(TRAINER_UID).firestore(DATABASE_ID);
  const otherDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

  // Self-approval on create MUST fail
  await assertFails(
    trainerDb.collection("trainerProfiles").doc(TRAINER_UID).set(validTrainerProfile(TRAINER_UID, "APPROVED"))
  );

  // Submitting VERIFICATION_PENDING succeeds
  await assertSucceeds(
    trainerDb.collection("trainerProfiles").doc(TRAINER_UID).set(validTrainerProfile(TRAINER_UID, "VERIFICATION_PENDING"))
  );

  // Self-escalating on update to APPROVED MUST fail
  await assertFails(
    trainerDb.collection("trainerProfiles").doc(TRAINER_UID).update({
      verificationStatus: "APPROVED",
      updatedAt: nowDate(),
    })
  );

  // Cross-user read denied
  await assertFails(otherDb.collection("trainerProfiles").doc(TRAINER_UID).get());
});

test("owner atomic organization creation succeeds; cross-org access & fake owner escalation denied", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore(DATABASE_ID);
  const attackerDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);
  const orgId = "org_ironhouse_01";

  // Atomic batch creating org + OWNER membership + org member mirror
  const batch = ownerDb.batch();
  batch.set(ownerDb.collection("organizations").doc(orgId), validOrg(OWNER_UID));
  batch.set(ownerDb.collection("memberships").doc(`${orgId}_${OWNER_UID}`), validMembership(OWNER_UID, orgId, "OWNER"));
  batch.set(
    ownerDb.collection("organizations").doc(orgId).collection("members").doc(OWNER_UID),
    validMembership(OWNER_UID, orgId, "OWNER")
  );
  await assertSucceeds(batch.commit());

  // Owner can query own orgs and memberships
  await assertSucceeds(ownerDb.collection("organizations").where("ownerUserId", "==", OWNER_UID).get());
  await assertSucceeds(ownerDb.collection("memberships").where("userId", "==", OWNER_UID).get());
  await assertSucceeds(ownerDb.collection("organizations").doc(orgId).collection("members").get());

  // Unrelated user CANNOT read org, list org members, or forge OWNER membership
  await assertFails(attackerDb.collection("organizations").doc(orgId).get());
  await assertFails(attackerDb.collection("organizations").doc(orgId).collection("members").get());
  await assertFails(
    attackerDb.collection("memberships").doc(`${orgId}_${BOB}`).set(validMembership(BOB, orgId, "OWNER"))
  );
});

test("single-use invitation flow works atomically; reuse, expired, and revoked tokens are rejected", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore(DATABASE_ID);
  const trainerDb = testEnv.authenticatedContext(TRAINER_UID).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);
  const orgId = "org_ironhouse_02";
  const token = "FRG-1234-5678-ABCD";

  // Setup org
  const setupBatch = ownerDb.batch();
  setupBatch.set(ownerDb.collection("organizations").doc(orgId), validOrg(OWNER_UID));
  setupBatch.set(ownerDb.collection("memberships").doc(`${orgId}_${OWNER_UID}`), validMembership(OWNER_UID, orgId, "OWNER"));
  setupBatch.set(
    ownerDb.collection("organizations").doc(orgId).collection("members").doc(OWNER_UID),
    validMembership(OWNER_UID, orgId, "OWNER")
  );
  await assertSucceeds(setupBatch.commit());

  // Owner issues invitation
  await assertSucceeds(
    ownerDb.collection("invitations").doc(token).set(validInvitation(token, orgId, OWNER_UID, "TRAINER"))
  );

  // Non-owner cannot issue invitations for orgId
  await assertFails(
    bobDb.collection("invitations").doc("FRG-FAKE-9999-8888").set(validInvitation("FRG-FAKE-9999-8888", orgId, BOB, "TRAINER"))
  );

  // Trainer cannot escalate role to BRANCH_MANAGER using a TRAINER token
  const escalateBatch = trainerDb.batch();
  escalateBatch.update(trainerDb.collection("invitations").doc(token), {
    status: "ACCEPTED",
    acceptedByUserId: TRAINER_UID,
    updatedAt: nowDate(),
  });
  escalateBatch.set(
    trainerDb.collection("memberships").doc(`${orgId}_${TRAINER_UID}`),
    validMembership(TRAINER_UID, orgId, "BRANCH_MANAGER", token)
  );
  await assertFails(escalateBatch.commit());

  // Valid atomic redemption with matching TRAINER role succeeds
  const redeemBatch = trainerDb.batch();
  redeemBatch.update(trainerDb.collection("invitations").doc(token), {
    status: "ACCEPTED",
    acceptedByUserId: TRAINER_UID,
    updatedAt: nowDate(),
  });
  redeemBatch.set(
    trainerDb.collection("memberships").doc(`${orgId}_${TRAINER_UID}`),
    validMembership(TRAINER_UID, orgId, "TRAINER", token)
  );
  redeemBatch.set(
    trainerDb.collection("organizations").doc(orgId).collection("members").doc(TRAINER_UID),
    validMembership(TRAINER_UID, orgId, "TRAINER", token)
  );
  await assertSucceeds(redeemBatch.commit());

  // Reusing the already-ACCEPTED token by Bob MUST fail
  const reuseBatch = bobDb.batch();
  reuseBatch.update(bobDb.collection("invitations").doc(token), {
    status: "ACCEPTED",
    acceptedByUserId: BOB,
    updatedAt: nowDate(),
  });
  reuseBatch.set(
    bobDb.collection("memberships").doc(`${orgId}_${BOB}`),
    validMembership(BOB, orgId, "TRAINER", token)
  );
  await assertFails(reuseBatch.commit());

  // Revoked token cannot be redeemed
  const revToken = "FRG-REVK-1111-2222";
  await assertSucceeds(
    ownerDb.collection("invitations").doc(revToken).set(validInvitation(revToken, orgId, OWNER_UID, "CLIENT"))
  );
  await assertSucceeds(
    ownerDb.collection("invitations").doc(revToken).update({ status: "REVOKED", updatedAt: nowDate() })
  );
  const revRedeem = bobDb.batch();
  revRedeem.update(bobDb.collection("invitations").doc(revToken), {
    status: "ACCEPTED",
    acceptedByUserId: BOB,
    updatedAt: nowDate(),
  });
  revRedeem.set(
    bobDb.collection("memberships").doc(`${orgId}_${BOB}`),
    validMembership(BOB, orgId, "CLIENT", revToken)
  );
  await assertFails(revRedeem.commit());

  // Expired token creation fails
  await assertFails(
    ownerDb.collection("invitations").doc("FRG-EXPD-0000-1111").set(
      validInvitation("FRG-EXPD-0000-1111", orgId, OWNER_UID, "CLIENT", pastDate(2))
    )
  );
});

test("private coaching inbox conversations are strictly isolated to participants (even from gym owner)", async () => {
  const trainerDb = testEnv.authenticatedContext(TRAINER_UID).firestore(DATABASE_ID);
  const clientDb = testEnv.authenticatedContext(CLIENT_UID).firestore(DATABASE_ID);
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore(DATABASE_ID);
  const convId = "conv_private_01";
  const ts = nowDate();

  await assertSucceeds(
    trainerDb.collection("conversations").doc(convId).set({
      participantUids: [TRAINER_UID, CLIENT_UID],
      participantNames: { [TRAINER_UID]: "Coach Arjun", [CLIENT_UID]: "Priya" },
      conversationType: "COACHING",
      orgId: "org_ironhouse_01",
      title: "Coaching · Priya",
      lastMessagePreview: "Ready for Push Day?",
      createdByUserId: TRAINER_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Client & Trainer can read and send messages
  await assertSucceeds(clientDb.collection("conversations").doc(convId).get());
  await assertSucceeds(
    clientDb.collection("conversations").doc(convId).collection("messages").doc("m1").set({
      senderUserId: CLIENT_UID,
      senderName: "Priya",
      text: "Feeling strong today!",
      cardType: "TEXT",
      cardTitle: "",
      cardSubtitle: "",
      cardPayloadId: "",
      createdAt: nowDate(),
    })
  );

  // Gym Owner who is NOT a participant CANNOT read the private coaching thread or its messages
  await assertFails(ownerDb.collection("conversations").doc(convId).get());
  await assertFails(ownerDb.collection("conversations").doc(convId).collection("messages").get());
});
