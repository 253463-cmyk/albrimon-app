/** Error con código HTTP; el mensaje (en español) se devuelve a la app como { "error": "..." }. */
export class HttpError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

export const badRequest = (message) => new HttpError(400, message);
export const unauthorized = (message = 'Tu sesión expiró. Inicia sesión de nuevo.') => new HttpError(401, message);
export const forbidden = (message = 'No tienes permiso para esta acción.') => new HttpError(403, message);
export const notFound = (message = 'Recurso no encontrado.') => new HttpError(404, message);
export const conflict = (message) => new HttpError(409, message);

// Express 5 reenvía aquí los errores de los manejadores async.
// eslint-disable-next-line no-unused-vars
export function errorHandler(error, _req, res, _next) {
  if (error instanceof HttpError) {
    return res.status(error.status).json({ error: error.message });
  }
  if (error?.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'El cuerpo de la petición no es un JSON válido.' });
  }
  if (error?.type === 'entity.too.large') {
    return res.status(413).json({ error: 'La petición es demasiado grande.' });
  }
  console.error(error);
  return res.status(500).json({ error: 'Error interno del servidor.' });
}
