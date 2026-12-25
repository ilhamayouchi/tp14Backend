const express = require('express');
const client = require('prom-client');
const logger = require('./logger');

const app = express();
app.use(express.json({ limit: '1mb' }));
client.collectDefaultMetrics();

const httpRequestsTotal = new client.Counter({
  name: 'nodejs_http_requests_total',
  help: 'Total number of HTTP requests',
  labelNames: ['method', 'route', 'status'],
});
const httpDuration = new client.Histogram({
  name: 'http_request_duration_seconds',
  help: 'HTTP request duration in seconds',
  labelNames: ['method', 'route', 'status'],
});

app.use((req, res, next) => {
  if (req.path === '/metrics') return next();
  const end = httpDuration.startTimer();
  res.on('finish', () => {
    // route déclarée (et non l'URL) pour éviter une série par URL différente
    const labels = { method: req.method, route: req.route?.path ?? 'unknown', status: res.statusCode };
    httpRequestsTotal.inc(labels);
    end(labels);
    logger.info({ method: req.method, path: req.path, ip: req.ip, status: res.statusCode },
      `status=${res.statusCode}`);
  });
  next();
});

app.get('/api/items', (req, res) => res.json([{ id: 1, name: 'Clavier' }, { id: 2, name: 'Souris' }]));
app.get('/api/error', (req, res) => res.status(500).json({ error: 'Erreur simulée' }));

// Récepteur des notifications d'Alertmanager : elles deviennent visibles dans Loki
app.post('/webhook', (req, res) => {
  for (const a of req.body.alerts ?? []) {
    logger.warn({ alert: a.labels?.alertname, job: a.labels?.job, state: a.status }, 'ALERTE');
  }
  res.sendStatus(204);
});

app.get('/metrics', async (req, res) => {
  res.setHeader('Content-Type', client.register.contentType);
  res.send(await client.register.metrics());
});

app.listen(3000, () => logger.info('API Node.js sur le port 3000'));
