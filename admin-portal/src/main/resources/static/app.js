const API_BASE = window.location.hostname === 'localhost' ? 'http://localhost:8080' : '';

const state = {
  accessToken: localStorage.getItem('admin_access_token') || null,
  refreshToken: localStorage.getItem('admin_refresh_token') || null,
  email: localStorage.getItem('admin_email') || null,
  role: localStorage.getItem('admin_role') || null,
};

function escapeHtml(value) {
  if (value === null || value === undefined) return '';
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function decodeJwtRole(token) {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return payload.role || null;
  } catch (e) {
    return null;
  }
}

async function api(path, options = {}) {
  const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
  if (state.accessToken) headers['Authorization'] = 'Bearer ' + state.accessToken;
  const res = await fetch(API_BASE + path, Object.assign({}, options, { headers }));
  if (res.status === 401) {
    logout();
    throw new Error('Session expired, please sign in again');
  }
  if (res.status === 204) return null;
  const body = await res.json().catch(() => null);
  if (!res.ok) {
    const message = body && body.error ? body.error.message : 'Request failed (' + res.status + ')';
    throw new Error(message);
  }
  return body;
}

function logout() {
  state.accessToken = null;
  state.refreshToken = null;
  state.email = null;
  state.role = null;
  localStorage.removeItem('admin_access_token');
  localStorage.removeItem('admin_refresh_token');
  localStorage.removeItem('admin_email');
  localStorage.removeItem('admin_role');
  document.getElementById('app-view').classList.add('hidden');
  document.getElementById('login-view').classList.remove('hidden');
}

document.getElementById('login-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const email = document.getElementById('login-email').value.trim();
  const password = document.getElementById('login-password').value;
  const errorEl = document.getElementById('login-error');
  errorEl.textContent = '';
  try {
    const res = await fetch(API_BASE + '/v1/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    });
    const body = await res.json();
    if (!res.ok) throw new Error(body?.error?.message || 'Login failed');
    const role = decodeJwtRole(body.token);
    if (role !== 'ADMIN') {
      throw new Error('This account does not have admin access');
    }
    state.accessToken = body.token;
    state.refreshToken = body.refresh_token;
    state.email = email;
    state.role = role;
    localStorage.setItem('admin_access_token', state.accessToken);
    localStorage.setItem('admin_refresh_token', state.refreshToken);
    localStorage.setItem('admin_email', email);
    localStorage.setItem('admin_role', role);
    enterApp();
  } catch (err) {
    errorEl.textContent = err.message;
  }
});

document.getElementById('logout-btn').addEventListener('click', logout);

document.querySelectorAll('.nav-link').forEach((btn) => {
  btn.addEventListener('click', () => switchView(btn.dataset.view));
});

function switchView(view) {
  document.querySelectorAll('.nav-link').forEach((b) => b.classList.toggle('active', b.dataset.view === view));
  document.querySelectorAll('.view').forEach((v) => v.classList.add('hidden'));
  document.getElementById('view-' + view).classList.remove('hidden');
  const renderers = { dashboard: renderDashboard, users: () => renderUsers(1, ''), products: () => renderProducts(1, ''), orders: () => renderOrders(1, ''), audit: () => renderAudit('users') };
  renderers[view]();
}

function enterApp() {
  document.getElementById('login-view').classList.add('hidden');
  document.getElementById('app-view').classList.remove('hidden');
  document.getElementById('current-user').textContent = state.email + ' (ADMIN)';
  switchView('dashboard');
}

// ---------- Modal ----------
function openModal(title, bodyHtml, onMount) {
  document.getElementById('modal-title').textContent = title;
  document.getElementById('modal-body').innerHTML = bodyHtml;
  document.getElementById('modal-backdrop').classList.remove('hidden');
  if (onMount) onMount();
}
function closeModal() {
  document.getElementById('modal-backdrop').classList.add('hidden');
}
document.getElementById('modal-close').addEventListener('click', closeModal);
document.getElementById('modal-backdrop').addEventListener('click', (e) => {
  if (e.target.id === 'modal-backdrop') closeModal();
});

// ---------- Dashboard ----------
async function renderDashboard() {
  const el = document.getElementById('view-dashboard');
  el.innerHTML = '<div class="view-header"><h2>Dashboard</h2></div><div class="cards" id="dash-cards"><div class="empty-state">Loading...</div></div>';
  try {
    const [users, products, orders] = await Promise.all([
      api('/v1/admin/dashboard/users-summary'),
      api('/v1/admin/dashboard/products-summary'),
      api('/v1/admin/dashboard/orders-summary'),
    ]);
    document.getElementById('dash-cards').innerHTML = [
      card('Total Users', users.total_users),
      card('Admins', users.admin_count),
      card('New Users (7d)', users.new_users_last_7_days),
      card('Total Products', products.total_products),
      card('Available Products', products.available_count),
      card('Total Orders', orders.total_orders),
      card('Pending Orders', orders.pending_count),
      card('Total Revenue', orders.total_revenue),
    ].join('');
  } catch (err) {
    document.getElementById('dash-cards').innerHTML = '<div class="empty-state">' + escapeHtml(err.message) + '</div>';
  }
}
function card(label, value) {
  return '<div class="card"><div class="label">' + escapeHtml(label) + '</div><div class="value">' + escapeHtml(value) + '</div></div>';
}

// ---------- Pagination helper ----------
function paginationHtml(page, pageSize, total, onPage) {
  const totalPages = Math.max(1, Math.ceil(total / pageSize));
  return '<div class="pagination">' +
    '<button class="btn secondary" ' + (page <= 1 ? 'disabled' : '') + ' data-page="' + (page - 1) + '">Prev</button>' +
    '<span>Page ' + page + ' of ' + totalPages + ' (' + total + ' total)</span>' +
    '<button class="btn secondary" ' + (page >= totalPages ? 'disabled' : '') + ' data-page="' + (page + 1) + '">Next</button>' +
    '</div>';
}

// ---------- Users ----------
async function renderUsers(page, search) {
  const el = document.getElementById('view-users');
  el.innerHTML = '<div class="view-header"><h2>Users</h2>' +
    '<div class="toolbar"><input id="user-search" placeholder="Search email or name" value="' + escapeHtml(search) + '" />' +
    '<button class="btn" id="user-search-btn">Search</button>' +
    '<button class="btn" id="user-new-btn">+ New User</button></div></div>' +
    '<div id="user-table-wrap"><div class="empty-state">Loading...</div></div>';

  document.getElementById('user-search-btn').addEventListener('click', () => renderUsers(1, document.getElementById('user-search').value.trim()));
  document.getElementById('user-new-btn').addEventListener('click', openUserForm);

  try {
    const qs = new URLSearchParams({ page, page_size: 10 });
    if (search) qs.set('search', search);
    const data = await api('/v1/admin/users?' + qs.toString());
    const rows = data.items.map((u) => (
      '<tr><td>' + escapeHtml(u.email) + '</td><td>' + escapeHtml(u.name || '-') + '</td>' +
      '<td><span class="badge ' + (u.role === 'ADMIN' ? 'admin' : 'customer') + '">' + escapeHtml(u.role) + '</span></td>' +
      '<td>' + new Date(u.created_at).toLocaleDateString() + '</td>' +
      '<td class="actions"><button class="btn secondary" data-edit="' + escapeHtml(u.id) + '">Edit</button>' +
      '<button class="btn danger" data-delete="' + escapeHtml(u.id) + '">Delete</button></td></tr>'
    )).join('');
    const wrap = document.getElementById('user-table-wrap');
    wrap.innerHTML = data.items.length
      ? '<table><thead><tr><th>Email</th><th>Name</th><th>Role</th><th>Created</th><th>Actions</th></tr></thead><tbody>' + rows + '</tbody></table>' +
        paginationHtml(data.page, data.page_size, data.total)
      : '<div class="empty-state">No users found.</div>';

    wrap.querySelectorAll('[data-page]').forEach((b) => b.addEventListener('click', () => !b.disabled && renderUsers(Number(b.dataset.page), search)));
    wrap.querySelectorAll('[data-edit]').forEach((b) => b.addEventListener('click', () => {
      const user = data.items.find((u) => u.id === b.dataset.edit);
      openUserForm(user);
    }));
    wrap.querySelectorAll('[data-delete]').forEach((b) => b.addEventListener('click', async () => {
      if (!confirm('Delete this user?')) return;
      try { await api('/v1/admin/users/' + b.dataset.delete, { method: 'DELETE' }); renderUsers(page, search); }
      catch (err) { alert(err.message); }
    }));
  } catch (err) {
    document.getElementById('user-table-wrap').innerHTML = '<div class="empty-state">' + escapeHtml(err.message) + '</div>';
  }
}

function openUserForm(user) {
  const isEdit = !!user;
  openModal(isEdit ? 'Edit User' : 'New User', (
    '<form id="user-form">' +
    '<label>Email</label><input name="email" type="email" required value="' + (isEdit ? escapeHtml(user.email) : '') + '" />' +
    '<label>Name</label><input name="name" value="' + (isEdit ? escapeHtml(user.name || '') : '') + '" />' +
    (isEdit ? '' : '<label>Password</label><input name="password" type="password" minlength="8" required />') +
    '<label>Role</label><select name="role">' +
    '<option value="CUSTOMER" ' + (isEdit && user.role === 'CUSTOMER' ? 'selected' : '') + '>CUSTOMER</option>' +
    '<option value="ADMIN" ' + (isEdit && user.role === 'ADMIN' ? 'selected' : '') + '>ADMIN</option>' +
    '</select>' +
    '<div class="modal-actions"><button type="button" class="btn secondary" id="user-cancel">Cancel</button>' +
    '<button type="submit" class="btn">' + (isEdit ? 'Save' : 'Create') + '</button></div>' +
    '<p class="error" id="user-form-error"></p>' +
    '</form>'
  ), () => {
    document.getElementById('user-cancel').addEventListener('click', closeModal);
    document.getElementById('user-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = new FormData(e.target);
      try {
        if (isEdit) {
          await api('/v1/admin/users/' + user.id, {
            method: 'PUT',
            body: JSON.stringify({ email: form.get('email'), name: form.get('name'), role: form.get('role') }),
          });
        } else {
          await api('/v1/admin/users', {
            method: 'POST',
            body: JSON.stringify({ email: form.get('email'), name: form.get('name'), password: form.get('password'), role: form.get('role') }),
          });
        }
        closeModal();
        renderUsers(1, '');
      } catch (err) {
        document.getElementById('user-form-error').textContent = err.message;
      }
    });
  });
}

// ---------- Products ----------
async function renderProducts(page, search) {
  const el = document.getElementById('view-products');
  el.innerHTML = '<div class="view-header"><h2>Products (Master Data)</h2>' +
    '<div class="toolbar"><input id="product-search" placeholder="Search name" value="' + escapeHtml(search) + '" />' +
    '<button class="btn" id="product-search-btn">Search</button>' +
    '<button class="btn" id="product-new-btn">+ New Product</button></div></div>' +
    '<div id="product-table-wrap"><div class="empty-state">Loading...</div></div>';

  document.getElementById('product-search-btn').addEventListener('click', () => renderProducts(1, document.getElementById('product-search').value.trim()));
  document.getElementById('product-new-btn').addEventListener('click', () => openProductForm());

  try {
    const qs = new URLSearchParams({ page, page_size: 10 });
    if (search) qs.set('search', search);
    const data = await api('/v1/admin/products?' + qs.toString());
    const rows = data.items.map((p) => (
      '<tr><td>' + escapeHtml(p.name) + '</td><td>' + escapeHtml(p.type) + '</td>' +
      '<td>' + p.price + (p.off_price != null ? ' <s>' : '') + (p.off_price != null ? '</s> &rarr; ' + p.off_price : '') + '</td>' +
      '<td><span class="badge ' + (p.is_available ? 'available' : 'unavailable') + '">' + (p.is_available ? 'Available' : 'Unavailable') + '</span></td>' +
      '<td>' + p.rating + '</td>' +
      '<td class="actions"><button class="btn secondary" data-edit="' + escapeHtml(p.id) + '">Edit</button>' +
      '<button class="btn danger" data-delete="' + escapeHtml(p.id) + '">Delete</button></td></tr>'
    )).join('');
    const wrap = document.getElementById('product-table-wrap');
    wrap.innerHTML = data.items.length
      ? '<table><thead><tr><th>Name</th><th>Type</th><th>Price</th><th>Status</th><th>Rating</th><th>Actions</th></tr></thead><tbody>' + rows + '</tbody></table>' +
        paginationHtml(data.page, data.page_size, data.total)
      : '<div class="empty-state">No products found.</div>';

    wrap.querySelectorAll('[data-page]').forEach((b) => b.addEventListener('click', () => !b.disabled && renderProducts(Number(b.dataset.page), search)));
    wrap.querySelectorAll('[data-edit]').forEach((b) => b.addEventListener('click', () => {
      const product = data.items.find((p) => p.id === b.dataset.edit);
      openProductForm(product);
    }));
    wrap.querySelectorAll('[data-delete]').forEach((b) => b.addEventListener('click', async () => {
      if (!confirm('Delete this product?')) return;
      try { await api('/v1/admin/products/' + b.dataset.delete, { method: 'DELETE' }); renderProducts(page, search); }
      catch (err) { alert(err.message); }
    }));
  } catch (err) {
    document.getElementById('product-table-wrap').innerHTML = '<div class="empty-state">' + escapeHtml(err.message) + '</div>';
  }
}

function openProductForm(product) {
  const isEdit = !!product;
  openModal(isEdit ? 'Edit Product' : 'New Product', (
    '<form id="product-form">' +
    '<label>Name</label><input name="name" required value="' + (isEdit ? escapeHtml(product.name) : '') + '" />' +
    '<label>Type</label><input name="type" required value="' + (isEdit ? escapeHtml(product.type) : '') + '" placeholder="mobile, watch, tablet, headphone, tv" />' +
    '<label>Price</label><input name="price" type="number" min="0" required value="' + (isEdit ? product.price : '') + '" />' +
    '<label>Off Price (optional)</label><input name="offPrice" type="number" min="0" value="' + (isEdit && product.off_price != null ? product.off_price : '') + '" />' +
    '<label>Rating</label><input name="rating" type="number" step="0.1" min="0" max="5" value="' + (isEdit ? product.rating : '0') + '" />' +
    '<label><input type="checkbox" name="isAvailable" style="width:auto;display:inline-block" ' + (isEdit && !product.is_available ? '' : 'checked') + ' /> Available</label>' +
    '<label>About</label><textarea name="about">' + (isEdit ? escapeHtml(product.about || '') : '') + '</textarea>' +
    '<label>Image URLs (comma separated)</label><textarea name="images">' + (isEdit && product.images ? escapeHtml(product.images.join(',')) : '') + '</textarea>' +
    '<div class="modal-actions"><button type="button" class="btn secondary" id="product-cancel">Cancel</button>' +
    '<button type="submit" class="btn">' + (isEdit ? 'Save' : 'Create') + '</button></div>' +
    '<p class="error" id="product-form-error"></p>' +
    '</form>'
  ), () => {
    document.getElementById('product-cancel').addEventListener('click', closeModal);
    document.getElementById('product-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const form = new FormData(e.target);
      const images = String(form.get('images') || '').split(',').map((s) => s.trim()).filter(Boolean);
      const payload = {
        name: form.get('name'),
        type: form.get('type'),
        price: Number(form.get('price')),
        off_price: form.get('offPrice') ? Number(form.get('offPrice')) : null,
        rating: Number(form.get('rating') || 0),
        is_available: form.get('isAvailable') === 'on',
        about: form.get('about'),
        images,
      };
      try {
        if (isEdit) {
          await api('/v1/admin/products/' + product.id, { method: 'PUT', body: JSON.stringify(payload) });
        } else {
          await api('/v1/admin/products', { method: 'POST', body: JSON.stringify(payload) });
        }
        closeModal();
        renderProducts(1, '');
      } catch (err) {
        document.getElementById('product-form-error').textContent = err.message;
      }
    });
  });
}

// ---------- Orders ----------
const ORDER_STATUSES = ['pending', 'paid', 'shipped', 'delivered', 'cancelled'];

async function renderOrders(page, statusFilter) {
  const el = document.getElementById('view-orders');
  el.innerHTML = '<div class="view-header"><h2>Orders</h2>' +
    '<div class="toolbar"><select id="order-status-filter">' +
    '<option value="">All statuses</option>' +
    ORDER_STATUSES.map((s) => '<option value="' + s + '" ' + (s === statusFilter ? 'selected' : '') + '>' + s + '</option>').join('') +
    '</select></div></div>' +
    '<div id="order-table-wrap"><div class="empty-state">Loading...</div></div>';

  document.getElementById('order-status-filter').addEventListener('change', (e) => renderOrders(1, e.target.value));

  try {
    const qs = new URLSearchParams({ page, page_size: 10 });
    if (statusFilter) qs.set('status', statusFilter);
    const data = await api('/v1/admin/orders?' + qs.toString());
    const rows = data.items.map((o) => (
      '<tr><td>' + escapeHtml(o.order_id) + '</td><td>' + escapeHtml(o.user_id) + '</td>' +
      '<td>' + o.items.length + ' item(s)</td>' +
      '<td>' + o.total_price + '</td>' +
      '<td><select data-status-for="' + escapeHtml(o.order_id) + '">' +
      ORDER_STATUSES.map((s) => '<option value="' + s + '" ' + (s === o.status ? 'selected' : '') + '>' + s + '</option>').join('') +
      '</select></td>' +
      '<td>' + new Date(o.created_at).toLocaleString() + '</td>' +
      '<td class="actions"><button class="btn secondary" data-view="' + escapeHtml(o.order_id) + '">View</button></td></tr>'
    )).join('');
    const wrap = document.getElementById('order-table-wrap');
    wrap.innerHTML = data.items.length
      ? '<table><thead><tr><th>Order ID</th><th>Customer</th><th>Items</th><th>Total</th><th>Status</th><th>Created</th><th>Actions</th></tr></thead><tbody>' + rows + '</tbody></table>' +
        paginationHtml(data.page, data.page_size, data.total)
      : '<div class="empty-state">No orders found.</div>';

    wrap.querySelectorAll('[data-page]').forEach((b) => b.addEventListener('click', () => !b.disabled && renderOrders(Number(b.dataset.page), statusFilter)));
    wrap.querySelectorAll('[data-status-for]').forEach((sel) => sel.addEventListener('change', async () => {
      try {
        await api('/v1/admin/orders/' + sel.dataset.statusFor + '/status', { method: 'PATCH', body: JSON.stringify({ status: sel.value }) });
      } catch (err) {
        alert(err.message);
        renderOrders(page, statusFilter);
      }
    }));
    wrap.querySelectorAll('[data-view]').forEach((b) => b.addEventListener('click', () => {
      const order = data.items.find((o) => o.order_id === b.dataset.view);
      openOrderDetail(order);
    }));
  } catch (err) {
    document.getElementById('order-table-wrap').innerHTML = '<div class="empty-state">' + escapeHtml(err.message) + '</div>';
  }
}

function openOrderDetail(order) {
  const itemRows = order.items.map((i) => (
    '<tr><td>' + escapeHtml(i.product_id) + '</td><td>' + i.quantity + '</td>' +
    '<td>' + i.unit_price + '</td><td>' + i.line_total + '</td></tr>'
  )).join('');
  const addr = order.shipping_address || {};
  openModal('Order ' + order.order_id, (
    '<p><strong>Customer:</strong> ' + escapeHtml(order.user_id) + '</p>' +
    '<p><strong>Status:</strong> ' + escapeHtml(order.status) + '</p>' +
    '<p><strong>Placed:</strong> ' + new Date(order.created_at).toLocaleString() + '</p>' +
    '<p><strong>Shipping address:</strong><br />' +
    escapeHtml(addr.line1 || '-') + ', ' + escapeHtml(addr.city || '-') + ', ' + escapeHtml(addr.country || '-') + '</p>' +
    '<table><thead><tr><th>Product</th><th>Qty</th><th>Unit Price</th><th>Line Total</th></tr></thead>' +
    '<tbody>' + itemRows + '</tbody></table>' +
    '<p style="margin-top:0.75rem"><strong>Order total:</strong> ' + order.total_price + '</p>' +
    '<div class="modal-actions"><button type="button" class="btn secondary" id="order-detail-close">Close</button></div>'
  ), () => {
    document.getElementById('order-detail-close').addEventListener('click', closeModal);
  });
}

// ---------- Audit log ----------
const AUDIT_SOURCES = {
  users: { label: 'Users', path: '/v1/admin/users/audit-logs' },
  products: { label: 'Products', path: '/v1/admin/products/audit-logs' },
  orders: { label: 'Orders', path: '/v1/admin/orders/audit-logs' },
};

async function renderAudit(source, page) {
  page = page || 1;
  const el = document.getElementById('view-audit');
  el.innerHTML = '<div class="view-header"><h2>Audit Log</h2></div>' +
    '<div class="tab-row">' + Object.keys(AUDIT_SOURCES).map((k) => (
      '<button class="btn ' + (k === source ? 'active' : 'secondary') + '" data-source="' + k + '">' + AUDIT_SOURCES[k].label + '</button>'
    )).join('') + '</div>' +
    '<div id="audit-table-wrap"><div class="empty-state">Loading...</div></div>';

  el.querySelectorAll('[data-source]').forEach((b) => b.addEventListener('click', () => renderAudit(b.dataset.source, 1)));

  try {
    const qs = new URLSearchParams({ page, page_size: 15 });
    const data = await api(AUDIT_SOURCES[source].path + '?' + qs.toString());
    const rows = data.items.map((log) => (
      '<tr><td>' + new Date(log.created_at).toLocaleString() + '</td>' +
      '<td>' + escapeHtml(log.actor_email || log.actor_id || '-') + '</td>' +
      '<td>' + escapeHtml(log.action) + '</td>' +
      '<td>' + escapeHtml(log.entity_id || '-') + '</td>' +
      '<td>' + escapeHtml(log.details || '') + '</td></tr>'
    )).join('');
    const wrap = document.getElementById('audit-table-wrap');
    wrap.innerHTML = data.items.length
      ? '<table><thead><tr><th>When</th><th>Actor</th><th>Action</th><th>Entity ID</th><th>Details</th></tr></thead><tbody>' + rows + '</tbody></table>' +
        paginationHtml(data.page, data.page_size, data.total)
      : '<div class="empty-state">No audit entries yet.</div>';
    wrap.querySelectorAll('[data-page]').forEach((b) => b.addEventListener('click', () => !b.disabled && renderAudit(source, Number(b.dataset.page))));
  } catch (err) {
    document.getElementById('audit-table-wrap').innerHTML = '<div class="empty-state">' + escapeHtml(err.message) + '</div>';
  }
}

// ---------- Boot ----------
if (state.accessToken && state.role === 'ADMIN') {
  enterApp();
}
