// Draws the guest screen: every full day of the stay is a mountain, as high as its heating.
const ROOMS = {
    it: { kitchen: 'Cucina', livingRoom: 'Soggiorno', bathroom: 'Bagno', bedroom_2: 'Camera', hallway_2: 'Disimpegno' },
    en: { kitchen: 'Kitchen', livingRoom: 'Living room', bathroom: 'Bathroom', bedroom_2: 'Bedroom', hallway_2: 'Hallway' },
};
const TEXT = {
    it: {
        cost: 'riscaldamento, costo stimato', total: 'dal primo giorno intero', room: 'la stanza che ha usato di più', typical: 'giornata tipica',
        welcome: 'Benvenuti in montagna', soon: 'Ogni giorno del vostro soggiorno diventerà una montagna: più riscaldamento usate, più è alta la cima. La prima arriva dopo il primo giorno intero.',
        idle: 'Qui trovate i consigli per stare al caldo senza sprechi.', error: 'Dati non disponibili al momento.', link: 'Link non valido.',
        note: 'Il riscaldamento è incluso nel prezzo. Stima informativa, aggiornata ogni mattina con i dati del giorno prima.', tip: 'Consiglio',
        tips: ['Per cambiare aria, chiudete i termosifoni e spalancate le finestre per 5 minuti: meglio che lasciarle socchiuse a lungo.', 'Uscite per la giornata? Abbassate i termosifoni, senza spegnerli del tutto.', 'Non coprite i termosifoni con vestiti o asciugamani: il calore resta bloccato.', 'La sera chiudete le tapparelle o le tende: il calore resta in casa.', 'Troppo caldo? Abbassate il termosifone prima di aprire la finestra.'],
    },
    en: {
        cost: 'heating, estimated cost', total: 'since your first full day', room: 'the room that used most', typical: 'typical day',
        welcome: 'Welcome to the mountains', soon: 'Every day of your stay becomes a mountain: the more heating you use, the higher the peak. The first appears after your first full day.',
        idle: 'Here are some tips for staying warm without waste.', error: 'Data is not available right now.', link: 'This link is not valid.',
        note: 'Heating is included in your price. This is an estimate for information, updated every morning with the previous day.', tip: 'Tip',
        tips: ['To air a room, turn the radiators down and open the windows wide for 5 minutes. It beats leaving them ajar for hours.', 'Out for the day? Turn the radiators down, but not fully off.', 'Keep clothes and towels off the radiators: they trap the heat.', 'Close the shutters or curtains in the evening to keep the warmth in.', 'Too warm? Turn the radiator down before opening a window.'],
    },
};
const DAY = 86_400_000;
const SVG = 'http://www.w3.org/2000/svg';
const $ = (id) => document.getElementById(id);
const iso = (ms) => new Date(ms).toISOString().slice(0, 10);

function el(tag, className, ...children) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    node.append(...children);
    return node;
}
function svg(tag, attributes, text) {
    const node = document.createElementNS(SVG, tag);
    for (const [k, v] of Object.entries(attributes)) node.setAttribute(k, v);
    if (text) node.textContent = text;
    return node;
}

function drawRange(root, view, locale, money) {
    const w = root.clientWidth;
    const h = root.clientHeight;
    const ground = h - 34;
    const out = svg('svg', { viewBox: `0 0 ${w} ${h}`, role: 'img' });
    const slots = [];
    if (view?.stay) for (let t = Date.parse(view.stay.start) + DAY; t < Date.parse(view.stay.end); t += DAY) slots.push(iso(t));
    const days = view?.days ?? {};
    out.append(svg('rect', { x: 0, y: ground, width: w, height: h - ground, fill: 'var(--paper)' }));
    if (slots.length && Object.keys(days).length) {
        const max = Math.max(...Object.values(days), view.typical ?? 0, 1);
        const top = 34;
        const y = (units) => ground - (units / max) * (ground - top);
        const gutter = Math.min(48, w * 0.04);
        const step = (w - gutter * 2) / slots.length;
        const half = Math.min(step * 0.62, 190); // neighbours overlap at the foot, like a range
        const every = Math.ceil(54 / step);
        const dayName = new Intl.DateTimeFormat(locale, { timeZone: 'UTC', weekday: 'short', day: 'numeric' });
        const labels = [];
        slots.forEach((date, i) => {
            const x = gutter + step * (i + 0.5);
            const units = days[date];
            if (i % every === 0) labels.push(svg('text', { x, y: h - 11, 'font-size': 16, class: 'day' }, dayName.format(Date.parse(date))));
            if (units === undefined) return;
            const peak = y(units);
            const at = (dx, share) => `${x + dx * half * share},${peak + (ground - peak) * share}`;
            const slope = i % 2 ? 'var(--over)' : 'var(--third)';
            out.append(svg('polygon', { points: `${at(-1, 1)} ${x},${peak} ${at(1, 1)}`, fill: slope }));
            const snow = 0.26;
            out.append(svg('polygon', { points: `${at(-1, snow)} ${x},${peak} ${at(1, snow)} ${at(0.45, snow * 0.8)} ${at(0.1, snow * 1.25)} ${at(-0.4, snow * 0.85)}`, fill: 'var(--paper)' }));
            if (i % every === 0) labels.push(svg('text', { x, y: peak - 9, 'font-size': 18 }, money(units)));
        });
        if (view.typical) {
            const line = y(view.typical);
            out.append(svg('line', { x1: 0, x2: w, y1: line, y2: line, stroke: 'var(--paper)', 'stroke-width': 1.5, 'stroke-dasharray': '6 4' }));
        }
        out.append(...labels);
        out.setAttribute('aria-label', Object.entries(days).sort().map(([d, v]) => `${dayName.format(Date.parse(d))}: ${money(v)}`).join('; '));
    } else {
        // A decorative range when there is nothing to plot yet.
        out.setAttribute('aria-hidden', 'true');
        out.append(svg('polygon', { points: `0,${ground} 0,${h * 0.5} ${w * 0.2},${h * 0.2} ${w * 0.36},${h * 0.55} ${w * 0.62},${h * 0.1} ${w * 0.8},${h * 0.5} ${w},${h * 0.3} ${w},${ground}`, fill: 'var(--third)' }));
        out.append(svg('polygon', { points: `0,${ground} 0,${h * 0.75} ${w * 0.3},${h * 0.5} ${w * 0.55},${h * 0.75} ${w * 0.85},${h * 0.55} ${w},${h * 0.7} ${w},${ground}`, fill: 'var(--over)' }));
    }
    root.replaceChildren(out);
}

/** state: { view } from the database, or { problem: 'error' | 'link' }. today is an ISO date. */
export function render({ view, problem }, language, today) {
    const t = TEXT[language];
    document.documentElement.lang = language;
    $('language').textContent = language === 'it' ? 'EN' : 'IT';
    $('language').setAttribute('aria-label', language === 'it' ? 'Switch to English' : 'Passa all’italiano');
    // Never show one stay's figures to the next guests, even if the morning update failed.
    const live = view?.stay && view.stay.start <= today && today <= view.stay.end ? view : null;
    const locale = language === 'it' ? 'it-IT' : 'en-IE';
    const currency = new Intl.NumberFormat(locale, { style: 'currency', currency: 'EUR' });
    const money = (units) => currency.format(units * live.eurPerUnit);
    const dates = Object.keys(live?.days ?? {}).sort();
    const screen = $('screen');
    if (dates.length) {
        const last = dates.at(-1);
        const when = new Intl.DateTimeFormat(locale, { timeZone: 'UTC', weekday: 'long', day: 'numeric', month: 'long' }).format(Date.parse(last));
        const total = dates.reduce((sum, d) => sum + live.days[d], 0);
        const [room, units] = Object.entries(live.rooms).sort((a, b) => b[1] - a[1])[0] ?? [];
        const side = el('div', 'side', el('div', '', el('strong', '', money(total)), t.total));
        if (units > 0) side.append(el('div', '', el('strong', '', ROOMS[language][room] ?? room), t.room));
        if (live.typical) side.append(el('div', '', el('span', 'key'), `${t.typical}: ${money(live.typical)}`));
        screen.replaceChildren(el('div', '', el('div', '', `${when[0].toUpperCase()}${when.slice(1)}`), el('div', 'big', money(live.days[last])), el('div', '', t.cost)), side);
    } else {
        screen.replaceChildren(el('div', '', el('h1', '', t.welcome), el('p', '', problem ? t[problem] : live ? t.soon : t.idle)));
    }
    const tip = t.tips[Math.floor(Date.parse(today) / DAY) % t.tips.length];
    $('tip').replaceChildren(el('b', '', `${t.tip}: `), tip, ...(dates.length ? [el('small', '', t.note)] : []));
    drawRange($('range'), live, locale, money);
}
