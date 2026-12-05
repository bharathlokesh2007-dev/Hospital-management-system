const API_BASE = "http://localhost:8090/api/patients";

let patientsCache = [];

async function apiRequest(url, method = "GET", body) {
    const options = {
        method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (body !== undefined) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(url, options);

    const text = await response.text();
    let data = text;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {}

    if (!response.ok) {
        const validationMsg = Array.isArray(data?.errors)
            ? data.errors.map(err => err.defaultMessage || err.message).join(", ")
            : null;
        throw new Error(validationMsg || data?.message || data?.error || `Error ${response.status}`);
    }

    return data;
}

function showToast(message, isError = false) {
    const toast = document.getElementById("toast");

    toast.textContent = message;
    toast.className = `toast show${isError ? " error" : ""}`;

    setTimeout(() => {
        toast.className = "toast";
    }, 3000);
}

function normalizePatients(data) {
    if (Array.isArray(data)) return data;
    if (data && Array.isArray(data.content)) return data.content;
    if (data && Array.isArray(data.data)) return data.data;
    return data ? [data] : [];
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    }[char]));
}

function patientPayload(values) {
    return {
        patientName: values.patientName.trim(),
        age: Number(values.age),
        gender: values.gender,
        phone: values.phone.trim(),
        disease: values.disease.trim(),
        admissionDate: values.admissionDate
    };
}

function formObject(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function setDefaultAdmissionDate() {
    const input = document.querySelector('#patientForm input[name="admissionDate"]');
    if (input && !input.value) {
        input.value = new Date().toISOString().split("T")[0];
    }
}

// GET ALL PATIENTS

async function loadPatients() {
    try {
        const data = await apiRequest(API_BASE);
        patientsCache = normalizePatients(data);
        renderPatients();
    } catch (error) {
        showToast(error.message, true);
    }
}

// DISPLAY PATIENTS

function renderPatients() {
    const tbody = document.getElementById("patientsTable");

    document.getElementById("totalPatients").textContent = patientsCache.length;

    const avgAge = patientsCache.length > 0
        ? Math.round(
            patientsCache.reduce((sum, p) => sum + Number(p.age || 0), 0) / patientsCache.length
        )
        : 0;
    document.getElementById("averageAge").textContent =
        patientsCache.length > 0 ? `${avgAge} yrs` : "—";

    const uniqueDiseases = new Set(
        patientsCache
            .map(p => String(p.disease || "").trim().toLowerCase())
            .filter(Boolean)
    );
    document.getElementById("distinctDiseases").textContent = uniqueDiseases.size;

    document.getElementById("tableCount").textContent =
        `${patientsCache.length} patient${patientsCache.length === 1 ? "" : "s"} found`;

    if (patientsCache.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7"><div class="empty-state compact"><span>▤</span><p>No patients found in the database.</p></div></td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = patientsCache.map(patient => {
        const gender = String(patient.gender || "");
        const initials = String(patient.patientName || "P")
            .split(/\s+/)
            .slice(0, 2)
            .map(part => part[0] || "")
            .join("")
            .toUpperCase();

        return `
            <tr>
                <td>
                    <div class="holder-cell">
                        <span class="mini-avatar">${escapeHtml(initials)}</span>
                        <span>${escapeHtml(patient.patientName)}</span>
                    </div>
                </td>
                <td>${escapeHtml(patient.age)}</td>
                <td>
                    <span class="status ${escapeHtml(gender.toLowerCase())}">
                        ${escapeHtml(gender)}
                    </span>
                </td>
                <td>${escapeHtml(patient.phone)}</td>
                <td>${escapeHtml(patient.disease)}</td>
                <td>${escapeHtml(patient.admissionDate)}</td>
                <td>${escapeHtml(patient.patientId)}</td>
            </tr>
        `;
    }).join("");
}

// ADMIT PATIENT - POST /api/patients

document.getElementById("patientForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);

        await apiRequest(
            API_BASE,
            "POST",
            patientPayload(values)
        );

        showToast("Patient admitted successfully!");
        this.reset();
        setDefaultAdmissionDate();
        loadPatients();
    } catch (error) {
        showToast(error.message, true);
    }
});

// UPDATE PATIENT BY ID - PUT /api/patients/{id}

document.getElementById("updateForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const id = values.patientId;

        await apiRequest(
            `${API_BASE}/${id}`,
            "PUT",
            patientPayload(values)
        );

        showToast("Patient updated successfully!");
        this.reset();
        loadPatients();
    } catch (error) {
        showToast(error.message, true);
    }
});

// SEARCH PATIENTS BY DISEASE

document.getElementById("diseaseSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(
            `${API_BASE}/disease/${encodeURIComponent(values.disease.trim())}`
        );

        const patients = normalizePatients(data);
        renderLookupResults(patients, "No patients matched that disease");
    } catch (error) {
        showToast(error.message, true);
    }
});

// SEARCH PATIENTS BY GENDER

document.getElementById("genderSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(
            `${API_BASE}/gender/${encodeURIComponent(values.gender)}`
        );

        const patients = normalizePatients(data);
        renderLookupResults(patients, "No patients found for that gender");
    } catch (error) {
        showToast(error.message, true);
    }
});

function renderLookupResults(patients, emptyMessage) {
    const container = document.getElementById("lookupResults");
    if (patients.length === 0) {
        container.innerHTML = `<div class="empty-state compact"><span>⌕</span><p>${escapeHtml(emptyMessage)}</p></div>`;
        return;
    }

    container.innerHTML = patients.map(patient => `
        <div class="result-card">
            <strong>${escapeHtml(patient.patientName)} (ID: ${escapeHtml(patient.patientId)})</strong>
            <p>Age / Gender: ${escapeHtml(patient.age)} yrs · ${escapeHtml(patient.gender)}</p>
            <p>Disease: ${escapeHtml(patient.disease)}</p>
            <p>Phone: ${escapeHtml(patient.phone)} · Admitted: ${escapeHtml(patient.admissionDate)}</p>
        </div>
    `).join("");
}

// GET PATIENT BY ID - GET /api/patients/{id}

document.getElementById("idSearch").addEventListener("submit", async function(event) {
    event.preventDefault();

    try {
        const values = formObject(this);
        const data = await apiRequest(`${API_BASE}/${values.id}`);

        document.getElementById("singleResult").innerHTML = `
            <div class="result-card">
                <strong>${escapeHtml(data.patientName)}</strong>
                <p>Patient ID: ${escapeHtml(data.patientId)}</p>
                <p>Age / Gender: ${escapeHtml(data.age)} yrs · ${escapeHtml(data.gender)}</p>
                <p>Phone: ${escapeHtml(data.phone)}</p>
                <p>Disease: ${escapeHtml(data.disease)}</p>
                <p>Admission Date: ${escapeHtml(data.admissionDate)}</p>
            </div>
        `;
    } catch (error) {
        document.getElementById("singleResult").innerHTML = "";
        showToast(error.message, true);
    }
});

// DELETE PATIENT BY ID - DELETE /api/patients/{id}

document.getElementById("deleteForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const values = formObject(this);
    const id = values.id;

    if (!confirm(`Delete patient ${id}?`)) {
        return;
    }

    try {
        await apiRequest(`${API_BASE}/${id}`, "DELETE");

        showToast("Patient deleted successfully!");
        this.reset();
        document.getElementById("singleResult").innerHTML = "";
        loadPatients();
    } catch (error) {
        showToast(error.message, true);
    }
});

// REFRESH PATIENTS

document.getElementById("refreshBtn").addEventListener("click", loadPatients);
document.getElementById("tableRefresh").addEventListener("click", loadPatients);

// TAB SWITCHING

document.querySelectorAll(".tab").forEach(tab => {
    tab.addEventListener("click", function() {
        document.querySelectorAll(".tab").forEach(item => item.classList.remove("active"));
        document.querySelectorAll(".tab-panel").forEach(panel => panel.classList.remove("active"));

        this.classList.add("active");
        document.querySelector(`[data-panel="${this.dataset.tab}"]`).classList.add("active");
    });
});

// INITIALIZE

setDefaultAdmissionDate();
loadPatients();
