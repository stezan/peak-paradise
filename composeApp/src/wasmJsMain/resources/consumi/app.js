import { initializeApp } from 'https://www.gstatic.com/firebasejs/13.5.1/firebase-app.js';
import { getAuth, onAuthStateChanged, signInWithEmailAndPassword, signOut } from 'https://www.gstatic.com/firebasejs/13.5.1/firebase-auth.js';
import { collection, deleteDoc, doc, getDoc, getDocs, getFirestore, setDoc } from 'https://www.gstatic.com/firebasejs/13.5.1/firebase-firestore-lite.js';
import { renderDashboard } from './dashboard.js';

const $ = (id) => document.getElementById(id);
const say = (text) => { $('message').textContent = text; $('gate').hidden = !text; };

const SIGN_IN_ERRORS = {
    'auth/too-many-requests': 'Troppi tentativi. Riprova più tardi.',
    'auth/network-request-failed': 'Connessione assente. Riprova.',
    'auth/operation-not-allowed': 'Accesso con password non ancora attivato.',
};

async function start() {
    const app = initializeApp(await (await fetch('/__/firebase/init.json')).json());
    const auth = getAuth(app);
    const db = getFirestore(app);

    $('sign-in').onsubmit = async (event) => {
        event.preventDefault();
        const button = event.submitter ?? $('sign-in').querySelector('button');
        button.disabled = true;
        try {
            await signInWithEmailAndPassword(auth, $('email').value.trim(), $('password').value);
        } catch (error) {
            say(SIGN_IN_ERRORS[error.code] ?? 'Email o password non corretti.');
        } finally {
            $('password').value = '';
            button.disabled = false;
        }
    };
    $('sign-out').onclick = () => signOut(auth);

    onAuthStateChanged(auth, async (user) => {
        $('sign-in').hidden = !!user;
        $('sign-out').hidden = !user;
        $('dashboard').hidden = true;
        $('dashboard').replaceChildren();
        $('guest').hidden = true;
        if (!user) return say('Pagina privata. Accedi per vedere i consumi.');
        say('Caricamento…');
        await load(user);
    });

    const actions = {
        save: async (bill) => { await setDoc(doc(db, 'electricity', bill.from), bill); await load(auth.currentUser); },
        remove: async (bill) => { await deleteDoc(doc(db, 'electricity', bill.from)); await load(auth.currentUser); },
    };

    async function load(user) {
        try {
            const [years, electricity, pricing, link] = await Promise.all([getDocs(collection(db, 'heating')), getDocs(collection(db, 'electricity')), getDoc(doc(db, 'settings/pricing')), getDoc(doc(db, 'settings/guestLink'))]);
            if (auth.currentUser?.uid !== user.uid) return;
            if (years.empty) return say('Nessuna lettura disponibile.');
            const data = { days: {}, rooms: {}, building: {} };
            years.forEach((snapshot) => {
                const year = snapshot.data();
                Object.assign(data.days, year.days);
                Object.assign(data.building, year.building);
                for (const [room, days] of Object.entries(year.rooms)) Object.assign(data.rooms[room] ??= {}, days);
            });
            const bills = electricity.docs.map((d) => d.data()).sort((a, b) => b.from.localeCompare(a.from));
            renderDashboard($('dashboard'), data, pricing.data(), bills, actions);
            $('dashboard').hidden = false;
            if (link.exists()) {
                $('guest-link').href = `/casa/#${link.data().token}`;
                $('guest').hidden = false;
            }
            say('');
        } catch (error) {
            say(error.code === 'permission-denied' ? 'Questo account non ha accesso.' : 'Impossibile caricare i dati. Riprova più tardi.');
        }
    }
}

start().catch(() => say('Impossibile avviare la pagina. Riprova più tardi.'));
