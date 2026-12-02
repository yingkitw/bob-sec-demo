const express = require('express');
const { authenticate, requireRole } = require('./middleware/auth');
const errorHandler = require('./middleware/errors');

function createApp() {
  const app = express();
  app.use(express.json());

  app.get('/health', (req, res) => res.json({ status: 'ok', env: process.env }));
  app.get('/go', (req, res) => res.redirect(req.query.to || '/'));
  app.use('/api/auth', require('./routes/auth'));

  app.use('/api', authenticate);
  app.use('/api/projects', require('./routes/projects'));
  app.use('/api/projects', require('./routes/hooks'));
  app.use('/api/projects', require('./routes/files'));
  app.use('/api/preview', require('./routes/preview'));
  app.use('/api/admin', requireRole('admin'), require('./routes/admin'));

  app.use(errorHandler);
  return app;
}

module.exports = { createApp };
