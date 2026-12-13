const currentUser = initDashBoard('报修人');

let notices = [];
let noticeIndex = 0;
let allOrders = [];
let overviewStatusFilter = 'ALL';
let orderTabFilter = 'ALL';

if (currentUser) {
    loadNotices();
    loadOrders();
    bindEvents();
    loadOptions();
}

async function loadNotices() {
    const data = await apiRequest('/api/v1/notices/all');
    if (!data) return;
    notices = data;
    noticeIndex = 0;
    renderNotice();
}

function renderNotice() {
    const body = document.getElementById('notice-body');
    const pager = document.getElementById('notice-pager');

    // length 为 0 也会进入
    if (!notices.length) {
        pager.textContent = '0 / 0';
        body.innerHTML = '<span>暂无公告</span>';
        return;
    }

    pager.textContent = `${noticeIndex + 1} / ${notices.length}`;

    const n = notices[noticeIndex];
    body.innerHTML = `
        <div class="notice-title-row">
            <span class="notice-title-text">${n.title}</span>
            <span class="notice-time">${n.publishTime.replace('T', ' ')}</span>
        </div>
        <p class="notice-content">${n.content}</p>
        `;
}

async function loadOrders() {
    const data = await apiRequest('/api/v1/orders/my');
    if (!data) return;
    allOrders = data;

    document.getElementById('statTotal').textContent = allOrders.length;
    document.getElementById('statAudit').textContent = allOrders.filter(o => o.status === '待审核').length;
    document.getElementById('statRepairing').textContent = allOrders.filter(o => o.status === '维修中').length;
    document.getElementById('statEval').textContent = allOrders.filter(o => o.status === '待评价').length;

    renderOverviewTable();
    renderAllOrderTable();
}

async function loadOptions() {
    const [categories, areas] = await Promise.all([
        apiRequest('/api/v1/categories/all'),
        apiRequest('/api/v1/areas/all')
    ]);
    if (categories) {
        document.getElementById('categorySelect').innerHTML = categories.map(c =>
            `<option value="${c.categoryId}">${c.categoryName}</option>`
        ).join('');
    }
    if (areas) {
        document.getElementById('areaSelect').innerHTML = areas.map(a =>
            `<option value="${a.areaId}">${a.areaName}</option>`
        ).join('');
    }
    console.log(categories);
    console.log(areas);
}

// 如果筛选条件是 ALL, 就把前 6 (0-5) 个渲染, 不是就过滤出来渲染
function renderOverviewTable() {
    const filtered = overviewStatusFilter === 'ALL'
        ? allOrders.slice(0, 6) : allOrders.filter(o => o.status === overviewStatusFilter);
    renderOrderRows(document.getElementById('overviewOrdersBody'), filtered);
}

function renderAllOrderTable() {
    const filtered = allOrders.filter(o => {
        return orderTabFilter === 'ALL' || o.status === orderTabFilter;
    })
    renderOrderRows(document.getElementById('allOrdersBody'), filtered);
}

// 负责在 tbody 里填入信息, 可以复用
function renderOrderRows(tbody, list) {
    if (!list.length) {
        // colspan 跨列合并
        tbody.innerHTML = `<tr><td colspan="8" style="text-align:center">暂无符合条件的工单</td></tr>`;
        return;
    }

    // map, 遍历数组里的每一个值, 交给函数处理, 把返回值放入新的数组中
    tbody.innerHTML = list.map(o => {
        const canCancel = ['待审核', '待重新派单', '待接单'].includes(o.status);
        const canEval = o.status === '待评价';
        return  `
            <tr>
                <td>${o.order_id}</td>
                <td>${o.category_name}</td>
                <td>${o.area_name}${o.location_detail}</td>
                <td>${o.description}</td>
                <td>${o.status}</td>
                <td>${o.repairman_name || '-'}</td>
                <td>${o.report_time.replace('T', ' ')}</td>
                <td>
                    <button onclick="openDetailModal(${o.order_id})" type="button">详情</button>
                    ${canCancel ? `<button onclick="cancelOrder(${o.order_id})" type="button">取消</button>` : ''}
                    ${canEval ? `<button onclick="openEvalModal(${o.order_id})" type="button">评价</button>` : ''}
                </td>
            </tr>
        `;
    }).join('');
}

async function cancelOrder(orderId) {
    if (!confirm(`确定要取消 ${orderId} 号报修申请吗？`)) return;
    const ok = await apiRequest(`/api/v1/orders/${orderId}/cancel`, { method: 'POST' });
    if (ok) {
        showToast('已取消报修申请', 'success');
        await loadOrders();
    }
}

function openEvalModal(orderId) {
    document.getElementById('evalForm').reset();
    document.getElementById('evalOrderId').value = orderId;
    document.getElementById('evalModal').classList.remove('hidden');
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

function bindEvents() {
    document.getElementById('prevNotice').addEventListener('click', () => {
        if (!notices.length) return;
        noticeIndex = (noticeIndex - 1 + notices.length) % notices.length;
        renderNotice();
    });
    document.getElementById('nextNotice').addEventListener('click', () => {
        if (!notices.length) return;
        noticeIndex = (noticeIndex + 1) % notices.length;
        renderNotice();
    });

    document.querySelectorAll('.stat-item').forEach(card => {
        card.addEventListener('click', () => {
            document.querySelectorAll('.stat-item').forEach(card => card.classList.remove('active'));
            card.classList.add('active');
            overviewStatusFilter = card.dataset.status;
            document.getElementById('overviewTableTitle').textContent =
                overviewStatusFilter === 'ALL' ? '近期报修' : `${overviewStatusFilter}`;
            renderOverviewTable();
        });
    })

    const modal = document.getElementById('submitModal');
    const closeSubmit = () => modal.classList.add('hidden');
    document.getElementById('openSubmitBtn').addEventListener('click', () => {
        document.getElementById('submitForm').reset();
        modal.classList.remove('hidden');
    })
    document.getElementById('closeSubmitBtn').addEventListener('click', closeSubmit);
    document.getElementById('cancelSubmitBtn').addEventListener('click', closeSubmit);

    document.getElementById('submitForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = document.getElementById('submitOrderBtn');
        btn.disabled = true;
        btn.textContent = '提交中...';

        try {
            let imagePath = null;
            const fileInput = document.getElementById('faultImageInput');
            if (fileInput.files.length > 0) {
                const fd = new FormData();
                fd.append('file', fileInput.files[0]);
                imagePath = await apiRequest('/api/v1/upload/image', { method: 'POST', body: fd });
                if (!imagePath) return;
            }

            const ok = await apiRequest('/api/v1/orders/submit', {
                method: 'POST',
                body: {
                    categoryId: Number(document.getElementById('categorySelect').value),
                    areaId: Number(document.getElementById('areaSelect').value),
                    locationDetail: document.getElementById('locationDetail').value.trim(),
                    contactPhone: document.getElementById('contactPhone').value.trim(),
                    description: document.getElementById('description').value.trim(),
                    image: imagePath
                }
            });

            if (ok) {
                showToast('提交成功', 'success');
                closeSubmit();
                await loadOrders();
            }
        } finally {
            btn.disabled = false;
            btn.textContent = '提交申请';
        }
    });

    document.getElementById('evalForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const ok = await apiRequest('/api/v1/evaluations/submit', {
            method: "POST",
            body: {
                orderId: Number(document.getElementById('evalOrderId').value),
                score: Number(document.getElementById('evalScore').value),
                comment: document.getElementById('evalComment').value.trim()
            }
        });
        if (ok) {
            showToast('评价成功', 'success');
            closeModal('evalModal');
            await loadOrders();
        }
    });

    document.querySelectorAll('#orderFilterTabs .filter-tab').forEach(tab => {
        tab.addEventListener('click', () => {
            document.querySelectorAll('#orderFilterTabs .filter-tab').forEach(t =>
                t.classList.remove('active'));
            tab.classList.add('active');
            orderTabFilter = tab.dataset.status;
            renderAllOrderTable();
        })
    });
}