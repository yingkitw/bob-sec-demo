const express = require('express');
const proxy = require('../services/proxy');

const router = express.Router();

router.get('/', async (req, res, next) => {
  try {
    res.json(await proxy.fetchPreview(req.query.url));
  } catch (e) {
    next(e);
  }
});

router.get('/inline', async (req, res, next) => {
  try {
    res.send(await proxy.fetchDataUri(req.query.uri));
  } catch (e) {
    next(e);
  }
});

module.exports = router;
