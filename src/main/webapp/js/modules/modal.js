const overlay = document.getElementById("modalOverlay");

export function initModals() {
    overlay.addEventListener("click", (event) => {
        if (event.target === overlay || event.target.hasAttribute("data-close-modal")) {
            closeModal();
        }
    });
}

export function openModal(name) {
    overlay.classList.remove("hidden");
    overlay.querySelectorAll(".modal").forEach((modal) => {
        modal.classList.toggle("is-open", modal.dataset.modal === name);
    });
}

export function closeModal() {
    overlay.classList.add("hidden");
    overlay.querySelectorAll(".modal").forEach((modal) => modal.classList.remove("is-open"));
}
