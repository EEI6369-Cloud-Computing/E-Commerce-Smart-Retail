const BASE_URL = "http://localhost:8080";

async function request(path, options = {}) {
  const response = await fetch(BASE_URL + path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.message || "Something went wrong");
  }
  return data;
}

export const getProducts = () => request("/api/products");

export const addProduct = (product) =>
  request("/api/products", { method: "POST", body: JSON.stringify(product) });

export const getOrders = () => request("/api/orders");

export const placeOrder = (productId, quantity) =>
  request("/api/orders", {
    method: "POST",
    body: JSON.stringify({ productId, quantity }),
  });