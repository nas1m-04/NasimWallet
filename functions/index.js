/**
 * Firebase Functions v2 — перевод средств + запись в transactions
 */

const { setGlobalOptions } = require('firebase-functions/v2/options');
const { onCall, HttpsError } = require('firebase-functions/v2/https');

const { initializeApp } = require('firebase-admin/app');
const { getFirestore, FieldValue } = require('firebase-admin/firestore');

setGlobalOptions({
  region: 'us-central1',   // общий регион по умолчанию
  maxInstances: 10,
});

initializeApp();
const db = getFirestore();

/**
 * Callable: transferBalance
 * Вход: { senderPhone: string, receiverPhone: string, amount: number }
 * Действия:
 *   1) Проверка входных данных
 *   2) Атомарно обновляем балансы sender/receiver
 *   3) Создаём документ в коллекции "transactions"
 * Выход: { success: true, message: string, txId: string }
 */
exports.transferBalance = onCall(async (request) => {
  const { senderPhone, receiverPhone, amount } = request.data || {};
  const amt = Number(amount);

  // --- Валидируем вход ---
  if (!senderPhone || !receiverPhone || !Number.isFinite(amt) || amt <= 0) {
    throw new HttpsError('invalid-argument', 'Invalid sender, receiver, or amount.');
  }
  if (senderPhone === receiverPhone) {
    throw new HttpsError('failed-precondition', 'Cannot transfer to yourself.');
  }

  const senderRef = db.collection('users').doc(String(senderPhone));
  const receiverRef = db.collection('users').doc(String(receiverPhone));

  // --- Транзакция по балансам ---
  await db.runTransaction(async (tx) => {
    const [sSnap, rSnap] = await Promise.all([tx.get(senderRef), tx.get(receiverRef)]);

    if (!sSnap.exists) throw new HttpsError('not-found', 'Sender not found.');
    if (!rSnap.exists) throw new HttpsError('not-found', 'Receiver not found.');

    // Баланс может храниться строкой — приводим к числу
    const sBal = Number(sSnap.get('balance') ?? 0);
    const rBal = Number(rSnap.get('balance') ?? 0);

    if (!Number.isFinite(sBal) || !Number.isFinite(rBal)) {
      throw new HttpsError('failed-precondition', 'Invalid balance type.');
    }
    if (sBal < amt) {
      throw new HttpsError('failed-precondition', 'Insufficient funds.');
    }

    // Пишем обратно строкой, чтобы не ломать текущую схему
    tx.update(senderRef, { balance: String(sBal - amt) });
    tx.update(receiverRef, { balance: String(rBal + amt) });
  });

  // --- Запись транзакции ---
  const txDoc = await db.collection('transactions').add({
    from: String(senderPhone),
    to: String(receiverPhone),
    amount: amt,
    timestamp: FieldValue.serverTimestamp(), // серверное время
    // participants: [String(senderPhone), String(receiverPhone)],
    // status: 'success',
  });

  return {
    success: true,
    message: 'Transfer completed successfully',
    txId: txDoc.id,
  };
});
