import assert from 'node:assert/strict';
import { test } from 'node:test';
import { readFile } from 'node:fs/promises';

// The page's module has no package.json beside it, so load it explicitly as an ES module.
const source = await readFile(new URL('../composeApp/src/wasmJsMain/resources/consumi/bills.js', import.meta.url), 'utf8');
const { billProblem, daysIn, electricityBetween, electricityOn, parseAmount } = await import(`data:text/javascript,${encodeURIComponent(source)}`);

const june = { from: '2040-06-01', to: '2040-06-30', eur: 30, kwh: null };

test('splits a bill evenly and keeps its total', () => {
  assert.equal(daysIn(june), 30);
  assert.deepEqual(electricityOn([june], '2040-06-30'), { eur: 1, estimated: false });
  assert.equal(electricityBetween([june], '2040-05-01', '2040-06-30').eur, 30);
});

test('estimates days after the last bill, not before the first', () => {
  assert.deepEqual(electricityOn([june], '2040-07-05'), { eur: 1, estimated: true });
  assert.deepEqual(electricityOn([june], '2040-05-31'), { eur: 0, estimated: false });
  assert.deepEqual(electricityOn([], '2040-05-31'), { eur: 0, estimated: false });
});

test('checks a bill before saving', () => {
  assert.equal(parseAmount('30,50'), 30.5);
  assert.equal(parseAmount(' '), null);
  assert.equal(billProblem(june, [june]), null);
  assert.match(billProblem({ ...june, from: '2040-06-15', to: '2040-07-14' }, [june]), /sovrappone/);
  assert.match(billProblem({ ...june, to: '2040-05-01' }, []), /date/);
  assert.match(billProblem({ ...june, eur: NaN }, []), /importo/);
});
