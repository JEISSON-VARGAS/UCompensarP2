const metadata = {
    dashboard: {
        kicker: "Resumen general",
        title: "Control operativo de inventario",
        description: "Consulte los indicadores principales y navegue por cada modulo del sistema."
    },
    suppliers: {
        kicker: "Modulo de proveedores",
        title: "Administracion de proveedores",
        description: "Gestione la relacion con terceros que abastecen el inventario."
    },
    products: {
        kicker: "Modulo de productos",
        title: "Catalogo e inventario",
        description: "Controle descripcion, precio, stock y proveedor asociado."
    },
    customers: {
        kicker: "Modulo de clientes",
        title: "Base comercial",
        description: "Mantenga organizada la informacion de contacto y ubicacion."
    },
    orders: {
        kicker: "Modulo de pedidos",
        title: "Operacion comercial",
        description: "Registre pedidos con varios productos y ajuste automatico de stock."
    },
    deliveries: {
        kicker: "Modulo de entregas",
        title: "Despacho e historial",
        description: "Consulte trazabilidad de entregas y seguimiento por cliente."
    }
};

export function initNavigation() {
    const links = [...document.querySelectorAll(".nav-link")];
    const screens = [...document.querySelectorAll(".module-screen")];

    links.forEach((link) => {
        link.addEventListener("click", () => {
            const moduleName = link.dataset.module;

            links.forEach((item) => item.classList.toggle("is-active", item === link));
            screens.forEach((screen) => {
                screen.classList.toggle("is-visible", screen.dataset.screen === moduleName);
            });

            const meta = metadata[moduleName];
            document.getElementById("pageKicker").textContent = meta.kicker;
            document.getElementById("pageTitle").textContent = meta.title;
            document.getElementById("pageDescription").textContent = meta.description;
        });
    });
}
