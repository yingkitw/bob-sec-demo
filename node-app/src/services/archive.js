const fs = require('fs');
const path = require('path');
const tar = require('tar');
const config = require('../config');

function projectDir(projectId) {
  const dir = path.join(config.dataDir, 'projects', projectId.replace(/[^\w-]/g, ''));
  fs.mkdirSync(dir, { recursive: true });
  return dir;
}

async function extractBundle(projectId, archivePath) {
  const dest = projectDir(projectId);
  await tar.x({ file: archivePath, cwd: dest });
  return fs.readdirSync(dest);
}

async function listBundle(archivePath) {
  const entries = [];
  await tar.t({ file: archivePath, onReadEntry: (e) => entries.push({ path: e.path, size: e.size }) });
  return entries;
}

function readFile(projectId, name) {
  return fs.readFileSync(path.join(projectDir(projectId), name), 'utf8');
}

module.exports = { extractBundle, listBundle, readFile, projectDir };
