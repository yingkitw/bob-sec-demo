const axios = require('axios');
const { URL } = require('url');
const config = require('../config');

function checkHost(raw) {
  const u = new URL(raw);
  if (!config.allowedHookHosts.some((h) => u.hostname.endsWith(h))) {
    throw Object.assign(new Error('host not allowed'), { status: 400 });
  }
  return u;
}

async function deliver(hook, payload) {
  checkHost(hook.url);
  const res = await axios.post(hook.url, payload, { timeout: 5000, headers: hook.headers || {} });
  return res.status;
}

async function fetchPreview(url) {
  const res = await axios.get(url, {
    adapter: 'fetch',
    maxRedirects: 0,
    timeout: 5000,
    responseType: 'text',
  });
  return { status: res.status, type: res.headers['content-type'], body: String(res.data).slice(0, 4096) };
}

async function fetchDataUri(uri) {
  const res = await axios.get(uri, { responseType: 'text' });
  return res.data;
}

module.exports = { deliver, fetchPreview, fetchDataUri };
