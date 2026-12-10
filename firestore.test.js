const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_workshop";
const BOB_UID = "bob_workshop";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validWorkerPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Pak Budi",
    role: "LAS",
    phone: "081234567890",
    payScheme: "HARIAN",
    baseRate: 175000,
    active: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validOrderPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    orderCode: "FG-101",
    customerName: "Ruko Ibu Sari",
    customerPhone: "081299887766",
    address: "Jl. Merdeka No. 45, Bekasi",
    stage: "SURVEI",
    assigneeId: "worker_1",
    assigneeName: "Pak Budi",
    targetDate: "15 Des 2026",
    widthCm: 340.5,
    heightCm: 250.0,
    gateModel: "Super 0.8mm",
    railType: "Rel Tanam",
    openingSide: "Tengah (2 Arah)",
    surveyNotes: "Lantai rata, perlu bobok beton 3cm untuk rel tanam",
    latestProgressNote: "Menunggu jadwal survei lokasi",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validMaterialPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Hollow 4x4 Galvanis 1.4mm",
    category: "BESI_HOLLOW",
    quantity: 12.0,
    minThreshold: 5.0,
    unit: "batang",
    storageLocation: "Rak Besi A1",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validProgressPayload(uid, orderId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    orderId,
    orderTitle: "Ruko Ibu Sari",
    workerName: "Pak Budi",
    stage: "POTONG",
    note: "Daun pintu dan unp sudah dipotong sesuai ukuran 340.5 x 250 cm",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPayrollPayload(uid, workerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    workerId,
    workerName: "Pak Budi",
    entryType: "UPAH_HARIAN",
    amount: 350000,
    quantityLabel: "2 hari x Rp 175.000",
    orderRefTitle: "Ruko Ibu Sari",
    note: "Kerja las rangka utama",
    settled: false,
    dateLabel: "10 Des 2026",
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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/workOrders`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/materials`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/workers`).doc("w1").set(validWorkerPayload(ALICE_UID))
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's workshop collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/workers`).doc("w1").set(validWorkerPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/workOrders`).doc("o1").set(validOrderPayload(ALICE_UID))
  );

  await assertFails(bobDb.collection(`users/${ALICE_UID}/workers`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/workOrders`).doc("o1").get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/workOrders`).doc("o1").update({
      stage: "PASANG",
      latestProgressNote: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/materials`).doc("m1").set(validMaterialPayload(ALICE_UID))
  );
});

test("WorkOrder: valid create, survey update, stage progression, and SELESAI terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const orderRef = aliceDb.collection(`users/${ALICE_UID}/workOrders`).doc("order_1");

  // Create order without @DocumentId `id`
  await assertSucceeds(orderRef.set(validOrderPayload(ALICE_UID)));

  // Reject ghost `id` field
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/workOrders`).doc("order_bad_id").set(
      validOrderPayload(ALICE_UID, { id: "order_bad_id" })
    )
  );

  // Action 1: Update survey dimensions and location photo
  await assertSucceeds(
    orderRef.update({
      widthCm: 342.0,
      heightCm: 251.5,
      gateModel: "Extra Heavy 1.2mm",
      railType: "Rel Tempel",
      openingSide: "Kanan",
      surveyNotes: "Updated after ukur ulang",
      locationPhotoBase64: "data_base64_preview_sample",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Progress stage to SELESAI
  await assertSucceeds(
    orderRef.update({
      stage: "SELESAI",
      latestProgressNote: "Terpasang rapi & serah terima kunci",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: subsequent update after SELESAI must fail
  await assertFails(
    orderRef.update({
      stage: "LAS",
      latestProgressNote: "Reopen",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("ProgressReport: requires existing WorkOrder and valid fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Orphaned progress report for non-existent order must fail
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/progressReports`)
      .doc("rep_orphan")
      .set(validProgressPayload(ALICE_UID, "missing_order"))
  );

  // Create order first, then progress report succeeds
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/workOrders`).doc("order_1").set(validOrderPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/progressReports`)
      .doc("rep_1")
      .set(validProgressPayload(ALICE_UID, "order_1", { photoBase64: "abc123base64" }))
  );

  // Query by orderId succeeds
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/progressReports`)
      .where("orderId", "==", "order_1")
      .get()
  );
});

test("MaterialItem: create, quick stock adjust, negative stock rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const matRef = aliceDb.collection(`users/${ALICE_UID}/materials`).doc("mat_1");

  await assertSucceeds(matRef.set(validMaterialPayload(ALICE_UID)));

  // Action 1: quick stock adjustment
  await assertSucceeds(
    matRef.update({
      quantity: 3.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Negative stock must be rejected
  await assertFails(
    matRef.update({
      quantity: -1.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("PayrollEntry: requires existing Worker, supports settling, locks once settled", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Orphaned payroll entry must fail
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/payrollEntries`)
      .doc("pay_orphan")
      .set(validPayrollPayload(ALICE_UID, "missing_worker"))
  );

  // Create worker first
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/workers`).doc("worker_1").set(validWorkerPayload(ALICE_UID))
  );

  const payRef = aliceDb.collection(`users/${ALICE_UID}/payrollEntries`).doc("pay_1");
  await assertSucceeds(payRef.set(validPayrollPayload(ALICE_UID, "worker_1")));

  // Settle entry
  await assertSucceeds(
    payRef.update({
      settled: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Subsequent edit after settled == true must fail
  await assertFails(
    payRef.update({
      amount: 500000,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Rejects future timestamps, ghost fields, and invalid enums", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const future = new Date(Date.now() + 60000);

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/workers`).doc("w_future").set(
      validWorkerPayload(ALICE_UID, { createdAt: future, updatedAt: future })
    )
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/workers`).doc("w_ghost").set(
      validWorkerPayload(ALICE_UID, { isAdmin: true })
    )
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/workOrders`).doc("o_bad_stage").set(
      validOrderPayload(ALICE_UID, { stage: "UNKNOWN_STAGE" })
    )
  );
});
