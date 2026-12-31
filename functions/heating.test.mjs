import assert from 'node:assert/strict';
import { test } from 'node:test';
import { heatingByYear, romeToday } from './heating.mjs';

const day = (iso, value, extra = {}) => ({ date: Date.parse(iso), value, missingData: false, invalid: false, ...extra });
const series = (year, days) => ({ Unit: { consumptionsPerYear: { [year]: { consumptionsPerDay: Object.fromEntries(days.map((d, i) => [i + 1, d])) } } } });
const response = (days) => ({
  consumptionByType: { HEATING: series(2040, days) },
  consumptionByRoom: { 'modules.rooms.kitchen': { HEATING: series(2040, days) } },
});

test('leaves out today, missing and invalid days but keeps real zeros', () => {
  const out = heatingByYear(response([
    day('2040-12-27', 0), day('2040-12-28', 5, { missingData: true }),
    day('2040-12-29', 5, { invalid: true }), day('2040-12-30', 37), day('2040-12-31', 0),
  ]), '2040-12-31');
  assert.deepEqual(out['2040'].days, { '2040-12-27': 0, '2040-12-30': 37 });
  assert.deepEqual(out['2040'].rooms.kitchen, out['2040'].days);
});

test('works out the whole building from the average flat', () => {
  const data = response([day('2040-12-29', 10), day('2040-12-30', 10)]);
  const unit = data.consumptionByType.HEATING.Unit;
  unit.avgConsumptionsPerYear = series(2040, [day('2040-12-29', 4.125), day('2040-12-30', 5)]).Unit.consumptionsPerYear;
  assert.deepEqual(heatingByYear(data, '2040-12-31')['2040'].building, {});
  unit.consumptionStatistics = { 2040: { totalRealestateConsumption: 73, averageRealestateConsumption: 9.125 } };
  assert.deepEqual(heatingByYear(data, '2040-12-31')['2040'].building, { '2040-12-29': 33, '2040-12-30': 40 });
});

test('picks up 31 December on 1 January', () => {
  assert.equal(heatingByYear(response([day('2040-12-31', 40)]), '2041-01-01')['2040'].days['2040-12-31'], 40);
});

test('fails instead of overwriting good data with nothing', () => {
  assert.throws(() => heatingByYear({}, '2040-12-31'), /no daily/);
});

test('uses the Italian date around midnight', () => {
  assert.equal(romeToday(new Date('2040-12-30T23:30:00Z')), '2040-12-31');
});
