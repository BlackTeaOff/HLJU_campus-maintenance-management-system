// 获得 html 里的表单
const loginForm = document.querySelector('.login-box');
// 选中表单里的按钮
const submitButton = loginForm.querySelector('button[type="submit"]');

// 监听表单的提交事件
loginForm.addEventListener('submit', async (e) => {
    // 关闭默认表单提交自动刷新
    e.preventDefault();

    // trim 去掉首尾空格
    const userName = loginForm.userName.value.trim();
    const password = loginForm.password.value;

    if (!userName || !password) {
        showToast('请输入账号和密码', 'warning');
        return;
    }

    submitButton.disabled = true;
    submitButton.textContent = '登录中...';

    try {
        // 返回的已经是从 Result 拆出来的 data 了
        const data = await apiRequest('/api/v1/users/login', {
            method: 'POST',
            body: { userName, password }
        });
        if (data !== null) {
            localStorage.setItem('token', data.token);
            // 把整个用户对象序列化变成 json 字符串
            localStorage.setItem('user', JSON.stringify(data));

            showToast('登录成功, 正在跳转...', 'success');
            submitButton.textContent = '跳转中...';

            setTimeout(() => {
                const role = data.role;
                if (role === '报修人') {
                    location.href = '/reporter.html'
                } else if (role === '维修人员') {
                    location.href = '/worker.html';
                } else if (role === '系统管理员') {
                    location.href = '/admin.html';
                } else {
                    showToast('未知用户角色: ' + role, 'error');
                    submitButton.disabled = false;
                    submitButton.textContent = '登录';
                }
            }, 600);
        } else {
            // 密码错误, data 等于 null, 也要恢复按钮
            submitButton.disabled = false;
            submitButton.textContent = '登录';
        }
    } catch (err) {
        // 网络错误 fetch 会抛出异常
        showToast('网络请求失败');
        // 失败恢复刚才的按钮
        submitButton.disabled = false;
        submitButton.textContent = '登录';
    }
})