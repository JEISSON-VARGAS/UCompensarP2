import { api } from "../api.js";
import { state } from "../state.js";
import { emptyRecord, formatMoney, showToast, stockBadge } from "../ui.js";
import { closeModal, openModal } from "./modal.js";

export function initProducts(dependencies) {
    const form = document.getElementById("productForm");
    const idField = form.elements.namedItem("id");
    document.getElementById("openProductModal").addEventListener("click", () => {
        form.reset();
        idField.value = "";
        document.getElementById("productModalTitle").textContent = "Nuevo producto";
        openModal("product");
    });

    document.getElementById("productsList").addEventListener("click", async (event) => {
        const action = event.target.dataset.action;
        const id = event.target.dataset.id;
        if (!action || !id) return;

        const product = state.products.find((item) => String(item.id) === String(id));
        if (!product) return;

        if (action === "edit") {
            idField.value = product.id;
            form.nombre.value = product.nombre;
            form.descripcion.value = product.descripcion;
            form.precio.value = product.precio;
            form.stock.value = product.stock;
            form.supplierId.value = product.supplierId;
            document.getElementById("productModalTitle").textContent = "Editar producto";
            openModal("product");
            return;
        }

        if (action === "delete") {
            if (!confirm(`Desea eliminar el producto ${product.nombre}?`)) return;
            await api(`api/products/${product.id}`, { method: "DELETE" });
            showToast("Producto eliminado.");
            await Promise.all([loadProducts(), dependencies.loadOrders()]);
        }
    });

    document.getElementById("productForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.target;
        const payload = {
            ...Object.fromEntries(new FormData(form).entries()),
            precio: Number(form.precio.value),
            stock: Number(form.stock.value),
            supplierId: Number(form.supplierId.value)
        };

        const isEdit = Boolean(payload.id);
        const path = isEdit ? `api/products/${payload.id}` : "api/products";
        const method = isEdit ? "PUT" : "POST";
        delete payload.id;
        await api(path, { method, body: JSON.stringify(payload) });
        form.reset();
        closeModal();
        showToast(isEdit ? "Producto actualizado." : "Producto registrado.");
        await Promise.all([loadProducts(), dependencies.loadOrders()]);
    });
}

export async function loadProducts() {
    state.products = await api("api/products");
    renderProducts();
    renderDashboardProducts();
    updateProductMetrics();
}

function renderProducts() {
    document.getElementById("productsList").innerHTML = state.products.map((item) => `
        <article class="record">
            <div class="record-top">
                <strong>${item.nombre}</strong>
                <span class="badge ${stockBadge(item.stock)}">Stock ${item.stock}</span>
            </div>
            <p>${item.descripcion}</p>
            <p>Proveedor: ${item.supplierNombre}</p>
            <p>Precio: ${formatMoney(item.precio)}</p>
            <div class="record-actions">
                <button class="secondary-button" data-action="edit" data-id="${item.id}" type="button">Editar</button>
                <button data-action="delete" data-id="${item.id}" type="button">Eliminar</button>
            </div>
        </article>
    `).join("") || emptyRecord("No hay productos registrados.");
}

function renderDashboardProducts() {
    document.getElementById("dashboardProducts").innerHTML = state.products.slice(0, 5).map((item) => `
        <article class="record">
            <div class="record-top">
                <strong>${item.nombre}</strong>
                <span class="badge ${stockBadge(item.stock)}">${item.stock} und</span>
            </div>
            <p>${item.supplierNombre}</p>
            <p>${formatMoney(item.precio)}</p>
        </article>
    `).join("") || emptyRecord("No hay productos recientes.");
}

function updateProductMetrics() {
    document.getElementById("productsCount").textContent = state.products.length;
    document.getElementById("stockValue").textContent = state.products.reduce((sum, item) => sum + Number(item.stock || 0), 0);
}
