const express = require('express');
const exporter = require('../services/exporter');
const { users, projects } = require('../store');

const router = express.Router();

router.get('/diagnose', async (req, res) => {
  res.type('text/plain').send(await exporter.diagnose(req.query.host));
});

router.get('/users', (req, res) => res.json([...users.values()]));

router.get('/projects', (req, res) => res.json([...projects.values()]));

module.exports = router;
