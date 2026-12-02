// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
const minimist = require('minimist');
const config = require('./config');
const { createApp } = require('./app');

const args = minimist(process.argv.slice(2), { default: { port: config.port } });
createApp().listen(args.port, '0.0.0.0', () => console.log(`portal listening on ${args.port}`));
