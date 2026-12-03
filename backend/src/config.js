/** Configuración leída de variables de entorno (ver .env.example). */
const env = process.env;

export const config = {
  nodeEnv: env.NODE_ENV ?? 'development',
  port: Number(env.PORT ?? 8080),
  databaseUrl: env.DATABASE_URL ?? '',
  /** true cuando la base de datos está en un proveedor en la nube que exige SSL. */
  databaseSsl: env.DB_SSL === 'true',
  jwtSecret: env.JWT_SECRET ?? '',
  jwtExpiresIn: env.JWT_EXPIRES_IN ?? '7d',
  /** Aplica db/schema.sql al arrancar (es idempotente). Desactivar con AUTO_MIGRATE=false. */
  autoMigrate: env.AUTO_MIGRATE !== 'false',
  rateLimitMax: Number(env.RATE_LIMIT_MAX ?? 100)
};

/** Falla al arrancar si falta algo imprescindible, en lugar de fallar en la primera petición. */
export function assertConfig(c = config) {
  const problems = [];
  if (!c.databaseUrl) problems.push('DATABASE_URL es obligatoria');
  if (c.jwtSecret.length < 32) problems.push('JWT_SECRET es obligatoria y debe tener al menos 32 caracteres');
  if (problems.length) throw new Error(`Configuración inválida: ${problems.join('; ')}`);
}
