import { api } from "../api.js";
import { state } from "../state.js";
import { fillSelect, emptyRecord, showToast } from "../ui.js";
import { closeModal, openModal } from "./modal.js";

export function initSuppliers(dependencies) {
    const form = document.getElementById("supplierForm");
    const idField = form.elements.namedItem("id");
    document.getElementById("openSupplierModal").addEventListener("click", () => {
        form.reset();
        idField.value = "";
        document.getElementById("supplierModalTitle").textContent = "Nuevo proveedor";
        openModal("supplier");
    });

    document.getElementById("suppliersList").addEventListener("click", async (event) => {
        const action = event.target.dataset.action;
        const id = event.target.dataset.id;
        if (!action || !id) return;

        const supplier = state.suppliers.find((item) => String(item.id) === String(id));
        if (!supplier) return;

        if (action === "edit") {
            idField.value = supplier.id;
            form.nombre.value = supplier.nombre;
            form.contacto.value = supplier.contacto;
            form.telefono.value = supplier.telefono;
            form.email.value = supplier.email;
            document.getElementById("supplierModalTitle").textContent = "Editar proveedor";
            openModal("supplier");
            return;
        }

        if (action === "delete") {
            if (!confirm(`Desea eliminar el proveedor ${supplier.nombre}?`)) return;
            await api(`api/suppliers/${supplier.id}`, { method: "DELETE" });
            showToast("Proveedor eliminado.");
            await Promise.all([loadSuppliers(), dependencies.loadProducts()]);
        }
    });

    document.getElementById("supplierForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.target;
        const payload = Object.fromEntries(new FormData(form).entries());
        const isEdit = Boolean(payload.id);
        const path = isEdit ? `api/suppliers/${payload.id}` : "api/suppliers";
        const method = isEdit ? "PUT" : "POST";
        delete payload.id;
        await api(path, { method, body: JSON.stringify(payload) });
        form.reset();
        closeModal();
        showToast(isEdit ? "Proveedor actualizado." : "Proveedor registrado.");
        await Promise.all([loadSuppliers(), dependencies.loadProducts()]);
    });
}

export async function loadSuppliers() {
    state.suppliers = await api("api/suppliers");
    renderSuppliers();
    fillSelect("productSupplier", state.suppliers, "Seleccione proveedor");
}

function renderSuppliers() {
    document.getElementById("suppliersCount").textContent = `${state.suppliers.length} registros`;
    document.getElementById("suppliersList").innerHTML = state.suppliers.map((item) => `
        <article class="record">
            <div class="record-top">
                <strong>${item.nombre}</strong>
                <span class="tag">${item.contacto}</span>
            </div>
            <p>Telefono: ${item.telefono}</p>
            <p>Correo: ${item.email}</p>
            <div class="record-actions">
                <button class="secondary-button" data-action="edit" data-id="${item.id}" type="button">Editar</button>
                <button data-action="delete" data-id="${item.id}" type="button">Eliminar</button>
            </div>
        </article>
    `).join("") || emptyRecord("No hay proveedores registrados.");
}
