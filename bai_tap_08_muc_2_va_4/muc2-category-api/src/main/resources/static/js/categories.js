// Category: REST API + AJAX (CRUD, tìm kiếm, phân trang)
const st = { page: 0, size: 5, keyword: '' };
const tbody = document.getElementById('tbody');
const form = document.getElementById('form');
const modal = new bootstrap.Modal(document.getElementById('modal'));

async function load() {
	try {
		const j = await api(`/api/category/search?keyword=${encodeURIComponent(st.keyword)}&page=${st.page}&size=${st.size}`);
		const d = j.body;
		tbody.innerHTML = d.content.map(c => `<tr>
			<td>${c.categoryId}</td><td>${imgTag(c.icon, 50)}</td><td>${esc(c.categoryName)}</td>
			<td class="text-end">
				<button class="btn btn-sm btn-outline-warning" onclick="openEdit(${c.categoryId})">Sửa</button>
				<button class="btn btn-sm btn-outline-danger" onclick="del(${c.categoryId})">Xóa</button>
			</td></tr>`).join('');
		renderPager('pager', d.page, d.totalPages, p => { st.page = p; load(); });
	} catch (e) { alert(e.message); }
}

document.getElementById('btnAdd').onclick = () => {
	form.reset();
	document.getElementById('categoryId').value = '';
	document.getElementById('modalTitle').textContent = 'Thêm Category';
	document.getElementById('iconHint').textContent = '';
	modal.show();
};

async function openEdit(id) {
	try {
		const j = await api('/api/category/getCategory?id=' + id, { method: 'POST' });
		const c = j.body;
		form.reset();
		document.getElementById('categoryId').value = c.categoryId;
		document.getElementById('categoryName').value = c.categoryName;
		document.getElementById('modalTitle').textContent = 'Sửa Category #' + c.categoryId;
		document.getElementById('iconHint').textContent = c.icon ? 'Icon hiện tại: ' + c.icon + ' (để trống nếu không đổi)' : '';
		modal.show();
	} catch (e) { alert(e.message); }
}

form.onsubmit = async e => {
	e.preventDefault();
	const fd = new FormData(form);
	const id = fd.get('categoryId');
	try {
		await api(id ? '/api/category/updateCategory' : '/api/category/addCategory',
			{ method: id ? 'PUT' : 'POST', body: fd });
		modal.hide();
		load();
	} catch (err) { alert(err.message); }
};

async function del(id) {
	if (!confirm('Xóa category này? (các sản phẩm thuộc category cũng bị xóa)')) return;
	try {
		await api('/api/category/deleteCategory?categoryId=' + id, { method: 'DELETE' });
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
load();
