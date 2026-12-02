const express = require('express');
const { projects } = require('../store');
const proxy = require('../services/proxy');

const router = express.Router();

router.post('/:id/hooks', (req, res) => {
  const project = projects.get(req.params.id);
  project.hooks.push({ url: req.body.url, headers: req.body.headers });
  res.status(201).json(project.hooks);
});

router.post('/:id/hooks/test', async (req, res, next) => {
  try {
    const project = projects.get(req.params.id);
    const results = await Promise.all(project.hooks.map((h) => proxy.deliver(h, { event: 'ping' })));
    res.json({ results });
  } catch (e) {
    next(e);
  }
});

module.exports = router;
