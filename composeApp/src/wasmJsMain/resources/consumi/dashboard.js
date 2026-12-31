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

export function renderDashboard(root, { days, rooms }, rate) {
    const last = Object.keys(days).sort().at(-1);
    const month = last.slice(0, 7);
    const year = last.slice(0, 4);
    root.replaceChildren(
        el('div', 'tiles',
            tile(date(last, { weekday: 'long', day: 'numeric', month: 'long' }), days[last], rate, 'ultimo giorno disponibile'),
            tile(date(last, { month: 'long' }), sum(days, month), rate, `fino al ${shortDay(last)}`),
            tile(year, sum(days, year), rate, `dal ${shortDay(Object.keys(days).filter((d) => d.startsWith(year)).sort()[0])}`)),
        dailyPanel(days, rate),
        roomsPanel(rooms, month, rate),
        el('p', 'soft', `Stima della sola quota a consumo, a ${rate.toLocaleString('it-IT', { maximumFractionDigits: 6 })} € per unità. I costi fissi non sono inclusi.`),
    );
}
