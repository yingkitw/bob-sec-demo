const crypto = require('crypto');

// seeded passwords were hardcoded here; now taken from the environment (random per process if unset)
const pw = (name) => process.env[name] || crypto.randomBytes(12).toString('hex');

const users = new Map([
  ['u1', { id: 'u1', email: 'admin@portal.local', password: pw('PORTAL_ADMIN_PASSWORD'), role: 'admin' }],
  ['u2', { id: 'u2', email: 'dev@portal.local', password: pw('PORTAL_DEV_PASSWORD'), role: 'member' }],
]);

const projects = new Map([
  ['p1', { id: 'p1', name: 'Website', ownerId: 'u2', settings: {}, hooks: [], notes: 'Q1 launch' }],
  ['p2', { id: 'p2', name: 'Billing', ownerId: 'u1', settings: {}, hooks: [], notes: 'PCI scope' }],
]);

const templates = new Map([
  ['t1', { id: 't1', name: 'summary', body: 'Project <%= project.name %> owned by <%= owner %>' }],
]);

module.exports = { users, projects, templates };
