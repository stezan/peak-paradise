import { initializeApp } from 'https://www.gstatic.com/firebasejs/13.5.1/firebase-app.js';
import { doc, getDoc, getFirestore } from 'https://www.gstatic.com/firebasejs/13.5.1/firebase-firestore-lite.js';
import { render } from './screen.js';

const REFRESH_MS = 30 * 60_000;
const token = location.hash.slice(1);
let language = localStorage.getItem('language') ?? (navigator.language.startsWith('it') ? 'it' : 'en');
let state = {};
let db;

const today = () => new Intl.DateTimeFormat('en-CA', { timeZone: 'Europe/Rome' }).format(new Date());
const draw = () => render(state, language, today());

async function refresh() {
    try {
        if (!/^[\w-]{20,}$/.test(token)) {
            state = { problem: 'link' };
        } else {
            db ??= getFirestore(initializeApp(await (await fetch('/__/firebase/init.json')).json()));
            const snapshot = await getDoc(doc(db, 'guest', token));
            state = snapshot.exists() ? { view: snapshot.data() } : { problem: 'link' };
        }
    } catch {
        if (!state.view) state = { problem: 'error' }; // keep the last figures through a wifi drop
    }
    draw();
}

const stayAwake = () => navigator.wakeLock?.request('screen').catch(() => {});

document.getElementById('language').onclick = () => {
    language = language === 'it' ? 'en' : 'it';
    localStorage.setItem('language', language);
    draw();
};
addEventListener('resize', draw);
document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') { stayAwake(); refresh(); }
});
setInterval(refresh, REFRESH_MS);
stayAwake();
draw();
refresh();
