const API_URL = "/employees";

const form = document.getElementById("employeeForm");
const table = document.getElementById("employeeTable");
const message = document.getElementById("message");

let editMode = false;

// Display all employees
async function loadEmployees() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load employees");
        }

        const employees = await response.json();

        table.innerHTML = "";

        employees.forEach(employee => {
            const row = document.createElement("tr");

            const values = [
                employee.id,
                employee.name,
                employee.department,
                employee.salary
            ];

            values.forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            });

            const actions = document.createElement("td");

            const editButton = document.createElement("button");
            editButton.textContent = "Edit";
            editButton.className = "edit-btn";
            editButton.addEventListener("click", () => editEmployee(employee));

            const deleteButton = document.createElement("button");
            deleteButton.textContent = "Delete";
            deleteButton.className = "delete-btn";
            deleteButton.addEventListener("click", () => deleteEmployee(employee.id));

            actions.appendChild(editButton);
            actions.appendChild(deleteButton);

            row.appendChild(actions);
            table.appendChild(row);
        });

    } catch (error) {
        showMessage(error.message);
    }
}

// Add or update employee
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const employee = {
        id: Number(document.getElementById("id").value),
        name: document.getElementById("name").value.trim(),
        department: document.getElementById("department").value.trim(),
        salary: Number(document.getElementById("salary").value)
    };

    if (!employee.name || !employee.department ||
        employee.salary < 0 || !Number.isFinite(employee.salary)) {
        showMessage("Please enter valid employee details.");
        return;
    }

    const method = editMode ? "PUT" : "POST";

    const url = editMode
        ? `${API_URL}/${employee.id}`
        : API_URL;

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(employee)
        });

        if (!response.ok) {
            throw new Error("Operation failed. Check employee details.");
        }

        showMessage(editMode
            ? "Employee updated successfully!"
            : "Employee added successfully!");

        resetForm();
        loadEmployees();

    } catch (error) {
        showMessage(error.message);
    }
});

// Select employee for editing
function editEmployee(employee) {
    document.getElementById("id").value = employee.id;
    document.getElementById("name").value = employee.name;
    document.getElementById("department").value = employee.department;
    document.getElementById("salary").value = employee.salary;

    document.getElementById("id").readOnly = true;

    editMode = true;

    document.getElementById("formTitle").textContent = "Update Employee";
    document.getElementById("submitBtn").textContent = "Update Employee";
    document.getElementById("cancelBtn").hidden = false;

    window.scrollTo({ top: 0, behavior: "smooth" });
}

// Delete employee
async function deleteEmployee(id) {
    if (!confirm("Are you sure you want to delete this employee?")) {
        return;
    }

    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Unable to delete employee.");
        }

        showMessage("Employee deleted successfully!");
        loadEmployees();

    } catch (error) {
        showMessage(error.message);
    }
}

// Reset form
function resetForm() {
    form.reset();
    editMode = false;

    document.getElementById("id").readOnly = false;
    document.getElementById("formTitle").textContent = "Add Employee";
    document.getElementById("submitBtn").textContent = "Add Employee";
    document.getElementById("cancelBtn").hidden = true;
}

// Cancel editing
document.getElementById("cancelBtn").addEventListener("click", resetForm);

// Display messages
function showMessage(text) {
    message.textContent = text;
}

// Load employees when page opens
loadEmployees();