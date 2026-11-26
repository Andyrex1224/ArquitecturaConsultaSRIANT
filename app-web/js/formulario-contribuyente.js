// Formulario 1: correo y RUC.

import { validarCorreo, validarRuc } from './validador-datos.js';
import { consultarContribuyente, consultarLicencia } from './controlador-consultas.js';
import * as vista from './vista-resultados.js';
import { limpiarErrores, mostrarError, ocupado } from './formularios.js';

export function iniciarFormularioContribuyente(form, { alVerificar }) {
  form.ruc.addEventListener('input', () => {
    form.ruc.value = form.ruc.value.replace(/\D/g, '').slice(0, 13);
  });

  form.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    limpiarErrores(form);
    vista.mensajeGlobal(null);

    const correo = form.correo.value.trim();
    const ruc = form.ruc.value.trim();
    const errorCorreo = validarCorreo(correo);
    const errorRuc = validarRuc(ruc);
    if (errorCorreo) mostrarError(form, 'correo', errorCorreo);
    if (errorRuc) mostrarError(form, 'ruc', errorRuc);
    if (errorCorreo || errorRuc) return;

    ocupado(form, true, 'Consultando SRI…');
    try {
      const respuesta = await consultarContribuyente(correo, ruc);
      vista.mostrarContribuyente(respuesta);
      alVerificar(respuesta);

      // Con la cedula se consultan los puntos en la ANT.
      vista.licenciaCargando();
      consultarLicencia(respuesta.cedula)
        .then(vista.mostrarLicencia)
        .catch((e) => vista.errorLicencia(e.message));
    } catch (e) {
      if (e.campo) mostrarError(form, e.campo, e.message);
      else vista.mensajeGlobal(e.message);
    } finally {
      ocupado(form, false);
    }
  });
}
