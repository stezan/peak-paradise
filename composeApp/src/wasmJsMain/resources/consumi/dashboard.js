// Draws the dashboard from heating readings, { days: {iso: units}, rooms: {key: {iso: units}} }, and electricity bills.
import { billProblem, daysIn, electricityBetween, parseAmount } from './bills.js';

const ROOMS = { kitchen: 'Cucina', livingRoom: 'Soggiorno', bathroom: 'Bagno', bedroom_2: 'Camera', hallway_2: 'Disimpegno' };
const euro = new Intl.NumberFormat('it-IT', { style: 'currency', currency: 'EUR' });
const number = new Intl.NumberFormat('it-IT');
const date = (iso, options) => new Intl.DateTimeFormat('it-IT', { timeZone: 'UTC', ...options }).format(new Date(`${iso}T00:00:00Z`));
const shortDay = (iso) => date(iso, { day: 'numeric', month: 'short' });
const sum = (days, prefix = '') => Object.entries(days).reduce((s, [d, v]) => (d.startsWith(prefix) ? s + v : s), 0);

function el(tag, className, ...children) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    node.append(...children);
    return node;
}

// Spreads the costs that don't follow our own units over the heating days, 1 November to 30 April.
function otherCostsPerDay(bill) {
    const isHeating = (iso) => iso.slice(5, 7) >= '11' || iso.slice(5, 7) <= '04';
    return (iso) => {
        if (!isHeating(iso)) return 0;
        const spring = Number(iso.slice(0, 4)) + (iso.slice(5, 7) >= '11' ? 1 : 0);
        const heatingDays = (Date.UTC(spring, 4, 1) - Date.UTC(spring - 1, 10, 1)) / 86_400_000;
        return (bill.lastBillInvoluntaryEur + bill.lastBillFixedEur) / heatingDays;
    };
}

function tile(label, units, rate, note, others) {
    return el('div', 'tile', el('div', 'label', label), el('div', 'value', euro.format(units * rate)),
        ...(others === null ? [] : [el('div', 'full', `${euro.format(units * rate + others)} con tutte le voci`)]),
        el('div', 'soft', `${number.format(units)} unità · ${note}`));
}

function dailyPanel(days, rate, other) {
    const full = (iso, units) => euro.format(units * rate + other(iso));
    const recent = Object.entries(days).sort().slice(-30);
    const max = Math.max(...recent.map(([, v]) => v), 1);
    const peak = recent.findLastIndex(([, v]) => v === max);
    const panel = el('section', 'panel', el('h2', '', `Ultimi ${recent.length} giorni`), el('div', 'soft', 'Costo a consumo stimato al giorno'));
    const tip = el('div', 'tip');
    tip.hidden = true;
    const bars = el('div', 'bars');
    recent.forEach(([iso, units], i) => {
        const fill = el('i');
        fill.style.height = `${(units / max) * 88}%`;
        const bar = el('div', 'bar');
        if (i === peak || i === recent.length - 1) {
            // Skip the peak label when it would collide with the last one.
            if (i === recent.length - 1 || recent.length - 1 - i > 4) bar.append(el('b', '', euro.format(units * rate)));
        }
        bar.append(fill);
        bar.tabIndex = 0;
        bar.setAttribute('role', 'img');
        bar.setAttribute('aria-label', `${shortDay(iso)}: ${euro.format(units * rate)}, ${number.format(units)} unità${other ? `, ${full(iso, units)} con tutte le voci` : ''}`);
        const show = () => {
            tip.replaceChildren(el('strong', '', euro.format(units * rate)), `${shortDay(iso)} · ${number.format(units)} unità${other ? ` · ${full(iso, units)} con tutte le voci` : ''}`);
            tip.hidden = false;
            const x = bar.offsetLeft + bar.offsetWidth / 2 - tip.offsetWidth / 2;
            tip.style.left = `${Math.max(0, Math.min(x, panel.clientWidth - tip.offsetWidth))}px`;
            tip.style.top = `${bars.offsetTop - 28}px`;
        };
        bar.addEventListener('pointerenter', show);
        bar.addEventListener('focus', show);
        for (const event of ['pointerleave', 'blur']) bar.addEventListener(event, () => { tip.hidden = true; });
        bars.append(bar);
    });
    const body = el('tbody', '', ...recent.toReversed().map(([iso, units]) =>
        el('tr', '', el('td', '', shortDay(iso)), el('td', '', number.format(units)), el('td', '', euro.format(units * rate)), ...(other ? [el('td', '', full(iso, units))] : []))));
    const table = el('table', '', el('thead', '', el('tr', '', el('th', '', 'Giorno'), el('th', '', 'Unità'), el('th', '', 'A consumo'), ...(other ? [el('th', '', 'Completo')] : []))), body);
    panel.append(bars, el('div', 'axis soft', el('span', '', shortDay(recent[0][0])), el('span', '', shortDay(recent.at(-1)[0]))),
        tip, el('details', '', el('summary', '', 'Mostra tabella'), table));
    return panel;
}

function roomsPanel(rooms, month, rate) {
    const totals = Object.entries(rooms).map(([key, days]) => [ROOMS[key] ?? key, sum(days, month)]).sort((a, b) => b[1] - a[1]);
    const max = Math.max(...totals.map(([, v]) => v), 1);
    return el('section', 'panel', el('h2', '', 'Per stanza'), el('div', 'soft', `Costo stimato, ${date(`${month}-01`, { month: 'long', year: 'numeric' })}`),
        ...totals.map(([name, units]) => {
            const fill = el('i');
            fill.style.width = `${(units / max) * 100}%`;
            return el('div', 'room', el('span', '', name), el('div', '', fill), el('span', '', euro.format(units * rate)));
        }));
}

// Techem bills from 1 July to 30 June.
function seasonOf(iso) {
    const start = Number(iso.slice(0, 4)) - (iso.slice(5, 7) < '07' ? 1 : 0);
    return { from: `${start}-07-01`, name: `${start}/${String(start + 1).slice(2)}` };
}

// The variable cost is a pool shared by consumption, so the bill follows our share of the
// building's units. That pool and the involuntary share are fuel: both follow its total cost.
function seasonPanel(season, used, buildingUsed, bill) {
    const pool = bill.lastBillBuildingUnits * bill.eurPerUnit;
    const lastShare = bill.lastBillUnits / bill.lastBillBuildingUnits;
    const share = used / buildingUsed;
    const costs = (s, fuel = 1) => {
        const parts = [pool * s * fuel, bill.lastBillInvoluntaryEur * fuel, bill.lastBillFixedEur];
        return [...parts, parts.reduce((x, y) => x + y)];
    };
    const percent = (v) => `${Math.round(v * 100)}%`;
    const before = costs(lastShare);
    const now = costs(share);
    const names = ['A consumo', 'Quota involontaria', 'Caldaia e noleggio', 'Totale'];
    const row = (...cells) => el('tr', '', ...cells.map((c) => el('td', '', c)));
    const fill = el('i');
    fill.style.width = percent(share);
    return el('section', 'panel', el('h2', '', `Stagione ${season.name}`),
        el('div', 'soft', 'La vostra parte dei consumi di tutto il condominio, dal 1° luglio'),
        el('div', 'meter', fill),
        el('div', '', `${number.format(used)} unità su ${number.format(buildingUsed)}: il ${percent(share)}. La stagione scorsa era il ${percent(lastShare)}.`),
        el('table', 'costs',
            el('thead', '', el('tr', '', el('th', '', 'Costi'), el('th', '', 'Ultima fattura'), el('th', '', 'Stima stagione'))),
            el('tbody', '', ...names.map((name, i) => row(name, euro.format(before[i]), euro.format(now[i]))))),
        el('p', 'soft', `La stima suppone che la vostra parte resti il ${percent(share)} e che il condominio spenda in gasolio quanto l’anno scorso. `
            + `Con una spesa in gasolio del 20% più bassa o più alta, il totale andrebbe da ${euro.format(costs(share, 0.8)[3])} a ${euro.format(costs(share, 1.2)[3])}.`));
}

function totalTile(label, heating, electricity, note) {
    return el('div', 'tile', el('div', 'label', label), el('div', 'value', euro.format(heating + electricity.eur)),
        el('div', '', `Riscaldamento ${euro.format(heating)}`),
        el('div', '', `Elettricità ${euro.format(electricity.eur)}${electricity.estimated ? ' (stima)' : ''}`),
        el('div', 'soft', note));
}

function electricityPanel(bills, { save, remove }) {
    const panel = el('section', 'panel', el('h2', 'group', 'Elettricità'));
    const problem = el('p');
    problem.setAttribute('role', 'alert');
    problem.hidden = true;
    const attempt = async (action, button) => {
        button.disabled = true;
        try {
            await action(); // redraws the page
        } catch {
            problem.textContent = 'Salvataggio non riuscito. Riprova.';
            problem.hidden = false;
            button.disabled = false;
        }
    };
    if (bills.length) {
        const rows = bills.map((bill) => {
            const button = el('button', 'outline', 'Elimina');
            button.setAttribute('aria-label', `Elimina la bolletta dal ${shortDay(bill.from)}`);
            // The second click confirms, so a stray tap can't delete a bill.
            button.onclick = () => {
                if (button.textContent === 'Elimina') button.textContent = 'Confermi?';
                else attempt(() => remove(bill), button);
            };
            button.onblur = () => { button.textContent = 'Elimina'; };
            return el('tr', '', el('td', '', `${shortDay(bill.from)} – ${date(bill.to, { day: 'numeric', month: 'short', year: 'numeric' })}`),
                el('td', '', euro.format(bill.eur)), el('td', '', bill.kwh === null ? '–' : number.format(bill.kwh)),
                el('td', '', euro.format(bill.eur / daysIn(bill))), el('td', '', button));
        });
        const table = el('table', '', el('thead', '', el('tr', '', ...['Periodo', 'Totale', 'kWh', 'Al giorno', ''].map((h) => el('th', '', h)))), el('tbody', '', ...rows));
        panel.append(el('p', 'soft', 'Ogni bolletta è divisa in parti uguali tra i suoi giorni. Dopo l’ultima bolletta si usa la sua media, indicata come stima.'), table);
    } else {
        panel.append(el('p', '', 'Nessuna bolletta. Aggiungi la prima per vedere il costo totale.'));
    }

    const form = el('form', 'bill');
    const field = (name, label, attributes) => {
        const input = el('input');
        Object.assign(input, { id: `bill-${name}`, name, ...attributes });
        const caption = el('label', '', label);
        caption.htmlFor = input.id;
        form.append(el('div', '', caption, input));
        return input;
    };
    const from = field('from', 'Dal', { type: 'date', required: true });
    const to = field('to', 'Al', { type: 'date', required: true });
    const eur = field('eur', 'Totale in €', { inputMode: 'decimal', required: true, autocomplete: 'off' });
    const kwh = field('kwh', 'kWh (facoltativo)', { inputMode: 'decimal', autocomplete: 'off' });
    const submit = el('button', 'solid', 'Salva');
    form.append(submit, problem);
    form.onsubmit = (event) => {
        event.preventDefault();
        const bill = { from: from.value, to: to.value, eur: parseAmount(eur.value), kwh: parseAmount(kwh.value) };
        problem.textContent = billProblem(bill, bills) ?? '';
        problem.hidden = !problem.textContent;
        if (problem.hidden) attempt(() => save(bill), submit);
    };
    panel.append(el('h2', 'costs', 'Aggiungi bolletta'), form);
    return panel;
}

export function renderDashboard(root, { days, rooms, building = {} }, pricing, bills, actions) {
    const rate = pricing.eurPerUnit;
    const last = Object.keys(days).sort().at(-1);
    const month = last.slice(0, 7);
    const season = seasonOf(last);
    const sinceStart = (series) => Object.entries(series).reduce((s, [d, v]) => (d >= season.from ? s + v : s), 0);
    const used = sinceStart(days);
    const buildingUsed = sinceStart(building);
    const hasBill = ['lastBillUnits', 'lastBillFixedEur', 'lastBillInvoluntaryEur', 'lastBillBuildingUnits'].every((k) => pricing[k]);
    const other = hasBill ? otherCostsPerDay(pricing) : null;
    const others = (from) => (other ? Object.keys(days).reduce((s, d) => (d >= from ? s + other(d) : s), 0) : null);
    const heatingSince = (from) => Object.entries(days).reduce((s, [d, v]) => (d >= from ? s + v * rate : s), 0) + (others(from) ?? 0);
    const lastDay = date(last, { weekday: 'long', day: 'numeric', month: 'long' });
    const monthName = date(last, { month: 'long' });
    const firstBill = bills.at(-1)?.from;
    const total = (label, from, note) => totalTile(label, heatingSince(from), electricityBetween(bills, from, last), note);
    const totals = bills.length ? [el('h2', 'group', 'Totale'), el('div', 'tiles',
        total(lastDay, last, 'ultimo giorno disponibile'),
        total(monthName, `${month}-01`, `fino al ${shortDay(last)}`),
        total(`Stagione ${season.name}`, season.from, firstBill > season.from ? `dal 1 lug · elettricità dal ${shortDay(firstBill)}` : 'dal 1 lug'))] : [];
    root.replaceChildren(
        ...totals,
        el('h2', 'group', 'Riscaldamento'),
        el('div', 'tiles',
            tile(lastDay, days[last], rate, 'ultimo giorno disponibile', others(last)),
            tile(monthName, sum(days, month), rate, `fino al ${shortDay(last)}`, others(`${month}-01`)),
            tile(`Stagione ${season.name}`, used, rate, 'dal 1 lug', others(season.from))),
        dailyPanel(days, rate, other),
        roomsPanel(rooms, month, rate),
        ...(hasBill && buildingUsed ? [seasonPanel(season, used, buildingUsed, pricing)] : []),
        el('p', 'soft', `Le cifre grandi e i grafici mostrano la sola parte a consumo, a ${rate.toLocaleString('it-IT', { maximumFractionDigits: 6 })} € per unità. È il prezzo dell’ultima fattura: quello di quest’anno dipenderà dal gasolio e dai consumi di tutti. “Con tutte le voci” aggiunge quota involontaria, caldaia e noleggio dell’ultima fattura, divisi in parti uguali tra i giorni di riscaldamento (1° novembre – 30 aprile).`),
        electricityPanel(bills, actions),
    );
}
