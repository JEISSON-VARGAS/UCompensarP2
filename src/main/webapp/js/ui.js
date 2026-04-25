export const toast = document.getElementById("toast");

export function showToast(message) {
    toast.textContent = message;
    toast.classList.remove("hidden");
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => toast.classList.add("hidden"), 2600);
}

export function emptyRecord(message) {
    return `<article class="record"><p>${message}</p></article>`;
}

export function fillSelect(id, items, placeholder, allowEmpty = false) {
    const select = document.getElementById(id);
    if (!select) return;

    const options = [];
    if (placeholder) {
        options.push(`<option value="">${placeholder}</option>`);
    }
    options.push(...items.map((item) => `<option value="${item.id}">${item.nombre}</option>`));
    select.innerHTML = options.join("");

    if (!allowEmpty && items.length) {
        select.value = String(items[0].id);
    }
}

export function formatMoney(value) {
    return new Intl.NumberFormat("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    }).format(Number(value || 0));
}

export function stockBadge(stock) {
    const units = Number(stock || 0);
    if (units <= 3) return "alert";
    if (units <= 10) return "pending";
    return "done";
}

export function statusBadge(status) {
    const value = String(status || "").toUpperCase();
    if (value === "PENDIENTE") return "pending";
    if (value === "EN_PROCESO") return "progress";
    return "done";
}

export function deliveryBadge(status) {
    const value = String(status || "").toLowerCase();
    if (value.includes("pend")) return "pending";
    if (value.includes("ruta") || value.includes("proceso")) return "progress";
    return "done";
}

export function labelStatus(status) {
    return String(status || "")
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/(^|\s)\S/g, (letter) => letter.toUpperCase());
}
