import { initializeApp } from "firebase-admin/app";
import { getFirestore, FieldValue, Timestamp } from "firebase-admin/firestore";
import { onDocumentWritten } from "firebase-functions/v2/firestore";
import { logger } from "firebase-functions";

initializeApp();
const db = getFirestore();

const MAX_PER_DAY = 5;
const DAY_MS = 24 * 60 * 60 * 1000;

function millis(value: unknown): number {
  return value instanceof Timestamp ? value.toMillis() : Date.now();
}

export const checkDeadline = onDocumentWritten("deadlines/{id}", async (event) => {
  const after = event.data?.after;
  if (!after || !after.exists) return; // deleted
  const r = after.data()!;
  if (r.status !== "pending") return; // ignore our own updates, so no loop

  const id = after.id;
  const created = millis(r.createdAt);
  const title = String(r.title ?? "").trim().toLowerCase();

  const snap = await db.collection("deadlines").where("ownerId", "==", r.ownerId).get();

  // records of the same user that win over this one: confirmed ones,
  // and pending ones created earlier (the id is the tie breaker)
  const earlier = snap.docs.filter((d) => {
    if (d.id === id) return false;
    const o = d.data();
    if (o.status === "confirmed") return true;
    if (o.status !== "pending") return false;
    const oc = millis(o.createdAt);
    return oc < created || (oc === created && d.id < id);
  });

  const duplicate = earlier.find((d) => {
    const o = d.data();
    const sameTitle = String(o.title ?? "").trim().toLowerCase() === title;
    return sameTitle && Math.abs(created - millis(o.createdAt)) <= DAY_MS;
  });

  const lastDay = earlier.filter((d) => {
    const age = created - millis(d.data().createdAt);
    return age >= 0 && age <= DAY_MS;
  });

  let reason: string | null = null;
  if (duplicate) {
    reason = "You already have a deadline with this title in the last 24 hours.";
  } else if (lastDay.length >= MAX_PER_DAY) {
    reason = "You can add at most 5 deadlines per day.";
  }

  if (reason) {
    await after.ref.update({
      status: "rejected",
      rejectReason: reason,
      updatedAt: FieldValue.serverTimestamp(),
    });
  } else {
    await after.ref.update({
      status: "confirmed",
      rejectReason: FieldValue.delete(),
      updatedAt: FieldValue.serverTimestamp(),
    });
  }
  logger.info("decision", { id, status: reason ? "rejected" : "confirmed", reason });
});