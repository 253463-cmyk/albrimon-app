import { createApp } from './app.js';
import { assertConfig, config } from './config.js';
import { createPgDb } from './db.js';
import { migrate } from './migrate.js';

assertConfig();
const db = createPgDb({ connectionString: config.databaseUrl, ssl: config.databaseSsl });
if (config.autoMigrate) await migrate(db);

const server = createApp({ db, config }).listen(config.port, () => {
  console.log(`Albrimon API escuchando en el puerto ${config.port}`);
});

// Cierre ordenado (Docker/Render envían SIGTERM al reiniciar o redesplegar).
for (const signal of ['SIGINT', 'SIGTERM']) {
  process.on(signal, () => server.close(() => db.close().finally(() => process.exit(0))));
}
