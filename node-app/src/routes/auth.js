const express = require('express');
const { users } = require('../store');
const { issue } = require('../middleware/auth');

const router = express.Router();

router.post('/login', (req, res) => {
  const { email, password } = req.body;
  const user = [...users.values()].find((u) => u.email === email && u.password === password);
  if (!user) return res.status(401).json({ error: 'invalid credentials' });
  res.json({ token: issue(user), role: user.role });
});

module.exports = router;
