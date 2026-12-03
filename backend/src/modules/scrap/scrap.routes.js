import { Router } from 'express';
import { badRequest, conflict, notFound } from '../../errors.js';
import { ROLE_DESIGNER, requireRole } from '../../middleware/auth.js';
import { bool, idParam, integer, requireObject, text } from '../../validate.js';

const HEX_RE = /^#[0-9A-Fa-f]{6}$/;
const MAX_USAGES = 200;

const SCRAP_COLUMNS = `id, name, fabric_type AS "fabricType", color_hex AS "colorHex",
  width_mm AS "widthMm", height_mm AS "heightMm", has_grain AS "hasGrain",
  photo_path AS "photoPath", available`;

const USAGE_COLUMNS = `id, project_id AS "projectId", scrap_id AS "scrapId", scrap_name AS "scrapName",
  used_area_mm2 AS "usedAreaMm2", leftover_w_mm AS "leftoverWmm", leftover_h_mm AS "leftoverHmm",
  created_at AS "createdAt"`;

/** Las áreas son BIGINT: se normalizan a Number (cabe de sobra) para serializar a JSON. */
const toUsage = (row) => ({ ...row, usedAreaMm2: Number(row.usedAreaMm2), createdAt: new Date(row.createdAt).toISOString() });

function parseScrap(body) {
  requireObject(body);
  const colorHex = text(body.colorHex, 'El color', { required: true });
  if (!HEX_RE.test(colorHex)) throw badRequest('El color debe tener el formato #RRGGBB.');
  return {
    name: text(body.name, 'El nombre', { max: 80, required: true }),
    fabricType: text(body.fabricType, 'El tipo de tela', { max: 40, required: true }),
    colorHex: colorHex.toUpperCase(),
    widthMm: integer(body.widthMm, 'El ancho', { min: 1, max: 100000, required: true }),
    heightMm: integer(body.heightMm, 'El alto', { min: 1, max: 100000, required: true }),
    hasGrain: bool(body.hasGrain, 'hasGrain', { fallback: false }),
    photoPath: text(body.photoPath, 'La foto', { max: 255 })
  };
}

/** /scraps: inventario de retazos del diseñador y aplicación del plan de corte. */
export function scrapRoutes({ db }) {
  const router = Router();
  router.use(requireRole(ROLE_DESIGNER));

  router.get('/', async (req, res) => {
    const result = await db.query(
      `SELECT ${SCRAP_COLUMNS} FROM scraps WHERE designer_id = $1 ORDER BY available DESC, id DESC`,
      [req.user.id]
    );
    res.json(result.rows);
  });

  router.post('/', async (req, res) => {
    const s = parseScrap(req.body);
    const result = await db.query(
      `INSERT INTO scraps (designer_id, name, fabric_type, color_hex, width_mm, height_mm, has_grain, photo_path)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8) RETURNING ${SCRAP_COLUMNS}`,
      [req.user.id, s.name, s.fabricType, s.colorHex, s.widthMm, s.heightMm, s.hasGrain, s.photoPath]
    );
    res.status(201).json(result.rows[0]);
  });

  // Aplicar un plan: marca los retazos como usados, guarda el historial y registra el sobrante
  // reutilizable como un retazo nuevo. Todo en una transacción (o se aplica completo o nada).
  router.post('/apply-plan', async (req, res) => {
    const body = requireObject(req.body);
    const projectId = integer(body.projectId, 'El proyecto', { min: 1, required: true });
    if (!Array.isArray(body.usages) || body.usages.length === 0) {
      throw badRequest('El plan no incluye ningún retazo.');
    }
    if (body.usages.length > MAX_USAGES) throw badRequest(`El plan no puede usar más de ${MAX_USAGES} retazos.`);
    const usages = body.usages.map((u) => {
      requireObject(u);
      return {
        scrapId: integer(u.scrapId, 'El retazo', { min: 1, required: true }),
        usedAreaMm2: integer(u.usedAreaMm2, 'El área usada', { min: 1, required: true }),
        leftoverWmm: integer(u.leftoverWmm, 'El ancho del sobrante', { min: 0, required: true }),
        leftoverHmm: integer(u.leftoverHmm, 'El alto del sobrante', { min: 0, required: true })
      };
    });
    if (new Set(usages.map((u) => u.scrapId)).size !== usages.length) {
      throw badRequest('El plan repite un retazo.');
    }

    const created = await db.transaction(async (tx) => {
      const project = await tx.query('SELECT 1 FROM projects WHERE id = $1 AND designer_id = $2', [projectId, req.user.id]);
      if (project.rows.length === 0) throw notFound('El proyecto no existe.');

      const rows = [];
      for (const u of usages) {
        const found = await tx.query(
          'SELECT name, fabric_type, color_hex, width_mm, height_mm, has_grain, photo_path, available FROM scraps WHERE id = $1 AND designer_id = $2 FOR UPDATE',
          [u.scrapId, req.user.id]
        );
        const scrap = found.rows[0];
        if (!scrap) throw notFound(`El retazo ${u.scrapId} no existe.`);
        if (!scrap.available) throw conflict(`El retazo "${scrap.name}" ya no está disponible.`);
        if (u.usedAreaMm2 > scrap.width_mm * scrap.height_mm) {
          throw badRequest(`El área usada supera el tamaño del retazo "${scrap.name}".`);
        }
        if (u.leftoverWmm > scrap.width_mm || u.leftoverHmm > scrap.height_mm) {
          throw badRequest(`El sobrante supera el tamaño del retazo "${scrap.name}".`);
        }

        await tx.query('UPDATE scraps SET available = FALSE WHERE id = $1', [u.scrapId]);
        const usage = await tx.query(
          `INSERT INTO scrap_usage (project_id, scrap_id, scrap_name, used_area_mm2, leftover_w_mm, leftover_h_mm)
           VALUES ($1,$2,$3,$4,$5,$6) RETURNING ${USAGE_COLUMNS}`,
          [projectId, u.scrapId, scrap.name, u.usedAreaMm2, u.leftoverWmm, u.leftoverHmm]
        );
        rows.push(toUsage(usage.rows[0]));

        if (u.leftoverWmm > 0 && u.leftoverHmm > 0) {
          await tx.query(
            `INSERT INTO scraps (designer_id, name, fabric_type, color_hex, width_mm, height_mm, has_grain, photo_path)
             VALUES ($1,$2,$3,$4,$5,$6,$7,$8)`,
            [
              req.user.id,
              `Sobrante de ${scrap.name}`.slice(0, 80),
              scrap.fabric_type,
              scrap.color_hex,
              u.leftoverWmm,
              u.leftoverHmm,
              scrap.has_grain,
              scrap.photo_path
            ]
          );
        }
      }
      return rows;
    });
    res.status(201).json(created);
  });

  router.get('/usage/project/:projectId', async (req, res) => {
    const projectId = idParam(req.params.projectId);
    const project = await db.query('SELECT 1 FROM projects WHERE id = $1 AND designer_id = $2', [projectId, req.user.id]);
    if (project.rows.length === 0) throw notFound('El proyecto no existe.');
    const result = await db.query(`SELECT ${USAGE_COLUMNS} FROM scrap_usage WHERE project_id = $1 ORDER BY id DESC`, [projectId]);
    res.json(result.rows.map(toUsage));
  });

  router.put('/:id', async (req, res) => {
    const s = parseScrap(req.body);
    const result = await db.query(
      `UPDATE scraps SET name=$3, fabric_type=$4, color_hex=$5, width_mm=$6, height_mm=$7, has_grain=$8, photo_path=$9
       WHERE id = $1 AND designer_id = $2 RETURNING ${SCRAP_COLUMNS}`,
      [idParam(req.params.id), req.user.id, s.name, s.fabricType, s.colorHex, s.widthMm, s.heightMm, s.hasGrain, s.photoPath]
    );
    if (result.rows.length === 0) throw notFound('El retazo no existe.');
    res.json(result.rows[0]);
  });

  router.delete('/:id', async (req, res) => {
    const result = await db.query('DELETE FROM scraps WHERE id = $1 AND designer_id = $2', [idParam(req.params.id), req.user.id]);
    if (result.rowCount === 0) throw notFound('El retazo no existe.');
    res.status(204).end();
  });

  return router;
}
