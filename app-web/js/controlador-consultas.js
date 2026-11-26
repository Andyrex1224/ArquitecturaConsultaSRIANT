// Hace las llamadas al backend.

// Direccion del backend.
const BASE = location.port === '8080' ? '' : 'http://localhost:8080';
const API = `${BASE}/api/consultas`;

export class ErrorConsulta extends Error {
  constructor(mensaje, estado, campo) {
    super(mensaje);
    this.estado = estado;
    this.campo = campo;
  }
}

async function solicitar(ruta, opciones = {}) {
  let respuesta;
  try {
    respuesta = await fetch(`${API}${ruta}`, {
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      ...opciones,
    });
  } catch {
    throw new ErrorConsulta('No se pudo conectar con el APP Backend (http://localhost:8080). ¿Está iniciado?', 0);
  }
  const cuerpo = await respuesta.json().catch(() => ({}));
  if (!respuesta.ok) {
    throw new ErrorConsulta(cuerpo.mensaje || `Error HTTP ${respuesta.status}`, respuesta.status, cuerpo.campo);
  }
  return cuerpo;
}

export const consultarContribuyente = (correo, ruc) =>
  solicitar('/contribuyente', { method: 'POST', body: JSON.stringify({ correo, ruc }) });

export const consultarVehiculo = (placa) =>
  solicitar('/vehiculo', { method: 'POST', body: JSON.stringify({ placa }) });

export const consultarLicencia = (cedula) =>
  solicitar(`/licencia/${encodeURIComponent(cedula)}`);

export const consultarEstado = () => solicitar('/estado');
