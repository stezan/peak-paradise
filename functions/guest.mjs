// Works out the current stay from Airbnb's calendar and what its guests may see.
const MAX_BLOCK_NIGHTS = 30; // longer blocks are closed seasons, not direct bookings
const DAY_MS = 86_400_000;
const addDays = (iso, n) => new Date(Date.parse(iso) + n * DAY_MS).toISOString().slice(0, 10);

export async function fetchCalendar(link) {
  const url = new URL(link.trim());
  if (url.protocol !== 'https:' || !/^www\.airbnb\.[a-z.]+$/.test(url.hostname)) {
    throw new Error('AIRBNB_ICAL_URL is not an Airbnb link');
  }
  const res = await fetch(url, { signal: AbortSignal.timeout(20_000) });
  const text = await res.text();
  if (!res.ok || !text.startsWith('BEGIN:VCALENDAR')) throw new Error(`Airbnb calendar failed: HTTP ${res.status}`);
  return text;
}

// Only dates are read: guest details in the calendar are ignored.
export function staysFrom(ics) {
  const lines = ics.replace(/\r?\n[ \t]/g, '');
  const date = (event, field) => {
    const m = event.match(new RegExp(`^${field}[^:\\n]*:(\\d{4})(\\d{2})(\\d{2})`, 'm'));
    return m && `${m[1]}-${m[2]}-${m[3]}`;
  };
  return [...lines.matchAll(/BEGIN:VEVENT([\s\S]*?)END:VEVENT/g)].flatMap(([, event]) => {
    const start = date(event, 'DTSTART');
    const end = date(event, 'DTEND');
    if (!start || !end) return [];
    const nights = (Date.parse(end) - Date.parse(start)) / DAY_MS;
    const reserved = /^SUMMARY[^:\n]*:\s*Reserved/im.test(event);
    return reserved || nights <= MAX_BLOCK_NIGHTS ? [{ start, end }] : [];
  });
}

// On a changeover day the arriving guests win.
export const currentStay = (stays, today) => stays
  .filter((s) => s.start <= today && today <= s.end)
  .sort((a, b) => b.start.localeCompare(a.start))[0] ?? null;

// Nothing from before the stay is exposed, except one rounded typical day.
export function guestView(years, stay, today, eurPerUnit) {
  if (!stay) return { stay: null };
  const allDays = Object.assign({}, ...Object.values(years).map((y) => y.days));
  const from = addDays(stay.start, 1); // arrival day includes heating from before check-in
  const during = ([date]) => date >= from && date < stay.end && date < today;
  const days = Object.fromEntries(Object.entries(allDays).filter(during));
  const rooms = {};
  for (const year of Object.values(years)) {
    for (const [room, roomDays] of Object.entries(year.rooms)) {
      const units = Object.entries(roomDays).filter(during).reduce((sum, [, v]) => sum + v, 0);
      rooms[room] = (rooms[room] ?? 0) + units;
    }
  }
  const before = Object.entries(allDays)
    .filter(([date, v]) => date >= addDays(stay.start, -30) && date < stay.start && v > 0)
    .map(([, v]) => v).sort((a, b) => a - b);
  const typical = before.length >= 7 ? Math.round(before[Math.floor(before.length / 2)]) : null;
  return { stay, days, rooms, typical, eurPerUnit };
}
