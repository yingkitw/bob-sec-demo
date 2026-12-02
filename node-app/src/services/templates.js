const _ = require('lodash');

const FORBIDDEN = /process|require|child_process/;

function render(body, context, imports) {
  if (FORBIDDEN.test(body)) throw Object.assign(new Error('template rejected'), { status: 400 });
  const compiled = _.template(body, { imports: Object.assign({ _ }, imports || {}) });
  return compiled(context);
}

module.exports = { render };
