const SESSION_KEY = "dmascota_user";

const loginView = document.getElementById("login-view");
const dashboardView = document.getElementById("dashboard-view");
const loginForm = document.getElementById("login-form");
const loginError = document.getElementById("login-error");
const logoutBtn = document.getElementById("logout-btn");
const userBadge = document.getElementById("user-badge");
const feedbackBanner = document.getElementById("feedback-banner");

const clientesBaseUrlInput = document.getElementById("url-clientes");
const citasBaseUrlInput = document.getElementById("url-citas");

// Toma las URLs de config.js (si existe) para no tener que escribirlas a mano en la nube.
const config = window.DMASCOTA_CONFIG || {};
if (config.clientesUrl) clientesBaseUrlInput.value = config.clientesUrl;
if (config.citasUrl) citasBaseUrlInput.value = config.citasUrl;

function getClientesUrl() {
  return clientesBaseUrlInput.value.trim().replace(/\/+$/, "");
}

function getCitasUrl() {
  return citasBaseUrlInput.value.trim().replace(/\/+$/, "");
}

function showBanner(message, isError = false) {
  feedbackBanner.textContent = message;
  feedbackBanner.className = `banner ${isError ? "err" : "ok"}`;
  clearTimeout(showBanner._timer);
  showBanner._timer = setTimeout(() => {
    feedbackBanner.className = "banner hidden";
  }, 4000);
}

// --- LOGIN ---
function checkSession() {
  const savedUser = sessionStorage.getItem(SESSION_KEY);
  if (savedUser) {
    userBadge.textContent = `Usuario: ${savedUser}`;
    loginView.classList.add("hidden");
    dashboardView.classList.remove("hidden");
    cargarTodo();
  } else {
    loginView.classList.remove("hidden");
    dashboardView.classList.add("hidden");
  }
}

loginForm.addEventListener("submit", (e) => {
  e.preventDefault();
  const user = document.getElementById("username").value.trim();
  const pass = document.getElementById("password").value.trim();

  // Credenciales simples para entorno académico/demo
  if (user === "admin" && pass === "1234") {
    loginError.classList.add("hidden");
    sessionStorage.setItem(SESSION_KEY, user);
    checkSession();
  } else {
    loginError.classList.remove("hidden");
  }
});

logoutBtn.addEventListener("click", () => {
  sessionStorage.removeItem(SESSION_KEY);
  checkSession();
});

// --- TABS ---
document.querySelectorAll(".tab-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab-btn").forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".tab-content").forEach((c) => c.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(btn.dataset.tab).classList.add("active");
  });
});

// --- API HELPERS ---
async function apiRequest(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options,
  });

  if (!res.ok) {
    let detail = `Error HTTP ${res.status}`;
    try {
      const errBody = await res.json();
      if (errBody.message) detail = errBody.message;
    } catch (_) {}
    throw new Error(detail);
  }

  if (res.status === 204) return null;
  return res.json();
}

// --- CLIENTES ---
async function cargarClientes() {
  const tbody = document.getElementById("clientes-tbody");
  try {
    const clientes = await apiRequest(`${getClientesUrl()}/api/clientes`);
    document.getElementById("stat-clientes").textContent = clientes.length;
    tbody.innerHTML = clientes.map((c) => `
      <tr>
        <td>${c.id}</td>
        <td>${c.dni}</td>
        <td>${c.nombreCompleto}</td>
        <td>${c.telefono}</td>
        <td>${c.email}</td>
        <td>
          <button class="btn btn-secondary" onclick="verMascotasDeDueno(${c.id})">Ver mascotas</button>
        </td>
      </tr>
    `).join("") || `<tr><td colspan="6">Sin clientes registrados</td></tr>`;
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="6">No se pudo cargar clientes: ${err.message}</td></tr>`;
  }
}

document.getElementById("cliente-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const payload = Object.fromEntries(fd.entries());
  try {
    await apiRequest(`${getClientesUrl()}/api/clientes`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
    e.target.reset();
    showBanner("Cliente registrado correctamente.");
    cargarClientes();
  } catch (err) {
    showBanner(err.message, true);
  }
});

// --- MASCOTAS ---
async function verMascotasDeDueno(duenoId) {
  document.getElementById("filtro-dueno-id").value = duenoId;
  const tbody = document.getElementById("mascotas-tbody");
  try {
    const mascotas = await apiRequest(`${getClientesUrl()}/api/mascotas/dueno/${duenoId}`);
    document.getElementById("stat-mascotas").textContent = mascotas.length;
    tbody.innerHTML = mascotas.map((m) => `
      <tr>
        <td>${m.id}</td>
        <td>${m.nombre}</td>
        <td>${m.especie}</td>
        <td>${m.raza || "-"}</td>
        <td>${m.pesoKg ?? "-"}</td>
        <td>${m.duenoId}</td>
      </tr>
    `).join("") || `<tr><td colspan="6">Este dueño no tiene mascotas registradas</td></tr>`;
  } catch (err) {
    document.getElementById("stat-mascotas").textContent = 0;
    tbody.innerHTML = `<tr><td colspan="6">${err.message}</td></tr>`;
    showBanner(err.message, true);
  }
}

document.getElementById("buscar-mascotas-btn").addEventListener("click", () => {
  const id = document.getElementById("filtro-dueno-id").value;
  if (!id) {
    showBanner("Ingresa un ID de dueño para consultar sus mascotas.", true);
    return;
  }
  verMascotasDeDueno(id);
});

document.getElementById("mascota-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const payload = {
    duenoId: Number(fd.get("duenoId")),
    nombre: fd.get("nombre"),
    especie: fd.get("especie"),
    raza: fd.get("raza") || null,
    pesoKg: fd.get("pesoKg") ? Number(fd.get("pesoKg")) : null,
  };
  try {
    await apiRequest(`${getClientesUrl()}/api/mascotas`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
    e.target.reset();
    showBanner("Mascota registrada correctamente.");
    verMascotasDeDueno(payload.duenoId);
  } catch (err) {
    showBanner(err.message, true);
  }
});

// --- CITAS ---
async function cargarCitas() {
  const estado = document.getElementById("filtro-estado-cita").value;
  const query = estado ? `?estado=${encodeURIComponent(estado)}` : "";
  const tbody = document.getElementById("citas-tbody");

  try {
    const citas = await apiRequest(`${getCitasUrl()}/api/citas${query}`);
    if (!estado) {
      document.getElementById("stat-citas").textContent = citas.length;
    }
    tbody.innerHTML = citas.map((cita) => `
      <tr>
        <td>${cita.id}</td>
        <td>${cita.mascotaId}</td>
        <td>${cita.duenoId}</td>
        <td>${(cita.fechaHora || "").replace("T", " ").slice(0, 16)}</td>
        <td>${cita.motivo}</td>
        <td>${cita.veterinario || "-"}</td>
        <td><strong>${cita.estado}</strong></td>
        <td>
          <select onchange="cambiarEstadoCita(${cita.id}, this.value)">
            <option value="">-- Estado --</option>
            <option value="PENDIENTE">PENDIENTE</option>
            <option value="CONFIRMADA">CONFIRMADA</option>
            <option value="ATENDIDA">ATENDIDA</option>
            <option value="CANCELADA">CANCELADA</option>
          </select>
        </td>
      </tr>
    `).join("") || `<tr><td colspan="8">No hay citas para mostrar</td></tr>`;
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="8">No se pudo cargar citas: ${err.message}</td></tr>`;
  }
}

document.getElementById("cita-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const fd = new FormData(e.target);
  const payload = {
    mascotaId: Number(fd.get("mascotaId")),
    fechaHora: fd.get("fechaHora"),
    veterinario: fd.get("veterinario") || null,
    motivo: fd.get("motivo"),
    observaciones: fd.get("observaciones") || null,
  };

  try {
    await apiRequest(`${getCitasUrl()}/api/citas`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
    e.target.reset();
    showBanner("Cita agendada correctamente.");
    cargarCitas();
  } catch (err) {
    showBanner(err.message, true);
  }
});

async function cambiarEstadoCita(citaId, nuevoEstado) {
  if (!nuevoEstado) return;
  try {
    await apiRequest(`${getCitasUrl()}/api/citas/${citaId}/estado`, {
      method: "PATCH",
      body: JSON.stringify({ estado: nuevoEstado }),
    });
    showBanner(`Cita #${citaId} actualizada a ${nuevoEstado}.`);
    cargarCitas();
  } catch (err) {
    showBanner(err.message, true);
  }
}

document.getElementById("filtrar-citas-btn").addEventListener("click", cargarCitas);
document.getElementById("refresh-all-btn").addEventListener("click", cargarTodo);

function cargarTodo() {
  cargarClientes();
  cargarCitas();
}

checkSession();