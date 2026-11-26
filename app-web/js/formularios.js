// Funciones que usan los dos formularios.

export function mostrarError(form, campo, mensaje) {
  const input = form.querySelector(`[name="${campo}"]`);
  const salida = form.querySelector(`[data-error-de="${campo}"]`);
  if (input) input.classList.toggle('invalido', Boolean(mensaje));
  if (salida) salida.textContent = mensaje || '';
}

export function limpiarErrores(form) {
  form.querySelectorAll('[data-error-de]').forEach((e) => (e.textContent = ''));
  form.querySelectorAll('.invalido').forEach((e) => e.classList.remove('invalido'));
}

export function ocupado(form, estaOcupado, textoOcupado) {
  const boton = form.querySelector('button[type="submit"]');
  if (!boton.dataset.texto) boton.dataset.texto = boton.textContent;
  boton.disabled = estaOcupado;
  boton.textContent = estaOcupado ? textoOcupado : boton.dataset.texto;
}

export function habilitar(form, habilitado) {
  form.classList.toggle('formulario--bloqueado', !habilitado);
  form.querySelectorAll('input, button').forEach((el) => (el.disabled = !habilitado));
}
