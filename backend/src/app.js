import express from 'express';
import helmet from 'helmet';
import { rateLimit } from 'express-rate-limit';
import { errorHandler, notFound } from './errors.js';
import { requireAuth } from './middleware/auth.js';
import { authRoutes } from './modules/auth/auth.routes.js';
import { clientRoutes } from './modules/client/client.routes.js';
import { projectRoutes } from './modules/project/project.routes.js';
import { scrapRoutes } from './modules/scrap/scrap.routes.js';

/** Construye la aplicación Express. Recibe la base de datos y la configuración (inyectables en pruebas). */
export function createApp({ db, config }) {
  const app = express();
  app.set('trust proxy', 1); // detrás del proxy de Render/Railway/Nginx la IP real viene en X-Forwarded-For
  app.disable('x-powered-by');
  app.use(helmet());
  app.use(express.json({ limit: '100kb' }));

  const api = express.Router();

  api.get('/health', async (_req, res) => {
    await db.query('SELECT 1');
    res.json({ status: 'ok' });
  });

  const authLimiter = rateLimit({
    windowMs: 15 * 60 * 1000,
    limit: config.rateLimitMax,
    standardHeaders: true,
    legacyHeaders: false,
    message: { error: 'Demasiados intentos. Espera unos minutos e intenta de nuevo.' }
  });
  api.use('/auth', authLimiter, authRoutes({ db, config }));

  const authenticated = requireAuth(config.jwtSecret);
  api.use('/clients', authenticated, clientRoutes({ db }));
  api.use('/projects', authenticated, projectRoutes({ db }));
  api.use('/scraps', authenticated, scrapRoutes({ db }));

  app.use('/api', api);
  app.use((_req, _res, next) => next(notFound('Recurso no encontrado.')));
  app.use(errorHandler);
  return app;
}
