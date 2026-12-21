const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SELLER_UID = "seller_101";
const BUYER_UID = "buyer_202";
const OTHER_UID = "other_303";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

const pastTs = (ms = 5000) => new Date(Date.now() - ms);
const fakeHash = "a".repeat(64);

test("KYC requires selfie flag + valid GPS coordinates and isolates PII", async () => {
  const sellerDb = testEnv.authenticatedContext(SELLER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  const validKyc = {
    userId: SELLER_UID,
    fullName: "Ahmed Benali",
    documentType: "NATIONAL_ID",
    maskedIdSuffix: "••••34",
    idNumberHash: fakeHash,
    country: "المغرب",
    city: "الدار البيضاء",
    verificationStatus: "PENDING",
    hasDocumentPhoto: true,
    hasSelfieCapture: true,
    latitude: 33.5731,
    longitude: -7.5898,
    createdAt: pastTs(),
    updatedAt: pastTs(),
  };

  await assertSucceeds(
    sellerDb.collection("users").doc(SELLER_UID).collection("private_kyc").doc("verification").set(validKyc)
  );
  await assertFails(
    otherDb.collection("users").doc(SELLER_UID).collection("private_kyc").doc("verification").get()
  );
  // Invalid latitude rejected
  await assertFails(
    sellerDb.collection("users").doc(SELLER_UID).collection("private_kyc").doc("bad_loc").set({
      ...validKyc,
      latitude: 120.0,
    })
  );
  // Self-verify blocked
  await assertFails(
    sellerDb.collection("users").doc(SELLER_UID).collection("private_kyc").doc("verification").update({
      verificationStatus: "VERIFIED",
      updatedAt: pastTs(1000),
    })
  );
});

test("Friends subcollection is owner-isolated and blocks self-friending", async () => {
  const buyerDb = testEnv.authenticatedContext(BUYER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertFails(
    buyerDb.collection("users").doc(BUYER_UID).collection("friends").doc(BUYER_UID).set({
      userId: BUYER_UID,
      friendId: BUYER_UID,
      friendName: "Self",
      friendCity: "Rabat",
      createdAt: pastTs(),
    })
  );

  await assertSucceeds(
    buyerDb.collection("users").doc(BUYER_UID).collection("friends").doc(SELLER_UID).set({
      userId: BUYER_UID,
      friendId: SELLER_UID,
      friendName: "متجر النور",
      friendCity: "الدار البيضاء",
      createdAt: pastTs(),
    })
  );

  await assertSucceeds(buyerDb.collection("users").doc(BUYER_UID).collection("friends").get());
  await assertFails(otherDb.collection("users").doc(BUYER_UID).collection("friends").get());
  await assertSucceeds(buyerDb.collection("users").doc(BUYER_UID).collection("friends").doc(SELLER_UID).delete());
});

test("Live stream supports location coordinates and blocks out-of-range coords", async () => {
  const sellerDb = testEnv.authenticatedContext(SELLER_UID).firestore();
  const baseStream = {
    sellerId: SELLER_UID,
    sellerName: "دار المغرب",
    sellerCity: "مراكش",
    sellerCountry: "المغرب",
    sellerVerified: false,
    title: "قفاطين تقليدية مباشرة",
    category: "ملابس وأزياء",
    coverKey: "fashion",
    whatsappNumber: "+212612345678",
    deliveryInCity: true,
    deliveryFeeMad: 20,
    currency: "MAD",
    latitude: 31.6295,
    longitude: -7.9811,
    status: "LIVE",
    viewerCount: 1,
    likeCount: 0,
    createdAt: pastTs(),
    updatedAt: pastTs(),
  };

  await assertSucceeds(sellerDb.collection("live_streams").doc("stream_ma").set(baseStream));
  await assertFails(sellerDb.collection("live_streams").doc("stream_bad").set({ ...baseStream, longitude: 999 }));
});
