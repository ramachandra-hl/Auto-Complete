let API_BASE_URL = window.location.origin; // fallback

async function loadConfig() {
    try {
        const res = await fetch("http://localhost:8080/api/config");
        const data = await res.json();

        if (data.apiBaseUrl) {
            API_BASE_URL = data.apiBaseUrl;
            console.log("✅ API Base URL:", API_BASE_URL);
        }
    } catch (err) {
        console.warn("⚠️ Could not load /api/config, using default:", API_BASE_URL);
    }
}

// --- DOM Ready ---
document.addEventListener('DOMContentLoaded', async () => {
    await loadConfig();           // ✅ MUST run first
    initUI();
    fetchTestSuites();
});

// ---- UI Vars ----
const suiteSelect = document.getElementById("suite-select");
const csvInput = document.getElementById("csv-file");
const csvPreview = document.getElementById("csv-preview");
const userProperties = document.getElementById("user-properties");
let csvData = null;
let selectedSuite = null;

// ---- Buttons ----
document.getElementById("refresh-suites").onclick = fetchTestSuites;
document.getElementById("add-property").onclick = addProperty;
document.getElementById("run-test").onclick = runTest;
document.getElementById("clear-form").onclick = clearForm;
csvInput.addEventListener("change", handleCSV);

function initUI() {
    addProperty(); // default one row
}

// ✅ Fetch suites
async function fetchTestSuites() {
    try {
        const res = await fetch(`${API_BASE_URL}/test/suites`);
        const list = await res.json();

        suiteSelect.innerHTML = `<option value="">-- Select Suite --</option>`;
        list.forEach(s => {
            const o = document.createElement("option");
            o.value = o.textContent = s;
            suiteSelect.appendChild(o);
        });
    } catch (err) {
        showToast("Failed to load suites");
    }
}

// ✅ Add property field
function addProperty() {
    const row = document.createElement("div");
    row.className = "property-row";
    row.innerHTML = `
        <input type="text" class="prop-key" placeholder="Key">
        <input type="text" class="prop-value" placeholder="Value">
        <button class="btn-small remove"><i class="fas fa-minus"></i></button>
    `;
    row.querySelector(".remove").onclick = () => row.remove();
    userProperties.appendChild(row);
}

// ✅ CSV handler
function handleCSV(e) {
    const file = e.target.files[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = evt => {
        const lines = evt.target.result.trim().split("\n");
        const headers = lines[0].split(",");

        csvData = lines.slice(1).map(line => {
            const obj = {};
            line.split(",").forEach((v, i) => obj[headers[i]] = v.trim());
            return obj;
        });

        csvPreview.innerHTML = `<pre>${JSON.stringify(csvData.slice(0, 5), null, 2)}\n...</pre>`;
    };
    reader.readAsText(file);
}

// ✅ Run test
async function runTest() {
    selectedSuite = suiteSelect.value;
    if (!selectedSuite) return showToast("Select suite");
    if (!csvData) return showToast("Upload CSV");

    const props = {};
    document.querySelectorAll(".prop-key").forEach((k, i) => {
        const v = document.querySelectorAll(".prop-value")[i].value;
        if (k.value && v) props[k.value] = v;
    });

    const qs = new URLSearchParams(props).toString();
    const url = `${API_BASE_URL}/run?xmlFile=${selectedSuite}${qs ? "&" + qs : ""}`;

    try {
        const res = await fetch(url, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({csvData: {"testData.csv": csvData}})
        });

        const data = await res.json();
        showToast("Test Completed ✅");
        console.log(data);
    } catch (err) {
        showToast("Run failed ❌");
    }
}

// ✅ Clear form
function clearForm() {
    suiteSelect.value = "";
    csvInput.value = "";
    csvData = null;
    csvPreview.innerHTML = "<p>No CSV file selected</p>";
    userProperties.innerHTML = "";
    addProperty();
    showToast("Form cleared");
}

// ✅ Toast UI
function showToast(msg) {
    alert(msg); // simple toast for now
}
