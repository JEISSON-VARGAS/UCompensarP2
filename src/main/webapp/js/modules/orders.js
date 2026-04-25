import { api } from "../api.js";
import { state } from "../state.js";
import { emptyRecord, fillSelect, formatMoney, labelStatus, showToast, statusBadge } from "../ui.js";
import { closeModal, openModal } from "./modal.js";

export function initOrders(dependencies) {
    const form = document.getElementById("orderForm");
    document.getElementById("openOrderModal").addEventListener("click", () => {
        form.reset();
        document.getElementById("orderItems").innerHTML = "";
        addOrderItem();
        openModal("order");
    });

    document.getElementById("addItemBtn").addEventListener("click", addOrderItem);

    document.getElementById("orderForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const customerId = Number(document.getElementById("orderCustomer").value);
        const items = [...document.querySelectorAll(".item-row")].map((row) => ({
            productId: Number(row.querySelector("select").value),
            cantidad: Number(row.querySelector("input").value)
        }));

        await api("api/orders", {
            method: "POST",
            body: JSON.stringify({ customerId, items })
        });

        document.getElementById("orderItems").innerHTML = "";
        addOrderItem();
        closeModal();
        showToast("Pedido registrado.");
        await Promise.all([loadOrders(), dependencies.loadProducts(), dependencies.loadDeliveries()]);
    });

    document.getElementById("ordersList").addEventListener("click", async (event) => {
        const action = event.target.dataset.action;
        const id = event.target.dataset.id;
        if (action !== "status" || !id) return;
        const current = state.orders.find((item) => String(item.id) === String(id));
        if (!current) return;

        const next = prompt("Nuevo estado: PENDIENTE, EN_PROCESO o ENTREGADO", current.estado);
        if (!next) return;

        await api(`api/orders/${id}/status`, {
            method: "PUT",
            body: JSON.stringify({ estado: next })
        });
        showToast("Estado del pedido actualizado.");
        await Promise.all([loadOrders(), dependencies.loadDeliveries()]);
    });

    document.getElementById("orderItems").innerHTML = "";
    addOrderItem();
}

export async function loadOrders() {
    state.orders = await api("api/orders");
    renderOrders();
    renderDashboardOrders();
    fillSelect(
        "deliveryOrder",
        state.orders.map((order) => ({ id: order.id, nombre: `Pedido #${order.id} - ${order.customer.nombre}` })),
        "Seleccione pedido"
    );
    document.getElementById("ordersCount").textContent = state.orders.length;
    syncOrderSelectors();
}

export function addOrderItem() {
    const container = document.getElementById("orderItems");
    const wrapper = document.createElement("div");
    wrapper.className = "item-row";

    const select = document.createElement("select");
    state.products.forEach((item) => {
        const option = document.createElement("option");
        option.value = item.id;
        option.textContent = `${item.nombre} | stock ${item.stock}`;
        select.appendChild(option);
    });

    const input = document.createElement("input");
    input.type = "number";
    input.min = "1";
    input.value = "1";

    wrapper.appendChild(select);
    wrapper.appendChild(input);
    container.appendChild(wrapper);
}

function syncOrderSelectors() {
    document.querySelectorAll(".item-row select").forEach((select) => {
        const current = select.value;
        select.innerHTML = state.products.map((item) =>
            `<option value="${item.id}">${item.nombre} | stock ${item.stock}</option>`
        ).join("");

        if (current) {
            select.value = current;
        }
    });
}

function renderOrders() {
    document.getElementById("ordersList").innerHTML = state.orders.map((order) => `
        <article class="record">
            <div class="record-top">
                <strong>Pedido #${order.id} - ${order.customer.nombre}</strong>
                <span class="badge ${statusBadge(order.estado)}">${labelStatus(order.estado)}</span>
            </div>
            <p>Fecha: ${order.fechaPedido}</p>
            <p>Detalle: ${order.items.map((item) => `${item.producto} x${item.cantidad}`).join(" | ")}</p>
            <p>Total: ${formatMoney(order.total)}</p>
            <div class="record-actions">
                <button class="secondary-button" data-action="status" data-id="${order.id}" type="button">Cambiar estado</button>
            </div>
        </article>
    `).join("") || emptyRecord("No hay pedidos registrados.");
}

function renderDashboardOrders() {
    document.getElementById("dashboardOrders").innerHTML = state.orders.slice(0, 5).map((order) => `
        <article class="record">
            <div class="record-top">
                <strong>Pedido #${order.id}</strong>
                <span class="badge ${statusBadge(order.estado)}">${labelStatus(order.estado)}</span>
            </div>
            <p>Cliente: ${order.customer.nombre}</p>
            <p>Total: ${formatMoney(order.total)}</p>
        </article>
    `).join("") || emptyRecord("No hay pedidos recientes.");
}
