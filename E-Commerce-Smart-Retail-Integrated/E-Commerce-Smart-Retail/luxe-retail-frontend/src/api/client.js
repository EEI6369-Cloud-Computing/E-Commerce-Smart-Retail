const base = (import.meta.env?.VITE_API_URL || '').replace(/\/$/, '');
export async function request(path, method = 'GET', body) {
  const response = await fetch(`${base}/api${path}`, { method, ...(body === undefined ? {} : {headers: {'Content-Type':'application/json'}, body: JSON.stringify(body)}) });
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}
export const productPayload = p => ({name:p.name.trim(), description:p.description || '', price:Number(p.price), stockQuantity:Number(p.stockQuantity)});
export const productView = p => ({...p, price:Number(p.price), image:'/product-placeholder.svg'});
export const orderPayload = p => ({productId:p.id, quantity:p.quantity});
