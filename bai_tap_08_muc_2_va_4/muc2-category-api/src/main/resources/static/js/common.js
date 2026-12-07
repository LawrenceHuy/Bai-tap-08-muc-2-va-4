// ---------- Tiện ích dùng chung ----------
const esc = s => String(s ?? '').replace(/[&<>"']/g,
	c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

const money = n => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(n || 0);

const imgTag = (name, w) => name
	? `<img src="/images/${esc(name)}" style="width:${w}px;height:${w}px;object-fit:cover" class="rounded" alt="">`
	: '';

// Gọi REST API (AJAX bằng fetch), ném lỗi kèm message từ server
async function api(url, opts) {
	const res = await fetch(url, opts);
	const json = await res.json().catch(() => null);
	if (!res.ok) throw new Error((json && json.message) || ('HTTP ' + res.status));
	return json;
}

// Gọi GraphQL (1 endpoint duy nhất: POST /graphql)
async function gql(query, variables = {}) {
	const res = await fetch('/graphql', {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify({ query, variables })
	});
	const json = await res.json();
	if (json.errors && json.errors.length) throw new Error(json.errors[0].message);
	return json.data;
}

// Vẽ thanh phân trang Bootstrap vào <ul id="...">
function renderPager(id, page, totalPages, go) {
	const ul = document.getElementById(id);
	ul.innerHTML = '';
	const add = (label, p, disabled, active) => {
		const li = document.createElement('li');
		li.className = 'page-item' + (disabled ? ' disabled' : '') + (active ? ' active' : '');
		const a = document.createElement('a');
		a.className = 'page-link';
		a.href = '#';
		a.textContent = label;
		a.onclick = e => { e.preventDefault(); if (!disabled && !active) go(p); };
		li.appendChild(a);
		ul.appendChild(li);
	};
	add('«', page - 1, page <= 0, false);
	for (let i = 0; i < totalPages; i++) add(String(i + 1), i, false, i === page);
	add('»', page + 1, page >= totalPages - 1, false);
}
