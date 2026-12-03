import { PGlite } from '@electric-sql/pglite';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { migrate } from '../src/migrate.js';

/** Base de datos PostgreSQL en memoria (PGlite) con la misma interfaz que src/db.js. */
export async function createTestContext() {
  const pglite = new PGlite();
  const db = {
    query: (text, params) => pglite.query(text, params),
    exec: (text) => pglite.exec(text),
    transaction: (work) => pglite.transaction((tx) => work(tx)),
    close: () => pglite.close()
  };
  await migrate(db);
  const config = { jwtSecret: 'x'.repeat(40), jwtExpiresIn: '1h', rateLimitMax: 1000 };
  const api = request(createApp({ db, config }));
  return { api, db };
}

export async function register(api, body) {
  const res = await api.post('/api/auth/register').send(body);
  return res;
}

export const bearer = (token) => ({ Authorization: `Bearer ${token}` });
