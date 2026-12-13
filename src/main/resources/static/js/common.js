// 显示弹窗用的, 传入显示信息和类型 (默认 error)
function showToast(message, type='error') {
    // 装弹窗的容器, 每个页面只创建一次, 创建好了就直接用
    let container = document.getElementById('toast-container');
    if (!container) {
        // createElement 创建但是先不放入 html
        container = document.createElement('div');
        container.id = 'toast-container';
        // 放入 html 的 body 中
        document.body.appendChild(container);
    }

    // 存放 svg 图标 (键值对), 只装值用数组 []
    const icons = {
        error: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>`,
        success: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/></svg>`,
        warning: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>`
    };

    // 弹窗容器, 放入 toast-container 里, 这个容器里面放弹窗里面的各种元素
    let toast = document.createElement('div');
    // 用类名在 css 里选中所有弹窗或者选中某一类弹窗
    // `` 模板字符串, 放入变量
    toast.className = `toast toast-${type}`;

    let icon = document.createElement('div');
    icon.className = 'toast-icon';
    // 显示对应类型的 icon, 主要是通过把 svg 代码直接放入 html 里, 不能用 textContent, 否则只会把代码显示出来
    // 传进来的 type 在 icons 里找不到用 error
    icon.innerHTML = icons[type] || icons.error;

    let text = document.createElement('div');
    text.className = 'toast-msg';
    // 用 textContent 防注入, 只显示文字
    text.textContent = message;

    // 关闭弹窗按钮
    let closeButton = document.createElement('button');
    closeButton.className = 'toast-close'
    // 乘号, 也就是叉号
    closeButton.innerHTML = '&times;';
    // 默认是 submit, 改回 button
    closeButton.type = 'button';

    // 下面的进度条
    let progress = document.createElement('div');
    progress.className = 'toast-progress';

    // 把弹窗里的元素放入 toast 容器
    toast.append(icon, text, closeButton, progress);

    // 最后把 toast 容器放入 html 的 toast-container 里
    container.appendChild(toast);

    // 弹窗是否关闭的变量
    let closed = false;

    // 关闭弹窗的函数 (只是声明)
    const closeToast = () => {
        if (closed) return;
        closed = true;
        // 加类名, 过度动画, 下面计时器等过渡动画完成之后在把弹窗从 html 里移除
        toast.classList.add('toast-hide');
        // setTimeout, 过了指定的秒数只执行一次, setInterval, 重复执行多次
        setTimeout(() => {
            toast.remove();
        }, 280);
    }

    // 3s 后自动关闭
    //const timer = setTimeout(closeToast, 3000);

    // 监听 progress 进度条, 结束的时候再关闭
    progress.addEventListener('animationend', () => {
        closeToast();
    })

    // 用户点击叉号, 取消自动关闭的定时器(无了)并执行 closeToast
    closeButton.addEventListener('click', () => {
        // clearTimeout(timer);
        closeToast();
    })
}

// showToast('Test', 'error');

// 不传默认空对象, 不会是 undefined
async function apiRequest(url, options = {}) {
    const token = localStorage.getItem('token');
    // 展开 options 里 headers 的所有内容放在 headers 里
    // options 里有多个键值对, headers, body(data), method
    // 没有 headers 这个键也是空对象
    const headers = {...options.headers};

    if (token) {
        // 请求头放 token
        headers['Authorization'] = token;
    }

    // 不是 FormData 就当作 json (如果是 FormData 就不设置)
    if (options.body && !(options.body instanceof FormData)) {
        headers['Content-Type'] = 'application/json';
        if (typeof options.body !== 'string') {
            // 如果没转成 json 字符串格式就转
            options.body = JSON.stringify(options.body);
        }
    }

    try {
        // 把 options 展开和 修改好的 headers (会覆盖 options 里的 headers) 放在一个对象里
        const response = await fetch(url, {...options, headers});
        // 未授权就清掉浏览器内存的数据 (token, user 等等)
        // 这里是 LoginInterceptor 里直接返回的状态码 (response.setStatus), 没有套 Result
        if (response.status === 401) {
            localStorage.clear();
            location.href = '/index.html';
            return null;
        }
        // 把 json 字符串反序列化成对象 (拿到的是 Result, 包装了一层)
        const res = await response.json();
        if (res.code !== 200) {
            // 如果返回状态码不是 200, 就返回返回体的信息, 如果没有就显示操作失败
            // 这个状态码是 Result 里的, 不是 HTTP 本身的
            showToast(res.message || '操作失败', 'error');
            return null;
        }
        // 有 data 就返回, 没有就返回 true, 因为 code 等于 200, 一定成功了
        return res.data ?? true;
    } catch (e) {
        showToast('网络请求失败', 'error');
        return null;
    }
}

initMenu();

// 把菜单的每一项绑定点击事件
function initMenu() {
    let menus = document.querySelectorAll('.menu-item');
    for (let i = 0; i < menus.length; i++) {
        menus[i].addEventListener('click', (e) => {
            setActiveMenu(e.currentTarget);
            updateTitleBar(menus[i].textContent.trim());
        })
    }
}

/* 方便在别处改变标题或者 activeMenu (不只是点击 Menu 本身) */
/* 分别拆成多个函数 */
function setActiveMenu(clicked) {
    let menus = document.querySelectorAll('.menu-item');
    for (let i = 0; i < menus.length; i++) {
        menus[i].classList.remove('active');
        // 把菜单项加上 data-target 项, 存右边区域 section 的 id, 和 section 建立一对一关系
        // 一个菜单项对应一个 section
        // 先隐藏所有, 之后显示目标 section
        const targetId = menus[i].dataset.target;
        if (targetId) {
            const sec = document.getElementById(targetId);
            if (sec) sec.classList.add('hidden');
        }
    }
    clicked.classList.add('active');
    const activeTarget = clicked.dataset.target;
    if (activeTarget) {
        const activeSec = document.getElementById(activeTarget);
        if (activeSec) activeSec.classList.remove('hidden');
    }
}

function updateTitleBar(message) {
    let title = document.querySelector('#topbarTitle');
    if (!title) return;
    if (message !== title.textContent) {
        title.classList.add('fade-out');
    }
    setTimeout(() => {
        title.textContent = message;
        title.classList.remove('fade-out');
    }, 200);
}

function initDashBoard(expectedRole) {
    const token = localStorage.getItem('token');
    const userStr = localStorage.getItem('user');
    if (!token || !userStr) {
        localStorage.clear();
        location.href = '/index.html';
        return null;
    }

    const user = JSON.parse(userStr);
    if (expectedRole && user.role !== expectedRole) {
        showToast('无权访问该页面', 'error');
        setTimeout(() => {
            localStorage.clear();
            location.href = '/index.html';
        }, 600);
        return null;
    }

    const name = document.querySelector('.user-name');
    const role = document.querySelector('.user-role');
    name.textContent = user.name;
    role.textContent = user.role;

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async () => {
            await apiRequest('/api/v1/users/logout', { method: 'POST'} );
            localStorage.clear();
            location.href = '/index.html';
        });
    }

    return user;
}

