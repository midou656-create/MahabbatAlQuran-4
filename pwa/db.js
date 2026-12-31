(() => {
  const DB_NAME = "mahabbat_al_quran_db";
  const DB_VERSION = 1;
  const STORES = ["circles", "students", "memorizations", "revisions", "attendances", "settings"];

  let dbPromise = null;

  function openDB() {
    if (dbPromise) return dbPromise;
    dbPromise = new Promise((resolve, reject) => {
      const req = indexedDB.open(DB_NAME, DB_VERSION);
      req.onupgradeneeded = (e) => {
        const db = e.target.result;
        STORES.forEach((name) => {
          if (!db.objectStoreNames.contains(name)) {
            if (name === "settings") {
              db.createObjectStore(name, { keyPath: "key" });
            } else {
              db.createObjectStore(name, { keyPath: "id", autoIncrement: true });
            }
          }
        });
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
    return dbPromise;
  }

  async function getAll(storeName) {
    const db = await openDB();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readonly");
      const req = tx.objectStore(storeName).getAll();
      req.onsuccess = () => resolve(req.result || []);
      req.onerror = () => reject(req.error);
    });
  }

  async function put(storeName, item) {
    const db = await openDB();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      const req = tx.objectStore(storeName).put(item);
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }

  async function remove(storeName, key) {
    const db = await openDB();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      const req = tx.objectStore(storeName).delete(key);
      req.onsuccess = () => resolve();
      req.onerror = () => reject(req.error);
    });
  }

  async function clearStore(storeName) {
    const db = await openDB();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      const req = tx.objectStore(storeName).clear();
      req.onsuccess = () => resolve();
      req.onerror = () => reject(req.error);
    });
  }

  async function getSetting(key, fallback = "") {
    const db = await openDB();
    return new Promise((resolve) => {
      const tx = db.transaction("settings", "readonly");
      const req = tx.objectStore("settings").get(key);
      req.onsuccess = () => resolve(req.result ? req.result.value : fallback);
      req.onerror = () => resolve(fallback);
    });
  }

  async function setSetting(key, value) {
    return put("settings", { key, value });
  }

  async function exportAllData() {
    const [circles, students, memorizations, revisions, attendances] = await Promise.all([
      getAll("circles"),
      getAll("students"),
      getAll("memorizations"),
      getAll("revisions"),
      getAll("attendances")
    ]);
    return {
      app: "mahabbat_al_quran",
      schemaVersion: 1,
      exportedAt: Date.now(),
      circles,
      students,
      memorizationRecords: memorizations,
      revisionRecords: revisions,
      attendanceRecords: attendances
    };
  }

  async function importAllData(json) {
    if (!json || json.app !== "mahabbat_al_quran") {
      throw new Error("هذا الملف لا يخص تطبيق محبة القرآن");
    }
    const db = await openDB();
    return new Promise((resolve, reject) => {
      const storeNames = ["circles", "students", "memorizations", "revisions", "attendances"];
      const tx = db.transaction(storeNames, "readwrite");
      storeNames.forEach((s) => tx.objectStore(s).clear());

      const circles = Array.isArray(json.circles) ? json.circles : [];
      const students = Array.isArray(json.students) ? json.students : [];
      const mems = Array.isArray(json.memorizationRecords) ? json.memorizationRecords : [];
      const revs = Array.isArray(json.revisionRecords) ? json.revisionRecords : [];
      const atts = Array.isArray(json.attendanceRecords) ? json.attendanceRecords : [];

      circles.forEach((c) => tx.objectStore("circles").put({ ...c, id: Number(c.id) }));
      students.forEach((s) => tx.objectStore("students").put({
        id: Number(s.id),
        fullName: s.fullName || "",
        photoDataUrl: s.photoDataUrl || null,
        circleId: s.circleId != null ? Number(s.circleId) : null,
        enrollmentDate: s.enrollmentDate || "",
        phone: s.phone || "",
        notes: s.notes || "",
        createdAt: s.createdAt || Date.now()
      }));
      mems.forEach((m) => tx.objectStore("memorizations").put({
        id: Number(m.id),
        studentId: Number(m.studentId),
        surahNumber: Number(m.surahNumber || 1),
        surahName: m.surahName || "",
        fromAyah: Number(m.fromAyah || 1),
        toAyah: Number(m.toAyah || 1),
        amountDescription: m.amountDescription || "",
        evaluation: m.evaluation || "GOOD",
        dateIso: m.dateIso || "",
        teacherNotes: m.teacherNotes || "",
        createdAt: m.createdAt || Date.now()
      }));
      revs.forEach((r) => tx.objectStore("revisions").put({
        id: Number(r.id),
        studentId: Number(r.studentId),
        surahNames: r.surahNames || "",
        amountDescription: r.amountDescription || "",
        masteryLevel: r.masteryLevel || "GOOD",
        needsReRevision: Boolean(r.needsReRevision),
        dateIso: r.dateIso || "",
        teacherNotes: r.teacherNotes || "",
        createdAt: r.createdAt || Date.now()
      }));
      atts.forEach((a) => tx.objectStore("attendances").put({
        id: Number(a.id),
        studentId: Number(a.studentId),
        circleId: a.circleId != null ? Number(a.circleId) : null,
        dateIso: a.dateIso || "",
        status: a.status || "PRESENT",
        note: a.note || "",
        updatedAt: a.updatedAt || Date.now()
      }));

      tx.oncomplete = () => resolve({ circles: circles.length, students: students.length });
      tx.onerror = () => reject(tx.error);
      tx.onabort = () => reject(tx.error || new Error("تعذرت استعادة البيانات"));
    });
  }

  async function hashPin(pin, salt) {
    const text = `${salt}:${pin}`;
    if (window.crypto && window.crypto.subtle) {
      const buf = new TextEncoder().encode(text);
      const digest = await window.crypto.subtle.digest("SHA-256", buf);
      return Array.from(new Uint8Array(digest)).map((b) => b.toString(16).padStart(2, "0")).join("");
    }
    // Lightweight fallback only if crypto.subtle is unavailable on insecure HTTP
    let h = 2166136261;
    for (let i = 0; i < text.length; i++) {
      h ^= text.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return (h >>> 0).toString(16);
  }

  function randomSalt() {
    const arr = new Uint8Array(16);
    if (window.crypto && window.crypto.getRandomValues) {
      window.crypto.getRandomValues(arr);
    } else {
      for (let i = 0; i < arr.length; i++) arr[i] = Math.floor(Math.random() * 256);
    }
    return Array.from(arr).map((b) => b.toString(16).padStart(2, "0")).join("");
  }

  window.MahabbatDB = {
    openDB,
    getAll,
    put,
    remove,
    clearStore,
    getSetting,
    setSetting,
    exportAllData,
    importAllData,
    hashPin,
    randomSalt
  };
})();
