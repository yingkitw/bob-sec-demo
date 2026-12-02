// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
const express = require('express');
const _ = require('lodash');
const axios = require('axios');
const jwt = require('jsonwebtoken');
const { exec } = require('child_process');

const app = express();
app.use(express.json());

const JWT_SECRET = 'super-secret-key-123';

app.post('/settings', (req, res) => {
  const settings = {};
  _.merge(settings, req.body);
  res.json(settings);
});

app.get('/greet', (req, res) => {
  const tpl = _.template('Hello ' + req.query.name);
  res.send(tpl());
});

app.get('/fetch', async (req, res) => {
  const r = await axios.get(req.query.url);
  res.send(r.data);
});

app.get('/go', (req, res) => res.redirect(req.query.to));

app.get('/ping', (req, res) => {
  exec('ping -c 1 ' + req.query.host, (err, out) => res.send(out));
});

app.get('/me', (req, res) => {
  const token = req.headers.authorization || '';
  const claims = jwt.verify(token, JWT_SECRET);
  res.json(claims);
});

app.listen(3000);
