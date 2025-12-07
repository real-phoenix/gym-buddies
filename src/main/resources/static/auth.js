// auth.js
const API_BASE = "/api";

async function login() {
  const email = document.getElementById("loginEmail").value.trim();
  const password = document.getElementById("loginPassword").value.trim();
  if (!email || !password) return alert("Enter email and password");

  const res = await fetch(`${API_BASE}/auth/login`, {
    method: "POST",
    headers: {"Content-Type":"application/json"},
    body: JSON.stringify({email, password})
  });

  if (!res.ok) {
    const text = await res.text();
    return alert("Login failed: " + text);
  }

  const data = await res.json();
  // Save token, role, userId for dashboard.js
  localStorage.setItem("token", data.token);
  localStorage.setItem("role", data.role);
  localStorage.setItem("userId", data.userId || "");

  if (data.role === "ADMIN") window.location.href = "admin.html";
  else window.location.href = "dashboard.html";
}

async function registerUser() {
  const name = document.getElementById("regName").value.trim();
  const email = document.getElementById("regEmail").value.trim();
  const password = document.getElementById("regPassword").value.trim();
  const plan = document.getElementById("regPlan")?.value;
  const startDate = document.getElementById("regStart")?.value || null;

  if (!name || !email || !password) return alert("Please fill name/email/password");

  const res = await fetch(`${API_BASE}/auth/register`, {
    method:"POST",
    headers:{"Content-Type":"application/json"},
    body: JSON.stringify({name, email, password})
  });

  if (!res.ok) {
    const text = await res.text();
    return alert("Register failed: " + text);
  }

  alert("Registered. You can now login.");
  window.location.href = "login.html";
}
