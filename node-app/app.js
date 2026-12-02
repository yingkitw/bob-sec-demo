// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
const express = require('express');
const _ = require('lodash');
const axios = require('axios');
const jwt = require('jsonwebtoken');
const { exec } = require('child_process');

const app = express();
app.use(express.json());

// CWE-798: hardcoded secret
const JWT_SECRET = 'super-secret-key-123';

// CWE-1321: prototype pollution via lodash.merge (CVE-2020-8203, CVE-2019-10744 family)
app.post('/settings', (req, res) => {
  const settings = {};
  _.merge(settings, req.body);
  res.json(settings);
});

// CWE-94: code injection via _.template (CVE-2021-23337)
app.get('/greet', (req, res) => {
  const tpl = _.template('Hello ' + req.query.name);
  res.send(tpl());
});

// CWE-918: SSRF - fetches any user-supplied URL (axios 0.21.0: CVE-2020-28168)
app.get('/fetch', async (req, res) => {
  const r = await axios.get(req.query.url);
  res.send(r.data);
});

// CWE-601: open redirect (express 4.17.1: CVE-2024-29041)
app.get('/go', (req, res) => res.redirect(req.query.to));

// CWE-78: OS command injection
app.get('/ping', (req, res) => {
  exec('ping -c 1 ' + req.query.host, (err, out) => res.send(out));
});

// CWE-347: JWT accepts unsigned tokens when alg is attacker-controlled (jsonwebtoken 8.5.1: CVE-2022-23540)
app.get('/me', (req, res) => {
  const token = req.headers.authorization || '';
  const claims = jwt.verify(token, JWT_SECRET);
  res.json(claims);
});

app.listen(3000);
