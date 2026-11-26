// Formulario 2: placa del vehiculo.

import { normalizarPlaca, validarPlaca } from './validador-datos.js';
import { consultarVehiculo } from './controlador-consultas.js';
import * as vista from './vista-resultados.js';
import { limpiarErrores, mostrarError, ocupado } from './formularios.js';

export function iniciarFormularioVehicular(form, { alConsultar }) {
  form.placa.addEventListener('input', () => {
    form.placa.value = form.placa.value.toUpperCase();
  });

  form.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    limpiarErrores(form);

    const placa = normalizarPlaca(form.placa.value);
    const error = validarPlaca(placa);
    if (error) {
      mostrarError(form, 'placa', error);
      return;
    }

    ocupado(form, true, 'Consultando SRI…');
    vista.vehiculoCargando();
    try {
      const respuesta = await consultarVehiculo(placa);
      vista.mostrarVehiculo(respuesta);
      alConsultar(respuesta);
    } catch (e) {
      if (e.campo) mostrarError(form, e.campo, e.message);
      vista.errorVehiculo(e.message);
    } finally {
      ocupado(form, false);
    }
  });
}
