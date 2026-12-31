// Read-only client for the Techem customer portal. The API is undocumented and may change.
// Errors never include response bodies, credentials or tokens: CI logs may be public.
const ORIGIN = 'https://portaleclienti.techem.it';
const TIMEOUT_MS = 30_000;

export class TechemSession {
  #cookies = new Map();
  #token = null;

  async #request(path, { method = 'GET', body, headers = {} } = {}) {
    let url = new URL(path, ORIGIN);
    for (let hop = 0; hop < 10; hop++) {
      if (url.origin !== ORIGIN) throw new Error('Techem redirected to another site');
      const res = await fetch(url, {
        method,
        body,
        redirect: 'manual',
        signal: AbortSignal.timeout(TIMEOUT_MS),
        headers: {
          ...headers,
          cookie: [...this.#cookies].map(([k, v]) => `${k}=${v}`).join('; '),
        },
      });
      for (const line of res.headers.getSetCookie()) {
        const pair = line.split(';', 1)[0];
        const eq = pair.indexOf('=');
        const name = pair.slice(0, eq).trim();
        if (/;\s*max-age=0\b/i.test(line)) this.#cookies.delete(name);
        else this.#cookies.set(name, pair.slice(eq + 1));
      }
      const location = res.headers.get('location');
      if (res.status < 300 || res.status >= 400 || !location) return res;
      await res.body?.cancel();
      url = new URL(location, url);
      method = 'GET';
      body = undefined;
    }
    throw new Error('Too many redirects from Techem');
  }

  async #page(path) {
    const res = await this.#request(path);
    if (!res.ok) throw new Error(`Techem page failed: HTTP ${res.status}`);
    return res.text();
  }

  async login(email, password) {
    const { action, fields, prefix } = parseLoginForm(await this.#page('/en/'));
    fields.set(`${prefix}login`, email);
    fields.set(`${prefix}password`, password);
    const res = await this.#request(action, {
      method: 'POST',
      body: fields,
      headers: { origin: ORIGIN, referer: `${ORIGIN}/en/` },
    });
    await res.body?.cancel();
    if (!res.ok) throw new Error(`Techem login failed: HTTP ${res.status}`);

    // The token changes after login, so read it from a fresh page.
    const html = await this.#page('/consumption');
    this.#token = html.match(/authToken:\s*'([^']+)'/)?.[1];
    if (!this.#token) throw new Error('Techem session token not found');
  }

  async #json(path) {
    const res = await this.#request(path, {
      headers: { accept: 'application/json', 'x-csrf-token': this.#token },
    });
    if (res.status === 401 || res.status === 403) {
      throw new Error(`Techem refused the session (HTTP ${res.status}): wrong login or blocked`);
    }
    if (!res.ok) throw new Error(`Techem API failed: HTTP ${res.status}`);
    return res.json();
  }

  // The response also holds personal details, so only the unit IDs leave this method.
  async unitIds() {
    const residents = await this.#json('/o/rest/resident/list-for-user');
    return residents.map((r) => r.unit?.unitId).filter(Boolean);
  }

  consumption(unitId, periodicity, year) {
    const query = new URLSearchParams({
      periodicity, unit_id: unitId, year1: year, year2: year - 1,
    });
    return this.#json(`/o/rest/meter-reading/resident-consumption-all-types?${query}`);
  }
}

export function parseLoginForm(html) {
  const form = html.match(/<form[^>]*sign-in-form[\s\S]*?<\/form>/)?.[0];
  const rawAction = html.match(/form\.action\s*=\s*'([^']*login[^']*)'/i)?.[1];
  if (!form || !rawAction) throw new Error('Techem login form not found: the page has changed');
  const action = rawAction.replace(/\\x([0-9a-f]{2})/gi, (_, h) => String.fromCharCode(parseInt(h, 16)));
  const fields = new URLSearchParams();
  let prefix;
  for (const [tag] of form.matchAll(/<input[^>]*>/g)) {
    const attr = (name) => tag.match(new RegExp(`\\s${name}="([^"]*)"`))?.[1] ?? '';
    if (attr('type') === 'hidden') fields.set(attr('name'), attr('value'));
    if (attr('type') === 'password') prefix = attr('name').replace(/password$/, '');
  }
  if (!prefix) throw new Error('Techem password field not found: the page has changed');
  return { action, fields, prefix };
}
