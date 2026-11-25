import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

admin.initializeApp();
const db = admin.firestore();

/**
 * Cloud Function: Atomic Laundry Slot Reservation
 * Prevents double-booking by using an admin Firestore transaction.
 */
export const reserveLaundrySlot = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "User must be authenticated.");
  }

  const { machineId, date, startTime, endTime, userName, studentId } = data;
  const userId = context.auth.uid;

  if (!machineId || !date || !startTime || !endTime) {
    throw new functions.https.HttpsError("invalid-argument", "Missing required booking details.");
  }

  // Deterministic slot document ID
  const slotDocId = `${machineId}_${date}_${startTime.replace(":", "")}`;
  const bookingRef = db.collection("bookings").doc(slotDocId);

  return db.runTransaction(async (transaction) => {
    const doc = await transaction.get(bookingRef);

    if (doc.exists) {
      const existingStatus = doc.data()?.status;
      if (existingStatus !== "CANCELLED") {
        throw new functions.https.HttpsError(
          "already-exists",
          `Slot ${startTime} - ${endTime} for machine ${machineId} is already reserved.`
        );
      }
    }

    const bookingPayload = {
      bookingId: slotDocId,
      userId: userId,
      userName: userName || "Student",
      studentId: studentId || "",
      machineId: machineId,
      date: date,
      startTime: startTime,
      endTime: endTime,
      status: "UPCOMING",
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    };

    transaction.set(bookingRef, bookingPayload);
    return { success: true, bookingId: slotDocId };
  });
});

/**
 * Cloud Function Trigger: Send Push Notification on Booking Confirmation
 */
export const onBookingCreated = functions.firestore
  .document("bookings/{bookingId}")
  .onCreate(async (snapshot) => {
    const booking = snapshot.data();
    if (!booking) return;

    const userDoc = await db.collection("users").doc(booking.userId).get();
    const fcmToken = userDoc.data()?.fcmToken;

    if (fcmToken) {
      const payload = {
        notification: {
          title: "Laundry Slot Reserved! 🧺",
          body: `Machine ${booking.machineId} reserved for ${booking.date} at ${booking.startTime}.`,
        },
        data: {
          bookingId: booking.bookingId,
          type: "BOOKING_SUCCESS",
        },
      };

      await admin.messaging().sendToDevice(fcmToken, payload);
    }
  });
