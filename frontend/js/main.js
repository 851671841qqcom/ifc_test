const API_BASE = 'http://localhost:8080/api';
let currentPage = 1;
const pageSize = 8;
let searchTimer = null;
let deleteTargetId = null;
let statsCache = null;

// ============ 初始化 ============
document.addEventListener('DOMContentLoaded', () => {
  const token = localStorage.getItem('token');
  if (!token) { window.location.href = 'login.html'; return; }
  initUserInfo();
  initTime();
  navigateTo('dashboard');
  document.addEventListener('click', e => {
    if (!e.target.closest('.notification-btn')) {
      document.getElementById('notificationPanel').classList.remove('show');
    }
  });
});

function initUserInfo() {
  const info = JSON.parse(localStorage.getItem('userInfo') || '{}');
  const initial = (info.name || 'U')[0].toUpperCase();
  document.getElementById('topbarAvatar').textContent = initial;
  document.getElementById('topbarName').textContent = info.name || '用户';
  document.getElementById('sidebarAvatar').textContent = initial;
  document.getElementById('sidebarName').textContent = info.name || '用户';
  document.getElementById('sidebarRole').textContent = info.role || '';
}

function initTime() {
  const update = () => {
    const now = new Date();
    document.getElementById('topbarTime').textContent =
      now.toLocaleDateString('zh-CN') + ' ' + now.toLocaleTimeString('zh-CN');
  };
  update();
  setInterval(update, 1000);
}

// ============ 导航 ============
function navigateTo(page) {
  document.querySelectorAll('.page').forEach(p => p.style.display = 'none');
  document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
  const pageEl = document.getElementById(`page-${page}`);
  if (pageEl) pageEl.style.display = '';
  const navEl = document.querySelector(`.nav-item[data-page="${page}"]`);
  if (navEl) navEl.classList.add('active');
  const titles = { dashboard: '数据概览', students: '学生管理', scores: '成绩分析', profile: '个人中心' };
  document.getElementById('breadcrumbCurrent').textContent = titles[page] || page;

  if (page === 'dashboard') loadDashboard();
  if (page === 'students') loadStudents();
  if (page === 'scores') loadScoreCharts();
  if (page === 'profile') loadProfile();

  // 移动端关闭侧边栏
  if (window.innerWidth <= 768) {
    document.getElementById('sidebar').classList.remove('mobile-open');
  }
}

// ============ 侧边栏折叠 ============
function toggleSidebar() {
  const sidebar = document.getElementById('sidebar');
  const wrapper = document.getElementById('mainWrapper');
  if (window.innerWidth <= 768) {
    sidebar.classList.toggle('mobile-open');
  } else {
    sidebar.classList.toggle('collapsed');
    wrapper.classList.toggle('sidebar-collapsed');
  }
}

function toggleNotification() {
  document.getElementById('notificationPanel').classList.toggle('show');
}

// ============ 通用请求 ============
async function request(url, options = {}) {
  const token = localStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(API_BASE + url, { ...options, headers });
  const data = await res.json();
  if (data.code === 401) { doLogout(); return null; }
  return data;
}

// ============ Toast ============
function showToast(msg, type = 'info') {
  const t = document.getElementById('mainToast');
  t.textContent = msg;
  t.className = `toast show ${type}`;
  setTimeout(() => { t.className = 'toast'; }, 2500);
}

// ============ 登出 ============
function doLogout() {
  localStorage.removeItem('token');
  localStorage.removeItem('userInfo');
  window.location.href = 'login.html';
}

// ============ 仪表盘 ============
async function loadDashboard() {
  const res = await request('/students/statistics');
  if (!res || res.code !== 200) return;
  const d = res.data;
  statsCache = d;

  // 统计卡片动画
  animateNum('statTotal', d.total);
  animateNum('statActive', d.active);

  const avgScore = Object.values(d.subjectAverage).reduce((a, b) => a + b, 0) / 5;
  animateNum('statAvgScore', Math.round(avgScore));

  const excellent = d.scoreRange['优秀(90+)'] || 0;
  animateNum('statExcellent', excellent);

  // TOP5
  const tbody = document.getElementById('top5Body');
  tbody.innerHTML = d.top5.map((s, i) => `
    <tr>
      <td><span class="rank-badge rank-${i < 3 ? i+1 : 'other'}">${i + 1}</span></td>
      <td><strong>${s.name}</strong></td>
      <td>${s.total}</td>
      <td>${s.average}</td>
      <td>${s.average >= 90 ? '🌟优秀' : s.average >= 75 ? '👍良好' : '📖一般'}</td>
    </tr>
  `).join('');

  // 延迟渲染图表
  setTimeout(() => {
    renderLineChart(d.monthly);
    renderPieChart(d.scoreRange);
    renderBarChart(d.subjectAverage);
    renderClassChart(d.classDistribution);
  }, 100);
}

function animateNum(id, target) {
  const el = document.getElementById(id);
  if (!el) return;
  let current = 0;
  const step = Math.ceil(target / 40);
  const timer = setInterval(() => {
    current = Math.min(current + step, target);
    el.textContent = current;
    if (current >= target) clearInterval(timer);
  }, 30);
}

// 折线图
function renderLineChart(monthly) {
  const chart = echarts.init(document.getElementById('lineChart'));
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: monthly.map(m => m.month), axisLine: { lineStyle: { color: '#e0e0e0' } }, axisLabel: { color: '#888' } },
    yAxis: { type: 'value', axisLabel: { color: '#888' }, splitLine: { lineStyle: { color: '#f5f5f5' } } },
    series: [{
      type: 'line', data: monthly.map(m => m.count),
      smooth: true,
      symbol: 'circle', symbolSize: 6,
      lineStyle: { color: '#1565c0', width: 3 },
      itemStyle: { color: '#1565c0', borderWidth: 2, borderColor: '#fff' },
      areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(21,101,192,0.25)' }, { offset: 1, color: 'rgba(21,101,192,0.02)' }] } }
    }]
  });
  window.addEventListener('resize', () => chart.resize());
}

// 饼图
function renderPieChart(scoreRange) {
  const chart = echarts.init(document.getElementById('pieChart'));
  const colors = ['#1565c0', '#2e7d32', '#e65100', '#c62828'];
  const data = Object.entries(scoreRange).map(([name, value], i) => ({ name, value, itemStyle: { color: colors[i] } }));
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { bottom: 10, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie', radius: ['40%', '70%'], center: ['50%', '45%'],
      data,
      label: { show: true, formatter: '{d}%', fontSize: 12 },
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.3)' } }
    }]
  });
  window.addEventListener('resize', () => chart.resize());
}

// 柱状图
function renderBarChart(subjectAvg) {
  const chart = echarts.init(document.getElementById('barChart'));
  const subjects = Object.keys(subjectAvg);
  const values = subjects.map(s => Math.round(subjectAvg[s] * 10) / 10);
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: subjects, axisLabel: { color: '#888' } },
    yAxis: { type: 'value', min: 60, max: 100, axisLabel: { color: '#888' }, splitLine: { lineStyle: { color: '#f5f5f5' } } },
    series: [{
      type: 'bar', data: values, barWidth: '50%',
      itemStyle: {
        color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#42a5f5' }, { offset: 1, color: '#1565c0' }] },
        borderRadius: [6, 6, 0, 0]
      },
      label: { show: true, position: 'top', formatter: '{c}', fontSize: 12 }
    }]
  });
  window.addEventListener('resize', () => chart.resize());
}

// 班级分布图
function renderClassChart(classDist) {
  const chart = echarts.init(document.getElementById('classChart'));
  const colors = ['#1565c0', '#2e7d32', '#e65100', '#6a1b9a', '#00838f', '#c62828'];
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 11 }, type: 'scroll' },
    series: [{
      type: 'pie', radius: ['30%', '60%'], center: ['50%', '42%'],
      data: Object.entries(classDist).map(([name, value], i) => ({ name, value, itemStyle: { color: colors[i % colors.length] } })),
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } }
    }]
  });
  window.addEventListener('resize', () => chart.resize());
}

// ============ 成绩分析页图表 ============
async function loadScoreCharts() {
  if (!statsCache) {
    const res = await request('/students/statistics');
    if (!res || res.code !== 200) return;
    statsCache = res.data;
  }
  const d = statsCache;
  setTimeout(() => {
    renderRadarChart(d.subjectAverage);
    renderGenderChart(d.genderDistribution);
    renderSubjectBarChart(d.subjectAverage);
  }, 100);
}

function renderRadarChart(subjectAvg) {
  const chart = echarts.init(document.getElementById('radarChart'));
  const subjects = Object.keys(subjectAvg);
  const values = subjects.map(s => Math.round(subjectAvg[s] * 10) / 10);
  chart.setOption({
    tooltip: {},
    radar: {
      indicator: subjects.map(s => ({ name: s, max: 100 })),
      splitArea: { areaStyle: { color: ['rgba(21,101,192,0.03)', 'rgba(21,101,192,0.06)'] } }
    },
    series: [{
      type: 'radar',
      data: [{ value: values, name: '平均分', areaStyle: { color: 'rgba(21,101,192,0.2)' }, lineStyle: { color: '#1565c0', width: 2 }, itemStyle: { color: '#1565c0' } }]
    }]
  });
  window.addEventListener('resize', () => chart.resize());
}

function renderGenderChart(genderDist) {
  const chart = echarts.init(document.getElementById('genderChart'));
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { bottom: 10 },
    series: [{
      type: 'pie', radius: ['45%', '72%'], center: ['50%', '45%'],
      data: [
        { name: '男生', value: genderDist['男'] || 0, itemStyle: { color: '#1565c0' } },
        { name: '女生', value: genderDist['女'] || 0, itemStyle: { color: '#e91e63' } }
      ],
      label: { formatter: '{b}\n{d}%', fontSize: 13 },
      emphasis: { itemStyle: { shadowBlur: 10 } }
    }]
  });
  window.addEventListener('resize', () => chart.resize());
}

function renderSubjectBarChart(subjectAvg) {
  const chart = echarts.init(document.getElementById('subjectBarChart'));
  const subjects = Object.keys(subjectAvg);
  const values = subjects.map(s => Math.round(subjectAvg[s] * 10) / 10);
  const colors = ['#1565c0', '#2e7d32', '#e65100', '#6a1b9a', '#00838f'];
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: subjects, axisLabel: { color: '#555', fontSize: 13 } },
    yAxis: { type: 'value', min: 50, max: 100, axisLabel: { color: '#888' }, splitLine: { lineStyle: { color: '#f5f5f5' } } },
    series: subjects.map((s, i) => ({
      type: 'bar', name: s, data: subjects.map((_, j) => j === i ? values[i] : null),
      barWidth: 40,
      itemStyle: { color: colors[i], borderRadius: [6, 6, 0, 0] },
      label: { show: true, position: 'top', fontSize: 12 }
    }))
  });
  window.addEventListener('resize', () => chart.resize());
}

// ============ 学生管理 ============
async function loadStudents() {
  const keyword = document.getElementById('searchInput')?.value || '';
  const className = document.getElementById('filterClass')?.value || '';
  const status = document.getElementById('filterStatus')?.value || '';
  const params = new URLSearchParams({ page: currentPage, pageSize, keyword, className, status });
  const res = await request(`/students?${params}`);
  if (!res || res.code !== 200) return;
  const { list, total, totalPages } = res.data;
  renderTable(list);
  renderPagination(total, totalPages);
}

function renderTable(list) {
  const tbody = document.getElementById('studentTableBody');
  if (!list.length) {
    tbody.innerHTML = '<tr><td colspan="9" class="loading-row">暂无数据</td></tr>';
    return;
  }
  tbody.innerHTML = list.map(s => `
    <tr>
      <td>${s.studentId}</td>
      <td><strong>${s.name}</strong></td>
      <td>${s.className}</td>
      <td>${s.gender}</td>
      <td>${s.age}</td>
      <td><strong>${s.total}</strong></td>
      <td>${s.average ? s.average.toFixed(1) : '--'}</td>
      <td><span class="status-badge status-${s.status}">${s.status}</span></td>
      <td>
        <button class="btn-icon btn-edit" onclick="openEditModal(${s.id})">✏️ 编辑</button>
        <button class="btn-icon btn-del" onclick="openDeleteModal(${s.id}, '${s.name}')">🗑️ 删除</button>
      </td>
    </tr>
  `).join('');
}

function renderPagination(total, totalPages) {
  const pg = document.getElementById('pagination');
  if (totalPages <= 1) { pg.innerHTML = `<span class="pg-info">共 ${total} 条</span>`; return; }
  let html = `<span class="pg-info">共 ${total} 条</span>`;
  html += `<button class="pg-btn" onclick="goPage(${currentPage - 1})" ${currentPage <= 1 ? 'disabled' : ''}>‹</button>`;
  const range = getPaginationRange(currentPage, totalPages);
  range.forEach(p => {
    if (p === '...') html += `<span class="pg-info">...</span>`;
    else html += `<button class="pg-btn ${p === currentPage ? 'active' : ''}" onclick="goPage(${p})">${p}</button>`;
  });
  html += `<button class="pg-btn" onclick="goPage(${currentPage + 1})" ${currentPage >= totalPages ? 'disabled' : ''}>›</button>`;
  pg.innerHTML = html;
}

function getPaginationRange(curr, total) {
  if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1);
  if (curr <= 4) return [1, 2, 3, 4, 5, '...', total];
  if (curr >= total - 3) return [1, '...', total-4, total-3, total-2, total-1, total];
  return [1, '...', curr-1, curr, curr+1, '...', total];
}

function goPage(p) {
  currentPage = p;
  loadStudents();
}

function debounceSearch() {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => { currentPage = 1; loadStudents(); }, 400);
}

// 添加弹窗
function openAddModal() {
  document.getElementById('modalTitle').textContent = '添加学生';
  document.getElementById('editStudentId').value = '';
  ['mName','mStudentId','mEmail','mPhone'].forEach(id => document.getElementById(id).value = '');
  document.getElementById('mClass').value = '计算机1班';
  document.getElementById('mGender').value = '男';
  document.getElementById('mAge').value = 20;
  document.getElementById('mStatus').value = '在读';
  ['mChinese','mMath','mEnglish','mPhysics','mChemistry'].forEach(id => document.getElementById(id).value = '');
  openModal('studentModal');
}

// 编辑弹窗
async function openEditModal(id) {
  const res = await request(`/students/${id}`);
  if (!res || res.code !== 200) return;
  const s = res.data;
  document.getElementById('modalTitle').textContent = '编辑学生';
  document.getElementById('editStudentId').value = s.id;
  document.getElementById('mName').value = s.name;
  document.getElementById('mStudentId').value = s.studentId;
  document.getElementById('mClass').value = s.className;
  document.getElementById('mGender').value = s.gender;
  document.getElementById('mAge').value = s.age;
  document.getElementById('mEmail').value = s.email;
  document.getElementById('mPhone').value = s.phone;
  document.getElementById('mStatus').value = s.status;
  document.getElementById('mChinese').value = s.chinese;
  document.getElementById('mMath').value = s.math;
  document.getElementById('mEnglish').value = s.english;
  document.getElementById('mPhysics').value = s.physics;
  document.getElementById('mChemistry').value = s.chemistry;
  openModal('studentModal');
}

// 保存学生
async function saveStudent() {
  const id = document.getElementById('editStudentId').value;
  const body = {
    name: document.getElementById('mName').value.trim(),
    studentId: document.getElementById('mStudentId').value.trim(),
    className: document.getElementById('mClass').value,
    gender: document.getElementById('mGender').value,
    age: parseInt(document.getElementById('mAge').value) || 20,
    email: document.getElementById('mEmail').value.trim(),
    phone: document.getElementById('mPhone').value.trim(),
    status: document.getElementById('mStatus').value,
    chinese: parseInt(document.getElementById('mChinese').value) || 0,
    math: parseInt(document.getElementById('mMath').value) || 0,
    english: parseInt(document.getElementById('mEnglish').value) || 0,
    physics: parseInt(document.getElementById('mPhysics').value) || 0,
    chemistry: parseInt(document.getElementById('mChemistry').value) || 0
  };
  if (!body.name || !body.studentId) { showToast('姓名和学号不能为空', 'error'); return; }
  let res;
  if (id) {
    res = await request(`/students/${id}`, { method: 'PUT', body: JSON.stringify(body) });
  } else {
    res = await request('/students', { method: 'POST', body: JSON.stringify(body) });
  }
  if (res && res.code === 200) {
    showToast(id ? '更新成功' : '添加成功', 'success');
    closeModal('studentModal');
    statsCache = null;
    loadStudents();
  } else {
    showToast((res && res.message) || '操作失败', 'error');
  }
}

// 删除弹窗
function openDeleteModal(id, name) {
  deleteTargetId = id;
  document.getElementById('deleteStudentName').textContent = name;
  openModal('deleteModal');
}

async function confirmDelete() {
  const res = await request(`/students/${deleteTargetId}`, { method: 'DELETE' });
  if (res && res.code === 200) {
    showToast('删除成功', 'success');
    closeModal('deleteModal');
    statsCache = null;
    loadStudents();
  } else {
    showToast('删除失败', 'error');
  }
}

// ============ 弹窗控制 ============
function openModal(id) { document.getElementById(id).classList.add('show'); }
function closeModal(id) { document.getElementById(id).classList.remove('show'); }

// 点击遮罩关闭
document.querySelectorAll('.modal-overlay').forEach(overlay => {
  overlay.addEventListener('click', e => {
    if (e.target === overlay) overlay.classList.remove('show');
  });
});

// ============ 个人中心 ============
async function loadProfile() {
  const token = localStorage.getItem('token');
  const res = await request('/auth/info', { headers: { Authorization: `Bearer ${token}` } });
  if (!res || res.code !== 200) return;
  const u = res.data;
  document.getElementById('profileName').textContent = u.name;
  document.getElementById('profileRoleBadge').textContent = u.role === 'admin' ? '管理员' : '教师';
  document.getElementById('pfUsername').value = u.username;
  document.getElementById('pfName').value = u.name || '';
  document.getElementById('pfEmail').value = u.email || '';
  document.getElementById('pfPhone').value = u.phone || '';
  const initial = (u.name || 'U')[0].toUpperCase();
  if (u.avatar) {
    document.getElementById('profileAvatar').innerHTML = `<img src="${u.avatar}" alt="头像">`;
  } else {
    document.getElementById('profileAvatar').textContent = initial;
  }
}

async function saveProfile() {
  const info = JSON.parse(localStorage.getItem('userInfo') || '{}');
  const body = {
    name: document.getElementById('pfName').value.trim(),
    email: document.getElementById('pfEmail').value.trim(),
    phone: document.getElementById('pfPhone').value.trim()
  };
  if (!body.name) { showToast('姓名不能为空', 'error'); return; }
  const res = await request(`/users/${info.id}`, { method: 'PUT', body: JSON.stringify(body) });
  if (res && res.code === 200) {
    showToast('保存成功', 'success');
    info.name = body.name;
    localStorage.setItem('userInfo', JSON.stringify(info));
    initUserInfo();
  } else {
    showToast('保存失败', 'error');
  }
}

async function savePassword() {
  const info = JSON.parse(localStorage.getItem('userInfo') || '{}');
  const oldPwd = document.getElementById('pfOldPwd').value;
  const newPwd = document.getElementById('pfNewPwd').value;
  const confirmPwd = document.getElementById('pfConfirmPwd').value;
  if (!oldPwd || !newPwd) { showToast('请填写完整密码信息', 'error'); return; }
  if (newPwd.length < 6 || newPwd.length > 20) { showToast('新密码需6-20位', 'error'); return; }
  if (newPwd !== confirmPwd) { showToast('两次密码不一致', 'error'); return; }
  const res = await request(`/users/${info.id}/password`, {
    method: 'POST',
    body: JSON.stringify({ oldPassword: oldPwd, newPassword: newPwd })
  });
  if (res && res.code === 200) {
    showToast('密码修改成功，请重新登录', 'success');
    setTimeout(doLogout, 1500);
  } else {
    showToast((res && res.message) || '修改失败', 'error');
  }
}

function uploadAvatar(event) {
  const file = event.target.files[0];
  if (!file) return;
  if (file.size > 2 * 1024 * 1024) { showToast('图片不超过2MB', 'error'); return; }
  const reader = new FileReader();
  reader.onload = e => {
    const src = e.target.result;
    document.getElementById('profileAvatar').innerHTML = `<img src="${src}" alt="头像">`;
    document.getElementById('topbarAvatar').innerHTML = `<img src="${src}" alt="头像">`;
    document.getElementById('sidebarAvatar').innerHTML = `<img src="${src}" alt="头像">`;
    const info = JSON.parse(localStorage.getItem('userInfo') || '{}');
    request(`/users/${info.id}`, { method: 'PUT', body: JSON.stringify({ avatar: src }) });
    showToast('头像更新成功', 'success');
  };
  reader.readAsDataURL(file);
}
