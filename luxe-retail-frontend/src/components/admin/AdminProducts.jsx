import { useCallback, useEffect, useState } from 'react';
import { api, money } from '../../api/client';

const empty = { name: '', sku: '', description: '', price: '', stockQuantity: 0, lowStockThreshold: 5, categoryId: '' };

export default function AdminProducts() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(empty);
  const [editingId, setEditingId] = useState(null);
  const [lowOnly, setLowOnly] = useState(false);
  const [stockEdits, setStockEdits] = useState({});
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try {
      const [p, c] = await Promise.all([lowOnly ? api.lowStock() : api.products(), api.categories()]);
      setProducts(p);
      setCategories(c);
    } catch (e) { setError(e.message); }
  }, [lowOnly]);

  useEffect(() => { load(); }, [load]);

  const f = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const catName = (id) => categories.find((c) => c.id === id)?.name ?? '-';

  const save = async (e) => {
    e.preventDefault();
    setError(''); setMessage('');
    const payload = {
      ...form,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
      lowStockThreshold: Number(form.lowStockThreshold),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
    };
    try {
      if (editingId) await api.updateProduct(editingId, payload); else await api.createProduct(payload);
      setMessage(editingId ? 'Product updated.' : 'Product added.');
      setForm(empty); setEditingId(null);
      load();
    } catch (err) { setError(err.message); }
  };

  const edit = (p) => {
    setEditingId(p.id);
    setForm({ name: p.name, sku: p.sku ?? '', description: p.description ?? '', price: p.price,
              stockQuantity: p.stockQuantity, lowStockThreshold: p.lowStockThreshold ?? 5, categoryId: p.categoryId ?? '' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const remove = async (p) => {
    if (!window.confirm(`Delete "${p.name}"? This cannot be undone.`)) return;
    try { await api.deleteProduct(p.id); load(); } catch (err) { setError(err.message); }
  };

  const saveStock = async (p) => {
    setError(''); setMessage('');
    try {
      await api.setStock(p.id, Number(stockEdits[p.id]));
      setStockEdits((s) => { const n = { ...s }; delete n[p.id]; return n; });
      setMessage(`Stock updated for ${p.name}.`);
      load();
    } catch (err) { setError(err.message); }
  };

  return (
    <section>
      <h1>Products and stock</h1>
      {message && <p className="notice" role="status">{message}</p>}
      {error && <p className="error" role="alert">{error}</p>}

      <form onSubmit={save} className="panel form-grid">
        <h2>{editingId ? 'Edit product' : 'Add a product'}</h2>
        <input placeholder="Name" value={form.name} onChange={f('name')} required />
        <input placeholder="SKU (unique)" value={form.sku} onChange={f('sku')} required />
        <input placeholder="Price" type="number" min="0.01" step="0.01" value={form.price} onChange={f('price')} required />
        <input placeholder="Stock quantity" type="number" min="0" value={form.stockQuantity} onChange={f('stockQuantity')} required />
        <input placeholder="Low stock at or below" type="number" min="0" value={form.lowStockThreshold} onChange={f('lowStockThreshold')} />
        <select value={form.categoryId} onChange={f('categoryId')}>
          <option value="">No category</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <input className="wide" placeholder="Description" value={form.description} onChange={f('description')} />
        <div className="row wide">
          <button className="btn">{editingId ? 'Save changes' : 'Add product'}</button>
          {editingId && <button type="button" className="btn ghost" onClick={() => { setEditingId(null); setForm(empty); }}>Cancel</button>}
        </div>
      </form>

      <label className="choice">
        <input type="checkbox" checked={lowOnly} onChange={(e) => setLowOnly(e.target.checked)} />
        <span>Show only low-stock products</span>
      </label>

      <div className="scroll">
        <table className="table">
          <thead><tr><th>Name</th><th>SKU</th><th>Category</th><th>Price</th><th>Stock</th><th /></tr></thead>
          <tbody>
            {products.map((p) => {
              const low = p.stockQuantity <= (p.lowStockThreshold ?? 5);
              return (
                <tr key={p.id}>
                  <td>{p.name}</td>
                  <td>{p.sku ?? <span className="warn">missing</span>}</td>
                  <td>{catName(p.categoryId)}</td>
                  <td>{money(p.price)}</td>
                  <td>
                    <div className="row tight">
                      <input type="number" min="0" className="qty" value={stockEdits[p.id] ?? p.stockQuantity}
                             onChange={(e) => setStockEdits({ ...stockEdits, [p.id]: e.target.value })} />
                      {stockEdits[p.id] !== undefined && <button className="btn small" onClick={() => saveStock(p)}>Save</button>}
                      {low && <span className="badge low">Low</span>}
                    </div>
                  </td>
                  <td className="right">
                    <button className="linkish" onClick={() => edit(p)}>Edit</button>{' '}
                    <button className="linkish danger" onClick={() => remove(p)}>Delete</button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
        {products.length === 0 && <p className="muted">{lowOnly ? 'Nothing is running low.' : 'No products yet. Add the first one above.'}</p>}
      </div>
    </section>
  );
}
