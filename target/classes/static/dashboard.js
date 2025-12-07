const API_BASE = "/api";
const token = localStorage.getItem("token");
if (!token) window.location.href = "login.html";

const headersAuth = () => ({ "Authorization": "Bearer " + token, "Content-Type":"application/json" });

async function loadInitial() {
  await Promise.all([loadMachines(), loadActivity(), loadMySlot(), loadMemberBadge()]);
}

async function loadMachines() {
  try {
    console.log('Loading machines...');
    const res = await fetch(`${API_BASE}/machines`, { headers: headersAuth() });
    if (!res.ok) {
      const errorText = await res.text();
      console.error('Machines API failed:', res.status, errorText);
      document.getElementById("machinesNow").innerHTML = `<div style="color:red;">Failed to load machines (${res.status})</div>`;
      return;
    }
    const machines = await res.json();
    console.log('Machines loaded:', machines);
    const machinesNow = document.getElementById("machinesNow");
    const activityDropdown = document.getElementById("activityMachine");
    machinesNow.innerHTML = "";
    activityDropdown.innerHTML = "";
    machines.forEach(m => {
      machinesNow.innerHTML += `<div><strong>${m.name}</strong> — ${m.status}</div>`;
      const disabledText = (m.status !== 'FREE') ? ' (engaged)' : '';
      activityDropdown.innerHTML += `<option value="${m.id}">${m.name}${disabledText}</option>`;
    });
  } catch (error) {
    console.error('loadMachines error:', error);
    document.getElementById("machinesNow").innerHTML = `<div style="color:red;">Network error loading machines</div>`;
  }
}

async function logActivity(){
  const machineId = Number(document.getElementById("activityMachine").value);
  const sets = parseInt(document.getElementById("sets").value || 0);
  const reps = parseInt(document.getElementById("reps").value || 0);
  const weight = parseFloat(document.getElementById("weight").value || 0);
  const notes = document.getElementById("notes").value || "";

  if (!machineId) return alert("Select a machine");

  try {
    const res = await fetch(`${API_BASE}/activities`, {
      method: "POST",
      headers: headersAuth(),
      body: JSON.stringify({
        machineId,
        setsCount: sets,
        repsCount: reps,
        weight: weight,
        notes: notes
      })
    });

    if (!res.ok) {
      const errorText = await res.text();
      return alert("Failed to log activity: " + errorText);
    }
    alert("Activity logged successfully!");
    document.getElementById("sets").value = "";
    document.getElementById("reps").value = "";
    document.getElementById("weight").value = "";
    document.getElementById("notes").value = "";
    loadActivity();
  } catch (error) {
    alert("Network error: " + error.message);
  }
}

async function loadActivity() {
  try {
    const res = await fetch(`${API_BASE}/activities/me`, { headers: headersAuth() });
    if (!res.ok) {
      console.warn('Failed to load activities:', res.status);
      return;
    }
    const list = await res.json();
    const el = document.getElementById("activityList");
    el.innerHTML = "";
    for (const a of list) {
      const machineName = a.machine?.name || (a.machineId ? `#${a.machineId}` : '—');
      const when = a.performedAt ? new Date(a.performedAt).toLocaleString() : '';
      el.innerHTML += `<li><strong>${machineName}</strong> — ${a.setsCount}x${a.repsCount} @ ${a.weight}kg<br/><small>${when} — ${a.notes || ''}</small></li>`;
    }
  } catch (error) {
    console.error('loadActivity error:', error);
  }
}

async function bookTodaySlot() {
  const dateInput = document.getElementById("slotDate").value;
  const timeInput = document.getElementById("slotTime").value;
  if (!dateInput || !timeInput) return alert("Choose date and time");

  const [hh, mm] = timeInput.split(':');
  const startLocal = new Date(`${dateInput}T${String(hh).padStart(2,'0')}:${String(mm).padStart(2,'0')}:00`);
  const endLocal = new Date(startLocal.getTime() + 60 * 60 * 1000);

  const body = {
    machineId: null,
    slotStart: startLocal.toISOString(),
    slotEnd: endLocal.toISOString()
  };

  try {
    const res = await fetch(`${API_BASE}/bookings`, {
      method: "POST",
      headers: headersAuth(),
      body: JSON.stringify(body)
    });

    if (!res.ok) {
      const txt = await res.text();
      return alert("Booking failed: " + txt);
    }

    alert("Booked for " + startLocal.toLocaleString());
    loadMySlot();
  } catch (error) {
    alert("Network error: " + error.message);
  }
}

async function loadMySlot() {
  try {
    const res = await fetch(`${API_BASE}/bookings/me`, { headers: headersAuth() });
    const list = await res.json();
    const el = document.getElementById("mySlot");
    if (!Array.isArray(list) || list.length === 0) {
      el.innerText = "No bookings";
      return;
    }
    const latest = list[0];
    el.innerText = `${latest.slotStart} → ${latest.slotEnd}`;
  } catch (error) {
    console.error('loadMySlot error:', error);
  }
}

function logout() {
  localStorage.clear();
  window.location.href = "login.html";
}

async function loadMemberBadge() {
  document.getElementById("memberBadge").innerText = localStorage.getItem("userId") || '';
}

loadInitial();
