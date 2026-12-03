import { badRequest } from './errors.js';

// Validadores pequeños: devuelven el valor limpio o lanzan 400 con un mensaje claro para la app.

const isMissing = (v) => v === undefined || v === null || (typeof v === 'string' && v.trim() === '');

export function text(value, field, { max, required = false } = {}) {
  if (isMissing(value)) {
    if (required) throw badRequest(`${field} es obligatorio.`);
    return null;
  }
  if (typeof value !== 'string') throw badRequest(`${field} debe ser texto.`);
  const clean = value.trim();
  if (max && clean.length > max) throw badRequest(`${field} no puede tener más de ${max} caracteres.`);
  return clean;
}

export function integer(value, field, { min, max, required = false } = {}) {
  if (value === undefined || value === null) {
    if (required) throw badRequest(`${field} es obligatorio.`);
    return null;
  }
  if (!Number.isInteger(value)) throw badRequest(`${field} debe ser un número entero.`);
  if (min !== undefined && value < min) throw badRequest(`${field} debe ser al menos ${min}.`);
  if (max !== undefined && value > max) throw badRequest(`${field} no puede ser mayor que ${max}.`);
  return value;
}

export function bool(value, field, { fallback }) {
  if (value === undefined || value === null) return fallback;
  if (typeof value !== 'boolean') throw badRequest(`${field} debe ser verdadero o falso.`);
  return value;
}

/** Fecha ISO "AAAA-MM-DD" válida (ej. 2026-12-12). */
export function isoDate(value, field) {
  if (isMissing(value)) return null;
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    throw badRequest(`${field} debe tener el formato AAAA-MM-DD.`);
  }
  const d = new Date(`${value}T00:00:00Z`);
  if (Number.isNaN(d.getTime()) || d.toISOString().slice(0, 10) !== value) {
    throw badRequest(`${field} no es una fecha válida.`);
  }
  return value;
}

export function oneOf(value, field, allowed, fallback) {
  if (isMissing(value)) return fallback;
  if (!allowed.includes(value)) throw badRequest(`${field} debe ser uno de: ${allowed.join(', ')}.`);
  return value;
}

/** Id numérico de la ruta (/clients/:id). Un id inválido se trata como "no existe". */
export function idParam(raw) {
  const n = Number(raw);
  return Number.isInteger(n) && n > 0 && n <= 2147483647 ? n : 0;
}

export function requireObject(body) {
  if (body === null || typeof body !== 'object' || Array.isArray(body)) {
    throw badRequest('El cuerpo de la petición debe ser un objeto JSON.');
  }
  return body;
}
