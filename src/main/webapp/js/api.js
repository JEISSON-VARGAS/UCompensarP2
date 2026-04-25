export async function api(path, options = {}) {
    // Centralized fetch wrapper so every module handles errors the same way.
    const response = await fetch(path, {
        headers: { "Content-Type": "application/json" },
        ...options
    });

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        throw new Error(data?.error || "Error inesperado");
    }

    return data;
}
