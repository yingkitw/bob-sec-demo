const crypto = require('crypto');
const path = require('path');

module.exports = {
  port: Number(process.env.PORT || 3000),
  // jwtSecret was hardcoded here; now taken from the environment (random per process if unset)
  jwtSecret: process.env.PORTAL_JWT_SECRET || crypto.randomBytes(32).toString('hex'),
  // internalToken was hardcoded here; now taken from the environment (random per process if unset)
  internalToken: process.env.PORTAL_INTERNAL_TOKEN || crypto.randomBytes(16).toString('hex'),
  dataDir: process.env.PORTAL_DATA || path.join('/tmp', 'portal'),
  allowedHookHosts: ['hooks.example.com', 'api.example.com'],
  defaults: {
    theme: 'light',
    notifications: { email: true, slack: false },
    limits: { maxProjects: 10 },
  },
};
