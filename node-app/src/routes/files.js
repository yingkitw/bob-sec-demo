const express = require('express');
const fs = require('fs');
const os = require('os');
const path = require('path');
const archive = require('../services/archive');
const exporter = require('../services/exporter');
const { projects } = require('../store');

const router = express.Router();

router.post('/:id/bundle', express.raw({ type: '*/*', limit: '50mb' }), async (req, res, next) => {
  try {
    const tmp = path.join(os.tmpdir(), `bundle-${Date.now()}.tar`);
    fs.writeFileSync(tmp, req.body);
    res.json({ files: await archive.extractBundle(req.params.id, tmp) });
  } catch (e) {
    next(e);
  }
});

router.get('/:id/files', (req, res, next) => {
  try {
    res.type('text/plain').send(archive.readFile(req.params.id, req.query.name));
  } catch (e) {
    next(e);
  }
});

router.get('/:id/export', async (req, res, next) => {
  try {
    const project = projects.get(req.params.id);
    res.json(await exporter.exportProject(project, req.query.format || 'html'));
  } catch (e) {
    next(e);
  }
});

module.exports = router;
