const SERIES_DEFAULT = {
  tac: {
    src: "/assets/img/dicom-tac-craneo.jpg",
    uid: "1.2.840.10008.TAC.1",
    hud: "MOD: TAC AXIAL · W:80 L:40"
  },
  rx: {
    src: "/assets/img/dicom-rx-torax.jpg",
    uid: "1.2.840.10008.RX.2",
    hud: "MOD: RX PA · W:256 L:128"
  }
};

const ROLE_CONFIG = {
  MEDICO: {
    label: "Área Clínica · Médico (MED-1)",
    defaultPanel: "pacs",
    toastLabel: "Médico prescriptor / radiólogo"
  },
  PACIENTE: {
    label: "Portal del Paciente",
    defaultPanel: "citacion",
    toastLabel: "Paciente (solo datos y autogestión personal)"
  },
  ADMINISTRATIVO_ADMISION: {
    label: "Área Administrativa · Admisión (ADM-1)",
    defaultPanel: "citacion",
    toastLabel: "Administrativo de Admisión"
  },
  ADMIN_SISTEMA: {
    label: "Administración del Sistema (ADMIN-1)",
    defaultPanel: "resumen",
    toastLabel: "Administrador del Sistema"
  }
};

const DISPLAY_OVERRIDES = {
  "Radiografia de Torax PA/Lat": "Radiografía de Tórax PA/Lat",
  "Sin preparacion previa": "Sin preparación previa",
  "Ayuno 4h y analitica renal": "Ayuno 4 h y analítica renal",
  "Lucia": "Lucía",
  "Gomez Ruiz": "Gómez Ruiz",
  "Ruiz Perez": "Ruiz Pérez",
  "GarciaLopez": "García López"
};

let solicitudSeleccionada = null;
let solicitudSeleccionadaPaciente = null;
let historialCache = [];
let catalogoCache = [];
const confirmadasEnSesion = new Set();
const citasAsignadasDetalle = {};
const consentimientosSesion = {};

function esc(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

function bonito(texto) {
  if (texto == null) return "";
  let s = String(texto);
  for (const [k, v] of Object.entries(DISPLAY_OVERRIDES)) {
    s = s.replaceAll(k, v);
  }
  return s;
}

function rolActual() {
  return document.getElementById("rol").value || "MEDICO";
}

function pacActivo() {
  return document.getElementById("global-pac").value || "PAC-1";
}

function esPacienteExterno(id) {
  return String(id || "").startsWith("CIP-");
}

function calcularEdad(fechaIso) {
  if (!fechaIso || fechaIso === "null") return "";
  const nac = new Date(fechaIso + "T00:00:00");
  if (Number.isNaN(nac.getTime())) return "";
  const hoy = new Date();
  let edad = hoy.getFullYear() - nac.getFullYear();
  const m = hoy.getMonth() - nac.getMonth();
  if (m < 0 || (m === 0 && hoy.getDate() < nac.getDate())) edad--;
  return `${edad} años`;
}

function idCortoHtml(id) {
  const s = String(id || "");
  return `<span class="id-trunc" title="${esc(s)}">${esc(s)}</span>`;
}

function pedirConfirmacionModal({ titulo, mensaje, textoConfirmar = "Confirmar", peligro = false }) {
  return new Promise(resolve => {
    const backdrop = document.getElementById("confirm-modal");
    const titleEl = document.getElementById("confirm-modal-title");
    const msgEl = document.getElementById("confirm-modal-msg");
    const okBtn = document.getElementById("confirm-modal-ok");
    const cancelBtn = document.getElementById("confirm-modal-cancel");

    titleEl.textContent = titulo || "Confirmar acción";
    msgEl.textContent = mensaje || "";
    okBtn.textContent = textoConfirmar;
    okBtn.className = peligro ? "btn btn-outline-danger" : "btn btn-primary";
    backdrop.classList.remove("hidden");

    const cerrar = (resultado) => {
      backdrop.classList.add("hidden");
      okBtn.onclick = null;
      cancelBtn.onclick = null;
      resolve(resultado);
    };
    okBtn.onclick = () => cerrar(true);
    cancelBtn.onclick = () => cerrar(false);
    okBtn.focus();
  });
}

function toast(msg, type = "ok") {
  const host = document.getElementById("toast-container");
  const el = document.createElement("div");
  el.className = `toast ${type}`;
  const span = document.createElement("span");
  span.textContent = msg;
  const close = document.createElement("button");
  close.type = "button";
  close.className = "toast-close";
  close.textContent = "×";
  close.onclick = () => el.remove();
  el.append(span, close);
  host.appendChild(el);
  setTimeout(() => el.remove(), 3500);
}

async function apiFetch(url, options = {}) {
  document.getElementById("last-api-url").textContent = url;
  const headers = Object.assign({ "X-Portal-Rol": rolActual() }, options.headers || {});
  const res = await fetch(url, { ...options, headers });
  const text = await res.text();
  let data;
  try {
    data = JSON.parse(text);
  } catch {
    data = { raw: text };
  }
  document.getElementById("raw-json-inspector").textContent = JSON.stringify(data, null, 2);
  if (!res.ok) {
    throw new Error(data.error || `Error HTTP ${res.status}`);
  }
  return data;
}

function aplicarPermisosRol() {
  const rol = rolActual();
  const cfg = ROLE_CONFIG[rol] || ROLE_CONFIG.MEDICO;
  document.getElementById("sidebar-role-title").textContent = cfg.label;

  // Mostrar solo pestañas y bloques autorizados al rol
  document.querySelectorAll(".nav-tab[data-roles]").forEach(btn => {
    const allowed = btn.dataset.roles.split(",");
    btn.classList.toggle("hidden", !allowed.includes(rol));
  });

  document.querySelectorAll("[data-roles]:not(.nav-tab)").forEach(el => {
    const allowed = el.dataset.roles.split(",");
    el.classList.toggle("hidden", !allowed.includes(rol));
  });

  // Ajustar textos y modos específicos del rol
  const pacsGrid = document.getElementById("pacs-grid");
  pacsGrid.classList.toggle("readonly-mode", rol !== "MEDICO");

  const pacSelectGlobal = document.getElementById("global-pac");
  const censoOpt = pacSelectGlobal.querySelector('option[value="CIP-CENSO-7788"]');
  const esPaciente = rol === "PACIENTE";
  if (censoOpt) censoOpt.disabled = esPaciente;

  let pacienteReasignado = false;
  if (esPaciente) {
    if (pacSelectGlobal.value !== "PAC-1") {
      pacSelectGlobal.value = "PAC-1";
      pacienteReasignado = true;
    }
    pacSelectGlobal.disabled = true;
    pacSelectGlobal.title = "En perfil Paciente solo puede consultar su propio expediente (PAC-1)";
  } else {
    pacSelectGlobal.disabled = false;
    pacSelectGlobal.title = "";
  }

  document.getElementById("nav-label-citacion").textContent =
    esPaciente ? "Mis Citas y Valoración" : "Prescripción, Espera y Citas";
  document.getElementById("nav-label-pacs").textContent =
    esPaciente ? "Mis Informes e Imágenes" : "Visor PACS e Informes";
  document.getElementById("citacion-heading").textContent =
    esPaciente ? "Mis Citas y Encuesta de Calidad" : "Prescripción, Lista de Espera y Citación en Sala";

  // Asegurar que no queda activa una pestaña oculta para el nuevo rol
  const activeTab = document.querySelector(".nav-tab.active");
  if (!activeTab || activeTab.classList.contains("hidden")) {
    irAPanel(cfg.defaultPanel);
  }
  return pacienteReasignado;
}

function irAPanel(nombre) {
  const targetTab = document.querySelector(`.nav-tab[data-panel="${nombre}"]`);
  if (!targetTab || targetTab.classList.contains("hidden")) {
    return;
  }
  document.querySelectorAll(".panel").forEach(p => p.classList.remove("active"));
  document.querySelectorAll(".nav-tab").forEach(b => b.classList.remove("active"));
  const panel = document.getElementById(`panel-${nombre}`);
  if (panel) panel.classList.add("active");
  targetTab.classList.add("active");
}

async function verificarSalud() {
  try {
    const h = await apiFetch("/api/health");
    document.getElementById("health-dot").classList.remove("offline");
    document.getElementById("health-text").textContent = h.status === "UP" ? "Sistema en línea" : h.status;
  } catch {
    document.getElementById("health-dot").classList.add("offline");
    document.getElementById("health-text").textContent = "Sin conexión";
  }
}

async function cargarMenu(autoNavigate = false) {
  const rol = rolActual();
  const data = await apiFetch("/api/menu?rol=" + encodeURIComponent(rol));
  const menuEl = document.getElementById("menu");
  menuEl.innerHTML = data.opciones.map(o =>
    `<span class="rbac-chip">${esc(o)}</span>`
  ).join("");
  aplicarPermisosRol();
  if (autoNavigate) {
    irAPanel((ROLE_CONFIG[rol] || ROLE_CONFIG.MEDICO).defaultPanel);
    toast(`Perfil activo: ${(ROLE_CONFIG[rol] || { toastLabel: rol }).toastLabel}`, "ok");
    await Promise.all([
      cambiarPacienteActivo(),
      cargarListaEspera(),
      cargarAgenda(),
      cargarCatalogo(),
      cargarGobernanza(),
      cargarDashboard()
    ]);
  }
}

function actualizarEstadoFormulariosPaciente(id) {
  const rol = rolActual();
  const externo = esPacienteExterno(id);

  document.getElementById("pacId").value = id;
  document.getElementById("cons-pac").value = id;
  document.getElementById("inf-pac").value = id;

  const etiqueta = externo ? `Censo externo: ${id} (Solo consulta)` : `Paciente activo: ${id}`;
  document.getElementById("presc-pac-meta").textContent = etiqueta;
  document.getElementById("encuesta-pac-meta").textContent = etiqueta;
  document.getElementById("inf-pac-meta").textContent = `${etiqueta} · Publicación HCE`;

  document.getElementById("presc-censo-note").classList.toggle("hidden", !externo);
  document.getElementById("cons-censo-note").classList.toggle("hidden", !externo);
  document.getElementById("inf-censo-note").classList.toggle("hidden", !externo);
  document.getElementById("encuesta-censo-note").classList.toggle("hidden", !externo);

  ["box-prescribir", "box-consentimiento", "box-editor-informe", "box-encuesta"].forEach(boxId => {
    const box = document.getElementById(boxId);
    if (!box) return;
    box.querySelectorAll("input, select, textarea, button").forEach(ctrl => {
      ctrl.disabled = externo;
    });
  });

  if (externo) {
    document.getElementById("consent-feedback-banner").classList.add("hidden");
  }
  if (rol === "PACIENTE") {
    document.getElementById("cons-pac").disabled = true;
  }
}

async function sincronizarPacienteDesdeFormulario(id) {
  if (rolActual() === "PACIENTE") {
    document.getElementById("global-pac").value = "PAC-1";
    document.getElementById("cons-pac").value = "PAC-1";
    return;
  }
  if (document.getElementById("global-pac").value !== id) {
    document.getElementById("global-pac").value = id;
  }
  await cambiarPacienteActivo();
}

async function cambiarPacienteActivo() {
  const id = pacActivo();
  document.getElementById("consent-feedback-banner").classList.add("hidden");
  actualizarEstadoFormulariosPaciente(id);
  await cargarFichaPaciente();
  await Promise.all([comprobarConsentimiento(), cargarCitas(), cargarHistorial()]);
}

async function cargarFichaPaciente() {
  const id = pacActivo();
  try {
    const p = await apiFetch("/api/pacientes?id=" + encodeURIComponent(id));
    const nombre = bonito(p.nombre || "");
    const apellidos = bonito(p.apellidos || "");
    const edad = calcularEdad(p.fechaNacimiento);
    const nombreCompleto = `${apellidos}, ${nombre}`;
    const pacEl = document.getElementById("pac-nombre");
    pacEl.textContent = nombreCompleto;
    pacEl.title = nombreCompleto;
    document.getElementById("pac-cip").textContent = p.cip || id;
    document.getElementById("pac-meta").textContent = `${p.fechaNacimiento || "N/D"}${edad ? ` (${edad})` : ""}`;
    document.getElementById("pac-status-chip").innerHTML = esPacienteExterno(id)
      ? `<span class="sq sq-info"></span> Censo externo`
      : (p.activo ? `<span class="sq sq-ok"></span> Activo` : `<span class="sq sq-danger"></span> Baja lógica`);
    document.getElementById("hud-patient").textContent = `${id} · ${apellidos.toUpperCase()}, ${nombre.toUpperCase()}`;
  } catch (e) {
    toast("No se pudo cargar el paciente: " + e.message, "error");
  }
}

async function comprobarConsentimiento() {
  const p = pacActivo();
  const prueba = document.getElementById("cons-tipo").value || "TAC-CRANEO";
  document.getElementById("pb-prueba-label").textContent = prueba;

  const strip = document.getElementById("pac-consent-strip");
  const badgeDetail = document.getElementById("consent-badge-detail");
  const warnBox = document.getElementById("consent-warning-box");

  if (esPacienteExterno(p)) {
    strip.innerHTML = `<span class="sq sq-info"></span> <span id="pac-consent-label">Sin alta local</span>`;
    badgeDetail.innerHTML = `<span class="sq sq-info"></span> Paciente de censo externo`;
    warnBox.classList.add("hidden");
    return false;
  }

  try {
    const data = await apiFetch(`/api/consentimientos?pacienteId=${encodeURIComponent(p)}&tipoPruebaId=${encodeURIComponent(prueba)}`);
    if (data.valido) {
      strip.innerHTML = `<span class="sq sq-ok"></span> <span id="pac-consent-label">APTO y firmado</span>`;
      badgeDetail.innerHTML = `<span class="sq sq-ok"></span> APTO y firmado (${esc(prueba)})`;
      warnBox.classList.add("hidden");
      await actualizarAvisoConsentimientoInforme();
      return true;
    }
    const clave = `${p}|${prueba}`;
    const previo = consentimientosSesion[clave];
    const msgEstado = previo ? "BLOQUEADO (contraindicado)" : "Pendiente de firma";
    const sqClass = previo ? "sq-danger" : "sq-warn";
    strip.innerHTML = `<span class="sq ${sqClass}"></span> <span id="pac-consent-label">${msgEstado}</span>`;
    badgeDetail.innerHTML = `<span class="sq ${sqClass}"></span> ${msgEstado} (${esc(prueba)})`;
    const pruebaCit = document.getElementById("filtro-prueba-cit").value;
    warnBox.classList.toggle("hidden", pruebaCit === "RX-TORAX");
    await actualizarAvisoConsentimientoInforme();
    return false;
  } catch {
    return false;
  }
}

async function firmarConsentimiento(ev) {
  ev.preventDefault();
  const pac = document.getElementById("cons-pac").value;
  if (esPacienteExterno(pac)) {
    toast("Registre primero el alta local para firmar el consentimiento de un paciente de censo externo.", "warn");
    return;
  }
  const tipo = document.getElementById("cons-tipo").value;
  const fg = Number(document.getElementById("cons-fg").value);
  if (!Number.isFinite(fg) || fg <= 0) {
    toast("Indique un valor numérico válido (> 0) de filtrado glomerular eGFR.", "warn");
    document.getElementById("cons-fg").focus();
    return;
  }
  const chk = document.getElementById("cons-chk").checked;
  const alergia = document.getElementById("cons-alergia").checked;
  const marcapasos = document.getElementById("cons-marcapasos").checked;
  const feedback = document.getElementById("consent-feedback-banner");
  const btn = document.getElementById("btn-firmar-consentimiento");
  btn.disabled = true;

  try {
    const firmado = await apiFetch("/api/consentimientos", {
      method: "POST",
      body: new URLSearchParams({
        pacienteId: pac,
        tipoPruebaId: tipo,
        filtrado: String(fg),
        checklist: String(chk),
        alergia: String(alergia),
        marcapasos: String(marcapasos)
      })
    });
    consentimientosSesion[`${pac}|${tipo}`] = { alergia, marcapasos, fg };
    if (document.getElementById("global-pac").value !== pac) {
      document.getElementById("global-pac").value = pac;
      actualizarEstadoFormulariosPaciente(pac);
      await cargarFichaPaciente();
    }
    const validoGet = await comprobarConsentimiento();
    const validoAhora = Boolean(firmado.valido) && validoGet;
    if (validoAhora) {
      feedback.classList.add("hidden");
      toast(`Consentimiento válido y APTO para ${pac} (${tipo})`, "ok");
    } else {
      const motivos = [];
      if (alergia) motivos.push("alergia a contraste yodado");
      if (marcapasos) motivos.push("marcapasos / implante metálico");
      if (fg > 0 && fg < 30) motivos.push(`filtrado glomerular ${fg} < 30 mL/min`);
      if (!chk) motivos.push("cuestionario de seguridad incompleto");
      const detalle = motivos.length
        ? motivos.join(", ")
        : "contraindicación clínica registrada por RN-04";
      feedback.innerHTML = `<strong>Declaración registrada, pero BLOQUEADA por seguridad clínica:</strong> ${esc(detalle)}.`;
      feedback.classList.remove("hidden");
      toast(`Consentimiento BLOQUEADO (${detalle})`, "warn");
    }
  } catch (e) {
    toast("No se pudo registrar consentimiento: " + e.message, "error");
  } finally {
    btn.disabled = esPacienteExterno(pacActivo());
  }
}

async function cargarDashboard() {
  const rol = rolActual();
  try {
    const [catalogo, presc, agenda] = await Promise.all([
      apiFetch("/api/catalogo"),
      apiFetch("/api/prescripciones?medicoId=MED-1"),
      apiFetch("/api/agendas?tipo=SALA&recursoId=SALA-TAC-1")
    ]);
    let cuadro = {};
    if (["MEDICO", "ADMINISTRATIVO_ADMISION", "ADMIN_SISTEMA"].includes(rol)) {
      cuadro = await apiFetch("/api/cuadro-mando");
    }
    let audit = [];
    if (["MEDICO", "ADMIN_SISTEMA"].includes(rol)) {
      audit = await apiFetch("/api/auditoria");
    }
    const notifs = await apiFetch("/api/notificaciones?usuarioId=MED-1");

    const citasPac1 = await apiFetch("/api/citas?pacienteId=PAC-1");
    const citasPac2 = await apiFetch("/api/citas?pacienteId=PAC-2");
    const citasReales = citasPac1.length + citasPac2.length;

    const ocupados = agenda.filter(t => t.estado === "OCUPADO").length;
    const totalTurnos = agenda.length || 1;
    const pctOcup = Math.round((ocupados / totalTurnos) * 100);

    document.getElementById("kpi-sol").textContent = String(presc.length);
    document.getElementById("kpi-real").textContent = String(citasReales);
    document.getElementById("kpi-ocup").textContent = `${pctOcup}% (${ocupados}/${totalTurnos})`;
    document.getElementById("kpi-notifs").textContent = String(notifs.length);
    document.getElementById("kpi-audit").textContent = ["MEDICO", "ADMIN_SISTEMA"].includes(rol) ? String(audit.length) : "—";

    const modPorTipo = {};
    const dist = {};
    catalogo.forEach(t => {
      const mod = t.modalidad || "OTRA";
      modPorTipo[t.id] = mod;
      dist[mod] = 0;
    });
    presc.forEach(s => {
      const mod = modPorTipo[s.tipoPruebaId] || "TAC";
      dist[mod] = (dist[mod] || 0) + 1;
    });
    const entries = Object.entries(dist);
    const maxVal = Math.max(1, ...entries.map(([, v]) => v));
    document.getElementById("chart-modalidades").innerHTML = entries.map(([mod, val]) => {
      const pct = Math.round((val / maxVal) * 100);
      return `
        <div class="bar-row">
          <div class="bar-label"><span>Modalidad ${esc(mod)}</span><span>${val} solicitudes</span></div>
          <div class="bar-track"><div class="bar-fill" style="width:${pct}%"></div></div>
        </div>`;
    }).join("");

    actualizarBadgeAlertas(notifs);
  } catch (e) {
    toast("Error cargando resumen: " + e.message, "error");
  }
}

async function cargarCatalogo() {
  try {
    const lista = await apiFetch("/api/catalogo");
    catalogoCache = lista;
    const puedePrescribir = rolActual() === "MEDICO";
    document.getElementById("catalogo-grid").innerHTML = lista.map(p => `
      <div class="catalog-card">
        <div class="item-head">
          <strong>${esc(bonito(p.nombre))}</strong>
          <span class="state-badge"><span class="sq sq-info"></span> ${esc(p.modalidad)}</span>
        </div>
        <div class="item-meta">Identificador: <span class="mono">${esc(p.id)}</span> (Cód. ${esc(p.codigo)}) · ${esc(p.duracionMinutos)} min</div>
        <div class="item-meta">Preparación: ${esc(bonito(p.preparacion || "Estándar"))}</div>
        <div class="item-meta">${p.requiereContraste ? "Requiere contraste intravenoso" : "Sin contraste"} · ${p.requiereConsentimiento ? "Exige consentimiento informado" : "Sin consentimiento previo"}</div>
        ${puedePrescribir ? `<button type="button" class="btn btn-ghost btn-sm" onclick="usarEnPrescripcion('${esc(p.id)}')">Prescribir esta prueba</button>` : ""}
      </div>
    `).join("");
  } catch (e) {
    toast("Error cargando catálogo: " + e.message, "error");
  }
}

function usarEnPrescripcion(tipoId) {
  document.getElementById("tipoPruebaPresc").value = tipoId;
  document.getElementById("filtro-prueba-cit").value = tipoId;
  irAPanel("citacion");
  refrescarBloqueCitacion();
}

async function cambiarFiltroPruebaCitacion() {
  const prueba = document.getElementById("filtro-prueba-cit").value;
  document.getElementById("cons-tipo").value = prueba;
  await Promise.all([cargarListaEspera(), comprobarConsentimiento()]);
}

async function prescribir(ev) {
  ev.preventDefault();
  const pac = document.getElementById("pacId").value;
  if (esPacienteExterno(pac)) {
    toast("Seleccione un paciente con alta local en la barra superior para prescribir.", "warn");
    return;
  }
  const indicacion = document.getElementById("indicacion").value.trim();
  if (!indicacion) {
    toast("La indicación clínica es obligatoria antes de emitir una prescripción.", "warn");
    document.getElementById("indicacion").focus();
    return;
  }
  const btn = document.getElementById("btn-prescribir");
  btn.disabled = true;
  try {
    const tipo = document.getElementById("tipoPruebaPresc").value;
    const body = new URLSearchParams({
      pacienteId: pac,
      medicoId: "MED-1",
      tipoPruebaId: tipo,
      prioridad: document.getElementById("prio").value,
      indicacion
    });
    const res = await apiFetch("/api/prescripciones", { method: "POST", body });
    document.getElementById("indicacion").value = "";
    document.getElementById("filtro-prueba-cit").value = tipo;
    solicitudSeleccionada = res.solicitudId;
    solicitudSeleccionadaPaciente = pac;
    document.getElementById("sel-sol-badge").textContent = `${solicitudSeleccionada} (${pac})`;
    toast(`Prescripción ${res.solicitudId} (${res.prioridad}) registrada`, "ok");
    await Promise.all([cargarListaEspera(), cargarDashboard()]);
  } catch (e) {
    toast("Error en prescripción: " + e.message, "error");
  } finally {
    btn.disabled = esPacienteExterno(pacActivo());
  }
}

function badgePrioridad(prio) {
  if (prio === "URGENTE") return `<span class="tag-urgent">URGENTE</span>`;
  if (prio === "PREFERENTE") return `<span class="tag-warn">PREFERENTE</span>`;
  return `<span class="state-badge"><span class="sq sq-info"></span> ORDINARIO</span>`;
}

async function cargarListaEspera() {
  try {
    const tipo = document.getElementById("filtro-prueba-cit").value || "TAC-CRANEO";
    const lista = await apiFetch(`/api/lista-espera?tipoPruebaId=${encodeURIComponent(tipo)}`);
    const host = document.getElementById("lista-espera-ui");
    if (!lista.length) {
      host.innerHTML = `<div class="item-meta">Sin solicitudes pendientes en lista de espera para <strong>${esc(tipo)}</strong>.</div>`;
      return;
    }
    const puedeAsignar = rolActual() === "ADMINISTRATIVO_ADMISION";
    host.innerHTML = `<table><thead><tr><th>Solicitud</th><th>Paciente</th><th>Prioridad</th><th>Estado</th></tr></thead><tbody>` +
      lista.map(e => `
        <tr class="${puedeAsignar ? "selectable" : ""} ${solicitudSeleccionada === e.idSolicitud ? "selected-row" : ""}" ${puedeAsignar ? `onclick="seleccionarSolicitud('${esc(e.idSolicitud)}','${esc(e.pacienteId)}')"` : ""}>
          <td>${idCortoHtml(e.idSolicitud)}</td>
          <td>${esc(e.pacienteId)}</td>
          <td>${badgePrioridad(e.prioridad)}</td>
          <td><span class="state-badge"><span class="sq sq-info"></span> ${esc(e.estado)}</span></td>
        </tr>`).join("") +
      `</tbody></table>`;
  } catch (e) {
    toast("Error cargando lista de espera: " + e.message, "error");
  }
}

function seleccionarSolicitud(solId, pacId) {
  solicitudSeleccionada = solId;
  solicitudSeleccionadaPaciente = pacId || null;
  document.getElementById("sel-sol-badge").textContent = pacId ? `${solId} (${pacId})` : solId;
  cargarListaEspera();
}

async function cargarAgenda() {
  const sala = document.getElementById("filtro-sala-cit").value || "SALA-TAC-1";
  document.getElementById("agenda-sala-titulo").textContent = sala;
  try {
    const turnos = await apiFetch(`/api/agendas?tipo=SALA&recursoId=${encodeURIComponent(sala)}`);
    const host = document.getElementById("agenda-slots-ui");
    if (!turnos.length) {
      host.innerHTML = `<div class="item-meta">La sala <strong>${esc(sala)}</strong> no tiene franjas horarias creadas para mañana en esta sesión demo.</div>`;
      return;
    }
    const esAdmision = rolActual() === "ADMINISTRATIVO_ADMISION";
    host.innerHTML = `<table><thead><tr><th>Horario</th><th>Estado</th><th>Cita / Detalle</th><th>Acción</th></tr></thead><tbody>` +
      turnos.map(t => {
        const libre = t.estado === "LIBRE";
        const det = t.idCita && citasAsignadasDetalle[t.idCita]
          ? `${t.idCita} (${citasAsignadasDetalle[t.idCita]})`
          : (t.idCita || "—");
        return `
          <tr>
            <td><strong>${esc(t.horaInicio)} – ${esc(t.horaFin)}</strong></td>
            <td><span class="state-badge"><span class="sq ${libre ? "sq-ok" : "sq-info"}"></span> ${libre ? "Libre" : "Ocupado"}</span></td>
            <td>${esc(det)}</td>
            <td>${libre && esAdmision
              ? `<button type="button" class="btn btn-primary btn-sm" onclick="asignarTurno('${esc(t.idTurno)}')">Asignar</button>`
              : (libre ? `<span class="item-meta">Solo Admisión</span>` : "—")}</td>
          </tr>`;
      }).join("") +
      `</tbody></table>`;
  } catch (e) {
    toast("Error cargando agenda: " + e.message, "error");
  }
}

async function asignarTurno(turnoId) {
  if (!solicitudSeleccionada) {
    toast("Seleccione primero una solicitud en la lista de espera.", "warn");
    return;
  }
  const prueba = document.getElementById("filtro-prueba-cit").value;
  const pacObjetivo = solicitudSeleccionadaPaciente || pacActivo();
  if (prueba === "TAC-CRANEO") {
    let apto = false;
    try {
      const cons = await apiFetch(`/api/consentimientos?pacienteId=${encodeURIComponent(pacObjetivo)}&tipoPruebaId=${encodeURIComponent(prueba)}`);
      apto = Boolean(cons.valido);
    } catch {
      apto = false;
    }
    if (!apto) {
      const continuar = await pedirConfirmacionModal({
        titulo: "Aviso de seguridad clínica (RN-04)",
        mensaje: `El paciente ${pacObjetivo} no tiene consentimiento previo válido para ${prueba}. Podrá citarse administrativamente, pero la realización clínica quedará bloqueada hasta regularizar el consentimiento. ¿Desea continuar con la asignación?`,
        textoConfirmar: "Citar bajo aviso RN-04",
        peligro: true
      });
      if (!continuar) return;
    }
  }
  try {
    const cita = await apiFetch("/api/citas/asignar", {
      method: "POST",
      body: new URLSearchParams({
        solicitudId: solicitudSeleccionada,
        turnoId,
        motivo: "Asignación administrativa desde estación"
      })
    });
    citasAsignadasDetalle[cita.id] = `${cita.pacienteId}`;
    if (cita.pacienteId === pacActivo()) {
      document.getElementById("val-cita").value = cita.id;
    }
    solicitudSeleccionada = null;
    solicitudSeleccionadaPaciente = null;
    document.getElementById("sel-sol-badge").textContent = "Ninguna";
    toast(`Cita ${cita.id} asignada al paciente ${cita.pacienteId}`, "ok");
    await Promise.all([cargarAgenda(), cargarListaEspera(), cargarCitas(), cargarDashboard()]);
  } catch (e) {
    toast("Error al asignar turno: " + e.message, "error");
  }
}

async function cargarCitas() {
  const id = pacActivo();
  const valCitaInput = document.getElementById("val-cita");
  if (esPacienteExterno(id)) {
    valCitaInput.value = "";
    const msg = `<div class="item-meta">Paciente externo de censo (${esc(id)}): sin citas locales registradas.</div>`;
    document.getElementById("citas-tabla-ui").innerHTML = msg;
    document.getElementById("resumen-citas").innerHTML = msg;
    return;
  }
  try {
    const citas = await apiFetch("/api/citas?pacienteId=" + encodeURIComponent(id));
    citas.forEach(c => {
      if (c.id) citasAsignadasDetalle[c.id] = c.pacienteId || id;
    });
    const idsPaciente = new Set(citas.map(c => c.id));
    if (!citas.length) {
      valCitaInput.value = "";
    } else if (!idsPaciente.has(valCitaInput.value.trim())) {
      valCitaInput.value = citas[citas.length - 1].id || "";
    }
    const host = document.getElementById("citas-tabla-ui");
    if (!citas.length) {
      host.innerHTML = `<div class="item-meta">No constan citas programadas todavía para ${esc(id)}.</div>`;
      document.getElementById("resumen-citas").innerHTML = `<div class="item-meta">Sin citas registradas para ${esc(id)}.</div>`;
      return;
    }
    const puedeConfirmar = rolActual() === "PACIENTE";
    host.innerHTML = `<table><thead><tr><th>Cita</th><th>Solicitud</th><th>Fecha / Hora</th><th>Estado</th><th>Acción</th></tr></thead><tbody>` +
      citas.map(c => {
        const yaConfirmada = c.estado === "CONFIRMADA" || confirmadasEnSesion.has(c.id);
        return `
          <tr>
            <td><strong>${esc(c.id)}</strong></td>
            <td>${idCortoHtml(c.solicitudId)}</td>
            <td>${esc((c.fechaHora || "").replace("T", " ").slice(0, 16))}</td>
            <td><span class="state-badge"><span class="sq ${yaConfirmada ? "sq-ok" : "sq-info"}"></span> ${yaConfirmada ? "Confirmación registrada" : esc(c.estado)}</span></td>
            <td>${puedeConfirmar && c.estado === "PROGRAMADA"
              ? `<button type="button" class="btn btn-ghost btn-sm" ${yaConfirmada ? "disabled" : ""} onclick="confirmarCita('${esc(c.id)}')">${yaConfirmada ? "Confirmada" : "Confirmar"}</button>`
              : `<button type="button" class="btn btn-ghost btn-sm" onclick="usarCitaEnValoracion('${esc(c.id)}')">Seleccionar</button>`}</td>
          </tr>`;
      }).join("") +
      `</tbody></table>`;

    document.getElementById("resumen-citas").innerHTML = citas.slice(0, 4).map(c => {
      const yaConf = c.estado === "CONFIRMADA" || confirmadasEnSesion.has(c.id);
      return `
        <div class="item-card">
          <div class="item-head"><strong>${esc(c.id)}</strong><span class="state-badge"><span class="sq ${yaConf ? "sq-ok" : "sq-info"}"></span> ${yaConf ? "Confirmación registrada" : esc(c.estado)}</span></div>
          <div class="item-meta">Solicitud: ${esc(c.solicitudId)} · ${esc((c.fechaHora || "").replace("T", " ").slice(0, 16))}</div>
        </div>`;
    }).join("");
  } catch (e) {
    toast("Error cargando citas: " + e.message, "error");
  }
}

function usarCitaEnValoracion(citaId) {
  document.getElementById("val-cita").value = citaId;
}

async function confirmarCita(citaId) {
  try {
    await apiFetch("/api/citas/confirmar", {
      method: "POST",
      body: new URLSearchParams({ citaId })
    });
    confirmadasEnSesion.add(citaId);
    toast(`Confirmación de asistencia registrada para ${citaId}`, "ok");
    await cargarCitas();
  } catch (e) {
    toast("No se pudo confirmar cita: " + e.message, "error");
  }
}

async function enviarValoracion(ev) {
  ev.preventDefault();
  if (esPacienteExterno(pacActivo())) {
    toast("Las encuestas no están disponibles para pacientes externos de censo.", "warn");
    return;
  }
  const cita = document.getElementById("val-cita").value.trim();
  const desc = document.getElementById("val-desc").value.trim();
  if (!cita || !desc) {
    toast("Indique el ID de cita y su comentario antes de enviar.", "warn");
    return;
  }
  try {
    const res = await apiFetch("/api/incidencias", {
      method: "POST",
      body: new URLSearchParams({
        pacienteId: pacActivo(),
        citaId: cita,
        puntuacion: document.getElementById("val-puntos").value,
        descripcion: desc
      })
    });
    document.getElementById("val-desc").value = "";
    toast(`Valoración ${res.id} registrada (${res.puntuacion}/5)`, "ok");
  } catch (e) {
    toast("No se pudo enviar valoración: " + e.message, "error");
  }
}

/* VISOR DICOM PACS */
function inferirTipoPruebaInforme(uid) {
  const u = String(uid || "").toUpperCase();
  if (u.includes("RX")) return "RX-TORAX";
  if (u.includes("TAC")) return "TAC-CRANEO";
  return document.getElementById("btn-serie-rx").classList.contains("active") ? "RX-TORAX" : "TAC-CRANEO";
}

function pruebaRequiereConsentimiento(tipoPruebaId) {
  const item = catalogoCache.find(t => t.id === tipoPruebaId);
  if (item) return Boolean(item.requiereConsentimiento);
  return tipoPruebaId !== "RX-TORAX";
}

async function actualizarAvisoConsentimientoInforme() {
  const warnEl = document.getElementById("inf-consent-warn");
  const pac = pacActivo();
  if (!warnEl || esPacienteExterno(pac) || rolActual() !== "MEDICO") {
    if (warnEl) warnEl.classList.add("hidden");
    return;
  }
  const uid = document.getElementById("inf-uid").value.trim();
  const tipo = inferirTipoPruebaInforme(uid);
  if (!pruebaRequiereConsentimiento(tipo)) {
    warnEl.classList.add("hidden");
    return;
  }
  try {
    const cons = await apiFetch(`/api/consentimientos?pacienteId=${encodeURIComponent(pac)}&tipoPruebaId=${encodeURIComponent(tipo)}`);
    if (cons.valido) {
      warnEl.classList.add("hidden");
      return;
    }
    const bloq = Boolean(consentimientosSesion[`${pac}|${tipo}`]);
    warnEl.innerHTML = bloq
      ? `<strong>Bloqueo clínico (RN-04):</strong> ${esc(pac)} tiene el consentimiento <strong>BLOQUEADO</strong> para ${esc(tipo)}; no se permite firmar informe con contraste contraindicado.`
      : `<strong>Aviso RN-04:</strong> ${esc(pac)} no tiene consentimiento previo válido para ${esc(tipo)}. Se solicitará confirmación explícita antes de firmar.`;
    warnEl.classList.remove("hidden");
  } catch {
    warnEl.classList.add("hidden");
  }
}

function actualizarBadgeDicom() {
  const id = pacActivo();
  const externo = esPacienteExterno(id);
  const uid = document.getElementById("inf-uid").value.trim();
  const validoUid = uid.length > 0 && !uid.toUpperCase().startsWith("INVALIDO");
  document.getElementById("hud-uid").textContent = `UID: ${externo ? "SIN ACCESO" : (uid || "SIN ESTUDIO")}`;

  const img = document.getElementById("dicom-img");
  const emptyOverlay = document.getElementById("dicom-empty-overlay");
  const sampleBanner = document.getElementById("dicom-sample-banner");
  const badge = document.getElementById("dicom-verify-badge");

  ["ctrl-brillo", "ctrl-contraste", "ctrl-zoom", "ctrl-invert", "btn-grid-dicom", "btn-serie-tac", "btn-serie-rx"].forEach(ctrlId => {
    const el = document.getElementById(ctrlId);
    if (el) el.disabled = externo;
  });

  if (externo) {
    img.classList.add("hidden");
    emptyOverlay.classList.remove("hidden");
    sampleBanner.classList.add("hidden");
    badge.textContent = "SIN ALTA LOCAL";
    badge.className = "dicom-verify-badge invalid";
    return;
  }

  img.classList.remove("hidden");
  emptyOverlay.classList.add("hidden");

  if (!validoUid) {
    sampleBanner.classList.add("hidden");
    badge.textContent = "UID NO VÁLIDO";
    badge.className = "dicom-verify-badge invalid";
    return;
  }

  const enHistorial = historialCache.some(inf => inf.studyInstanceUID === uid);
  sampleBanner.classList.toggle("hidden", enHistorial);
  if (enHistorial) {
    badge.textContent = "UID VÁLIDO · HISTORIAL";
    badge.className = "dicom-verify-badge";
  } else {
    badge.textContent = "EJEMPLO · SIN ESTUDIO";
    badge.className = "dicom-verify-badge sample";
  }
}

function seleccionarSerieDicom(serie) {
  const cfg = SERIES_DEFAULT[serie] || SERIES_DEFAULT.tac;
  document.getElementById("btn-serie-tac").classList.toggle("active", serie === "tac");
  document.getElementById("btn-serie-rx").classList.toggle("active", serie === "rx");
  document.getElementById("dicom-img").src = cfg.src;
  document.getElementById("hud-modality").textContent = cfg.hud;
  document.getElementById("inf-uid").value = cfg.uid;
  document.getElementById("inf-hallazgos").value = "";
  document.getElementById("inf-conclusion").value = "";
  document.getElementById("inf-critico").checked = false;
  actualizarBadgeDicom();
  actualizarAvisoConsentimientoInforme();
}

function aplicarFiltrosDicom() {
  const b = document.getElementById("ctrl-brillo").value;
  const c = document.getElementById("ctrl-contraste").value;
  const z = Number(document.getElementById("ctrl-zoom").value) / 10;
  const inv = document.getElementById("ctrl-invert").checked ? 1 : 0;
  document.getElementById("val-brillo").textContent = `${b}%`;
  document.getElementById("val-contraste").textContent = `${c}%`;
  document.getElementById("val-zoom").textContent = `${z.toFixed(1)}x`;
  document.getElementById("hud-zoom").textContent = `Zoom: ${z.toFixed(1)}x`;
  const img = document.getElementById("dicom-img");
  img.style.filter = `brightness(${b}%) contrast(${c}%) invert(${inv})`;
  img.style.transform = `scale(${z})`;
}

function resetVisorDicom() {
  document.getElementById("ctrl-brillo").value = 100;
  document.getElementById("ctrl-contraste").value = 105;
  document.getElementById("ctrl-zoom").value = 10;
  document.getElementById("ctrl-invert").checked = false;
  document.getElementById("dicom-grid").classList.add("hidden");
  aplicarFiltrosDicom();
}

function toggleGridDicom() {
  document.getElementById("dicom-grid").classList.toggle("hidden");
}

function rellenarPlantillaEjemplo() {
  const isRx = document.getElementById("btn-serie-rx").classList.contains("active");
  document.getElementById("inf-hallazgos").value = isRx
    ? "Campos pulmonares bien aireados, senos costofrénicos libres y silueta cardiomediastínica dentro de límites normales."
    : "Hemorragia subdural aguda frontoparietal izquierda con discreto efecto masa sobre línea media.";
  document.getElementById("inf-conclusion").value = isRx
    ? "Radiografía de tórax sin alteraciones pleuropulmonares agudas"
    : "Valoración neuroquirúrgica urgente recomendada";
  document.getElementById("inf-critico").checked = !isRx;
}

function cerrarBannerCritico() {
  document.getElementById("critical-banner").classList.add("hidden");
}

async function firmarInforme(ev) {
  ev.preventDefault();
  const pac = document.getElementById("inf-pac").value;
  if (esPacienteExterno(pac)) {
    toast("No se puede firmar un informe para un paciente externo sin alta clínica local.", "warn");
    return;
  }
  const hallazgos = document.getElementById("inf-hallazgos").value.trim();
  const conclusion = document.getElementById("inf-conclusion").value.trim();
  const uid = document.getElementById("inf-uid").value.trim();
  const critico = document.getElementById("inf-critico").checked;

  if (!hallazgos || !conclusion) {
    toast("Complete hallazgos y conclusión diagnóstica antes de firmar.", "warn");
    return;
  }

  const tipoPruebaId = inferirTipoPruebaInforme(uid);
  if (pruebaRequiereConsentimiento(tipoPruebaId)) {
    let valido = false;
    try {
      const cons = await apiFetch(`/api/consentimientos?pacienteId=${encodeURIComponent(pac)}&tipoPruebaId=${encodeURIComponent(tipoPruebaId)}`);
      valido = Boolean(cons.valido);
    } catch {
      valido = false;
    }
    const contraindicado = Boolean(consentimientosSesion[`${pac}|${tipoPruebaId}`]);
    if (!valido && contraindicado) {
      toast(`Bloqueado (RN-04): ${pac} tiene consentimiento contraindicado para ${tipoPruebaId}. Regularice el consentimiento o cambie a serie RX sin contraste.`, "error");
      await actualizarAvisoConsentimientoInforme();
      return;
    }
    if (!valido) {
      const continuarSinConsent = await pedirConfirmacionModal({
        titulo: "Consentimiento previo pendiente (RN-04)",
        mensaje: `El paciente ${pac} no consta como APTO ni con consentimiento válido firmado para ${tipoPruebaId}. ¿Confirmar firma de informe bajo responsabilidad clínica?`,
        textoConfirmar: "Continuar bajo criterio médico",
        peligro: true
      });
      if (!continuarSinConsent) return;
    }
  }

  if (critico) {
    const confirmado = await pedirConfirmacionModal({
      titulo: "Emitir alerta prioritaria por hallazgo crítico",
      mensaje: `Va a firmar el informe de ${pac} marcado con HALLAZGO CRÍTICO y notificar urgentemente al médico prescriptor (MED-1). ¿Confirmar firma digital?`,
      textoConfirmar: "Confirmar alerta y firmar",
      peligro: true
    });
    if (!confirmado) return;
  }

  try {
    const res = await apiFetch("/api/informes/firmar", {
      method: "POST",
      body: new URLSearchParams({
        pacienteId: document.getElementById("inf-pac").value,
        medicoPrescriptorId: "MED-1",
        radiologoId: "RAD-1",
        studyInstanceUID: uid,
        hallazgos,
        conclusion,
        critico: String(critico)
      })
    });
    document.getElementById("inf-hallazgos").value = "";
    document.getElementById("inf-conclusion").value = "";
    document.getElementById("inf-critico").checked = false;
    if (critico) {
      document.getElementById("critical-banner-title").textContent = `Informe ${res.id} (${res.pacienteId})`;
      document.getElementById("critical-banner-msg").textContent = "Notificación crítica enviada a MED-1 y publicada en HCE.";
      document.getElementById("critical-banner").classList.remove("hidden");
      toast(`Informe ${res.id} firmado con alerta crítica enviada`, "critical");
    } else {
      toast(`Informe ${res.id} firmado y publicado en HCE`, "ok");
    }
    await Promise.all([cargarHistorial(), cargarGobernanza(), cargarDashboard()]);
  } catch (e) {
    toast("Rechazo PACS / Validación: " + e.message, "error");
  }
}

async function cargarHistorial() {
  const id = pacActivo();
  const host = document.getElementById("historial-ui");
  if (esPacienteExterno(id)) {
    historialCache = [];
    host.innerHTML = `<div class="item-meta">Paciente procedente de censo externo (${esc(id)}): historial radiológico local no disponible sin alta asistencial previa.</div>`;
    actualizarBadgeDicom();
    await actualizarAvisoConsentimientoInforme();
    return;
  }
  if (!["MEDICO", "PACIENTE"].includes(rolActual())) {
    historialCache = [];
    host.innerHTML = "";
    actualizarBadgeDicom();
    await actualizarAvisoConsentimientoInforme();
    return;
  }
  try {
    const lista = await apiFetch("/api/historial?pacienteId=" + encodeURIComponent(id));
    historialCache = lista;
    actualizarBadgeDicom();
    await actualizarAvisoConsentimientoInforme();
    if (!lista.length) {
      host.innerHTML = `<div class="item-meta">No constan informes firmados para ${esc(id)}.</div>`;
      return;
    }
    host.innerHTML = lista.map((inf, idx) => `
      <div class="item-card ${inf.hallazgoCritico ? "critical" : ""}">
        <div class="item-head">
          <strong>${esc(inf.id)} · UID <span class="mono">${esc(inf.studyInstanceUID)}</span></strong>
          <div>
            ${inf.hallazgoCritico ? `<span class="tag-urgent">HALLAZGO CRÍTICO</span> ` : ""}
            <span class="state-badge"><span class="sq sq-ok"></span> ${esc(inf.estado)} (${esc(inf.firmaHash || "SHA-256")})</span>
          </div>
        </div>
        <div>${esc(inf.hallazgos)}</div>
        <div class="item-meta">Conclusión: ${esc(inf.conclusion || "")} · Radiólogo: ${esc(inf.radiologoId || "RAD-1")}</div>
        <div><button type="button" class="btn btn-ghost btn-sm" onclick="abrirEstudioEnVisor(${idx})">Ver en Visor DICOM</button></div>
      </div>`).join("");
  } catch (e) {
    historialCache = [];
    actualizarBadgeDicom();
    host.innerHTML = `<div class="item-meta">Historial restringido para el perfil actual (${esc(e.message)}).</div>`;
  }
}

function abrirEstudioEnVisor(idx) {
  const inf = historialCache[idx];
  if (!inf) return;
  const uid = inf.studyInstanceUID || "1.2.840.10008.TAC.1";
  seleccionarSerieDicom(uid.toUpperCase().includes("RX") ? "rx" : "tac");
  document.getElementById("inf-uid").value = uid;
  actualizarBadgeDicom();
  irAPanel("pacs");
}

function actualizarBadgeAlertas(notifs) {
  const badge = document.getElementById("alert-counter");
  badge.textContent = String(notifs.length);
  badge.classList.toggle("hidden", notifs.length === 0);
}

async function cargarNotificaciones() {
  const notifs = await apiFetch("/api/notificaciones?usuarioId=MED-1");
  actualizarBadgeAlertas(notifs);
  const host = document.getElementById("notificaciones-ui");
  host.innerHTML = notifs.length ? notifs.map(n => {
    const esCritica = n.tipo === "ALERTA_HALLAZGO_CRITICO";
    return `
      <div class="item-card ${esCritica ? "critical" : ""}">
        <div class="item-head">
          <strong>${esc(n.titulo || n.tipo)}</strong>
          ${esCritica ? `<span class="tag-urgent">PRIORITARIA</span>` : `<span class="state-badge"><span class="sq sq-info"></span> ${esc(n.tipo)}</span>`}
        </div>
        <div>${esc(n.mensaje)}</div>
        <div class="item-meta">Destinatario: ${esc(n.destinatarioId)} · Ref: ${esc(n.referencia || n.id)}</div>
      </div>`;
  }).join("") : `<div class="item-meta">Sin notificaciones registradas.</div>`;
}

async function cargarAuditoria() {
  const host = document.getElementById("auditoria-ui");
  if (!["MEDICO", "ADMIN_SISTEMA"].includes(rolActual())) {
    host.innerHTML = "";
    return;
  }
  const trazas = await apiFetch("/api/auditoria");
  host.innerHTML = trazas.length
    ? `<table><thead><tr><th>Acción</th><th>Actor</th><th>Paciente</th><th>Recurso</th><th>Fecha/Hora</th></tr></thead><tbody>` +
      trazas.slice().reverse().map(a => `
        <tr>
          <td><strong>${esc(a.accion)}</strong></td>
          <td class="mono">${esc(a.usuarioId)}</td>
          <td class="mono">${esc(a.pacienteId)}</td>
          <td>${idCortoHtml(a.recurso)}</td>
          <td class="mono">${esc((a.timestamp || "").replace("T", " ").slice(0, 19))}</td>
        </tr>`).join("") +
      `</tbody></table>`
    : `<div class="item-meta">Sin registros de auditoría en la sesión.</div>`;
}

async function cargarGobernanza() {
  await Promise.all([cargarNotificaciones(), cargarAuditoria()]);
}

async function refrescarBloqueCitacion() {
  await Promise.all([cargarListaEspera(), cargarAgenda(), cargarCitas()]);
}

async function probarEndpointRaw(url) {
  await apiFetch(url);
  toast(`Respuesta actualizada de ${url}`, "ok");
}

async function probarDicomInvalido() {
  try {
    await apiFetch("/api/informes/firmar", {
      method: "POST",
      headers: { "X-Portal-Rol": "MEDICO" },
      body: new URLSearchParams({
        pacienteId: pacActivo(),
        studyInstanceUID: "INVALIDO-TEST-400",
        hallazgos: "Prueba rechazo UID"
      })
    });
  } catch (e) {
    toast("PACS rechazó UID inválido con HTTP 400: " + e.message, "ok");
  }
}

async function ejecutarDemoGuiada() {
  const pac = esPacienteExterno(pacActivo()) ? "PAC-1" : pacActivo();
  const confirmado = await pedirConfirmacionModal({
    titulo: "Simular circuito completo E2E",
    mensaje: `Se ejecutará la secuencia de demostración para ${pac} (consentimiento válido, prescripción urgente y asignación de turno si hay hueco libre). ¿Continuar?`,
    textoConfirmar: "Ejecutar simulación"
  });
  if (!confirmado) {
    return;
  }
  const pasos = [];
  try {
    await apiFetch("/api/consentimientos", {
      method: "POST",
      body: new URLSearchParams({ pacienteId: pac, tipoPruebaId: "TAC-CRANEO", filtrado: "90", checklist: "true" })
    });
    const valido = await comprobarConsentimiento();
    pasos.push(`1. Consentimiento ${pac}: ${valido ? "APTO" : "BLOQUEADO en sesión"}`);

    if (rolActual() === "MEDICO") {
      const presc = await apiFetch("/api/prescripciones", {
        method: "POST",
        body: new URLSearchParams({ pacienteId: pac, medicoId: "MED-1", tipoPruebaId: "TAC-CRANEO", prioridad: "URGENTE", indicacion: "Circuito demostración clínica" })
      });
      pasos.push(`2. Prescripción creada: ${presc.solicitudId} (${presc.prioridad})`);

      const turnos = await apiFetch("/api/agendas?tipo=SALA&recursoId=SALA-TAC-1");
      const libre = turnos.find(t => t.estado === "LIBRE");
      if (libre) {
        const resCita = await fetch("/api/citas/asignar", {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded", "X-Portal-Rol": "ADMINISTRATIVO_ADMISION" },
          body: new URLSearchParams({ solicitudId: presc.solicitudId, turnoId: libre.idTurno, motivo: "Demo E2E" })
        });
        if (resCita.ok) {
          const c = await resCita.json();
          citasAsignadasDetalle[c.id] = pac;
          pasos.push(`3. Cita asignada (rol Admisión): ${c.id} en turno ${libre.horaInicio}`);
        }
      } else {
        pasos.push("3. Sin turnos libres en SALA-TAC-1 para asignar nueva cita.");
      }
    } else {
      pasos.push("2. Cambia al perfil Médico para generar prescripciones automáticas en la demo.");
    }

    const sumEl = document.getElementById("e2e-summary");
    sumEl.innerHTML = "<strong>Resumen de ejecución E2E:</strong><br>" + pasos.map(p => esc(p)).join("<br>");
    sumEl.classList.remove("hidden");
    await Promise.all([refrescarBloqueCitacion(), cargarDashboard(), cargarGobernanza()]);
    toast("Simulación E2E completada", "ok");
  } catch (e) {
    toast("Interrupción en simulación E2E: " + e.message, "error");
  }
}

window.addEventListener("DOMContentLoaded", async () => {
  actualizarBadgeDicom();
  await cargarMenu(false);
  actualizarEstadoFormulariosPaciente(pacActivo());
  await Promise.all([
    verificarSalud(),
    cargarFichaPaciente(),
    comprobarConsentimiento(),
    cargarCatalogo(),
    refrescarBloqueCitacion(),
    cargarHistorial(),
    cargarGobernanza(),
    cargarDashboard()
  ]);
});
