// Product: REST API + AJAX (CRUD, tìm kiếm, phân trang)
const st = { page: 0, size: 5, keyword: '' };
const tbody = document.getElementById('tbody');
const form = document.getElementById('form');
const catSelect = document.getElementById('catSelect');
const modal = new bootstrap.Modal(document.getElementById('modal'));

async function loadCategories() {
	const j = await api('/api/category');
	catSelect.innerHTML = j.body.map(c => `<option value="${c.categoryId}">${esc(c.categoryName)}</option>`).join('');
}

async function load() {
	try {
		const j = await api(`/api/product/search?keyword=${encodeURIComponent(st.keyword)}&page=${st.page}&size=${st.size}`);
		const d = j.body;
		tbody.innerHTML = d.content.map(p => `<tr>
			<td>${p.productId}</td><td>${imgTag(p.images, 50)}</td><td>${esc(p.productName)}</td>
			<td>${money(p.unitPrice)}</td><td>${esc(p.discount)}</td><td>${p.quantity}</td>
			<td>${esc(p.category ? p.category.categoryName : '')}</td>
			<td>${p.status == 1 ? '<span class="badge bg-success">Bán</span>' : '<span class="badge bg-secondary">Ngừng</span>'}</td>
			<td class="text-end text-nowrap">
				<button class="btn btn-sm btn-outline-warning" onclick="openEdit(${p.productId})">Sửa</button>
				<button class="btn btn-sm btn-outline-danger" onclick="del(${p.productId})">Xóa</button>
			</td></tr>`).join('');
		renderPager('pager', d.page, d.totalPages, pg => { st.page = pg; load(); });
	} catch (e) { alert(e.message); }
}

document.getElementById('btnAdd').onclick = () => {
	form.reset();
	document.getElementById('productId').value = '';
	document.getElementById('modalTitle').textContent = 'Thêm sản phẩm';
	document.getElementById('imgHint').textContent = '';
	modal.show();
};

async function openEdit(id) {
	try {
		const j = await api('/api/product/getProduct?id=' + id, { method: 'POST' });
		const p = j.body;
		form.reset();
		document.getElementById('productId').value = p.productId;
		document.getElementById('productName').value = p.productName;
		document.getElementById('unitPrice').value = p.unitPrice;
		document.getElementById('discount').value = p.discount;
		document.getElementById('quantity').value = p.quantity;
		document.getElementById('description').value = p.description;
		document.getElementById('status').value = p.status;
		if (p.category) catSelect.value = p.category.categoryId;
		document.getElementById('modalTitle').textContent = 'Sửa sản phẩm #' + p.productId;
		document.getElementById('imgHint').textContent = p.images ? 'Ảnh hiện tại: ' + p.images + ' (để trống nếu không đổi)' : '';
		modal.show();
	} catch (e) { alert(e.message); }
}

form.onsubmit = async e => {
	e.preventDefault();
	const fd = new FormData(form);
	const id = fd.get('productId');
	try {
		await api(id ? '/api/product/updateProduct' : '/api/product/addProduct',
			{ method: id ? 'PUT' : 'POST', body: fd });
		modal.hide();
		load();
	} catch (err) { alert(err.message); }
};

async function del(id) {
	if (!confirm('Xóa sản phẩm này?')) return;
	try {
		await api('/api/product/deleteProduct?productId=' + id, { method: 'DELETE' });
		if (tbody.children.length === 1 && st.page > 0) st.page--;
		load();
	} catch (e) { alert(e.message); }
}

document.getElementById('searchForm').onsubmit = e => {
	e.preventDefault();
	st.keyword = document.getElementById('kw').value.trim();
	st.page = 0;
	load();
};

loadCategories().then(load).catch(e => alert(e.message));
