import { api } from "../api.js";
import { state } from "../state.js";
import { deliveryBadge, emptyRecord, labelStatus, showToast } from "../ui.js";
import { closeModal, openModal } from "./modal.js";

export function initDeliveries(dependencies) {
    document.getElementById("openDeliveryModal").addEventListener("click", () => {
        document.getElementById("deliveryForm").reset();
        openModal("delivery");
    });

    document.getElementById("deliveryForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.target;
        const payload = {
            orderId: Number(form.orderId.value),
            fechaEntrega: form.fechaEntrega.value,
            estadoEntrega: form.estadoEntrega.value
        };

        await api("api/deliveries", { method: "POST", body: JSON.stringify(payload) });
        form.reset();
        closeModal();
        showToast("Entrega registrada.");
        await Promise.all([loadDeliveries(), dependencies.loadOrders()]);
    });

    document.getElementById("loadHistoryBtn").addEventListener("click", async () => {
        const customerId = document.getElementById("historyCustomer").value;
        await loadDeliveries(customerId || null);
    });
}

export async function loadDeliveries(customerId) {
    const suffix = customerId ? `?customerId=${customerId}` : "";
    state.deliveries = await api(`api/deliveries${suffix}`);
    renderDeliveries();
}

function renderDeliveries() {
    document.getElementById("deliveriesList").innerHTML = state.deliveries.map((item) => `
        <article class="record">
            <div class="record-top">
                <strong>Pedido #${item.pedidoId} - ${item.cliente}</strong>
                <span class="badge ${deliveryBadge(item.estadoEntrega)}">${item.estadoEntrega}</span>
            </div>
            <p>Fecha de entrega: ${item.fechaEntrega}</p>
            <p>Estado del pedido: ${labelStatus(item.pedidoEstado)}</p>
        </article>
    `).join("") || emptyRecord("No hay entregas registradas.");
}
