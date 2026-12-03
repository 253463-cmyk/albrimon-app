import jwt from 'jsonwebtoken';
import { forbidden, unauthorized } from '../errors.js';

export const ROLE_DESIGNER = 'DISENADOR';
export const ROLE_CLIENT = 'CLIENTE';

export function signToken(user, { secret, expiresIn }) {
  return jwt.sign({ role: user.role }, secret, { subject: user.id, expiresIn });
}

/** Exige "Authorization: Bearer <JWT>" y deja { id, role } en req.user. */
export function requireAuth(secret) {
  return (req, _res, next) => {
    const header = req.get('Authorization') ?? '';
    const [scheme, token] = header.split(' ');
    if (scheme !== 'Bearer' || !token) return next(unauthorized('Inicia sesión para continuar.'));
    try {
      const payload = jwt.verify(token, secret, { algorithms: ['HS256'] });
      req.user = { id: payload.sub, role: payload.role };
      return next();
    } catch {
      return next(unauthorized());
    }
  };
}

export const requireRole = (role) => (req, _res, next) =>
  req.user?.role === role ? next() : next(forbidden());
