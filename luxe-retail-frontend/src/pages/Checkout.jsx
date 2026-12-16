import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, money } from '../api/client';

const formatAddress = (a) =>
  [a.line1, a.line2, a.city, a.postalCode, a.country].filter(Boolean).join(', ');

export default function Checkout() {
  const navigate = useNavigate();
  const [items, setItems] = useState([]);
  const [addresses, setAddresses] = useState([]);
  const [choice, setChoice] = useState('');        // saved address id, or 'new'
  const [typed, setTyped] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    Promise.all([api.cart(), api.addresses()]).then(([c, a]) => {
      setItems(c);
      setAddresses(a);
      const def = a.find((x) => x.defaultAddress) ?? a[0];
      setChoice(def ? String(def.id) : 'new');
    }).catch((e) => setError(e.message));
  }, []);

  const total = items.reduce((sum, i) => sum + Number(i.unitPrice) * i.quantity, 0);

  const place = async () => {
    const chosen = addresses.find((a) => String(a.id) === choice);
    const shippingAddress = chosen ? formatAddress(chosen) : typed.trim();
    if (!shippingAddress) return setError('Please choose or type a delivery address.');
    setError('');
    setBusy(true);
    try {
      await api.checkout(shippingAddress);
      navigate('/orders');
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  if (items.length === 0 && !error) {
    return <p className="muted">Your cart is empty. <Link to="/">Browse the collection</Link></p>;
  }

  return (
    <section className="narrow">
      <h1>Checkout</h1>
      {error && <p className="error" role="alert">{error}</p>}

      <h2>Delivery address</h2>
      {addresses.map((a) => (
        <label key={a.id} className="choice">
          <input type="radio" name="addr" checked={choice === String(a.id)} onChange={() => setChoice(String(a.id))} />
          <span>{a.label && <strong>{a.label}: </strong>}{formatAddress(a)}</span>
        </label>
      ))}
      <label className="choice">
        <input type="radio" name="addr" checked={choice === 'new'} onChange={() => setChoice('new')} />
        <span>Use a different address</span>
      </label>
      {choice === 'new' && (
        <textarea rows="3" placeholder="Street, city, postal code, country" value={typed}
                  onChange={(e) => setTyped(e.target.value)} />
      )}
      <p className="muted small">You can save addresses in <Link to="/profile">your profile</Link>.</p>

      <h2>Order summary</h2>
      <ul className="plain">
        {items.map((i) => (
          <li key={i.id} className="split"><span>{i.productName} x {i.quantity}</span><span>{money(Number(i.unitPrice) * i.quantity)}</span></li>
        ))}
      </ul>
      <div className="summary"><span>Total</span><strong className="price">{money(total)}</strong></div>
      <button className="btn" onClick={place} disabled={busy || items.length === 0}>{busy ? 'Placing order...' : 'Place order'}</button>
    </section>
  );
}
