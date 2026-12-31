// Electricity bills, each { from, to, eur, kwh } with ISO dates, spread evenly over their days.
const DAY = 86_400_000;
export const daysIn = ({ from, to }) => Math.round((Date.parse(to) - Date.parse(from)) / DAY) + 1;

/** Cost of one day: { eur, estimated }. After the last bill it assumes that bill's daily rate. */
export function electricityOn(bills, iso) {
    const bill = bills.find((b) => b.from <= iso && iso <= b.to);
    if (bill) return { eur: bill.eur / daysIn(bill), estimated: false };
    const latest = bills.reduce((a, b) => (!a || b.to > a.to ? b : a), null);
    if (latest && iso > latest.to) return { eur: latest.eur / daysIn(latest), estimated: true };
    return { eur: 0, estimated: false };
}

export function electricityBetween(bills, from, to) {
    const total = { eur: 0, estimated: false };
    for (let t = Date.parse(from); t <= Date.parse(to); t += DAY) {
        const day = electricityOn(bills, new Date(t).toISOString().slice(0, 10));
        total.eur += day.eur;
        total.estimated ||= day.estimated;
    }
    return total;
}

/** Accepts "25,40" as well as "25.40". Empty gives null, anything else invalid gives NaN. */
export const parseAmount = (text) => (text.trim() === '' ? null : Number(text.trim().replace(',', '.')));

/** Returns an Italian error message, or null when the bill can be saved. */
export function billProblem(bill, others) {
    if (!bill.from || !bill.to || bill.to < bill.from) return 'Controlla le date: la fine deve essere dopo l’inizio.';
    if (daysIn(bill) > 366) return 'Il periodo è più lungo di un anno.';
    if (!(bill.eur > 0 && bill.eur < 10_000)) return 'Inserisci un importo valido, per esempio 25,40.';
    if (bill.kwh !== null && !(bill.kwh >= 0 && bill.kwh < 100_000)) return 'Controlla i kWh.';
    // Same start date replaces the saved bill.
    if (others.some((b) => b.from !== bill.from && b.from <= bill.to && bill.from <= b.to)) return 'Questo periodo si sovrappone a una bolletta già inserita.';
    return null;
}
