// One place for every call to the backend (through the API gateway).
// IMPORTANT: if your old src/api file used a different base URL (for example '' with an nginx proxy,
// or your AWS load balancer address), put that same value here.
const BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export const money = (n) => `$${Number(n ?? 0).toFixed(2)}`;   // change the currency symbol here

async function request(path, { method = 'GET', body } = {}) {
  const token = localStorage.getItem('token');
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let res;
  try {
    res = await fetch(BASE + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error('Cannot reach the server. Please try again.');
  }

  // token expired or invalid -> back to the login page
  if (res.status === 401 && token) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/login';
    throw new Error('Your session has expired. Please log in again.');
  }
  if (res.status === 204) return null;

  const data = await res.json().catch(() => null);
  if (!res.ok) throw new Error(data?.message || `Request failed (${res.status})`);
  return data;
}

const post = (path, body) => request(path, { method: 'POST', body });
const put = (path, body) => request(path, { method: 'PUT', body });
const del = (path) => request(path, { method: 'DELETE' });

export const api = {
  // auth
  login: (b) => post('/api/auth/login', b),
  register: (b) => post('/api/auth/register', b),

  // products and categories
  products: () => request('/api/products'),
  product: (id) => request(`/api/products/${id}`),
  lowStock: () => request('/api/products/low-stock'),
  createProduct: (b) => post('/api/products', b),
  updateProduct: (id, b) => put(`/api/products/${id}`, b),
  setStock: (id, stockQuantity) => put(`/api/products/${id}/stock`, { stockQuantity }),
  deleteProduct: (id) => del(`/api/products/${id}`),
  categories: () => request('/api/categories'),
  createCategory: (b) => post('/api/categories', b),
  updateCategory: (id, b) => put(`/api/categories/${id}`, b),
  deleteCategory: (id) => del(`/api/categories/${id}`),

  // cart and orders
  cart: () => request('/api/cart'),
  addToCart: (productId, quantity = 1) => post('/api/cart/items', { productId, quantity }),
  setCartQuantity: (productId, quantity) => put(`/api/cart/items/${productId}`, { quantity }),
  removeFromCart: (productId) => del(`/api/cart/items/${productId}`),
  checkout: (shippingAddress) => post('/api/orders/checkout', { shippingAddress }),
  myOrders: () => request('/api/orders/my'),
  allOrders: () => request('/api/orders'),
  setOrderStatus: (id, status) => put(`/api/orders/${id}/status`, { status }),

  // profile and addresses (customer)
  profile: () => request('/api/profile'),
  updateProfile: (b) => put('/api/profile', b),
  addresses: () => request('/api/profile/addresses'),
  addAddress: (b) => post('/api/profile/addresses', b),
  updateAddress: (id, b) => put(`/api/profile/addresses/${id}`, b),
  deleteAddress: (id) => del(`/api/profile/addresses/${id}`),

  // users (super admin)
  users: () => request('/api/users'),
  setUserRole: (id, role) => put(`/api/users/${id}/role`, { role }),
  setUserStatus: (id, status) => put(`/api/users/${id}/status`, { status }),
};
