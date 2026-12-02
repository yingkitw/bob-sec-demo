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

// CWE-1321: prototype pollution via lodash.merge
app.post('/settings', (req, res) => {
  const settings = {};
  _.merge(settings, req.body);
  res.json(settings);
});

// CWE-94: code injection via _.template
app.get('/greet', (req, res) => {
  const tpl = _.template('Hello ' + req.query.name);
  res.send(tpl());
});

// CWE-918: SSRF - fetches any user-supplied URL
app.get('/fetch', async (req, res) => {
  const r = await axios.get(req.query.url);
  res.send(r.data);
});

// CWE-601: open redirect
app.get('/go', (req, res) => res.redirect(req.query.to));

// CWE-78: OS command injection
app.get('/ping', (req, res) => {
  exec('ping -c 1 ' + req.query.host, (err, out) => res.send(out));
});

// CWE-347: JWT accepts unsigned tokens when alg is attacker-controlled
app.get('/me', (req, res) => {
  const token = req.headers.authorization || '';
  const claims = jwt.verify(token, JWT_SECRET);
  res.json(claims);
});

app.listen(3000);
