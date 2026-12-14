const currentUser = initDashBoard('系统管理员');

let allOrders = [];
let overviewStatusFilter = 'ALL';
let allUsers = [];
let allCategories = [];
let allAreas = [];
let allNotices = [];

if (currentUser) {
    loadUsers();
    loadOrders();
    bindEvents();
    loadRepairmen();
    loadCategories();
    loadAreas();
    loadNotices();
    loadStats();
}

async function loadOrders() {
    const data = await apiRequest('/api/v1/orders/my');
    if (!data) return;
    allOrders = data;

    document.getElementById('statTotal').textContent = allOrders.length;
    document.getElementById('statAudit').textContent = allOrders.filter(o => ['待审核', '待重新派单'].includes(o.status)).length;
    document.getElementById('statRepairing').textContent = allOrders.filter(o => o.status === '维修中').length;
    document.getElementById('statEval').textContent = allOrders.filter(o => o.status === '已完成').length;

    renderOverviewTable();
}

async function loadRepairmen() {
    const repairmen = await apiRequest('/api/v1/users/all_repairmen');
    if (repairmen) {
        document.getElementById('repairmanSelect').innerHTML = repairmen.map(r =>
            `<option value="${r.userId}">${r.name}</option>`
        ).join('');
    }
    console.log(repairmen);
}

// 如果筛选条件是 ALL, 就把前 6 (0-5) 个渲染, 不是就过滤出来渲染
function renderOverviewTable() {
    const filtered = overviewStatusFilter === 'ALL'
        ? allOrders : allOrders.filter((o) => {
            if (overviewStatusFilter === '待处理') {
                return o.status === '待审核' || o.status === '待重新派单';
            } else {
                return overviewStatusFilter === o.status;
            }
        });
    renderOrderRows(document.getElementById('overviewOrdersBody'), filtered);
}

// 负责在 tbody 里填入信息, 可以复用
function renderOrderRows(tbody, list) {
    if (!list.length) {
        // colspan 跨列合并
        tbody.innerHTML = `<tr><td colspan="9" style="text-align:center">暂无符合条件的工单</td></tr>`;
        return;
    }

    // map, 遍历数组里的每一个值, 交给函数处理, 把返回值放入新的数组中
    tbody.innerHTML = list.map(o => {
        return  `
            <tr>
                <td>${o.order_id}</td>
                <td>${o.reporter_name}</td>
                <td>${o.category_name}</td>
                <td>${o.area_name}${o.location_detail}</td>
                <td>${o.description}</td>
                <td>${o.status}</td>
                <td>${o.repairman_name || '-'}</td>
                <td>${o.report_time.replace('T', ' ')}</td>
                <td>
                    <button onclick="openDetailModal(${o.order_id})" type="button">详情</button>
                    ${['待审核', '待重新派单'].includes(o.status) ? `<button onclick="openDispatchModal(${o.order_id})" type="button">派单</button>` : ''}
                    ${o.status === '待审核' ? `<button onclick="openRejectModal(${o.order_id})" type="button">驳回</button>` : ''}
                </td>
            </tr>
        `;
    }).join('');
}

function openDispatchModal(orderId) {
    document.getElementById('submitForm').reset();
    document.getElementById('dispatchOrderId').value = orderId;
    document.getElementById('dispatchModal').classList.remove('hidden');
}

function openRejectModal(orderId) {
    document.getElementById('rejectForm').reset();
    document.getElementById('rejectOrderId').value = orderId;
    document.getElementById('rejectModal').classList.remove('hidden');
}

function openDetailModal(orderId) {
    const o = allOrders.find(item => item.order_id === orderId);
    if (!o) return;

    const fmt = t => t ? t.replace('T', ' ').slice(0, 16) : '-';
    document.getElementById('detailBody').innerHTML = `
        <div class="detail-row"><span class="detail-label">工单编号</span><span class="detail-val">#${o.order_id}</span></div>
        <div class="detail-row"><span class="detail-label">当前状态</span><span class="detail-val">${o.status}</span></div>
        <div class="detail-row"><span class="detail-label">报修分类</span><span class="detail-val">${o.category_name}</span></div>
        <div class="detail-row"><span class="detail-label">报修位置</span><span class="detail-val">${o.area_name} · ${o.location_detail}</span></div>
        <div class="detail-row"><span class="detail-label">联系电话</span><span class="detail-val">${o.contact_phone}</span></div>
        <div class="detail-row"><span class="detail-label">故障描述</span><span class="detail-val">${o.description}</span></div>
        ${o.image ? `<div class="detail-row"><span class="detail-label">故障照片</span><span class="detail-val"><img class="detail-img" src="${o.image}" alt="故障照片"></span></div>` : ''}
        <div class="detail-row"><span class="detail-label">维修人员</span><span class="detail-val">${o.repairman_name || '-'}</span></div>
        <div class="detail-row"><span class="detail-label">报修时间</span><span class="detail-val">${fmt(o.report_time)}</span></div>
        <div class="detail-row"><span class="detail-label">派单时间</span><span class="detail-val">${fmt(o.dispatch_time)}</span></div>
        <div class="detail-row"><span class="detail-label">接单时间</span><span class="detail-val">${fmt(o.accept_time)}</span></div>
        <div class="detail-row"><span class="detail-label">维修完成时间</span><span class="detail-val">${fmt(o.repair_finish_time)}</span></div>
        ${o.repair_result ? `<div class="detail-row"><span class="detail-label">维修结果</span><span class="detail-val">${o.repair_result}</span></div>` : ''}
        ${o.repair_image ? `<div class="detail-row"><span class="detail-label">维修后照片</span><span class="detail-val"><img class="detail-img" src="${o.repair_image}" alt="维修后照片"></span></div>` : ''}
        ${o.reject_reason ? `<div class="detail-row"><span class="detail-label">驳回/回退原因</span><span class="detail-val">${o.reject_reason}</span></div>` : ''}
        ${o.score ? `<div class="detail-row"><span class="detail-label">服务评价</span><span class="detail-val">${o.score} 星 ${o.comment ? '· ' + o.comment : ''}</span></div>` : ''}
    `;
    document.getElementById('detailModal').classList.remove('hidden');
}

function closeModal(id) {
    document.getElementById(id).classList.add('hidden');
}

async function loadUsers() {
    const data = await apiRequest('/api/v1/users/all_users');
    if (!data) return;
    allUsers = data;
    renderUsersTable();
}

function renderUsersTable() {
    const tbody = document.getElementById('usersBody');
    if (!allUsers.length) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center">暂无用户数据</td></tr>`;
        return;
    }

    tbody.innerHTML = allUsers.map(u => {
        const isAdmin = u.role === '系统管理员';
        return `
            <tr>
                <td>#${u.userId}</td>
                <td>${u.name}</td>
                <td>${u.gender || '未知'}</td>
                <td>${u.userName}</td>
                <td>${u.role}</td>
                <td>${u.phone}</td>
                <td>
                    ${isAdmin ? '<span style="color:#94a3b8;font-size:13px;">-</span>' 
                    : `<button onclick="openEditUserModal(${u.userId})" type="button">编辑</button>
                    <button onclick="deleteUser(${u.userId})" type="button">删除</button>`
                    }
                </td>
            </tr>
        `;
    }).join('');
}

function openAddUserModal() {
    document.getElementById('userForm').reset();
    document.getElementById('editUserId').value = '';
    document.getElementById('userModalTitle').textContent = '新增用户';
    document.getElementById('userFormPasswordLabel').textContent = '登录密码';
    const pwdInput = document.getElementById('userFormPassword');
    pwdInput.placeholder = '请输入密码';
    pwdInput.required = true;
    document.getElementById('userModal').classList.remove('hidden');
}

function openEditUserModal(userId) {
    const u = allUsers.find(item => item.userId === userId);
    if (!u) return;

    document.getElementById('userForm').reset();
    document.getElementById('editUserId').value = u.userId;
    document.getElementById('userModalTitle').textContent = '编辑用户';
    document.getElementById('userFormName').value = u.name;
    document.getElementById('userFormGender').value = u.gender || '未知';
    document.getElementById('userFormUsername').value = u.userName;
    document.getElementById('userFormRole').value = u.role;
    document.getElementById('userFormPhone').value = u.phone;

    document.getElementById('userFormPasswordLabel').textContent = '登录密码（留空则不修改）';
    const pwdInput = document.getElementById('userFormPassword');
    pwdInput.placeholder = '留空则保持原密码';
    pwdInput.required = false;

    document.getElementById('userModal').classList.remove('hidden');
}

async function deleteUser(userId) {
    if (!confirm(`确定要删除 #${userId} 号用户吗？`)) return;
    const ok = await apiRequest(`/api/v1/users/${userId}/delete`, { method: 'DELETE' });
    if (ok) {
        showToast('删除成功', 'success');
        await loadUsers();
        await loadRepairmen();
    }
}

async function loadCategories() {
    const data = await apiRequest('/api/v1/categories/all');
    if (!data) return;
    allCategories = data;
    const tbody = document.getElementById('categoriesBody');
    tbody.innerHTML = allCategories.length
        ? allCategories.map(c => `
            <tr>
                <td>#${c.categoryId}</td>
                <td>${c.categoryName}</td>
                <td>
                    <button onclick="openDictModal('category', ${c.categoryId})" type="button">编辑</button>
                    <button onclick="deleteDict('category', ${c.categoryId})" type="button">删除</button>
                </td>
            </tr>
        `).join('')
        : `<tr><td colspan="3" style="text-align:center">暂无分类</td></tr>`;
}

async function loadAreas() {
    const data = await apiRequest('/api/v1/areas/all');
    if (!data) return;
    allAreas = data;
    const tbody = document.getElementById('areasBody');
    tbody.innerHTML = allAreas.length
        ? allAreas.map(a => `
            <tr>
                <td>#${a.areaId}</td>
                <td>${a.areaName}</td>
                <td>
                    <button onclick="openDictModal('area', ${a.areaId})" type="button">编辑</button>
                    <button onclick="deleteDict('area', ${a.areaId})" type="button">删除</button>
                </td>
            </tr>
        `).join('')
        : `<tr><td colspan="3" style="text-align:center">暂无区域</td></tr>`;
}

function openDictModal(type, id = null) {
    document.getElementById('dictForm').reset();
    document.getElementById('dictType').value = type;
    document.getElementById('editDictId').value = id || '';

    const isCategory = type === 'category';
    document.getElementById('dictNameLabel').textContent = isCategory ? '分类名称' : '区域名称';
    document.getElementById('dictModalTitle').textContent =
        (id ? '编辑' : '新增') + (isCategory ? '报修分类' : '维修区域');

    if (id) {
        const item = isCategory
            ? allCategories.find(c => c.categoryId === id)
            : allAreas.find(a => a.areaId === id);
        if (item) {
            document.getElementById('dictNameInput').value = isCategory ? item.categoryName : item.areaName;
        }
    }
    document.getElementById('dictModal').classList.remove('hidden');
}

async function deleteDict(type, id) {
    const label = type === 'category' ? '分类' : '区域';
    if (!confirm(`确定要删除 #${id} 号${label}吗？`)) return;
    const base = type === 'category' ? '/api/v1/categories' : '/api/v1/areas';
    const ok = await apiRequest(`${base}/${id}/delete`, { method: 'DELETE' });
    if (ok) {
        showToast('删除成功', 'success');
        type === 'category' ? await loadCategories() : await loadAreas();
    }
}

async function loadNotices() {
    const data = await apiRequest('/api/v1/notices/all');
    if (!data) return;
    allNotices = data;
    const tbody = document.getElementById('noticesBody');
    tbody.innerHTML = allNotices.length
        ? allNotices.map(n => `
            <tr>
                <td>#${n.noticeId}</td>
                <td>${n.title}</td>
                <td class="td-ellipsis" title="${n.content}">${n.content}</td>
                <td>${n.publishTime ? n.publishTime.replace('T', ' ').slice(0, 16) : '-'}</td>
                <td>
                    <button onclick="openNoticeModal(${n.noticeId})" type="button">编辑</button>
                    <button onclick="deleteNotice(${n.noticeId})" type="button">删除</button>
                </td>
            </tr>
        `).join('')
        : `<tr><td colspan="5" style="text-align:center">暂无公告</td></tr>`;
}

function openNoticeModal(id = null) {
    document.getElementById('noticeForm').reset();
    document.getElementById('editNoticeId').value = id || '';
    document.getElementById('noticeModalTitle').textContent = id ? '编辑公告' : '发布公告';
    if (id) {
        const n = allNotices.find(item => item.noticeId === id);
        if (n) {
            document.getElementById('noticeTitleInput').value = n.title;
            document.getElementById('noticeContentInput').value = n.content;
        }
    }
    document.getElementById('noticeModal').classList.remove('hidden');
}

async function deleteNotice(id) {
    if (!confirm(`确定要删除 #${id} 号公告吗？`)) return;
    const ok = await apiRequest(`/api/v1/notices/${id}/delete`, { method: 'DELETE' });
    if (ok) {
        showToast('删除成功', 'success');
        await loadNotices();
    }
}

async function loadStats() {
    const data = await apiRequest('/api/v1/stats/overview');
    if (!data) return;

    const summary = data.summary || {};
    const total = Number(summary.totalOrders) || 0;
    const pending = Number(summary.pendingOrders) || 0;
    const finished = Number(summary.finishedOrders) || 0;
    const rate = total > 0 ? ((finished / total) * 100).toFixed(1) + '%' : '0.0%';

    document.getElementById('statsTotalOrders').textContent = total;
    document.getElementById('statsPendingOrders').textContent = pending;
    document.getElementById('statsFinishedOrders').textContent = finished;
    document.getElementById('statsFinishRate').textContent = rate;

    const renderDimRows = (tbodyId, list) => {
        const tbody = document.getElementById(tbodyId);
        if (!list || !list.length) {
            tbody.innerHTML = `<tr><td colspan="3" style="text-align:center">暂无数据</td></tr>`;
            return;
        }
        tbody.innerHTML = list.map(item => {
            const cnt = Number(item.count) || 0;
            const pct = total > 0 ? ((cnt / total) * 100).toFixed(1) + '%' : '0.0%';
            return `
                <tr>
                    <td>${item.name}</td>
                    <td>${cnt}</td>
                    <td>${pct}</td>
                </tr>
            `;
        }).join('');
    };

    renderDimRows('statsCategoryBody', data.byCategory);
    renderDimRows('statsAreaBody', data.byArea);

    const workerBody = document.getElementById('statsWorkerBody');
    const workers = data.byWorker || [];
    workerBody.innerHTML = workers.length
        ? workers.map(w => `
            <tr>
                <td>#${w.workerId}</td>
                <td>${w.workerName}</td>
                <td>${w.finishedCount}</td>
                <td>${Number(w.avgScore || 0).toFixed(2)} 星</td>
            </tr>
        `).join('')
        : `<tr><td colspan="4" style="text-align:center">暂无维修人员数据</td></tr>`;
}

async function exportOrdersCsv() {
    const token = localStorage.getItem('token');
    try {
        const response = await fetch('/api/v1/orders/export', {
            method: 'GET',
            headers: token ? { 'Authorization': token } : {}
        });
        if (response.status === 401) {
            localStorage.clear();
            location.href = '/index.html';
            return;
        }
        const contentType = response.headers.get('content-type') || '';
        if (contentType.includes('application/json')) {
            const res = await response.json();
            showToast(res.message || '导出失败', 'error');
            return;
        }
        if (!response.ok) {
            showToast('导出失败', 'error');
            return;
        }

        const blob = await response.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'repair_orders.csv';
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(url);
        showToast('导出成功', 'success');
    } catch (e) {
        showToast('网络请求失败', 'error');
    }
}

function bindEvents() {
    document.querySelectorAll('#overview-section .stat-item').forEach(card => {
        card.addEventListener('click', () => {
            document.querySelectorAll('#overview-section .stat-item').forEach(card => card.classList.remove('active'));
            card.classList.add('active');
            overviewStatusFilter = card.dataset.status;
            document.getElementById('overviewTableTitle').textContent =
                overviewStatusFilter === 'ALL' ? '总工单' : `${overviewStatusFilter}`;
            renderOverviewTable();
        });
    })


    // 派发
    document.getElementById('submitForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = document.getElementById('submitOrderBtn');
        btn.disabled = true;
        btn.textContent = '派发中...';

        const orderId = document.getElementById('dispatchOrderId').value;
        try {
            const ok = await apiRequest(`/api/v1/orders/${orderId}/dispatch`, {
                method: 'POST',
                body: {
                    repairmanId: Number(document.getElementById('repairmanSelect').value),
                }
            });

            if (ok) {
                showToast('派发成功', 'success');
                closeModal('dispatchModal');
                await loadOrders();
            }
        } finally {
            btn.disabled = false;
            btn.textContent = '确认派发';
        }
    });


    // 驳回
    document.getElementById('rejectForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const orderId = document.getElementById('rejectOrderId').value;
        const ok = await apiRequest(`/api/v1/orders/${orderId}/reject`, {
            method: "POST",
            body: {
                reason: document.getElementById('rejectReason').value.trim()
            }
        });
        if (ok) {
            showToast('驳回成功', 'success');
            closeModal('rejectModal');
            await loadOrders();
        }
    });

    document.getElementById('openAddUserBtn').addEventListener('click', openAddUserModal);

    document.getElementById('userForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const editId = document.getElementById('editUserId').value;
        const body = {
            name: document.getElementById('userFormName').value.trim(),
            gender: document.getElementById('userFormGender').value,
            userName: document.getElementById('userFormUsername').value.trim(),
            password: document.getElementById('userFormPassword').value,
            role: document.getElementById('userFormRole').value,
            phone: document.getElementById('userFormPhone').value.trim()
        };

        const url = editId ? `/api/v1/users/${editId}/update` : '/api/v1/users/add';
        const ok = await apiRequest(url, { method: 'POST', body });
        if (ok) {
            showToast(editId ? '修改成功' : '新增成功', 'success');
            closeModal('userModal');
            await loadUsers();
            await loadRepairmen();
        }
    });

    document.getElementById('dictForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const type = document.getElementById('dictType').value;
        const editId = document.getElementById('editDictId').value;
        const nameVal = document.getElementById('dictNameInput').value.trim();

        const isCategory = type === 'category';
        const base = isCategory ? '/api/v1/categories' : '/api/v1/areas';
        const url = editId ? `${base}/${editId}/update` : `${base}/add`;
        const body = isCategory ? { categoryName: nameVal } : { areaName: nameVal };

        const ok = await apiRequest(url, { method: 'POST', body });
        if (ok) {
            showToast(editId ? '修改成功' : '新增成功', 'success');
            closeModal('dictModal');
            isCategory ? await loadCategories() : await loadAreas();
        }
    });

    document.getElementById('openAddNoticeBtn').addEventListener('click', () => openNoticeModal());

    document.getElementById('noticeForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const editId = document.getElementById('editNoticeId').value;
        const url = editId ? `/api/v1/notices/${editId}/update` : '/api/v1/notices/post';
        const body = {
            title: document.getElementById('noticeTitleInput').value.trim(),
            content: document.getElementById('noticeContentInput').value.trim()
        };

        const ok = await apiRequest(url, { method: 'POST', body });
        if (ok) {
            showToast(editId ? '修改成功' : '发布成功', 'success');
            closeModal('noticeModal');
            await loadNotices();
        }
    });

    document.getElementById('exportCsvBtn').addEventListener('click', exportOrdersCsv);
}