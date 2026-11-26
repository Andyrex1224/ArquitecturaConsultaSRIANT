// Muestra los resultados en pantalla.

const $ = (id) => document.getElementById(id);

const esc = (v) =>
  String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

const mostrarValor = (v) => (v === null || v === undefined || v === '' ? '—' : esc(v));

const dinero = (v) =>
  new Intl.NumberFormat('es-EC', { style: 'currency', currency: 'USD' }).format(Number(v || 0));

const fechaHora = (iso) => {
  if (!iso) return '—';
  const d = new Date(iso);
  return isNaN(d) ? esc(iso) : d.toLocaleString('es-EC', { dateStyle: 'medium', timeStyle: 'short' });
};

function lista(pares) {
  return `<dl class="datos">${pares
    .map(([etiqueta, valor]) => `<div><dt>${esc(etiqueta)}</dt><dd>${mostrarValor(valor)}</dd></div>`)
    .join('')}</dl>`;
}

function mostrar(id, html) {
  $('vacio').classList.add('oculto');
  const el = $(id);
  el.innerHTML = html;
  el.classList.remove('oculto');
}

function cargando(id, texto) {
  mostrar(id, `<div class="cargando"><div class="giro"></div>${esc(texto)}</div>`);
}

// ---------------- Contribuyente ----------------
export function mostrarContribuyente(r) {
  const c = r.contribuyente;
  const activo = (c.estado || '').toUpperCase() === 'ACTIVO';
  mostrar('tarjeta-contribuyente', `
    <div class="cabecera-tarjeta">
      <div>
        <h2>${esc(c.nombre)}</h2>
        <p class="subtitulo">RUC ${esc(r.ruc)} · ${esc(r.correo)}</p>
      </div>
      <span class="insignia ${activo ? 'insignia--ok' : 'insignia--aviso'}">RUC ${esc(c.estado)}</span>
    </div>
    <p class="nota nota--ok">✔ Es contribuyente del SRI y es ${esc(c.tipoContribuyente)}.</p>
    ${lista([
      ['Cédula', r.cedula],
      ['Tipo', c.tipoContribuyente],
      ['Régimen', c.regimen],
      ['Categoría', c.categoria],
      ['Actividad económica', c.actividadEconomica],
      ['Inicio de actividades', c.fechaInicioActividades],
      ['Fecha de cese', c.fechaCese],
      ['Obligado a llevar contabilidad', c.obligadoLlevarContabilidad],
      ['Agente de retención', c.agenteRetencion],
      ['Contribuyente especial', c.contribuyenteEspecial],
      ['Motivo suspensión/cancelación', c.motivoCancelacionSuspension],
    ])}
  `);
}

// ---------------- Licencia (ANT) ----------------
export function licenciaCargando() {
  cargando('tarjeta-licencia', 'Consultando puntos de licencia en la ANT (puede tardar, su portal es lento)…');
}

export function mostrarLicencia(r) {
  const l = r.licencia || {};
  const desdeCache = r.procedencia === 'CACHE';
  const puntos = Number(l.puntos ?? 0);
  const porcentaje = Math.max(0, Math.min(100, (puntos / 30) * 100));
  const citaciones = l.citaciones || [];

  const origen = desdeCache
    ? `<span class="insignia insignia--aviso">Desde caché</span>`
    : `<span class="insignia insignia--ok">En línea · ANT</span>`;
  const simulado = r.simulado ? `<span class="insignia insignia--error">SIMULADOR</span>` : '';

  let tablaCitaciones = '<p class="subtitulo">No registra citaciones.</p>';
  if (citaciones.length) {
    const columnas = Object.keys(citaciones[0]);
    tablaCitaciones = `<div class="tabla-envoltura"><table>
      <thead><tr>${columnas.map((c) => `<th>${esc(c)}</th>`).join('')}</tr></thead>
      <tbody>${citaciones.map((f) => `<tr>${columnas.map((c) => `<td>${mostrarValor(f[c])}</td>`).join('')}</tr>`).join('')}</tbody>
    </table></div>`;
  }

  mostrar('tarjeta-licencia', `
    <div class="cabecera-tarjeta">
      <div>
        <h2>Puntos de licencia</h2>
        <p class="subtitulo">Cédula ${esc(l.cedula)}${l.nombre ? ' · ' + esc(l.nombre) : ''}</p>
      </div>
      <div>${origen} ${simulado}</div>
    </div>
    <div class="puntos"><span class="puntos__numero">${esc(puntos)}</span><span class="puntos__de">/ 30 puntos</span></div>
    <div class="barra"><div class="barra__relleno" style="width:${porcentaje}%"></div></div>
    ${lista([
      ['Tipo de licencia', l.tipoLicencia],
      ['Fecha de expiración', l.fechaExpiracion],
      ['Fecha de la consulta', fechaHora(r.fechaConsulta)],
      ['Circuito ANT', r.estadoCircuito],
    ])}
    <div class="nota ${desdeCache ? '' : 'nota--ok'}">${esc(r.mensaje)}${
      desdeCache ? ` (antigüedad: ${esc(r.antiguedadMinutos)} min)` : ''
    }</div>
    <h3>Citaciones</h3>
    ${tablaCitaciones}
  `);
}

export function errorLicencia(mensaje) {
  mostrar('tarjeta-licencia', `
    <div class="cabecera-tarjeta">
      <h2>Puntos de licencia</h2>
      <span class="insignia insignia--error">No disponible</span>
    </div>
    <p class="nota">${esc(mensaje)}</p>
  `);
}

// ---------------- Vehiculo y matricula ----------------
export function vehiculoCargando() {
  $('tarjeta-matricula').classList.add('oculto');
  cargando('tarjeta-vehiculo', 'Consultando el vehículo y los valores de matrícula en el SRI…');
}

export function mostrarVehiculo(r) {
  const v = r.vehiculo;
  mostrar('tarjeta-vehiculo', `
    <div class="cabecera-tarjeta">
      <div>
        <h2>${esc(v.marca)} ${esc(v.modelo)}</h2>
        <p class="subtitulo">Placa ${esc(v.placa)} · Año ${mostrarValor(v.anio)}</p>
      </div>
      <span class="insignia insignia--ok">Placa registrada</span>
    </div>
    ${lista([
      ['Código vehículo (SRI)', v.codigoVehiculo],
      ['CAMV / CPN', v.camvCpn],
      ['País de origen', v.paisOrigen],
      ['Clase', v.clase],
      ['Servicio', v.servicio],
      ['Cilindraje', v.cilindraje],
      ['Color', v.color],
      ['Cantón', v.canton],
      ['Último año pagado', v.ultimoAnioPagado],
      ['Última matrícula', v.fechaUltimaMatricula],
      ['Caducidad matrícula', v.fechaCaducidadMatricula],
      ['Exoneración', v.estadoExoneracion],
    ])}
  `);

  const m = r.matricula;
  const filas = (m.rubros || [])
    .map((x) => `<tr>
        <td>${esc(x.descripcion)}</td>
        <td>${esc(x.beneficiario)}</td>
        <td>${esc(x.tipoDeuda)}</td>
        <td>${esc(x.anioDesde)}${x.anioHasta && x.anioHasta !== x.anioDesde ? '–' + esc(x.anioHasta) : ''}</td>
        <td class="numero">${dinero(x.valor)}</td>
      </tr>`)
    .join('');

  mostrar('tarjeta-matricula', `
    <div class="cabecera-tarjeta">
      <h2>Valores a pagar por matrícula</h2>
      <span class="insignia ${m.alDia ? 'insignia--ok' : 'insignia--aviso'}">${m.alDia ? 'Al día' : 'Pendiente'}</span>
    </div>
    <p class="subtitulo">${esc(m.mensaje)}</p>
    ${m.alDia ? '' : `<div class="tabla-envoltura"><table>
      <thead><tr><th>Rubro</th><th>Beneficiario</th><th>Tipo</th><th>Año</th><th class="numero">Valor</th></tr></thead>
      <tbody>${filas}</tbody>
      <tfoot><tr><td colspan="4">Total a pagar</td><td class="numero">${dinero(m.totalPagar)}</td></tr></tfoot>
    </table></div>`}
  `);
}

export function errorVehiculo(mensaje) {
  mostrar('tarjeta-vehiculo', `
    <div class="cabecera-tarjeta">
      <h2>Vehículo</h2>
      <span class="insignia insignia--error">Error</span>
    </div>
    <p class="nota">${esc(mensaje)}</p>
  `);
  $('tarjeta-matricula').classList.add('oculto');
}

// ---------------- General ----------------
export function mensajeGlobal(texto) {
  const el = $('mensaje-global');
  el.textContent = texto || '';
  el.classList.toggle('oculto', !texto);
}

export function limpiar() {
  ['tarjeta-contribuyente', 'tarjeta-licencia', 'tarjeta-vehiculo', 'tarjeta-matricula'].forEach((id) => {
    $(id).innerHTML = '';
    $(id).classList.add('oculto');
  });
  mensajeGlobal(null);
  $('vacio').classList.remove('oculto');
}
