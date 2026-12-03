import { randomInt } from 'node:crypto';
import { Router } from 'express';
import { notFound } from '../../errors.js';
import { ROLE_CLIENT, ROLE_DESIGNER, requireRole } from '../../middleware/auth.js';
import { bool, idParam, integer, requireObject, text } from '../../validate.js';

// Sin 0/O/1/I para que el código se lea y se escriba sin confusiones.
const CODE_ALPHABET = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
const UNIQUE_VIOLATION = '23505';

const COLUMNS = `id, name, phone, age, size, active,
  bust_cm AS "bustCm", waist_cm AS "waistCm", hip_cm AS "hipCm", length_cm AS "lengthCm", link_code AS "linkCode"`;

const newLinkCode = () =>
  Array.from({ length: 6 }, () => CODE_ALPHABET[randomInt(CODE_ALPHABET.length)]).join('');

function parseClient(body) {
  requireObject(body);
  const measure = (value, field) => integer(value, field, { min: 0, max: 400 });
  return {
    name: text(body.name, 'El nombre', { max: 120, required: true }),
    phone: text(body.phone, 'El teléfono', { max: 30 }),
    age: integer(body.age, 'La edad', { min: 1, max: 120 }),
    size: text(body.size, 'La talla', { max: 10 })?.toUpperCase() ?? null,
    bustCm: measure(body.bustCm, 'El busto'),
    waistCm: measure(body.waistCm, 'La cintura'),
    hipCm: measure(body.hipCm, 'La cadera'),
    lengthCm: measure(body.lengthCm, 'El largo'),
    active: bool(body.active, 'active', { fallback: true })
  };
}

/** /clients: el diseñador administra sus clientes; la clienta solo ve su propia ficha (/clients/me). */
export function clientRoutes({ db }) {
  const router = Router();
  const designerOnly = requireRole(ROLE_DESIGNER);

  router.get('/', designerOnly, async (req, res) => {
    const result = await db.query(
      `SELECT ${COLUMNS} FROM clients WHERE designer_id = $1 ORDER BY lower(name), id`,
      [req.user.id]
    );
    res.json(result.rows);
  });

  // Antes de "/:id" para que "me" no se interprete como un id.
  router.get('/me', requireRole(ROLE_CLIENT), async (req, res) => {
    const result = await db.query(`SELECT ${COLUMNS} FROM clients WHERE user_id = $1`, [req.user.id]);
    if (result.rows.length === 0) throw notFound('Tu cuenta aún no está vinculada a una ficha de cliente.');
    res.json(result.rows[0]);
  });

  router.get('/:id', async (req, res) => {
    const id = idParam(req.params.id);
    const column = req.user.role === ROLE_DESIGNER ? 'designer_id' : 'user_id';
    const result = await db.query(`SELECT ${COLUMNS} FROM clients WHERE id = $1 AND ${column} = $2`, [id, req.user.id]);
    if (result.rows.length === 0) throw notFound('El cliente no existe.');
    res.json(result.rows[0]);
  });

  router.post('/', designerOnly, async (req, res) => {
    const c = parseClient(req.body);
    // El código es único; en el caso improbable de choque se reintenta con otro.
    for (let attempt = 0; attempt < 5; attempt += 1) {
      try {
        const result = await db.query(
          `INSERT INTO clients (designer_id, name, phone, age, size, active, bust_cm, waist_cm, hip_cm, length_cm, link_code)
           VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11) RETURNING ${COLUMNS}`,
          [req.user.id, c.name, c.phone, c.age, c.size, c.active, c.bustCm, c.waistCm, c.hipCm, c.lengthCm, newLinkCode()]
        );
        return res.status(201).json(result.rows[0]);
      } catch (error) {
        if (error?.code !== UNIQUE_VIOLATION) throw error;
      }
    }
    throw new Error('No se pudo generar un código de vínculo único.');
  });

  router.put('/:id', designerOnly, async (req, res) => {
    const id = idParam(req.params.id);
    const c = parseClient(req.body);
    const result = await db.query(
      `UPDATE clients SET name=$3, phone=$4, age=$5, size=$6, active=$7,
              bust_cm=$8, waist_cm=$9, hip_cm=$10, length_cm=$11
       WHERE id = $1 AND designer_id = $2 RETURNING ${COLUMNS}`,
      [id, req.user.id, c.name, c.phone, c.age, c.size, c.active, c.bustCm, c.waistCm, c.hipCm, c.lengthCm]
    );
    if (result.rows.length === 0) throw notFound('El cliente no existe.');
    res.json(result.rows[0]);
  });

  return router;
}
