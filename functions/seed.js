process.env.FIRESTORE_EMULATOR_HOST = "127.0.0.1:8080";
process.env.FIREBASE_AUTH_EMULATOR_HOST = "127.0.0.1:9099";

const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore } = require("firebase-admin/firestore");

initializeApp({ projectId: "deadlinetracker-3094f" });

async function main() {
  const users = [
    { uid: "user1", email: "user1@test.com", password: "test1234" },
    { uid: "user2", email: "user2@test.com", password: "test1234" },
  ];
  for (const u of users) {
    try {
      await getAuth().createUser(u);
    } catch (e) {
      console.log("user exists:", u.email);
    }
  }
  const db = getFirestore();
  const courses = [
    { id: "c1", name: "Mobile Applications", code: "MOB101", ects: 5 },
    { id: "c2", name: "Databases", code: "DB201", ects: 6 },
    { id: "c3", name: "Web Development", code: "WEB102", ects: 4 },
  ];
  for (const c of courses) {
    await db.collection("courses").doc(c.id).set({ name: c.name, code: c.code, ects: c.ects });
  }
  console.log("seed done");
}

main();