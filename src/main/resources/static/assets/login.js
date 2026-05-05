(() => {
  const stage = document.getElementById('stage');
  const card = document.getElementById('card');
  const form = document.getElementById('loginForm');
  const statusEl = document.getElementById('status');
  const hintEl = document.getElementById('hint');
  const submitBtn = document.getElementById('submitBtn');
  const submitLabel = document.getElementById('submitLabel');
  const togglePw = document.getElementById('togglePw');
  const bgBtn = document.getElementById('bgBtn');
  const drawer = document.getElementById('drawer');
  const bgFile = document.getElementById('bgFile');
  const bgReset = document.getElementById('bgReset');

  const loginUrl = stage?.dataset?.loginUrl || '/api/auth/login';

  const STORAGE = {
    bgMode: 'login.bg.mode',
    bgImg: 'login.bg.img',
    rememberedUser: 'login.remember.user',
    rememberedCompany: 'login.remember.company'
  };

  function setStatus(msg, tone) {
    statusEl.textContent = msg || '';
    if (tone) statusEl.dataset.tone = tone;
    else delete statusEl.dataset.tone;
  }

  function setHint(msg) {
    hintEl.textContent = msg || '';
  }

  function setBusy(busy) {
    submitBtn.disabled = !!busy;
    const sp = submitBtn.querySelector('.btn__spinner');
    if (sp) sp.style.display = busy ? 'inline-block' : 'none';
    submitLabel.textContent = busy ? 'Signing in...' : 'Sign in';
  }

  // 3D tilt + light hotspot
  const tilt = {
    rx: 0,
    ry: 0,
    lx: 50,
    ly: 35,
    raf: 0
  };
  function applyTilt() {
    card.style.setProperty('--rx', `${tilt.rx.toFixed(2)}deg`);
    card.style.setProperty('--ry', `${tilt.ry.toFixed(2)}deg`);
    card.style.setProperty('--lx', `${tilt.lx.toFixed(2)}%`);
    card.style.setProperty('--ly', `${tilt.ly.toFixed(2)}%`);
    tilt.raf = 0;
  }
  function scheduleTilt() {
    if (tilt.raf) return;
    tilt.raf = requestAnimationFrame(applyTilt);
  }
  function onMove(e) {
    const r = card.getBoundingClientRect();
    const x = Math.min(Math.max(0, e.clientX - r.left), r.width);
    const y = Math.min(Math.max(0, e.clientY - r.top), r.height);
    const px = (x / r.width) * 2 - 1;
    const py = (y / r.height) * 2 - 1;
    tilt.ry = px * 10;
    tilt.rx = -py * 8;
    tilt.lx = (x / r.width) * 100;
    tilt.ly = (y / r.height) * 100;
    scheduleTilt();
  }
  function resetTilt() {
    tilt.rx = 0; tilt.ry = 0; tilt.lx = 50; tilt.ly = 35;
    scheduleTilt();
  }
  if (card) {
    stage.addEventListener('mousemove', onMove);
    stage.addEventListener('mouseleave', resetTilt);
  }

  // Background picker
  function openDrawer(open) {
    const next = (open == null) ? drawer.hasAttribute('hidden') : open;
    if (next) drawer.removeAttribute('hidden');
    else drawer.setAttribute('hidden', '');
  }
  bgBtn?.addEventListener('click', () => openDrawer());
  document.addEventListener('click', (e) => {
    if (!drawer) return;
    if (drawer.hasAttribute('hidden')) return;
    const target = e.target;
    if (drawer.contains(target) || bgBtn.contains(target)) return;
    openDrawer(false);
  });

  function setBgMode(mode) {
    if (!mode) return;
    stage.dataset.bg = mode;
    stage.dataset.hasImg = 'false';
    stage.style.removeProperty('--bg-url');
    localStorage.setItem(STORAGE.bgMode, mode);
    localStorage.removeItem(STORAGE.bgImg);
  }

  function setBgImage(dataUrl) {
    if (!dataUrl) return;
    stage.dataset.hasImg = 'true';
    stage.style.setProperty('--bg-url', `url("${dataUrl}")`);
    localStorage.setItem(STORAGE.bgImg, dataUrl);
  }

  function restoreBg() {
    const mode = localStorage.getItem(STORAGE.bgMode) || 'preset-b';
    stage.dataset.bg = mode;
    const img = localStorage.getItem(STORAGE.bgImg);
    if (img) setBgImage(img);
  }

  drawer?.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-bg]');
    if (!btn) return;
    setBgMode(btn.getAttribute('data-bg'));
  });
  bgReset?.addEventListener('click', () => setBgMode('preset-b'));
  bgFile?.addEventListener('change', async () => {
    const file = bgFile.files && bgFile.files[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) return;
    const max = 2_500_000; // ~2.5MB
    if (file.size > max) {
      setStatus('Image too large (max ~2.5MB).', 'danger');
      return;
    }
    const dataUrl = await new Promise((resolve, reject) => {
      const r = new FileReader();
      r.onload = () => resolve(String(r.result));
      r.onerror = () => reject(new Error('read failed'));
      r.readAsDataURL(file);
    });
    setBgImage(dataUrl);
    openDrawer(false);
    setStatus('Background updated.', 'ok');
    setTimeout(() => setStatus(''), 1500);
  });

  // Remembered fields
  function restoreRemembered() {
    const u = localStorage.getItem(STORAGE.rememberedUser);
    const c = localStorage.getItem(STORAGE.rememberedCompany);
    if (u) document.getElementById('username').value = u;
    if (c) document.getElementById('companyName').value = c;
    if (u || c) document.getElementById('remember').checked = true;
  }
  function persistRemembered(companyName, username, remember) {
    if (remember) {
      localStorage.setItem(STORAGE.rememberedUser, username);
      localStorage.setItem(STORAGE.rememberedCompany, companyName);
    } else {
      localStorage.removeItem(STORAGE.rememberedUser);
      localStorage.removeItem(STORAGE.rememberedCompany);
    }
  }

  // Password toggle
  togglePw?.addEventListener('click', () => {
    const pw = document.getElementById('password');
    const next = pw.type === 'password' ? 'text' : 'password';
    pw.type = next;
    togglePw.setAttribute('aria-label', next === 'password' ? 'Show password' : 'Hide password');
  });

  // Login flow
  async function doLogin(companyName, username, password) {
    // Note: backend currently only accepts username/password. We still send companyName
    // for future compatibility; server will ignore unknown fields unless strict binding is enabled.
    const resp = await fetch(loginUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ companyName, username, password })
    });

    const text = await resp.text();
    let json;
    try { json = text ? JSON.parse(text) : null; } catch { json = null; }

    if (!resp.ok) {
      const msg = (json && (json.message || json.error)) ? (json.message || json.error) : `Login failed (${resp.status})`;
      throw new Error(msg);
    }
    if (!json || !json.accessToken) throw new Error('Unexpected response from server');
    return json;
  }

  function setTokens(pair) {
    sessionStorage.setItem('auth.accessToken', pair.accessToken);
    sessionStorage.setItem('auth.refreshToken', pair.refreshToken || '');
    sessionStorage.setItem('auth.tokenType', pair.tokenType || 'Bearer');
    sessionStorage.setItem('auth.accessExp', String(pair.accessTokenExpiresAtEpochSeconds || ''));
    sessionStorage.setItem('auth.refreshExp', String(pair.refreshTokenExpiresAtEpochSeconds || ''));
  }

  form?.addEventListener('submit', async (e) => {
    e.preventDefault();
    setStatus('');
    setHint('');

    const companyName = String(document.getElementById('companyName').value || '').trim();
    const username = String(document.getElementById('username').value || '').trim();
    const password = String(document.getElementById('password').value || '');
    const remember = !!document.getElementById('remember').checked;

    if (!companyName || !username || !password) {
      setStatus('Please fill company, username, and password.', 'danger');
      return;
    }

    setBusy(true);
    try {
      const pair = await doLogin(companyName, username, password);
      setTokens(pair);
      persistRemembered(companyName, username, remember);
      setStatus('Signed in.', 'ok');
      setHint('Access token stored in sessionStorage (auth.accessToken).');
    } catch (err) {
      setStatus(err && err.message ? err.message : 'Login failed.', 'danger');
    } finally {
      setBusy(false);
    }
  });

  // Init
  restoreBg();
  restoreRemembered();
  setHint('');
})();

