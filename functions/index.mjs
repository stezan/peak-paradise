import { randomBytes } from 'node:crypto';
import { initializeApp } from 'firebase-admin/app';
import { FieldValue, getFirestore } from 'firebase-admin/firestore';
import { logger } from 'firebase-functions';
import { defineSecret, defineString } from 'firebase-functions/params';
import { onSchedule } from 'firebase-functions/v2/scheduler';
import { currentStay, fetchCalendar, guestView, staysFrom } from './guest.mjs';
import { heatingByYear, romeToday } from './heating.mjs';
import { TechemSession } from './techem.mjs';

initializeApp();

const techemEmail = defineSecret('TECHEM_EMAIL');
const techemPassword = defineSecret('TECHEM_PASSWORD');
const airbnbCalendar = defineSecret('AIRBNB_ICAL_URL');
// Firebase Auth user IDs, not emails: anyone could register an account with any email.
const allowedUids = defineString('ALLOWED_UIDS');
// From the latest Techem statement, which runs from 1 July to 30 June.
const eurPerUnit = defineString('EUR_PER_UNIT');
const lastBillUnits = defineString('LAST_BILL_UNITS');
const lastBillFixedEur = defineString('LAST_BILL_FIXED_EUR');
const lastBillInvoluntaryEur = defineString('LAST_BILL_INVOLUNTARY_EUR');
const lastBillBuildingUnits = defineString('LAST_BILL_BUILDING_UNITS');

export const syncTechem = onSchedule({
  schedule: '30 9 * * *',
  timeZone: 'Europe/Rome',
  region: 'europe-west1',
  memory: '256MiB',
  timeoutSeconds: 120,
  maxInstances: 1,
  retryCount: 0, // repeated failed logins could lock the Techem account
  secrets: [techemEmail, techemPassword, airbnbCalendar],
}, async () => {
  const today = romeToday();
  const techem = new TechemSession();
  await techem.login(techemEmail.value(), techemPassword.value());
  const units = await techem.unitIds();
  if (units.length !== 1) throw new Error(`Expected one flat, found ${units.length}`);

  // The response covers last year too, so 31 December is still picked up on 1 January.
  const years = heatingByYear(
    await techem.consumption(units[0], 'DAILY', Number(today.slice(0, 4))), today,
  );

  const rate = Number(eurPerUnit.value());
  if (!(rate > 0)) throw new Error('EUR_PER_UNIT must be a positive number');
  const db = getFirestore();
  const batch = db.batch();
  for (const [year, data] of Object.entries(years)) {
    batch.set(db.doc(`heating/${year}`), { ...data, updatedAt: FieldValue.serverTimestamp() });
  }
  batch.set(db.doc('settings/pricing'), {
    eurPerUnit: rate,
    lastBillUnits: Number(lastBillUnits.value()) || null,
    lastBillFixedEur: Number(lastBillFixedEur.value()) || null,
    lastBillInvoluntaryEur: Number(lastBillInvoluntaryEur.value()) || null,
    lastBillBuildingUnits: Number(lastBillBuildingUnits.value()) || null,
  });
  batch.set(db.doc('settings/access'), {
    uids: allowedUids.value().split(',').map((id) => id.trim()).filter(Boolean),
  });
  await batch.commit();
  logger.info('Techem sync done', { years: Object.keys(years) });

  // Runs after the readings are saved, so a calendar problem can't lose them.
  const stay = currentStay(staysFrom(await fetchCalendar(airbnbCalendar.value())), today);
  const linkRef = db.doc('settings/guestLink');
  let token = (await linkRef.get()).data()?.token;
  if (!token) {
    token = randomBytes(24).toString('base64url');
    await linkRef.set({ token });
  }
  await db.doc(`guest/${token}`).set({
    ...guestView(years, stay, today, rate), updatedAt: FieldValue.serverTimestamp(),
  });
  logger.info('Guest screen updated', { hasStay: !!stay });
});
