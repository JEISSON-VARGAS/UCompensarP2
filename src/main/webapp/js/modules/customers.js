import { api } from "../api.js";
import { state } from "../state.js";
import { emptyRecord, fillSelect, showToast } from "../ui.js";
import { closeModal, openModal } from "./modal.js";

export function initCustomers(dependencies) {
    const form = document.getElementById("customerForm");
    const idField = form.elements.namedItem("id");
    document.getElementById("openCustomerModal").addEventListener("click", () => {
        form.reset();
        idField.value = "";
        document.getElementById("customerModalTitle").textContent = "Nuevo cliente";
        openModal("customer");
    });

    document.getElementById("customersList").addEventListener("click", async (event) => {
        const action = event.target.dataset.action;
        const id = event.target.dataset.id;
        if (!action || !id) return;

        const customer = state.customers.find((item) => String(item.id) === String(id));
        if (!customer) return;

        if (action === "edit") {
            idField.value = customer.id;
            form.nombre.value = customer.nombre;
            form.direccion.value = customer.direccion;
            form.telefono.value = customer.telefono;
            form.email.value = customer.email;
            document.getElementById("customerModalTitle").textContent = "Editar cliente";
            openModal("customer");
            return;
        }

        if (action === "delete") {
            if (!confirm(`Desea eliminar el cliente ${customer.nombre}?`)) return;
            await api(`api/customers/${customer.id}`, { method: "DELETE" });
            showToast("Cliente eliminado.");
            await Promise.all([loadCustomers(), dependencies.loadOrders(), dependencies.loadDeliveries()]);
        }
    });

    document.getElementById("customerForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.target;
        const payload = Object.fromEntries(new FormData(form).entries());
        const isEdit = Boolean(payload.id);
        const path = isEdit ? `api/customers/${payload.id}` : "api/customers";
        const method = isEdit ? "PUT" : "POST";
        delete payload.id;
        await api(path, { method, body: JSON.stringify(payload) });
        form.reset();
        closeModal();
        showToast(isEdit ? "Cliente actualizado." : "Cliente registrado.");
        await Promise.all([loadCustomers(), dependencies.loadOrders(), dependencies.loadDeliveries()]);
    });
}

export async function loadCustomers() {
    state.customers = await api("api/customers");
    renderCustomers();
    fillSelect("orderCustomer", state.customers, "Seleccione cliente");
    fillSelect("historyCustomer", state.customers, "Todos los clientes", true);
    document.getElementById("customersCount").textContent = state.customers.length;
}

function renderCustomers() {
    document.getElementById("customersList").innerHTML = state.customers.map((item) => `
        <article class="record">
            <strong>${item.nombre}</strong>
            <p>Direccion: ${item.direccion}</p>
            <p>Telefono: ${item.telefono}</p>
            <p>Correo: ${item.email}</p>
            <div class="record-actions">
                <button class="secondary-button" data-action="edit" data-id="${item.id}" type="button">Editar</button>
                <button data-action="delete" data-id="${item.id}" type="button">Eliminar</button>
            </div>
        </article>
    `).join("") || emptyRecord("No hay clientes registrados.");
}
