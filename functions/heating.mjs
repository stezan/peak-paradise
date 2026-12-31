// Turns a Techem DAILY response into one small document per year, keyed by ISO date.
const isoDay = (ms) => new Date(ms).toISOString().slice(0, 10);

export const romeToday = (now = new Date()) =>
  new Intl.DateTimeFormat('en-CA', { timeZone: 'Europe/Rome' }).format(now);

function daysOf(series, year, today) {
  const days = {};
  for (const day of Object.values(series?.consumptionsPerYear?.[year]?.consumptionsPerDay ?? {})) {
    if (!day || day.missingData || day.invalid || !Number.isFinite(day.value)) continue;
    const date = isoDay(day.date);
    // Techem reports 0 for the current day until it closes, so leave it out.
    if (date < today) days[date] = day.value;
  }
  return days;
}

export function heatingByYear(response, today) {
  const total = response?.consumptionByType?.HEATING?.Unit;
  // Room keys are flat translation keys, such as "modules.rooms.kitchen".
  const rooms = Object.entries(response?.consumptionByRoom ?? {})
    .map(([key, data]) => [key.split('.').at(-1), data]);
  const result = {};
  for (const year of Object.keys(total?.consumptionsPerYear ?? {})) {
    const days = daysOf(total, year, today);
    if (!Object.keys(days).length) continue;
    result[year] = { days, rooms: {} };
    for (const [room, data] of rooms) {
      const roomDays = daysOf(data?.HEATING?.Unit, year, today);
      if (Object.keys(roomDays).length) result[year].rooms[room] = roomDays;
    }
  }
  if (!Object.keys(result).length) throw new Error('Techem returned no daily heating readings');
  return result;
}
