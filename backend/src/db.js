import pg from 'pg';

/**
 * Acceso a PostgreSQL. Toda la API usa solo esta interfaz:
 *   db.query(sql, params)        -> { rows }
 *   db.exec(sql)                 -> ejecuta un script con varias sentencias (migraciones)
 *   db.transaction(async (tx) => tx.query(sql, params))
 * Así las pruebas pueden usar una base en memoria (PGlite) sin cambiar el código de la API.
 */
export function createPgDb({ connectionString, ssl }) {
  // BIGINT (oid 20) llega como texto por defecto; las áreas en mm² caben de sobra en un Number.
  pg.types.setTypeParser(20, (value) => Number(value));
  const pool = new pg.Pool({
    connectionString,
    ssl: ssl ? { rejectUnauthorized: false } : undefined,
    max: 10
  });

  return {
    query: (text, params) => pool.query(text, params),
    exec: (text) => pool.query(text),
    async transaction(work) {
      const client = await pool.connect();
      try {
        await client.query('BEGIN');
        const result = await work(client);
        await client.query('COMMIT');
        return result;
      } catch (error) {
        await client.query('ROLLBACK');
        throw error;
      } finally {
        client.release();
      }
    },
    close: () => pool.end()
  };
}
