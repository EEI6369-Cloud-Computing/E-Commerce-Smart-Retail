import { useCallback, useEffect, useState } from 'react';
import { api } from '../../api/client';

export default function AdminCategories() {
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ name: '', description: '' });
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(() => api.categories().then(setCategories).catch((e) => setError(e.message)), []);
  useEffect(() => { load(); }, [load]);

  const save = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (editingId) await api.updateCategory(editingId, form); else await api.createCategory(form);
      setForm({ name: '', description: '' }); setEditingId(null);
      load();
    } catch (err) { setError(err.message); }
  };

  const remove = async (c) => {
    if (!window.confirm(`Delete the category "${c.name}"?`)) return;
    setError('');
    try { await api.deleteCategory(c.id); load(); } catch (err) { setError(err.message); }
  };

  return (
    <section>
      <h1>Categories</h1>
      {error && <p className="error" role="alert">{error}</p>}
      <form onSubmit={save} className="panel row">
        <input placeholder="Category name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
        <input placeholder="Description" value={form.description ?? ''} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <button className="btn">{editingId ? 'Save' : 'Add category'}</button>
        {editingId && <button type="button" className="btn ghost" onClick={() => { setEditingId(null); setForm({ name: '', description: '' }); }}>Cancel</button>}
      </form>
      <table className="table">
        <thead><tr><th>Name</th><th>Description</th><th /></tr></thead>
        <tbody>
          {categories.map((c) => (
            <tr key={c.id}>
              <td>{c.name}</td>
              <td className="muted">{c.description}</td>
              <td className="right">
                <button className="linkish" onClick={() => { setEditingId(c.id); setForm({ name: c.name, description: c.description ?? '' }); }}>Edit</button>{' '}
                <button className="linkish danger" onClick={() => remove(c)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {categories.length === 0 && <p className="muted">No categories yet.</p>}
    </section>
  );
}
