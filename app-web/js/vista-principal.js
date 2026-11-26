// Inicia la pagina y controla los pasos.

import { iniciarFormularioContribuyente } from './formulario-contribuyente.js';
import { iniciarFormularioVehicular } from './formulario-vehicular.js';
import { consultarEstado } from './controlador-consultas.js';
import * as vista from './vista-resultados.js';
import { habilitar, limpiarErrores } from './formularios.js';

const formContribuyente = document.getElementById('form-contribuyente');
const formVehiculo = document.getElementById('form-vehiculo');
const botonNueva = document.getElementById('btn-nueva');

function marcarPaso(actual) {
  document.querySelectorAll('.paso').forEach((li) => {
    const n = Number(li.dataset.paso);
    li.classList.toggle('paso--activo', n === actual);
    li.classList.toggle('paso--hecho', n < actual);
  });
}

iniciarFormularioContribuyente(formContribuyente, {
  alVerificar: () => {
    habilitar(formVehiculo, true);
    formVehiculo.querySelector('.ayuda').textContent = 'Ingrese la placa de su vehículo (ej. PBA1234).';
    botonNueva.classList.remove('oculto');
    marcarPaso(2);
    formVehiculo.placa.focus();
  },
});

iniciarFormularioVehicular(formVehiculo, {
  alConsultar: () => marcarPaso(3),
});

botonNueva.addEventListener('click', () => {
  formContribuyente.reset();
  formVehiculo.reset();
  limpiarErrores(formContribuyente);
  limpiarErrores(formVehiculo);
  habilitar(formVehiculo, false);
  formVehiculo.querySelector('.ayuda').textContent = 'Disponible después de verificar al contribuyente.';
  botonNueva.classList.add('oculto');
  vista.limpiar();
  marcarPaso(1);
  formContribuyente.correo.focus();
});

// ---------- Estado de los microservicios (cada 30 s) ----------
async function refrescarEstado() {
  const punto = (s) => document.querySelector(`.punto[data-servicio="${s}"]`);
  const extra = document.getElementById('estado-extra');
  try {
    const e = await consultarEstado();
    const sriOk = e.microservicioSri?.estado === 'UP';
    const antOk = e.microservicioAnt?.estado === 'UP';
    punto('sri').className = `punto ${sriOk ? 'punto--ok' : 'punto--mal'}`;
    punto('ant').className = `punto ${antOk ? 'punto--ok' : 'punto--mal'}`;
    if (antOk) {
      const cache = e.microservicioAnt.cache?.almacenamientoActivo ?? '';
      const circuito = e.microservicioAnt.disponibilidadAnt?.estadoCircuito ?? '';
      extra.textContent = `· Caché: ${cache.split(' ')[0]} · Circuito: ${circuito}`;
    } else {
      extra.textContent = '';
    }
  } catch {
    punto('sri').className = 'punto punto--mal';
    punto('ant').className = 'punto punto--mal';
    extra.textContent = '· Backend sin conexión';
  }
}

refrescarEstado();
setInterval(refrescarEstado, 30000);
