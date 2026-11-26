// Valida los datos antes de enviarlos.
// Devuelve null si esta bien, o el mensaje de error.

export function validarCorreo(correo) {
  const c = (correo || '').trim();
  if (!c) return 'Ingrese su correo electrónico.';
  if (!/^[\w.%+-]+@[\w.-]+\.[A-Za-z]{2,}$/.test(c)) return 'El correo no tiene un formato válido.';
  return null;
}

export function cedulaValida(cedula) {
  if (!/^\d{10}$/.test(cedula)) return false;
  const provincia = Number(cedula.slice(0, 2));
  if (!((provincia >= 1 && provincia <= 24) || provincia === 30) || Number(cedula[2]) > 5) return false;
  let suma = 0;
  for (let i = 0; i < 9; i++) {
    let d = Number(cedula[i]) * (i % 2 === 0 ? 2 : 1);
    suma += d > 9 ? d - 9 : d;
  }
  return (10 - (suma % 10)) % 10 === Number(cedula[9]);
}

export function validarRuc(ruc) {
  const r = (ruc || '').trim();
  if (!/^\d{13}$/.test(r)) return 'El RUC debe tener exactamente 13 dígitos.';
  if (r[2] === '6' || r[2] === '9') return 'Ese RUC es de una sociedad o entidad pública, no de una persona natural.';
  if (!r.endsWith('001')) return 'El RUC de persona natural termina en 001.';
  if (!cedulaValida(r.slice(0, 10))) return 'Los 10 primeros dígitos no forman una cédula válida.';
  return null;
}

export function normalizarPlaca(placa) {
  return (placa || '').replace(/[\s-]/g, '').toUpperCase();
}

export function validarPlaca(placa) {
  const p = normalizarPlaca(placa);
  if (!p) return 'Ingrese la placa del vehículo.';
  if (!/^[A-Z]{3}\d{3,4}$/.test(p) && !/^[A-Z]{2}\d{3}[A-Z]$/.test(p)) {
    return 'Formato inválido. Ejemplos: PBA1234 (auto) o IB123C (moto).';
  }
  return null;
}
