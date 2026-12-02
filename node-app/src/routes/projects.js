const express = require('express');
const { projects, users, templates: savedTemplates } = require('../store');
const settings = require('../services/settings');
const templates = require('../services/templates');

const router = express.Router();

function owned(req, res, next) {
  const project = projects.get(req.params.id);
  if (!project) return res.status(404).json({ error: 'not found' });
  req.project = project;
  next();
}

router.get('/', (req, res) => {
  const all = [...projects.values()];
  res.json(req.user.role === 'admin' ? all : all.filter((p) => p.ownerId === req.user.sub));
});

router.get('/:id', owned, (req, res) => res.json(req.project));

router.patch('/:id/settings', owned, (req, res) => {
  res.json(settings.applyPatch(req.project, req.body));
});

router.post('/:id/redact', owned, (req, res) => {
  res.json(settings.redact(req.project, req.body.paths || []));
});

router.post('/:id/report', owned, (req, res) => {
  const tpl = savedTemplates.get(req.body.template) || { body: req.body.body };
  const owner = users.get(req.project.ownerId);
  const html = templates.render(tpl.body, { project: req.project, owner: owner.email }, req.body.imports);
  res.type('text/plain').send(html);
});

module.exports = router;
