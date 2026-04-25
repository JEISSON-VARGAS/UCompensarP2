import { showToast } from "./ui.js";
import { initModals } from "./modules/modal.js";
import { initNavigation } from "./modules/navigation.js";
import { initSuppliers, loadSuppliers } from "./modules/suppliers.js";
import { initProducts, loadProducts } from "./modules/products.js";
import { initCustomers, loadCustomers } from "./modules/customers.js";
import { initOrders, loadOrders } from "./modules/orders.js";
import { initDeliveries, loadDeliveries } from "./modules/deliveries.js";

const dependencies = { loadProducts, loadOrders, loadDeliveries };

// The shell initializes shared UI behavior first and then each business module.
initModals();
initNavigation();
initSuppliers(dependencies);
initProducts({ loadOrders });
initCustomers({ loadOrders, loadDeliveries });
initOrders({ loadProducts, loadDeliveries });
initDeliveries({ loadOrders });

bootstrap();

async function bootstrap() {
    // Initial data load keeps dashboard metrics and module lists synchronized from the first render.
    await Promise.all([
        loadSuppliers(),
        loadProducts(),
        loadCustomers(),
        loadOrders(),
        loadDeliveries()
    ]);
}

window.addEventListener("error", (event) => showToast(event.message));
window.addEventListener("unhandledrejection", (event) => showToast(event.reason?.message || "Ocurrio un error"));
