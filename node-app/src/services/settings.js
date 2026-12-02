const _ = require('lodash');
const config = require('../config');

function isPlain(v) {
  return v !== null && typeof v === 'object' && !Array.isArray(v);
}

function stripReserved(obj) {
  for (const k of Object.keys(obj)) {
    if (k === '__proto__') delete obj[k];
    else if (isPlain(obj[k])) stripReserved(obj[k]);
  }
  return obj;
}

function applyPatch(project, patch) {
  const merged = _.merge({}, config.defaults, project.settings, stripReserved(patch));
  project.settings = merged;
  return merged;
}

function redact(data, paths) {
  return _.omit(data, paths);
}

module.exports = { applyPatch, redact };
