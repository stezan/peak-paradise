// Tests a scripted Techem login. Prompts for the login, saves nothing, prints only counts.
import { createInterface } from 'node:readline/promises';
import { Writable } from 'node:stream';
import { TechemSession } from './techem.mjs';

if (!process.stdin.isTTY) {
  console.error('Run this in a normal terminal window so the password can be typed hidden.');
  process.exit(1);
}
let muted = false;
const output = new Writable({
  write(chunk, _enc, done) { if (!muted) process.stdout.write(chunk); done(); },
});
const rl = createInterface({ input: process.stdin, output, terminal: true, historySize: 0 });
const email = (await rl.question('Techem email: ')).trim();
process.stdout.write('Techem password (hidden): ');
muted = true;
const password = await rl.question('');
muted = false;
rl.close();
console.log();

try {
  const techem = new TechemSession();
  await techem.login(email, password);
  const units = await techem.unitIds();
  console.log(`Login OK, flats found: ${units.length}`);
  const year = new Date().getFullYear();
  for (const unit of units) {
    const data = await techem.consumption(unit, 'DAILY', year);
    const days = data.consumptionByType?.HEATING?.Unit?.consumptionsPerYear?.[year]?.consumptionsPerDay;
    console.log(`Daily heating readings for ${year}: ${Object.keys(days ?? {}).length}`);
  }
} catch (error) {
  console.error(`FAILED: ${error.message}`);
  process.exitCode = 1;
}
