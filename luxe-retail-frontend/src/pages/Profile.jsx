import { useEffect, useState } from 'react';
import { api } from '../api/client';

const blank = { label: '', line1: '', line2: '', city: '', postalCode: '', country: '', defaultAddress: false };

export default function Profile() {
  const [profile, setProfile] = useState({ fullName: '', email: '', phone: '' });
  const [addresses, setAddresses] = useState([]);
  const [form, setForm] = useState(blank);
  const [editingId, setEditingId] = useState(null);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const loadAddresses = () => api.addresses().then(setAddresses).catch((e) => setError(e.message));

  useEffect(() => {
    api.profile().then((p) => setProfile({ ...p, phone: p.phone ?? '' })).catch((e) => setError(e.message));
    loadAddresses();
  }, []);

  const saveProfile = async (e) => {
    e.preventDefault();
    setError(''); setMessage('');
    try {
      const p = await api.updateProfile({ fullName: profile.fullName, phone: profile.phone });
      localStorage.setItem('user', JSON.stringify(p));
      setMessage('Profile saved.');
    } catch (err) { setError(err.message); }
  };

  const saveAddress = async (e) => {
    e.preventDefault();
    setError(''); setMessage('');
    try {
      if (editingId) await api.updateAddress(editingId, form); else await api.addAddress(form);
      setForm(blank); setEditingId(null);
      await loadAddresses();
    } catch (err) { setError(err.message); }
  };

  const edit = (a) => {
    setEditingId(a.id);
    setForm({ label: a.label ?? '', line1: a.line1, line2: a.line2 ?? '', city: a.city,
              postalCode: a.postalCode ?? '', country: a.country, defaultAddress: a.defaultAddress });
  };

  const remove = async (id) => {
    try { await api.deleteAddress(id); await loadAddresses(); } catch (err) { setError(err.message); }
  };

  const f = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  return (
    <section className="narrow">
      <h1>Your profile</h1>
      {message && <p className="notice" role="status">{message}</p>}
      {error && <p className="error" role="alert">{error}</p>}

      <form onSubmit={saveProfile} className="stack">
        <label>Full name
          <input value={profile.fullName} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} required />
        </label>
        <label>Email
          <input value={profile.email} disabled />
        </label>
        <label>Phone
          <input value={profile.phone} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} />
        </label>
        <button className="btn">Save profile</button>
      </form>

      <h2>Addresses</h2>
      {addresses.length === 0 && <p className="muted">No saved addresses yet.</p>}
      {addresses.map((a) => (
        <div key={a.id} className="split address">
          <span>
            {a.label && <strong>{a.label}: </strong>}
            {[a.line1, a.line2, a.city, a.postalCode, a.country].filter(Boolean).join(', ')}
            {a.defaultAddress && <span className="badge confirmed">Default</span>}
          </span>
          <span className="row tight">
            <button className="linkish" onClick={() => edit(a)}>Edit</button>
            <button className="linkish danger" onClick={() => remove(a.id)}>Delete</button>
          </span>
        </div>
      ))}

      <form onSubmit={saveAddress} className="stack">
        <h3>{editingId ? 'Edit address' : 'Add an address'}</h3>
        <input placeholder="Label (Home, Work)" value={form.label} onChange={f('label')} />
        <input placeholder="Address line 1" value={form.line1} onChange={f('line1')} required />
        <input placeholder="Address line 2" value={form.line2} onChange={f('line2')} />
        <div className="row">
          <input placeholder="City" value={form.city} onChange={f('city')} required />
          <input placeholder="Postal code" value={form.postalCode} onChange={f('postalCode')} />
        </div>
        <input placeholder="Country" value={form.country} onChange={f('country')} required />
        <label className="choice">
          <input type="checkbox" checked={form.defaultAddress}
                 onChange={(e) => setForm({ ...form, defaultAddress: e.target.checked })} />
          <span>Make this my default address</span>
        </label>
        <div className="row">
          <button className="btn">{editingId ? 'Save address' : 'Add address'}</button>
          {editingId && <button type="button" className="btn ghost" onClick={() => { setEditingId(null); setForm(blank); }}>Cancel</button>}
        </div>
      </form>
    </section>
  );
}
