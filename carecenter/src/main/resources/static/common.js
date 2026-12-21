// ── 날짜 포맷 ──────────────────────────────────────────
function fmt(d) {
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function fmtShort(dateStr) {
  // "2025-06-01" → "6/1"
  const [, m, d] = dateStr.split('-');
  return `${Number(m)}/${Number(d)}`;
}

// ── 상태 표시 ───────────────────────────────────────────
function statusLabel(status) {
  return status === 'ACTIVE' ? '활성' : '비활성';
}

function statusBadge(status) {
  const label = statusLabel(status);
  const cls = status === 'ACTIVE' ? 'badge-active' : 'badge-inactive';
  const span = document.createElement('span');
  span.className = 'badge ' + cls;
  span.textContent = label;
  return span;
}

// ── 메시지 표시 ─────────────────────────────────────────
function showMsg(el, type, text) {
  el.className = 'msg msg-' + type;
  el.textContent = text;        // XSS 방지: textContent 사용
  el.style.display = 'block';
}

function hideMsg(el) {
  el.style.display = 'none';
  el.textContent = '';
}

// ── API 래퍼 ────────────────────────────────────────────
const api = {
  async get(url) {
    const res = await fetch(url);
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: res.statusText }));
      throw new Error(err.message || res.statusText);
    }
    return res.json();
  },

  async post(url, body) {
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || res.statusText);
    return data;
  },

  async put(url, body) {
    const res = await fetch(url, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || res.statusText);
    return data;
  },

  async patch(url, body) {
    const res = await fetch(url, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || res.statusText);
    return data;
  },

  async delete(url) {
    const res = await fetch(url, { method: 'DELETE' });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: res.statusText }));
      throw new Error(err.message || res.statusText);
    }
    return res.status === 204 ? null : res.json().catch(() => null);
  },
};

// ── 현재 페이지 네비 강조 ────────────────────────────────
function setActiveNav() {
  const path = location.pathname.split('/').pop() || 'index.html';
  document.querySelectorAll('nav a').forEach(a => {
    const href = a.getAttribute('href').split('/').pop();
    if (href === path) a.classList.add('active');
  });
}

document.addEventListener('DOMContentLoaded', setActiveNav);
