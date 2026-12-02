process.env.PORTAL_ADMIN_PASSWORD = 'test-admin-pw';
process.env.PORTAL_DEV_PASSWORD = 'test-dev-pw';

const test = require('node:test');
const assert = require('node:assert');
const { createApp } = require('../src/app');

async function withServer(fn) {
  const server = createApp().listen(0);
  const base = `http://127.0.0.1:${server.address().port}`;
  try {
    await fn(base);
  } finally {
    server.close();
  }
}

async function login(base, email, password) {
  const r = await fetch(`${base}/api/auth/login`, {
    method: 'POST',
    headers: { 'content-type': 'application/json' },
    body: JSON.stringify({ email, password }),
  });
  return (await r.json()).token;
}

test('login and list own projects', () =>
  withServer(async (base) => {
    const token = await login(base, 'dev@portal.local', 'test-dev-pw');
    const r = await fetch(`${base}/api/projects`, { headers: { authorization: `Bearer ${token}` } });
    const list = await r.json();
    assert.equal(list.length, 1);
  }));

test('anonymous is rejected', () =>
  withServer(async (base) => {
    const r = await fetch(`${base}/api/projects`);
    assert.equal(r.status, 401);
  }));
