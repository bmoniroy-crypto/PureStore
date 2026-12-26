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

function validAppPayload(ownerId, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    ownerId,
    name: "Meadow Notes",
    tagline: "Offline plain-text notebook built with care",
    developerName: "Astrid Holm",
    developerLocation: "PureStore Portal",
    developerBio: "Indie Android developer.",
    developerStory: "Built by hand without generative AI tools.",
    category: "PRODUCTIVITY",
    version: "1.0.0",
    apkSizeMb: "6.4 MB",
    description: "A calm, offline-first notebook designed for writers who prefer local Markdown files.",
    openSource: true,
    featured: false,
    repoOrApkUrl: "https://codeberg.org/astrid/meadow-notes",
    iconGlyph: "NOTEBOOK",
    iconTileHex: "#234E3A",
    badges: ["HUMAN_CODE", "NO_GEN_AI_ASSETS", "OPEN_SOURCE", "PENDING_AUDIT"],
    auditCode: "Developer declared 100% human-written code",
    auditArt: "Developer declared zero generative-AI visual assets",
    auditAudio: "Silent app with system haptics only",
    auditorName: "Editorial Intake Queue",
    auditNote: "Signed No-AI Declaration received.",
    checksumPrefix: "sha256:pend1234",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write apps, reviews, or reports", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("apps").get());
  await assertFails(unauthDb.collection("apps").doc("app_1").set(validAppPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("reports").get());
});

test("Apps: authenticated owner can create, update, and delete; non-owner can read only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("apps").doc("meadow-1").set(validAppPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("apps").doc("meadow-1").get());
  await assertSucceeds(bobDb.collection("apps").orderBy("createdAt", "desc").get());

  // Owner partial update succeeds while preserving immutable fields
  await assertSucceeds(
    aliceDb.collection("apps").doc("meadow-1").update({
      tagline: "Updated calm plain-text notebook",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field, @DocumentId `id`, future timestamp, and invalid URL
  await assertFails(aliceDb.collection("apps").doc("meadow-bad-1").set(validAppPayload(ALICE_UID, { id: "meadow-bad-1" })));
  await assertFails(aliceDb.collection("apps").doc("meadow-bad-2").set(validAppPayload(ALICE_UID, { repoOrApkUrl: "ftp://bad.example" })));
  await assertFails(aliceDb.collection("apps").doc("meadow-bad-3").set(validAppPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })));
  await assertFails(aliceDb.collection("apps").doc("meadow-bad-4").set(validAppPayload(BOB_UID)));

  // Reject immutable ownerId or createdAt mutation
  await assertFails(aliceDb.collection("apps").doc("meadow-1").update({ ownerId: BOB_UID, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(aliceDb.collection("apps").doc("meadow-1").update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));

  // Cross-user update & delete rejected
  await assertFails(bobDb.collection("apps").doc("meadow-1").update({ tagline: "Hijacked", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("apps").doc("meadow-1").delete());

  // Owner delete succeeds
  await assertSucceeds(aliceDb.collection("apps").doc("meadow-1").delete());
});

test("Reviews: requires parent app, validates rating bounds, author-only delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("apps").doc("meadow-1").set(validAppPayload(ALICE_UID)));

  // Parent missing fails
  await assertFails(
    bobDb.collection("apps").doc("missing-app").collection("reviews").doc("rev-1").set({
      userId: BOB_UID,
      authorName: "Bob",
      rating: 5,
      comment: "Great app!",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid rating fails
  await assertFails(
    bobDb.collection("apps").doc("meadow-1").collection("reviews").doc("rev-bad").set({
      userId: BOB_UID,
      authorName: "Bob",
      rating: 6,
      comment: "Out of range",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Valid review succeeds
  await assertSucceeds(
    bobDb.collection("apps").doc("meadow-1").collection("reviews").doc("rev-1").set({
      userId: BOB_UID,
      authorName: "Bob",
      rating: 5,
      comment: "Crisp and calm notebook.",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("apps").doc("meadow-1").collection("reviews").get());
  await assertFails(aliceDb.collection("apps").doc("meadow-1").collection("reviews").doc("rev-1").delete());
  await assertSucceeds(bobDb.collection("apps").doc("meadow-1").collection("reviews").doc("rev-1").delete());
});

test("Reports: strictly isolated to reporterId and immutable after creation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("apps").doc("meadow-1").set(validAppPayload(ALICE_UID)));

  await assertSucceeds(
    bobDb.collection("reports").doc("rep-1").set({
      reporterId: BOB_UID,
      ticketId: "PS-123456",
      appId: "meadow-1",
      appName: "Meadow Notes",
      reason: "Suspected AI-generated art/icons",
      details: "Icon artwork looks suspicious on closer look.",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Reporter can query their own reports
  await assertSucceeds(bobDb.collection("reports").where("reporterId", "==", BOB_UID).get());
  // Unfiltered list rejected
  await assertFails(bobDb.collection("reports").get());
  // Cross-user get rejected
  await assertFails(aliceDb.collection("reports").doc("rep-1").get());
  // Updates forbidden (immutable ticket)
  await assertFails(bobDb.collection("reports").doc("rep-1").update({ reason: "Tampered" }));
});
