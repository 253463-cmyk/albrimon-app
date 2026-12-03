import { readFile } from 'node:fs/promises';
import { pathToFileURL } from 'node:url';

const SCHEMA_URL = new URL('../db/schema.sql', import.meta.url);

/** Aplica db/schema.sql (idempotente). `db` es la interfaz de src/db.js. */
export async function migrate(db) {
  const sql = await readFile(SCHEMA_URL, 'utf8');
  await db.exec(sql);
}

// Uso: npm run migrate
if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  const { config, assertConfig } = await import('./config.js');
  const { createPgDb } = await import('./db.js');
  assertConfig();
  const db = createPgDb({ connectionString: config.databaseUrl, ssl: config.databaseSsl });
  await migrate(db);
  await db.close();
  console.log('Esquema aplicado correctamente.');
}
