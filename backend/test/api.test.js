import assert from 'node:assert/strict';
import { after, before, describe, test } from 'node:test';
import { bearer, createTestContext, register } from './helpers.js';

let api;
let db;
let designer; // { token, user }
let other; // otra diseñadora, para probar aislamiento de datos
// Estado compartido entre bloques (node:test ejecuta los bloques en orden)
let client; // cliente de 'ana', ya vinculado a una cuenta CLIENTE
let clientToken;
let project;

before(async () => {
  ({ api, db } = await createTestContext());
  designer = (await register(api, { name: 'Ana Diseñadora', email: 'ana@taller.test', password: 'secreto1' })).body;
  other = (await register(api, { name: 'Otra', email: 'otra@taller.test', password: 'secreto2' })).body;
});
after(() => db.close());

describe('salud y errores generales', () => {
  test('GET /api/health responde ok', async () => {
    const res = await api.get('/api/health');
    assert.equal(res.status, 200);
    assert.deepEqual(res.body, { status: 'ok' });
  });

  test('ruta desconocida devuelve { error } con 404', async () => {
    const res = await api.get('/api/nada');
    assert.equal(res.status, 404);
    assert.equal(typeof res.body.error, 'string');
  });

  test('JSON inválido devuelve 400', async () => {
    const res = await api.post('/api/auth/login').set('Content-Type', 'application/json').send('{no');
    assert.equal(res.status, 400);
    assert.ok(res.body.error);
  });
});

describe('autenticación', () => {
  test('registro de diseñadora entrega token, rol DISENADOR y id UUID', async () => {
    assert.equal(designer.tokenType, 'Bearer');
    assert.equal(designer.user.role, 'DISENADOR');
    assert.match(designer.user.id, /^[0-9a-f-]{36}$/);
    assert.equal(designer.user.password, undefined);
    assert.equal(designer.user.passwordHash, undefined);
  });

  test('correo duplicado (sin importar mayúsculas) devuelve 409', async () => {
    const res = await register(api, { name: 'Ana 2', email: 'ANA@taller.test', password: 'secreto1' });
    assert.equal(res.status, 409);
  });

  test('valida nombre, correo y contraseña', async () => {
    assert.equal((await register(api, { name: '', email: 'a@b.co', password: 'secreto1' })).status, 400);
    assert.equal((await register(api, { name: 'X', email: 'sin-arroba', password: 'secreto1' })).status, 400);
    assert.equal((await register(api, { name: 'X', email: 'x@y.co', password: '123' })).status, 400);
  });

  test('login correcto e incorrecto', async () => {
    const ok = await api.post('/api/auth/login').send({ email: 'ana@taller.test', password: 'secreto1' });
    assert.equal(ok.status, 200);
    assert.ok(ok.body.token);
    const bad = await api.post('/api/auth/login').send({ email: 'ana@taller.test', password: 'mala' });
    assert.equal(bad.status, 401);
    const ghost = await api.post('/api/auth/login').send({ email: 'nadie@taller.test', password: 'secreto1' });
    assert.equal(ghost.status, 401);
    assert.equal(ghost.body.error, bad.body.error); // no revela si el correo existe
  });

  test('GET /auth/me con y sin token', async () => {
    const ok = await api.get('/api/auth/me').set(bearer(designer.token));
    assert.equal(ok.status, 200);
    assert.equal(ok.body.email, 'ana@taller.test');
    assert.equal((await api.get('/api/auth/me')).status, 401);
    assert.equal((await api.get('/api/auth/me').set(bearer('basura'))).status, 401);
  });

  test('un código de vínculo inexistente devuelve 400', async () => {
    const res = await register(api, { name: 'Cli', email: 'cli0@taller.test', password: 'secreto1', linkCode: 'ZZZZZZ' });
    assert.equal(res.status, 400);
  });
});

describe('clientes', () => {
  test('crear cliente genera linkCode de 6 caracteres y respeta el contrato', async () => {
    const res = await api
      .post('/api/clients')
      .set(bearer(designer.token))
      .send({ name: 'Lucía Pérez', phone: '961 000 0000', age: 28, size: 'm', bustCm: 90, waistCm: 70, hipCm: 96, lengthCm: 40 });
    assert.equal(res.status, 201);
    client = res.body;
    assert.equal(client.name, 'Lucía Pérez');
    assert.equal(client.size, 'M');
    assert.equal(client.active, true);
    assert.equal(client.bustCm, 90);
    assert.match(client.linkCode, /^[A-HJ-NP-Z2-9]{6}$/);
    assert.equal(typeof client.id, 'number');
  });

  test('valida datos del cliente', async () => {
    const post = (body) => api.post('/api/clients').set(bearer(designer.token)).send(body);
    assert.equal((await post({ name: '' })).status, 400);
    assert.equal((await post({ name: 'X', age: 200 })).status, 400);
    assert.equal((await post({ name: 'X', bustCm: -1 })).status, 400);
    assert.equal((await post({ name: 'X', bustCm: 12.5 })).status, 400);
  });

  test('listar, obtener y actualizar', async () => {
    const list = await api.get('/api/clients').set(bearer(designer.token));
    assert.equal(list.body.length, 1);
    const one = await api.get(`/api/clients/${client.id}`).set(bearer(designer.token));
    assert.equal(one.body.id, client.id);
    const upd = await api
      .put(`/api/clients/${client.id}`)
      .set(bearer(designer.token))
      .send({ name: 'Lucía P.', age: 29, size: 'L', active: false });
    assert.equal(upd.status, 200);
    assert.equal(upd.body.active, false);
    assert.equal(upd.body.linkCode, client.linkCode); // la edición no cambia el código
  });

  test('otra diseñadora no ve ni edita clientes ajenos', async () => {
    assert.equal((await api.get(`/api/clients/${client.id}`).set(bearer(other.token))).status, 404);
    assert.equal((await api.put(`/api/clients/${client.id}`).set(bearer(other.token)).send({ name: 'Hack' })).status, 404);
    assert.deepEqual((await api.get('/api/clients').set(bearer(other.token))).body, []);
  });

  test('vincular cuenta con el código: rol CLIENTE, código consumido y /clients/me', async () => {
    const reg = await register(api, { name: 'Lucía', email: 'lucia@mail.test', password: 'secreto1', linkCode: client.linkCode.toLowerCase() });
    assert.equal(reg.status, 201);
    assert.equal(reg.body.user.role, 'CLIENTE');

    const me = await api.get('/api/clients/me').set(bearer(reg.body.token));
    assert.equal(me.status, 200);
    assert.equal(me.body.id, client.id);
    assert.equal(me.body.linkCode, null);

    // El diseñador ve la ficha como vinculada (linkCode null)
    const seen = await api.get(`/api/clients/${client.id}`).set(bearer(designer.token));
    assert.equal(seen.body.linkCode, null);

    // El código no se puede usar dos veces
    const again = await register(api, { name: 'Otra', email: 'otra2@mail.test', password: 'secreto1', linkCode: client.linkCode });
    assert.equal(again.status, 400);

    // La clienta no puede usar endpoints del diseñador
    assert.equal((await api.get('/api/clients').set(bearer(reg.body.token))).status, 403);
    assert.equal((await api.post('/api/clients').set(bearer(reg.body.token)).send({ name: 'X' })).status, 403);
    assert.equal((await api.get('/api/scraps').set(bearer(reg.body.token))).status, 403);
    clientToken = reg.body.token;
  });

  test('sin sesión no se accede a clientes', async () => {
    assert.equal((await api.get('/api/clients')).status, 401);
  });

});

describe('proyectos y piezas', () => {
  test('crear proyecto con cliente, fecha y estado por defecto', async () => {
    const res = await api
      .post('/api/projects')
      .set(bearer(designer.token))
      .send({ name: 'Vestido de gala', clientId: client.id, dueDate: '2026-12-12', notes: 'Talla M' });
    assert.equal(res.status, 201);
    project = res.body;
    assert.equal(project.status, 'PENDIENTE');
    assert.equal(project.dueDate, '2026-12-12');
    assert.equal(project.clientName, 'Lucía P.');
    assert.equal(project.clientId, client.id);
  });

  test('valida proyecto: nombre, cliente ajeno, estado y fecha', async () => {
    const post = (body, token = designer.token) => api.post('/api/projects').set(bearer(token)).send(body);
    assert.equal((await post({ name: '', clientId: client.id })).status, 400);
    assert.equal((await post({ name: 'X', clientId: 9999 })).status, 400);
    assert.equal((await post({ name: 'X', clientId: client.id }, other.token)).status, 400); // cliente de otra diseñadora
    assert.equal((await post({ name: 'X', clientId: client.id, status: 'RARO' })).status, 400);
    assert.equal((await post({ name: 'X', clientId: client.id, dueDate: '2026-02-30' })).status, 400);
    assert.equal((await post({ name: 'X', clientId: client.id, dueDate: '12/12/2026' })).status, 400);
  });

  test('actualizar estado reemplazando los campos', async () => {
    const res = await api
      .put(`/api/projects/${project.id}`)
      .set(bearer(designer.token))
      .send({ name: project.name, clientId: project.clientId, status: 'EN_PROCESO', dueDate: project.dueDate, notes: project.notes });
    assert.equal(res.status, 200);
    assert.equal(res.body.status, 'EN_PROCESO');
  });

  test('la clienta vinculada ve sus proyectos pero no puede crear ni editar', async () => {
    const list = await api.get('/api/projects').set(bearer(clientToken));
    assert.equal(list.body.length, 1);
    assert.equal((await api.get(`/api/projects/${project.id}`).set(bearer(clientToken))).status, 200);
    assert.equal((await api.post('/api/projects').set(bearer(clientToken)).send({ name: 'X', clientId: client.id })).status, 403);
    assert.equal((await api.put(`/api/projects/${project.id}`).set(bearer(clientToken)).send({ name: 'X', clientId: client.id })).status, 403);
  });

  test('otra diseñadora no ve el proyecto', async () => {
    assert.equal((await api.get(`/api/projects/${project.id}`).set(bearer(other.token))).status, 404);
    assert.deepEqual((await api.get('/api/projects').set(bearer(other.token))).body, []);
  });

  test('piezas: crear, listar, validar y eliminar (204)', async () => {
    const add = await api
      .post(`/api/projects/${project.id}/pieces`)
      .set(bearer(designer.token))
      .send({ name: 'Delantero', widthMm: 500, heightMm: 700, canRotate: true });
    assert.equal(add.status, 201);
    assert.deepEqual({ ...add.body, id: 0 }, { id: 0, name: 'Delantero', widthMm: 500, heightMm: 700, canRotate: true });

    const bad = await api.post(`/api/projects/${project.id}/pieces`).set(bearer(designer.token)).send({ name: 'X', widthMm: 0, heightMm: 5 });
    assert.equal(bad.status, 400);

    const list = await api.get(`/api/projects/${project.id}/pieces`).set(bearer(clientToken));
    assert.equal(list.body.length, 1);

    assert.equal((await api.delete(`/api/projects/${project.id}/pieces/${add.body.id}`).set(bearer(clientToken))).status, 403);
    const del = await api.delete(`/api/projects/${project.id}/pieces/${add.body.id}`).set(bearer(designer.token));
    assert.equal(del.status, 204);
    assert.equal((await api.delete(`/api/projects/${project.id}/pieces/${add.body.id}`).set(bearer(designer.token))).status, 404);
  });
});

describe('retazos y plan de corte', () => {
  let scrap;

  const newScrap = (over = {}) => ({
    name: 'Seda azul',
    fabricType: 'Seda',
    colorHex: '#3a5fcd',
    widthMm: 1000,
    heightMm: 800,
    hasGrain: false,
    photoPath: 'scrap_photos/a.jpg',
    ...over
  });

  test('crear retazo normaliza el color y queda disponible', async () => {
    const res = await api.post('/api/scraps').set(bearer(designer.token)).send(newScrap());
    assert.equal(res.status, 201);
    scrap = res.body;
    assert.equal(scrap.colorHex, '#3A5FCD');
    assert.equal(scrap.available, true);
    assert.equal(scrap.photoPath, 'scrap_photos/a.jpg');
  });

  test('valida retazo', async () => {
    const post = (over) => api.post('/api/scraps').set(bearer(designer.token)).send(newScrap(over));
    assert.equal((await post({ colorHex: 'azul' })).status, 400);
    assert.equal((await post({ widthMm: 0 })).status, 400);
    assert.equal((await post({ fabricType: '' })).status, 400);
  });

  test('editar y listar solo los propios', async () => {
    const upd = await api.put(`/api/scraps/${scrap.id}`).set(bearer(designer.token)).send(newScrap({ name: 'Seda azul marino' }));
    assert.equal(upd.body.name, 'Seda azul marino');
    assert.equal((await api.put(`/api/scraps/${scrap.id}`).set(bearer(other.token)).send(newScrap())).status, 404);
    assert.deepEqual((await api.get('/api/scraps').set(bearer(other.token))).body, []);
  });

  test('aplicar plan: marca el retazo, guarda historial y crea el sobrante', async () => {
    const res = await api
      .post('/api/scraps/apply-plan')
      .set(bearer(designer.token))
      .send({ projectId: project.id, usages: [{ scrapId: scrap.id, usedAreaMm2: 350000, leftoverWmm: 1000, leftoverHmm: 450 }] });
    assert.equal(res.status, 201);
    assert.equal(res.body.length, 1);
    assert.equal(res.body[0].scrapName, 'Seda azul marino');
    assert.equal(res.body[0].usedAreaMm2, 350000);
    assert.equal(res.body[0].projectId, project.id);

    const inv = (await api.get('/api/scraps').set(bearer(designer.token))).body;
    assert.equal(inv.find((s) => s.id === scrap.id).available, false);
    const leftover = inv.find((s) => s.name === 'Sobrante de Seda azul marino');
    assert.ok(leftover);
    assert.equal(leftover.available, true);
    assert.equal(leftover.widthMm, 1000);
    assert.equal(leftover.heightMm, 450);
    assert.equal(leftover.colorHex, '#3A5FCD');
  });

  test('no se puede aplicar dos veces sobre el mismo retazo (409) y no deja datos a medias', async () => {
    const before = (await api.get('/api/scraps').set(bearer(designer.token))).body.length;
    const res = await api
      .post('/api/scraps/apply-plan')
      .set(bearer(designer.token))
      .send({ projectId: project.id, usages: [{ scrapId: scrap.id, usedAreaMm2: 1000, leftoverWmm: 0, leftoverHmm: 0 }] });
    assert.equal(res.status, 409);
    const after = (await api.get('/api/scraps').set(bearer(designer.token))).body.length;
    assert.equal(after, before);
  });

  test('validaciones del plan y transacción atómica', async () => {
    const fresh = (await api.post('/api/scraps').set(bearer(designer.token)).send(newScrap({ name: 'Lino' }))).body;
    const post = (body, token = designer.token) => api.post('/api/scraps/apply-plan').set(bearer(token)).send(body);
    assert.equal((await post({ projectId: project.id, usages: [] })).status, 400);
    assert.equal((await post({ projectId: project.id, usages: [{ scrapId: fresh.id, usedAreaMm2: 999999999, leftoverWmm: 0, leftoverHmm: 0 }] })).status, 400);
    assert.equal((await post({ projectId: 9999, usages: [{ scrapId: fresh.id, usedAreaMm2: 10, leftoverWmm: 0, leftoverHmm: 0 }] })).status, 404);
    assert.equal((await post({ projectId: project.id, usages: [{ scrapId: fresh.id, usedAreaMm2: 10, leftoverWmm: 0, leftoverHmm: 0 }] }, other.token)).status, 404);

    // Un plan con un retazo válido y otro inexistente no debe aplicar ninguno
    const mixed = await post({
      projectId: project.id,
      usages: [
        { scrapId: fresh.id, usedAreaMm2: 10, leftoverWmm: 0, leftoverHmm: 0 },
        { scrapId: 99999, usedAreaMm2: 10, leftoverWmm: 0, leftoverHmm: 0 }
      ]
    });
    assert.equal(mixed.status, 404);
    const inv = (await api.get('/api/scraps').set(bearer(designer.token))).body;
    assert.equal(inv.find((s) => s.id === fresh.id).available, true);
  });

  test('historial por proyecto', async () => {
    const res = await api.get(`/api/scraps/usage/project/${project.id}`).set(bearer(designer.token));
    assert.equal(res.status, 200);
    assert.equal(res.body.length, 1);
    assert.equal((await api.get(`/api/scraps/usage/project/${project.id}`).set(bearer(other.token))).status, 404);
  });

  test('eliminar retazo conserva el historial (204) y luego 404', async () => {
    assert.equal((await api.delete(`/api/scraps/${scrap.id}`).set(bearer(designer.token))).status, 204);
    assert.equal((await api.delete(`/api/scraps/${scrap.id}`).set(bearer(designer.token))).status, 404);
    const usage = await api.get(`/api/scraps/usage/project/${project.id}`).set(bearer(designer.token));
    assert.equal(usage.body.length, 1);
  });
});
