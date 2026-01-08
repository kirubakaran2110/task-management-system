const API = "http://localhost:8081";

/* ================= LOGIN ================= */
function login() {
  const email = document.getElementById("email");
  const password = document.getElementById("password");
  const error = document.getElementById("error");

  error.innerText = "";

  fetch(API + "/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      email: email.value,
      password: password.value
    })
  })
  .then(res => {
    if (!res.ok) throw new Error("Login failed");
    return res.json();
  })
  .then(d => {
    localStorage.setItem("accessToken", d.accessToken);
    localStorage.setItem("refreshToken", d.refreshToken);
    localStorage.setItem("role", d.role);

    window.location =
      d.role === "ADMIN" ? "admin.html" : "user.html";
  })
  .catch(() => {
    error.innerText = "❌ Invalid email or password";
  });
}

/* ================= LOGOUT ================= */
function logout() {
  localStorage.clear();
  window.location = "login.html";
}

/* ================= FETCH WITH AUTO REFRESH ================= */
async function fetchWithAuth(url, options = {}) {
  let token = localStorage.getItem("accessToken");

  options.headers = {
    ...options.headers,
    "Authorization": "Bearer " + token,
    "Content-Type": "application/json"
  };

  let res = await fetch(url, options);

  if (res.status === 401 || res.status === 403) {
    const refresh = localStorage.getItem("refreshToken");

    const r = await fetch(API + "/auth/refresh", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ refreshToken: refresh })
    });

    if (!r.ok) {
      alert("Login expired. Please login again.");
      logout();
      return;
    }

    const d = await r.json();
    localStorage.setItem("accessToken", d.accessToken);

    options.headers.Authorization =
      "Bearer " + d.accessToken;

    return fetch(url, options);
  }

  return res;
}

/* ================= ADMIN ASSIGN TASK ================= */
function assignTask() {
  const msg = document.getElementById("msg");

  fetchWithAuth(API + "/admin/assign-task", {
    method: "POST",
    body: JSON.stringify({
      title: document.getElementById("title").value,
      description: document.getElementById("description").value,
      assignedTo: document.getElementById("assignedTo").value
    })
  })
  .then(res => {
    if (!res.ok) throw new Error();
    return res.text();
  })
  .then(() => {
    msg.innerText = "✅ Task assigned successfully";
    msg.className = "success";
  })
  .catch(() => {
    msg.innerText = "❌ Error assigning task";
    msg.className = "error";
  });
}

/* ================= USER TASKS ================= */
function loadUserTasks() {
  fetchWithAuth(API + "/user/tasks")
    .then(res => res.json())
    .then(tasks => {
      const table = document.getElementById("taskTable");
      table.innerHTML = "";

      tasks.forEach(t => {
        table.innerHTML += `
          <tr>
            <td>${t.title}</td>
            <td>${t.description}</td>
            <td>
              <span class="badge ${t.status}">
                ${t.status}
              </span>
            </td>
          </tr>`;
      });
    });
}
