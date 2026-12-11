const $ = (s) => document.querySelector(s);
const user = JSON.parse(localStorage.getItem('user') || 'null');
const home = (role) => ({ ROLE_ADMIN: '/admin.html', ROLE_MERCHANT: '/merchant.html' }[role] || '/dashboard.html');

function logout() { localStorage.clear(); location.replace('/login.html'); }

async function apiRequest(path, method = 'GET', body, extraHeaders = {}) {
  const headers = { ...extraHeaders };
  const token = localStorage.getItem('token');
  const isAuth = path.startsWith('/api/auth/');
  if (token && !isAuth) headers.Authorization = `Bearer ${token}`;
  if (body) headers['Content-Type'] = 'application/json';
  const res = await fetch(path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  const data = await res.json().catch(() => null);
  if (res.status === 401 && !isAuth) logout();
  if (!res.ok) throw new Error(data?.message || `Request failed (${res.status})`);
  return data;
}

function show(text, ok = false) { $('#msg').textContent = text; $('#msg').className = ok ? 'ok' : ''; }

// Redirects if the visitor is signed out or on a page for another role, then draws the nav
function guard(...roles) {
  if (!user || !localStorage.getItem('token')) return logout();
  if (roles.length && !roles.includes(user.role)) return location.replace(home(user.role));
  const link = document.createElement('a');
  link.href = home(user.role); link.textContent = 'Home';
  $('#nav').append(link);
  if (user.role !== 'ROLE_ADMIN') {
    const t = document.createElement('a');
    t.href = '/transactions.html'; t.textContent = 'Transactions';
    $('#nav').append(t);
  }
  const out = document.createElement('button');
  out.textContent = `Logout (${user.fullName})`; out.onclick = logout;
  $('#nav').append(out);
}

function badge(value) {
  const el = document.createElement('span');
  el.className = `badge ${value}`; el.textContent = value;
  return el;
}

function row(cells) {
  const tr = document.createElement('tr');
  cells.forEach((c) => { const td = document.createElement('td'); td.append(c ?? '-'); tr.append(td); });
  return tr;
}

const money = (n) => Number(n).toLocaleString('en-IN', { minimumFractionDigits: 2 });

async function loadBalance() {
  const w = await apiRequest('/api/wallets/me');
  $('#balance').textContent = `${w.currency} ${money(w.balance)}`;
  $('#status').replaceChildren(badge(w.status));
  return w;
}

function pagedTable(query, keep = () => true) {
  let page = 0;
  async function load() {
    try {
      const params = new URLSearchParams({ page, size: 10, ...query() });
      const data = await apiRequest(`/api/transactions?${params}`);
      const items = data.content.filter(keep);
      $('#rows').replaceChildren(...items.map((t) => row([new Date(t.createdAt).toLocaleString(),
        t.referenceCode, t.type, t.senderName, t.receiverName, money(t.amount), badge(t.status), t.remarks])));
      if (!items.length) $('#rows').append(row(['No transactions']));
      $('#pageInfo').textContent = `Page ${page + 1} of ${Math.max(data.page.totalPages, 1)}`;
      $('#prev').disabled = page === 0;
      $('#next').disabled = page + 1 >= data.page.totalPages;
    } catch (e) { show(e.message); }
  }
  $('#prev').onclick = () => { page--; load(); };
  $('#next').onclick = () => { page++; load(); };
  load();
  return () => { page = 0; load(); };
}
