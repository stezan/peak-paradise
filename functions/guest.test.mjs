import assert from 'node:assert/strict';
import { test } from 'node:test';
import { currentStay, guestView, staysFrom } from './guest.mjs';

const event = (start, end, summary) => `BEGIN:VEVENT\r\nDTSTART;VALUE=DATE:${start}\r\nDTEND;VALUE=DATE:${end}\r\nSUMMARY:${summary}\r\nEND:VEVENT\r\n`;
const ics = (...events) => `BEGIN:VCALENDAR\r\n${events.join('')}END:VCALENDAR`;

test('keeps bookings and short blocks, drops closed seasons', () => {
  assert.deepEqual(staysFrom(ics(
    event('20401229', '20410103', 'Airbnb (Not available)'),
    event('20410201', '20410320', 'Reserved'),
    event('20410331', '20420101', 'Airbnb (Not available)'),
  )), [{ start: '2040-12-29', end: '2041-01-03' }, { start: '2041-02-01', end: '2041-03-20' }]);
});

test('arriving guests win on a changeover day', () => {
  const stays = [{ start: '2041-01-03', end: '2041-01-08' }, { start: '2040-12-29', end: '2041-01-03' }];
  assert.equal(currentStay(stays, '2041-01-03').start, '2041-01-03');
  assert.equal(currentStay(stays, '2041-01-02').start, '2040-12-29');
  assert.equal(currentStay(stays, '2041-01-09'), null);
});

test('shows only full days of the stay, across New Year', () => {
  const years = {
    2040: { days: { '2040-12-28': 36, '2040-12-29': 36, '2040-12-30': 37, '2040-12-31': 40 }, rooms: { kitchen: { '2040-12-28': 9, '2040-12-30': 10 } } },
    2041: { days: { '2041-01-01': 30 }, rooms: { kitchen: { '2041-01-01': 5 } } },
  };
  const view = guestView(years, { start: '2040-12-29', end: '2041-01-03' }, '2041-01-02', 0.13);
  assert.deepEqual(view.days, { '2040-12-30': 37, '2040-12-31': 40, '2041-01-01': 30 });
  assert.deepEqual(view.rooms, { kitchen: 15 });
  assert.equal(view.typical, null);
});

test('exposes nothing between stays', () => {
  assert.deepEqual(guestView({ 2040: { days: { '2040-12-30': 37 }, rooms: {} } }, null, '2040-12-31', 0.13), { stay: null });
});
