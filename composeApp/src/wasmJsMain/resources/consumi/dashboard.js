// Draws the heating dashboard from { days: {iso: units}, rooms: {key: {iso: units}} }.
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

function tile(label, units, rate, note) {
    return el('div', 'tile', el('div', 'label', label), el('div', 'value', euro.format(units * rate)),
        el('div', 'soft', `${number.format(units)} unità · ${note}`));
}

function dailyPanel(days, rate) {
    const recent = Object.entries(days).sort().slice(-30);
    const max = Math.max(...recent.map(([, v]) => v), 1);
    const peak = recent.findLastIndex(([, v]) => v === max);
    const panel = el('section', 'panel', el('h2', '', `Ultimi ${recent.length} giorni`), el('div', 'soft', 'Costo stimato al giorno'));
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
        bar.setAttribute('aria-label', `${shortDay(iso)}: ${euro.format(units * rate)}, ${number.format(units)} unità`);
        const show = () => {
            tip.replaceChildren(el('strong', '', euro.format(units * rate)), `${shortDay(iso)} · ${number.format(units)} unità`);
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
        el('tr', '', el('td', '', shortDay(iso)), el('td', '', number.format(units)), el('td', '', euro.format(units * rate)))));
    const table = el('table', '', el('thead', '', el('tr', '', el('th', '', 'Giorno'), el('th', '', 'Unità'), el('th', '', 'Stima'))), body);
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
    return { from: `${start}-07-01`, heatingEnd: `${start + 1}-04-30`, name: `${start}/${String(start + 1).slice(2)}` };
}

function seasonPanel(days, last, season, used, { eurPerUnit: rate, lastBillUnits, lastBillFixedEur }) {
    const share = Math.round((used / lastBillUnits) * 100);
    const fill = el('i');
    fill.style.width = `${Math.min(share, 100)}%`;
    const row = (...cells) => el('tr', '', ...cells.map((c) => el('td', '', c)));
    const costs = (units) => [units * rate, lastBillFixedEur, units * rate + lastBillFixedEur];
    const before = costs(lastBillUnits);

    // Assumes the last 30 days' pace holds until the heating is switched off on 30 April.
    const daysLeft = Math.round((Date.parse(season.heatingEnd) - Date.parse(last)) / 86_400_000);
    const recent = Object.entries(days).filter(([d]) => d >= season.from).sort().slice(-30).map(([, v]) => v);
    const pace = recent.reduce((s, v) => s + v, 0) / recent.length;
    const projected = daysLeft > 0 && recent.length === 30 ? Math.round(used + pace * daysLeft) : null;
    const now = projected && costs(projected);

    const head = el('tr', '', el('th', '', 'Costi'), el('th', '', 'Ultima fattura'), ...(now ? [el('th', '', 'A questo ritmo')] : []));
    const names = ['A consumo', 'Fissi e involontari', 'Totale'];
    const table = el('table', 'costs', el('thead', '', head), el('tbody', '',
        row('Unità', number.format(lastBillUnits), ...(now ? [number.format(projected)] : [])),
        ...names.map((name, i) => row(name, euro.format(before[i]), ...(now ? [euro.format(now[i])] : [])))));
    return el('section', 'panel', el('h2', '', `Stagione ${season.name}`),
        el('div', 'soft', 'Confronto con l’ultima fattura Techem, da luglio a giugno'),
        el('div', 'meter', fill), el('div', '', `${number.format(used)} unità su ${number.format(lastBillUnits)}: il ${share}% dell’intera stagione scorsa`),
        table, el('p', 'soft', now
            ? 'La proiezione estende il ritmo degli ultimi 30 giorni fino al 30 aprile, con le tariffe dell’ultima fattura. Non tiene conto del meteo.'
            : 'Calcolato con le tariffe dell’ultima fattura.'));
}

export function renderDashboard(root, { days, rooms }, pricing) {
    const rate = pricing.eurPerUnit;
    const last = Object.keys(days).sort().at(-1);
    const month = last.slice(0, 7);
    const season = seasonOf(last);
    const used = Object.entries(days).reduce((s, [d, v]) => (d >= season.from ? s + v : s), 0);
    root.replaceChildren(
        el('div', 'tiles',
            tile(date(last, { weekday: 'long', day: 'numeric', month: 'long' }), days[last], rate, 'ultimo giorno disponibile'),
            tile(date(last, { month: 'long' }), sum(days, month), rate, `fino al ${shortDay(last)}`),
            tile(`Stagione ${season.name}`, used, rate, 'dal 1 lug')),
        dailyPanel(days, rate),
        roomsPanel(rooms, month, rate),
        ...(pricing.lastBillUnits && pricing.lastBillFixedEur ? [seasonPanel(days, last, season, used, pricing)] : []),
        el('p', 'soft', `Stima della sola quota a consumo, a ${rate.toLocaleString('it-IT', { maximumFractionDigits: 6 })} € per unità. Nei grafici i costi fissi e involontari non sono inclusi.`),
    );
}
