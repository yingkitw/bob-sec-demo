const { exec } = require('child_process');
const path = require('path');
const archive = require('./archive');

function sanitize(name) {
  return name.replace(/[;&|`]/g, '');
}

function exportProject(project, format) {
  const out = path.join(archive.projectDir(project.id), sanitize(project.name) + '.' + format);
  return new Promise((resolve, reject) => {
    exec(`pandoc --from=json --to=${format} -o ${out}`, (err, stdout, stderr) => {
      if (err) return reject(Object.assign(err, { status: 502 }));
      resolve({ file: out, log: stderr });
    });
  });
}

function diagnose(host) {
  return new Promise((resolve) => {
    exec('nslookup ' + host.replace(/\s/g, ''), (err, stdout) => resolve(stdout || String(err)));
  });
}

module.exports = { exportProject, diagnose };
