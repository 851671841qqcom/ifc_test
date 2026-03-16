const API_BASE = 'http://localhost:8080/api';

// 生成粒子
(function () {
  const container = document.getElementById('particles');
  for (let i = 0; i < 40; i++) {
    const p = document.createElement('div');
    p.className = 'particle';
    p.style.cssText = `
      left: ${Math.random() * 100}%;
      width: ${2 + Math.random() * 4}px;
      height: ${2 + Math.random() * 4}px;
      animation-duration: ${5 + Math.random() * 10}s;
      animation-delay: ${Math.random() * 10}s;
    `;
    container.appendChild(p);
  }
})();

// 切换登录/注册
function switchTab(tab) {
  document.getElementById('loginForm').style.display = tab === 'login' ? '' : 'none';
  document.getElementById('registerForm').style.display = tab === 'register' ? '' : 'none';
  document.getElementById('loginTab').classList.toggle('active', tab === 'login');
  document.getElementById('registerTab').classList.toggle('active', tab === 'register');
}

// 切换密码显示
function togglePwd(id, el) {
  const input = document.getElementById(id);
  input.type = input.type === 'password' ? 'text' : 'password';
  el.textContent = input.type === 'password' ? '👁' : '🙈';
}

// Toast提示
function showToast(msg, type = 'info') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = `toast show ${type}`;
  setTimeout(() => { t.className = 'toast'; }, 2500);
}

// 登录
async function doLogin() {
  const username = document.getElementById('loginUsername').value.trim();
  const password = document.getElementById('loginPassword').value;
  let valid = true;

  if (!username) {
    document.getElementById('usernameError').textContent = '请输入用户名';
    valid = false;
  } else {
    document.getElementById('usernameError').textContent = '';
  }
  if (!password) {
    document.getElementById('passwordError').textContent = '请输入密码';
    valid = false;
  } else {
    document.getElementById('passwordError').textContent = '';
  }
  if (!valid) return;

  const btn = document.getElementById('loginBtn');
  btn.disabled = true;
  btn.textContent = '登录中...';

  try {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    const data = await res.json();
    if (data.code === 200) {
      const info = data.data;
      localStorage.setItem('token', info.token);
      localStorage.setItem('userInfo', JSON.stringify({ id: info.userId, name: info.name, role: info.role, username: info.username }));
      if (document.getElementById('rememberMe').checked) {
        localStorage.setItem('savedUsername', username);
      }
      showToast('登录成功，正在跳转...', 'success');
      setTimeout(() => { window.location.href = 'index.html'; }, 800);
    } else {
      showToast(data.message || '登录失败', 'error');
      document.getElementById('passwordError').textContent = data.message || '用户名或密码错误';
    }
  } catch (e) {
    showToast('网络错误，请检查后端服务', 'error');
  } finally {
    btn.disabled = false;
    btn.textContent = '登 录';
  }
}

// 注册
async function doRegister() {
  const username = document.getElementById('regUsername').value.trim();
  const name = document.getElementById('regName').value.trim();
  const email = document.getElementById('regEmail').value.trim();
  const password = document.getElementById('regPassword').value;
  const confirm = document.getElementById('regConfirm').value;
  let valid = true;

  const clearErrors = () => {
    ['regUsernameError','regNameError','regEmailError','regPasswordError','regConfirmError']
      .forEach(id => document.getElementById(id).textContent = '');
  };
  clearErrors();

  if (!username || !/^[a-zA-Z0-9]{4,16}$/.test(username)) {
    document.getElementById('regUsernameError').textContent = '用户名需4-16位字母或数字';
    valid = false;
  }
  if (!name) {
    document.getElementById('regNameError').textContent = '请输入真实姓名';
    valid = false;
  }
  if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    document.getElementById('regEmailError').textContent = '请输入有效的邮箱地址';
    valid = false;
  }
  if (!password || password.length < 6 || password.length > 20) {
    document.getElementById('regPasswordError').textContent = '密码需6-20位';
    valid = false;
  }
  if (password !== confirm) {
    document.getElementById('regConfirmError').textContent = '两次密码不一致';
    valid = false;
  }
  if (!valid) return;

  try {
    const res = await fetch(`${API_BASE}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, name, email, password })
    });
    const data = await res.json();
    if (data.code === 200) {
      showToast('注册成功，请登录', 'success');
      setTimeout(() => switchTab('login'), 1000);
    } else {
      showToast(data.message || '注册失败', 'error');
    }
  } catch (e) {
    showToast('网络错误，请检查后端服务', 'error');
  }
}

// 回车触发登录
document.addEventListener('keydown', e => {
  if (e.key === 'Enter') {
    const loginVisible = document.getElementById('loginForm').style.display !== 'none';
    if (loginVisible) doLogin();
  }
});

// 恢复保存的用户名
const savedUsername = localStorage.getItem('savedUsername');
if (savedUsername) {
  document.getElementById('loginUsername').value = savedUsername;
  document.getElementById('rememberMe').checked = true;
}

// 已登录则跳转
if (localStorage.getItem('token')) {
  window.location.href = 'index.html';
}
