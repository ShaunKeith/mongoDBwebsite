/***** CONFIG *****/
/*const API_BASE = 'http://localhost:8080/api';*/
const API_BASE = 'https://parkshareback-abc2431cd8e9.herokuapp.com/api';
const byId = (id) => document.getElementById(id);

/***** SIMPLE FETCH WRAPPER (adds JWT automatically) *****/
async function safeJson(res){ const t=await res.text(); try{return t?JSON.parse(t):null;}catch{return t;} }
function msgOf(res,data){ return typeof data==='string'? data : (data?.message || res.statusText || `${res.status}`); }
async function api(path, options={}) {
  const url = API_BASE + (path.startsWith('/') ? path : `/${path}`);
  const headers = { 'Content-Type':'application/json', ...(options.headers||{}) };
  const t = localStorage.getItem('ps_token');
  if (t) headers['Authorization'] = `Bearer ${t}`;
  try{
    const res = await fetch(url, { ...options, headers });
    const data = await safeJson(res);
    if (!res.ok) throw new Error(msgOf(res, data));
    return data;
  }catch(e){
    if (e instanceof TypeError) throw new Error('Network error (CORS/server). Open DevTools → Network.');
    throw e;
  }
}

/***** AUTH *****/
const Auth = {
  me(){ return localStorage.getItem('ps_user'); },
  token(){ return localStorage.getItem('ps_token'); },
  set(email, token){ localStorage.setItem('ps_user', email); if(token) localStorage.setItem('ps_token', token); },
  clear(){ localStorage.removeItem('ps_user'); localStorage.removeItem('ps_token'); },
  require(){ const u=this.me(); if(!u){ location.href='login.html'; } return u; },

  async register(name,email,password){
    const res = await fetch(`${API_BASE}/auth/register`, {
      method:'POST', headers:{'Content-Type':'application/json'},
      body: JSON.stringify({name,email,password})
    });
    const data = await res.json().catch(()=> ({}));
    if(!res.ok) throw new Error(data.message||'Register failed');
    this.set(email, data.token);
    location.href='home.html';
  },
  async login(email,password){
    const res = await fetch(`${API_BASE}/auth/login`, {
      method:'POST', headers:{'Content-Type':'application/json'},
      body: JSON.stringify({email,password})
    });
    const data = await res.json().catch(()=> ({}));
    if(!res.ok) throw new Error(data.message||'Login failed');
    this.set(email, data.token);
    location.href='home.html';
  },
  logout(){ this.clear(); location.href='login.html'; }
};
window.Auth = Auth;

/***** UTILS *****/
function toIso(id){ const v=byId(id)?.value; return v? new Date(v).toISOString() : null; }
function fmt(dt){ return dt? new Date(dt).toLocaleString() : '-'; }
function setBusy(btn,b){ if(!btn) return; btn.disabled=!!b; btn.dataset.label ??= btn.textContent; btn.textContent = b? 'Please wait…' : btn.dataset.label; }

/***** SLOT LABEL CACHE (id -> "Downtown • Size • Rs.x") *****/
let _slotCache = null;
async function getSlotMap(force=false){
  if (_slotCache && !force) return _slotCache;
  const list = await api('/slots');           // full list (not only available) for labels
  const labels = {};
  list.forEach(s => {
    const price = (s.price ?? 0);
    labels[s.id] = `${s.location} • ${s.size} • Rs.${price}`;
  });
  _slotCache = { list, labels };
  return _slotCache;
}

/***** SLOTS (Dashboard/Add Slot) *****/
async function loadSlots(){
  const tbody = byId('slots-tbody'); if(!tbody) return;
  const slots = await api('/slots');
  tbody.innerHTML = slots.map(s=>`
    <tr>
      <td>${s.id}</td>
      <td><input class="slot-location" data-id="${s.id}" value="${s.location??''}"></td>
      <td>
        <select class="slot-size" data-id="${s.id}">
          ${['Small','Medium','Large'].map(x=>`<option ${x===s.size?'selected':''}>${x}</option>`).join('')}
        </select>
      </td>
      <td><span class="badge">${s.available? 'Available':'Unavailable'}</span></td>
      <td><input class="slot-price" data-id="${s.id}" type="number" step="0.01" value="${s.price ?? 0}"></td>
      <td class="row-actions">
        <button onclick="updateSlot('${s.id}')">Save</button>
        <button onclick="toggleAvailability('${s.id}', ${!s.available})">${s.available?'Disable':'Enable'}</button>
        <button onclick="deleteSlot('${s.id}')">Delete</button>
      </td>
    </tr>`).join('');
}
async function createSlotForm(ev){
  ev.preventDefault(); Auth.require();
  const payload = {
    location: byId('new-location').value.trim(),
    size: byId('new-size').value,
    available: true,
    price: parseFloat(byId('new-price').value || '0')
  };
  await api('/slots', { method:'POST', body: JSON.stringify(payload) });
  _slotCache = null;  // bust label cache
  ev.target.reset(); await loadSlots();
}
async function updateSlot(id){
  const q = s => document.querySelector(`${s}[data-id="${id}"]`);
  const payload = {
    ...(await api(`/slots/${id}`)),
    location: q('.slot-location').value.trim(),
    size: q('.slot-size').value,
    price: parseFloat(q('.slot-price').value||'0')
  };
  await api(`/slots/${id}`, { method:'PUT', body: JSON.stringify(payload) });
  _slotCache = null;
  await loadSlots();
}
async function toggleAvailability(id, val){
  const s = await api(`/slots/${id}`); s.available = val;
  await api(`/slots/${id}`, { method:'PUT', body: JSON.stringify(s) });
  _slotCache = null;
  await loadSlots();
}
async function deleteSlot(id){
  if(!confirm('Delete this slot?')) return;
  await api(`/slots/${id}`, { method:'DELETE' });
  _slotCache = null;
  await loadSlots();
}
window.updateSlot=updateSlot; window.toggleAvailability=toggleAvailability; window.deleteSlot=deleteSlot;

/***** BOOKINGS *****/
async function loadSlotsForBooking(){
  const sel = byId('bk-slot'); if(!sel) return;
  // now backend supports onlyAvailable=true
  const slots = await api('/slots?onlyAvailable=true');
  sel.innerHTML = (slots||[]).map(s => `<option value="${s.id}">${s.location} • ${s.size} • Rs.${s.price ?? 0}</option>`).join('');
}
async function loadBookings(){
  const tbody = byId('bookings-tbody'); if(!tbody) return;
  const me = Auth.me();
  const list = me ? await api(`/bookings/by-user?email=${encodeURIComponent(me)}`) : await api('/bookings');

  const { labels } = await getSlotMap();  // id -> human label
  tbody.innerHTML = list.map(b => `
    <tr>
      <td>${b.id}</td>
      <td>${labels[b.slotId] || b.slotId}</td>
      <td>${fmt(b.startTime)}</td>
      <td>${fmt(b.endTime)}</td>
      <td>${(b.price||0).toFixed(2)}</td>
      <td><span class="badge">${b.status||'-'}</span></td>
      <td class="row-actions"><button onclick="deleteBooking('${b.id}')">Delete</button></td>
    </tr>`).join('');
}
async function createBooking(ev){
  ev.preventDefault(); Auth.require();
  const btn = byId('bk-btn'); setBusy(btn,true);
  const slotId = byId('bk-slot').value;
  const startIso = toIso('bk-start');
  const endIso   = toIso('bk-end');
  const userEmail = Auth.me() || 'guest@example.com';
  if(!slotId || !startIso || !endIso){ alert('Please fill all fields'); setBusy(btn,false); return; }

  try{
    const payload = { slotId, userEmail, startTime: startIso, endTime: endIso };
    await api('/bookings', { method:'POST', body: JSON.stringify(payload) });
    alert('Booked!');
    _slotCache = null;               // labels may change availability/price later
    await loadBookings();            // show with readable label
    await loadSlotsForBooking();     // dropdown now hides the booked slot
  }catch(e){ alert('Booking failed: ' + e.message); }
  finally{ setBusy(btn,false); }
}
async function deleteBooking(id){
  if(!confirm('Cancel this booking?')) return;
  await api(`/bookings/${id}`, { method:'DELETE' });
  _slotCache = null;
  await loadBookings(); await loadSlotsForBooking();
}
window.deleteBooking = deleteBooking;

/***** PAYMENTS (mark paid locally or call Stripe flow) *****/
async function loadUnpaid(){
  const tbody = byId('pay-tbody'); if(!tbody) return;
  const me = Auth.require();
  const data = await api(`/bookings/by-user?email=${encodeURIComponent(me)}`);
  const { labels } = await getSlotMap();
  tbody.innerHTML = data
    .filter(b => (b.status||'').toUpperCase()==='BOOKED')
    .map(b=>`
      <tr id="row-${b.id}">
        <td>${b.id}</td>
        <td>${labels[b.slotId] || b.slotId}</td>
        <td>${(b.price||0).toFixed(2)}</td>
        <td class="row-actions"><button onclick="pay('${b.id}')">Pay</button></td>
      </tr>`).join('');
}
async function pay(bookingId){
  const row = document.getElementById(`row-${bookingId}`);
  const btn = row?.querySelector('button'); setBusy(btn,true);
  try{
    // If you’re not using Stripe right now, just mark local success:
    await api(`/bookings/${bookingId}`, { method:'PUT', body: JSON.stringify({ status:'PAID' }) });
    alert('Payment successful ✅');
    window.location.href = 'ticket.html?booking=' + bookingId;
  }catch(e){ alert('Payment failed: ' + e.message); }
  finally{ setBusy(btn,false); }
}
window.pay = pay;

/***** (Optional) TICKET PAGE FILLER *****/
async function loadTicket(){
  const p = new URLSearchParams(location.search);
  const id = p.get('booking');
  if(!id) return;
  const b = await api(`/bookings/${id}`);
  const { labels, list } = await getSlotMap();
  const slot = list.find(s => s.id === b.slotId);

  // these ids are optional—only update if present in your ticket.html
  byId('t-id')?.append(b.id);
  byId('t-slot')?.append(labels[b.slotId] || b.slotId);
  byId('t-size')?.append(slot?.size ?? '-');
  byId('t-user')?.append(b.userEmail || '-');
  byId('t-start')?.append(fmt(b.startTime));
  byId('t-end')?.append(fmt(b.endTime));
  byId('t-price')?.append((b.price||0).toFixed(2) + ' Rs');
  byId('t-status')?.append(b.status || '-');
}

/***** BOOTSTRAP *****/
document.addEventListener('DOMContentLoaded', async () => {
  const page = document.body.dataset.page || '';
  const meEl = byId('me-email'); if(meEl) meEl.textContent = Auth.me() || 'Guest';
  try{
    if (page==='dashboard'){ Auth.require(); await loadSlots(); await loadBookings(); byId('create-slot-form')?.addEventListener('submit', createSlotForm); }
    if (page==='add-slot') { Auth.require(); byId('create-slot-form')?.addEventListener('submit', createSlotForm); }
    if (page==='book-slot'){ Auth.require(); await loadSlotsForBooking(); byId('booking-form')?.addEventListener('submit', createBooking); await loadBookings(); }
    if (page==='payment'){ Auth.require(); await loadUnpaid(); }
    if (page==='ticket'){ Auth.require(); await loadTicket(); } // optional
  }catch(e){ alert(e.message); console.error(e); }
});
