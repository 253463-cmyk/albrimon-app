import { randomUUID } from 'node:crypto';
import bcrypt from 'bcryptjs';
import { Router } from 'express';
import { badRequest, conflict, unauthorized } from '../../errors.js';
import { ROLE_CLIENT, ROLE_DESIGNER, requireAuth, signToken } from '../../middleware/auth.js';
import { requireObject, text } from '../../validate.js';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const UNIQUE_VIOLATION = '23505';

const toUserDto = (row) => ({
  id: row.id,
  name: row.name,
  email: row.email,
  role: row.role,
  createdAt: row.created_at instanceof Date ? row.created_at.toISOString() : row.created_at
});

/** POST /auth/register · POST /auth/login · GET /auth/me */
export function authRoutes({ db, config }) {
  const router = Router();
  const tokenOptions = { secret: config.jwtSecret, expiresIn: config.jwtExpiresIn };
  const respond = (row) => ({ token: signToken(row, tokenOptions), tokenType: 'Bearer', user: toUserDto(row) });

  router.post('/register', async (req, res) => {
    const body = requireObject(req.body);
    const name = text(body.name, 'El nombre', { max: 120, required: true });
    const email = text(body.email, 'El correo', { max: 254, required: true }).toLowerCase();
    const password = body.password;
    const linkCode = (text(body.linkCode, 'El código de vínculo', { max: 8 }) ?? '').toUpperCase();

    if (!EMAIL_RE.test(email)) throw badRequest('Ingresa un correo electrónico válido.');
    if (typeof password !== 'string' || password.length < 6) {
      throw badRequest('La contraseña debe tener al menos 6 caracteres.');
    }
    // bcrypt solo considera los primeros 72 bytes.
    if (Buffer.byteLength(password) > 72) throw badRequest('La contraseña no puede superar 72 caracteres.');

    const passwordHash = await bcrypt.hash(password, 10);
    try {
      const user = await db.transaction(async (tx) => {
        // Con código de vínculo la cuenta es de CLIENTE y queda ligada a su ficha; sin código es de DISENADOR.
        let clientId = null;
        if (linkCode) {
          const found = await tx.query(
            'SELECT id FROM clients WHERE link_code = $1 AND user_id IS NULL FOR UPDATE',
            [linkCode]
          );
          if (found.rows.length === 0) throw badRequest('El código de vínculo no es válido o ya fue usado.');
          clientId = found.rows[0].id;
        }
        const id = randomUUID();
        const role = clientId ? ROLE_CLIENT : ROLE_DESIGNER;
        const created = await tx.query(
          `INSERT INTO users (id, name, email, password_hash, role)
           VALUES ($1, $2, $3, $4, $5) RETURNING id, name, email, role, created_at`,
          [id, name, email, passwordHash, role]
        );
        if (clientId) {
          await tx.query('UPDATE clients SET user_id = $1, link_code = NULL WHERE id = $2', [id, clientId]);
        }
        return created.rows[0];
      });
      res.status(201).json(respond(user));
    } catch (error) {
      if (error?.code === UNIQUE_VIOLATION) throw conflict('Ya existe una cuenta con ese correo.');
      throw error;
    }
  });

  router.post('/login', async (req, res) => {
    const body = requireObject(req.body);
    const email = text(body.email, 'El correo', { max: 254, required: true }).toLowerCase();
    const password = typeof body.password === 'string' ? body.password : '';

    const result = await db.query(
      'SELECT id, name, email, role, created_at, password_hash FROM users WHERE lower(email) = $1',
      [email]
    );
    const user = result.rows[0];
    // Mismo mensaje si el correo no existe o la contraseña falla: no revela qué cuentas existen.
    if (!user || !(await bcrypt.compare(password, user.password_hash))) {
      throw unauthorized('Correo o contraseña incorrectos.');
    }
    res.json(respond(user));
  });

  router.get('/me', requireAuth(config.jwtSecret), async (req, res) => {
    const result = await db.query('SELECT id, name, email, role, created_at FROM users WHERE id = $1', [req.user.id]);
    if (result.rows.length === 0) throw unauthorized();
    res.json(toUserDto(result.rows[0]));
  });

  return router;
}
