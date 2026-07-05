// =========================================================
// SkyTrack — Track a Flight + Live Map
// =========================================================

const PLANE_SVG = `<svg viewBox="0 0 24 24"><path d="M21 16v-2l-8-5V3.5a1.5 1.5 0 0 0-3 0V9l-8 5v2l8-2.5V19l-2.5 1.8V22l3.5-1 3.5 1v-1.2L13 19v-5.5l8 2.5z"/></svg>`;

// ---------------------------------------------------------
// NAV / VIEW SWITCHING
// ---------------------------------------------------------
function wireNav() {
  document.querySelectorAll(".nav-tab").forEach((tab) => {
    tab.addEventListener("click", () => switchView(tab.dataset.view));
  });
}

function switchView(view) {
  document.querySelectorAll(".nav-tab").forEach((t) => t.classList.toggle("active", t.dataset.view === view));
  document.getElementById("view-track").classList.toggle("hidden", view !== "track");
  document.getElementById("view-map").classList.toggle("hidden", view !== "map");

  if (view === "map") {
    if (!map) {
      initMap();
      wireMapEvents();
      fetchFlights();
      startCountdown();
    } else {
      setTimeout(() => map.invalidateSize(), 50);
    }
  }
}

// =========================================================
// TRACK A FLIGHT
// =========================================================
const STATUS_META = {
  SCHEDULED: { label: "Scheduled", cls: "st-blue" },
  DEPARTED: { label: "Departed", cls: "st-blue" },
  EN_ROUTE: { label: "En Route", cls: "st-blue" },
  LANDED: { label: "Landed", cls: "st-green" },
  DELAYED: { label: "Delayed", cls: "st-amber" },
  CANCELLED: { label: "Cancelled", cls: "st-red" },
  DIVERTED: { label: "Diverted", cls: "st-amber" },
};

let trackMiniMap = null;

function wireTrackView() {
  const form = document.getElementById("trackForm");
  const input = document.getElementById("trackInput");

  form.addEventListener("submit", (e) => {
    e.preventDefault();
    const q = input.value.trim();
    if (q) runTrackSearch(q);
  });

  document.querySelectorAll(".sample-chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      input.value = chip.dataset.code;
      runTrackSearch(chip.dataset.code);
    });
  });

  showTrackPlaceholder();
}

function showTrackPlaceholder() {
  document.getElementById("trackResults").innerHTML =
    `<div class="track-placeholder">Enter a flight number above to see live status, gate info, and route progress.</div>`;
}

async function runTrackSearch(query) {
  const results = document.getElementById("trackResults");
  results.innerHTML = `<div class="track-placeholder">Searching for “${escapeHtml(query)}”…</div>`;

  try {
    const res = await fetch(`/api/flights/search?q=${encodeURIComponent(query)}`);
    if (!res.ok) throw new Error("HTTP " + res.status);
    const matches = await res.json();

    if (!matches || matches.length === 0) {
      results.innerHTML = `
        <div class="track-empty">
          No flights found for <strong>“${escapeHtml(query)}”</strong>.<br>
          Try a flight number like <strong>AI101</strong>, <strong>6E202</strong>, or <strong>EK501</strong>.
        </div>`;
      return;
    }

    // exact flight-number match wins outright
    const exact = matches.find((f) => f.flightNo.toLowerCase() === query.trim().toLowerCase());

    if (exact) {
      renderFlightCard(exact);
    } else if (matches.length === 1) {
      renderFlightCard(matches[0]);
    } else {
      renderMatchList(matches, query);
    }
  } catch (err) {
    console.error(err);
    results.innerHTML = `<div class="track-empty">⚠ Something went wrong fetching flight data. Please try again.</div>`;
  }
}

function renderMatchList(matches, query) {
  const results = document.getElementById("trackResults");
  results.innerHTML = `
    <div class="match-list-title">${matches.length} flights match “${escapeHtml(query)}”</div>
    <div id="matchRows"></div>
  `;
  const rowsEl = document.getElementById("matchRows");
  rowsEl.innerHTML = matches
    .slice(0, 25)
    .map(
      (f, i) => `
      <div class="match-row" data-idx="${i}">
        <div class="match-left">
          <div class="match-flightno">${escapeHtml(f.flightNo)}</div>
          <div class="match-airline">${escapeHtml(f.airline)}</div>
        </div>
        <div class="match-route">${escapeHtml(f.originCode)} → ${escapeHtml(f.destCode)}</div>
        ${statusBadgeHtml(f.status)}
      </div>`
    )
    .join("");

  rowsEl.querySelectorAll(".match-row").forEach((row) => {
    row.addEventListener("click", () => renderFlightCard(matches[Number(row.dataset.idx)]));
  });
}

function statusBadgeHtml(status) {
  const meta = STATUS_META[status] || { label: status, cls: "st-blue" };
  return `<span class="status-badge ${meta.cls}"><span class="dot"></span>${meta.label}</span>`;
}

function renderFlightCard(f) {
  const results = document.getElementById("trackResults");
  const meta = STATUS_META[f.status] || { label: f.status, cls: "st-blue" };
  const showLive = f.status === "EN_ROUTE" || (f.status === "DEPARTED" && f.progressPercent > 0);

  results.innerHTML = `
    <div class="flight-card">
      <div class="fc-header">
        <div class="fc-title-block">
          <div class="fc-airline-badge">${escapeHtml(f.airlineCode || "??")}</div>
          <div>
            <div class="fc-flightno">${escapeHtml(f.flightNo)}</div>
            <div class="fc-airline">${escapeHtml(f.airline)} · ${escapeHtml(f.aircraftType || "")}</div>
          </div>
        </div>
        ${statusBadgeHtml(f.status)}
      </div>

      <div class="fc-route">
        <div class="fc-route-endpoints">
          <div class="fc-endpoint">
            <div class="fc-code">${escapeHtml(f.originCode)}</div>
            <div class="fc-city">${escapeHtml(f.originCity)}</div>
            <div class="fc-airport-name">${escapeHtml(f.originAirport || "")}</div>
          </div>

          <div class="fc-progress-wrap">
            <div class="fc-progress-meta">
              <span>${escapeHtml(meta.label)}</span>
              <span>${f.progressPercent || 0}%</span>
            </div>
            <div class="fc-progress-track">
              <div class="fc-progress-fill" style="width:${Math.max(f.progressPercent || 0, 2)}%"></div>
              <div class="fc-plane-icon" style="left:${Math.min(Math.max(f.progressPercent || 0, 2), 98)}%">${PLANE_SVG}</div>
            </div>
            <div class="fc-dist-duration">${(f.distanceMiles || 0).toLocaleString()} mi · ${fmtDuration(f.durationMinutes)} flight time</div>
          </div>

          <div class="fc-endpoint dest">
            <div class="fc-code">${escapeHtml(f.destCode)}</div>
            <div class="fc-city">${escapeHtml(f.destCity)}</div>
            <div class="fc-airport-name">${escapeHtml(f.destAirport || "")}</div>
          </div>
        </div>
      </div>

      <div class="fc-columns">
        <div class="fc-col">
          <div class="fc-col-heading">Departure — ${escapeHtml(f.originCode)}</div>
          ${timeField("Scheduled", f.scheduledDeparture)}
          ${timeFieldDelta("Estimated / Actual", f.actualDeparture, f.estimatedDeparture, f.scheduledDeparture)}
          ${plainField("Terminal", f.terminalOrigin)}
          ${plainField("Gate", f.gateOrigin)}
        </div>
        <div class="fc-col">
          <div class="fc-col-heading">Arrival — ${escapeHtml(f.destCode)}</div>
          ${timeField("Scheduled", f.scheduledArrival)}
          ${timeFieldDelta("Estimated / Actual", f.actualArrival, f.estimatedArrival, f.scheduledArrival)}
          ${plainField("Terminal", f.terminalDest)}
          ${plainField("Gate", f.gateDest)}
          ${f.baggageClaim && f.baggageClaim !== "-" ? plainField("Baggage claim", f.baggageClaim) : ""}
        </div>
      </div>

      <div class="fc-footer">
        <div class="fc-footer-item"><span class="fc-footer-label">Aircraft</span><span class="fc-footer-value">${escapeHtml(f.aircraftType || "—")}</span></div>
        <div class="fc-footer-item"><span class="fc-footer-label">Registration</span><span class="fc-footer-value">${escapeHtml(f.registration || "—")}</span></div>
        ${showLive ? `<div class="fc-footer-item"><span class="fc-footer-label">Altitude</span><span class="fc-footer-value">${Math.round(f.altitude).toLocaleString()} ft</span></div>` : ""}
        ${showLive ? `<div class="fc-footer-item"><span class="fc-footer-label">Ground speed</span><span class="fc-footer-value">${Math.round(f.speed)} kt</span></div>` : ""}
        ${showLive ? `<div class="fc-footer-item"><span class="fc-footer-label">Position</span><span class="fc-footer-value">${f.lat.toFixed(2)}, ${f.lng.toFixed(2)}</span></div>` : ""}
      </div>

      <div class="fc-mini-map" id="fcMiniMap"></div>
    </div>
  `;

  results.scrollIntoView({ behavior: "smooth", block: "start" });
  renderMiniMap(f);
}

function timeField(label, value) {
  return `<div class="fc-field"><span class="fc-field-label">${label}</span><span class="fc-field-value">${escapeHtml(value || "—")}</span></div>`;
}

function timeFieldDelta(label, actual, estimated, scheduled) {
  const shown = actual || estimated;
  if (!shown || shown === scheduled) {
    return `<div class="fc-field"><span class="fc-field-label">${label}</span><span class="fc-field-value">${escapeHtml(shown || "—")}</span></div>`;
  }
  return `<div class="fc-field"><span class="fc-field-label">${label}</span><span class="fc-field-value"><span class="fc-field-value strike">${escapeHtml(scheduled)}</span>${escapeHtml(shown)}</span></div>`;
}

function plainField(label, value) {
  return `<div class="fc-field"><span class="fc-field-label">${label}</span><span class="fc-field-value">${escapeHtml(value || "—")}</span></div>`;
}

function fmtDuration(mins) {
  if (!mins) return "—";
  const h = Math.floor(mins / 60);
  const m = mins % 60;
  return `${h}h ${m}m`;
}

function renderMiniMap(f) {
  if (trackMiniMap) {
    trackMiniMap.remove();
    trackMiniMap = null;
  }
  const el = document.getElementById("fcMiniMap");
  if (!el) return;

  trackMiniMap = L.map(el, {
    zoomControl: false,
    attributionControl: false,
    dragging: true,
    scrollWheelZoom: false,
  });

  L.tileLayer("https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png", {
    subdomains: "abcd",
    maxZoom: 19,
  }).addTo(trackMiniMap);

  const originLatLng = [f.originLat, f.originLng];
  const destLatLng = [f.destLat, f.destLng];

  const dotIcon = (color) =>
    L.divIcon({ className: "", html: `<div style="width:10px;height:10px;border-radius:50%;background:${color};border:2px solid white;box-shadow:0 1px 4px rgba(0,0,0,.4)"></div>`, iconSize: [10, 10], iconAnchor: [5, 5] });

  L.marker(originLatLng, { icon: dotIcon("#1a73c1") }).addTo(trackMiniMap);
  L.marker(destLatLng, { icon: dotIcon("#f2811d") }).addTo(trackMiniMap);

  L.polyline([originLatLng, destLatLng], { color: "#98a2b3", weight: 2, dashArray: "4,6" }).addTo(trackMiniMap);

  const showLive = f.status === "EN_ROUTE" || (f.status === "DEPARTED" && f.progressPercent > 0);
  if (showLive) {
    const planeIcon = L.divIcon({
      className: "",
      html: `<div style="width:20px;height:20px;transform:rotate(${f.heading || 0}deg)"><svg viewBox="0 0 24 24" style="width:100%;height:100%;fill:#0b1f3a;filter:drop-shadow(0 1px 3px rgba(0,0,0,.4))"><path d="M21 16v-2l-8-5V3.5a1.5 1.5 0 0 0-3 0V9l-8 5v2l8-2.5V19l-2.5 1.8V22l3.5-1 3.5 1v-1.2L13 19v-5.5l8 2.5z"/></svg></div>`,
      iconSize: [20, 20],
      iconAnchor: [10, 10],
    });
    L.marker([f.lat, f.lng], { icon: planeIcon }).addTo(trackMiniMap);
  }

  trackMiniMap.fitBounds(L.latLngBounds([originLatLng, destLatLng]), { padding: [30, 30] });
  setTimeout(() => trackMiniMap.invalidateSize(), 50);
}

// =========================================================
// LIVE MAP (OpenSky real-time positions)
// =========================================================
const API_URL = "/api/opensky/live";
const REFRESH_SECONDS = 15;

let map, markersLayer;
let markerById = new Map();
let flightsById = new Map();
let selectedId = null;
let autoRefreshOn = true;
let countdownTimer = null;
let secondsLeft = REFRESH_SECONDS;
let groundFilterOn = false;
let searchTerm = "";

function initMap() {
  map = L.map("map", {
    zoomControl: true,
    worldCopyJump: true,
    minZoom: 2,
  }).setView([20.5937, 78.9629], 4);

  L.tileLayer("https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png", {
    attribution: "&copy; OpenStreetMap &copy; CARTO",
    subdomains: "abcd",
    maxZoom: 19,
  }).addTo(map);

  markersLayer = L.layerGroup().addTo(map);
  map.on("click", () => closeDetail());
}

function planeIcon(heading, onGround, isSelected) {
  const cls = `plane-marker${onGround ? " ground" : ""}${isSelected ? " selected" : ""}`;
  return L.divIcon({
    className: "",
    html: `<div class="${cls}" style="transform:rotate(${heading || 0}deg)">${PLANE_SVG}</div>`,
    iconSize: [26, 26],
    iconAnchor: [13, 13],
  });
}

async function fetchFlights() {
  setRefreshSpinning(true);
  try {
    const res = await fetch(API_URL);
    if (!res.ok) throw new Error("HTTP " + res.status);
    const data = await res.json();
    renderFlights(data);
    showBanner(null);
  } catch (err) {
    console.error(err);
    showBanner("⚠ Live feed temporarily unavailable — retrying shortly", true);
  } finally {
    setRefreshSpinning(false);
  }
}

function setRefreshSpinning(spin) {
  const icon = document.querySelector("#refreshBtn .refresh-icon");
  if (!icon) return;
  icon.classList.toggle("spin", spin);
}

function showBanner(msg, isError) {
  const el = document.getElementById("statusBanner");
  if (!msg) {
    el.classList.add("hidden");
    return;
  }
  el.textContent = msg;
  el.classList.toggle("error", !!isError);
  el.classList.remove("hidden");
}

function renderFlights(data) {
  flightsById.clear();
  const countries = new Set();
  let airborne = 0, ground = 0;

  data.forEach((f) => {
    if (f.latitude == null || f.longitude == null) return;
    const id = f.icao24 || (f.callsign || "") + f.latitude;
    flightsById.set(id, f);
    if (f.country) countries.add(f.country);
    if (f.onGround) ground++; else airborne++;
  });

  document.getElementById("statTotal").textContent = flightsById.size.toLocaleString();
  document.getElementById("statAirborne").textContent = airborne.toLocaleString();
  document.getElementById("statGround").textContent = ground.toLocaleString();
  document.getElementById("statCountries").textContent = countries.size.toLocaleString();

  syncMarkers();
  renderList();

  if (selectedId && flightsById.has(selectedId)) {
    fillDetail(flightsById.get(selectedId));
  } else if (selectedId) {
    closeDetail();
  }
}

function passesFilter(f) {
  if (groundFilterOn && f.onGround) return false;
  if (!searchTerm) return true;
  const hay = `${f.callsign || ""} ${f.icao24 || ""} ${f.country || ""}`.toLowerCase();
  return hay.includes(searchTerm);
}

function syncMarkers() {
  const seen = new Set();

  flightsById.forEach((f, id) => {
    seen.add(id);
    const visible = passesFilter(f);
    let marker = markerById.get(id);

    if (!visible) {
      if (marker) { markersLayer.removeLayer(marker); markerById.delete(id); }
      return;
    }

    const icon = planeIcon(f.heading, f.onGround, id === selectedId);

    if (marker) {
      marker.setLatLng([f.latitude, f.longitude]);
      marker.setIcon(icon);
    } else {
      marker = L.marker([f.latitude, f.longitude], { icon })
        .on("click", (e) => {
          L.DomEvent.stopPropagation(e);
          selectFlight(id);
        });
      marker.addTo(markersLayer);
      markerById.set(id, marker);
    }

    marker.bindPopup(popupHtml(f));
  });

  markerById.forEach((marker, id) => {
    if (!seen.has(id) || !passesFilter(flightsById.get(id))) {
      markersLayer.removeLayer(marker);
      markerById.delete(id);
    }
  });
}

function popupHtml(f) {
  return `
    <div class="popup-title">${escapeHtml(f.callsign?.trim() || "Unknown")}</div>
    <div class="popup-row">${escapeHtml(f.country || "—")}</div>
    <div class="popup-row">Alt: ${fmtAlt(f.altitude)} · Spd: ${fmtSpeed(f.velocity)}</div>
  `;
}

function renderList() {
  const container = document.getElementById("flightList");
  const list = Array.from(flightsById.entries()).filter(([, f]) => passesFilter(f));

  if (list.length === 0) {
    container.innerHTML = `<div class="list-empty">No flights match your filters</div>`;
    return;
  }

  list.sort((a, b) => {
    const fa = a[1], fb = b[1];
    if (!!fa.onGround !== !!fb.onGround) return fa.onGround ? 1 : -1;
    return (fb.altitude || 0) - (fa.altitude || 0);
  });

  const top = list.slice(0, 200);

  container.innerHTML = top
    .map(([id, f]) => {
      const sel = id === selectedId ? " selected" : "";
      const groundCls = f.onGround ? " ground" : "";
      return `
        <div class="flight-row${sel}" data-id="${escapeAttr(id)}">
          <div class="fr-left">
            <div class="fr-icon${groundCls}">${PLANE_SVG}</div>
            <div class="fr-info">
              <div class="fr-callsign">${escapeHtml(f.callsign?.trim() || "—")}</div>
              <div class="fr-country">${escapeHtml(f.country || "Unknown")}</div>
            </div>
          </div>
          <div class="fr-right">
            <div class="fr-alt">${fmtAlt(f.altitude)}</div>
            <div>${fmtSpeed(f.velocity)}</div>
          </div>
        </div>
      `;
    })
    .join("");

  container.querySelectorAll(".flight-row").forEach((row) => {
    row.addEventListener("click", () => selectFlight(row.dataset.id));
  });
}

function selectFlight(id) {
  selectedId = id;
  const f = flightsById.get(id);
  if (!f) return;

  syncMarkers();
  renderList();
  fillDetail(f);

  const marker = markerById.get(id);
  if (marker) {
    map.flyTo([f.latitude, f.longitude], Math.max(map.getZoom(), 6), { duration: 0.6 });
    marker.openPopup();
  }
}

function fillDetail(f) {
  document.getElementById("detailPanel").classList.remove("hidden");
  document.getElementById("dCallsign").textContent = f.callsign?.trim() || "Unknown flight";
  document.getElementById("dCountry").textContent = f.country || "—";
  document.getElementById("dAlt").textContent = fmtAlt(f.altitude);
  document.getElementById("dSpeed").textContent = fmtSpeed(f.velocity);
  document.getElementById("dHeading").textContent = f.heading != null ? `${Math.round(f.heading)}°` : "—";
  document.getElementById("dVrate").textContent = fmtVrate(f.verticalRate);
  document.getElementById("dPos").textContent = `${f.latitude.toFixed(2)}, ${f.longitude.toFixed(2)}`;
  document.getElementById("dStatus").textContent = f.onGround ? "On ground" : "Airborne";
}

function closeDetail() {
  selectedId = null;
  document.getElementById("detailPanel").classList.add("hidden");
  syncMarkers();
  renderList();
}

function fmtAlt(m) {
  if (m == null) return "—";
  const ft = Math.round(m * 3.28084);
  return `${ft.toLocaleString()} ft`;
}
function fmtSpeed(ms) {
  if (ms == null) return "—";
  const kt = Math.round(ms * 1.94384);
  return `${kt} kt`;
}
function fmtVrate(ms) {
  if (ms == null) return "—";
  const fpm = Math.round(ms * 196.85);
  const arrow = fpm > 50 ? "▲" : fpm < -50 ? "▼" : "▬";
  return `${arrow} ${Math.abs(fpm)} fpm`;
}
function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function escapeAttr(s) { return escapeHtml(s); }

function startCountdown() {
  clearInterval(countdownTimer);
  secondsLeft = REFRESH_SECONDS;
  document.getElementById("countdown").textContent = secondsLeft;

  countdownTimer = setInterval(() => {
    if (!autoRefreshOn) return;
    secondsLeft -= 1;
    if (secondsLeft <= 0) {
      fetchFlights();
      secondsLeft = REFRESH_SECONDS;
    }
    document.getElementById("countdown").textContent = secondsLeft;
  }, 1000);
}

function wireMapEvents() {
  document.getElementById("refreshBtn").addEventListener("click", () => {
    fetchFlights();
    secondsLeft = REFRESH_SECONDS;
  });

  document.getElementById("autoRefreshToggle").addEventListener("change", (e) => {
    autoRefreshOn = e.target.checked;
  });

  document.getElementById("onGroundToggle").addEventListener("click", (e) => {
    groundFilterOn = !groundFilterOn;
    e.target.classList.toggle("active", groundFilterOn);
    syncMarkers();
    renderList();
  });

  const search = document.getElementById("searchInput");
  const clearBtn = document.getElementById("clearSearch");

  search.addEventListener("input", (e) => {
    searchTerm = e.target.value.trim().toLowerCase();
    clearBtn.style.visibility = searchTerm ? "visible" : "hidden";
    syncMarkers();
    renderList();

    const matches = Array.from(flightsById.entries()).filter(([, f]) => passesFilter(f));
    if (searchTerm && matches.length === 1) {
      selectFlight(matches[0][0]);
    }
  });

  clearBtn.addEventListener("click", () => {
    search.value = "";
    searchTerm = "";
    clearBtn.style.visibility = "hidden";
    syncMarkers();
    renderList();
  });

  document.getElementById("closeDetail").addEventListener("click", closeDetail);
}

// =========================================================
// INIT
// =========================================================
window.addEventListener("DOMContentLoaded", () => {
  wireNav();
  wireTrackView();
});
