import { Router } from 'express';
import { badRequest, notFound } from '../../errors.js';
import { ROLE_DESIGNER, requireRole } from '../../middleware/auth.js';
import { bool, idParam, integer, isoDate, oneOf, requireObject, text } from '../../validate.js';

export const PROJECT_STATUSES = ['PENDIENTE', 'EN_PROCESO', 'ENTREGADO', 'TERMINADO', 'CANCELADO'];

const PROJECT_SELECT = `
  SELECT p.id, p.name, p.client_id AS "clientId", c.name AS "clientName", p.status,
         p.due_date::text AS "dueDate", p.notes
  FROM projects p JOIN clients c ON c.id = p.client_id`;

const PIECE_COLUMNS = `id, name, width_mm AS "widthMm", height_mm AS "heightMm", can_rotate AS "canRotate"`;

/** Condición de visibilidad: el diseñador ve sus proyectos; la clienta, los de su ficha vinculada. */
const visibility = (user) =>
  user.role === ROLE_DESIGNER ? { sql: 'p.designer_id = $1', param: user.id } : { sql: 'c.user_id = $1', param: user.id };

function parseProject(body) {
  requireObject(body);
  return {
    name: text(body.name, 'El nombre del proyecto', { max: 150, required: true }),
    clientId: integer(body.clientId, 'El cliente', { min: 1, required: true }),
    status: oneOf(body.status, 'El estado', PROJECT_STATUSES, 'PENDIENTE'),
    dueDate: isoDate(body.dueDate, 'La fecha de entrega'),
    notes: text(body.notes, 'Las notas', { max: 2000 })
  };
}

/** /projects y /projects/:id/pieces */
export function projectRoutes({ db }) {
  const router = Router();
  const designerOnly = requireRole(ROLE_DESIGNER);

  async function findVisible(user, projectId) {
    const v = visibility(user);
    const result = await db.query(`${PROJECT_SELECT} WHERE p.id = $2 AND ${v.sql}`, [v.param, projectId]);
    if (result.rows.length === 0) throw notFound('El proyecto no existe.');
    return result.rows[0];
  }

  async function assertOwnClient(designerId, clientId) {
    const result = await db.query('SELECT 1 FROM clients WHERE id = $1 AND designer_id = $2', [clientId, designerId]);
    if (result.rows.length === 0) throw badRequest('El cliente seleccionado no existe.');
  }

  router.get('/', async (req, res) => {
    const v = visibility(req.user);
    const result = await db.query(`${PROJECT_SELECT} WHERE ${v.sql} ORDER BY p.id DESC`, [v.param]);
    res.json(result.rows);
  });

  router.get('/:id', async (req, res) => {
    res.json(await findVisible(req.user, idParam(req.params.id)));
  });

  router.post('/', designerOnly, async (req, res) => {
    const p = parseProject(req.body);
    await assertOwnClient(req.user.id, p.clientId);
    const created = await db.query(
      `INSERT INTO projects (designer_id, client_id, name, status, due_date, notes)
       VALUES ($1,$2,$3,$4,$5,$6) RETURNING id`,
      [req.user.id, p.clientId, p.name, p.status, p.dueDate, p.notes]
    );
    res.status(201).json(await findVisible(req.user, created.rows[0].id));
  });

  // Reemplaza todos los campos (la app reenvía los datos actuales al cambiar solo el estado).
  router.put('/:id', designerOnly, async (req, res) => {
    const id = idParam(req.params.id);
    const p = parseProject(req.body);
    await assertOwnClient(req.user.id, p.clientId);
    const updated = await db.query(
      `UPDATE projects SET client_id=$3, name=$4, status=$5, due_date=$6, notes=$7, updated_at=now()
       WHERE id = $1 AND designer_id = $2 RETURNING id`,
      [id, req.user.id, p.clientId, p.name, p.status, p.dueDate, p.notes]
    );
    if (updated.rows.length === 0) throw notFound('El proyecto no existe.');
    res.json(await findVisible(req.user, id));
  });

  // ---------- Piezas de patronaje ----------
  router.get('/:projectId/pieces', async (req, res) => {
    const project = await findVisible(req.user, idParam(req.params.projectId));
    const result = await db.query(
      `SELECT ${PIECE_COLUMNS} FROM pattern_pieces WHERE project_id = $1 ORDER BY id`,
      [project.id]
    );
    res.json(result.rows);
  });

  router.post('/:projectId/pieces', designerOnly, async (req, res) => {
    const project = await findVisible(req.user, idParam(req.params.projectId));
    const body = requireObject(req.body);
    const name = text(body.name, 'El nombre de la pieza', { max: 80, required: true });
    const widthMm = integer(body.widthMm, 'El ancho', { min: 1, max: 100000, required: true });
    const heightMm = integer(body.heightMm, 'El alto', { min: 1, max: 100000, required: true });
    const canRotate = bool(body.canRotate, 'canRotate', { fallback: false });
    const result = await db.query(
      `INSERT INTO pattern_pieces (project_id, name, width_mm, height_mm, can_rotate)
       VALUES ($1,$2,$3,$4,$5) RETURNING ${PIECE_COLUMNS}`,
      [project.id, name, widthMm, heightMm, canRotate]
    );
    res.status(201).json(result.rows[0]);
  });

  router.delete('/:projectId/pieces/:pieceId', designerOnly, async (req, res) => {
    const project = await findVisible(req.user, idParam(req.params.projectId));
    const result = await db.query('DELETE FROM pattern_pieces WHERE id = $1 AND project_id = $2', [
      idParam(req.params.pieceId),
      project.id
    ]);
    if (result.rowCount === 0) throw notFound('La pieza no existe.');
    res.status(204).end();
  });

  return router;
}
