import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, money } from '../api/client';

export default function Cart() {
  const [items, setItems] = useState([]);
  const [loaded, setLoaded] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api.cart().then(setItems).catch((e) => setError(e.message)).finally(() => setLoaded(true));
  }, []);

  const run = async (action) => {
    setError('');
    try { setItems(await action()); } catch (e) { setError(e.message); }
  };

  const total = items.reduce((sum, i) => sum + Number(i.unitPrice) * i.quantity, 0);

  if (!loaded) return <p className="muted">Loading...</p>;

  return (
    <section>
      <h1>Your cart</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {items.length === 0 ? (
        <p className="muted">Your cart is empty. <Link to="/">Browse the collection</Link></p>
      ) : (
        <>
          <table className="table">
            <thead><tr><th>Product</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th /></tr></thead>
            <tbody>
              {items.map((i) => (
                <tr key={i.id}>
                  <td>{i.productName}<br /><span className="muted small">{i.sku}</span></td>
                  <td>{money(i.unitPrice)}</td>
                  <td>
                    <div className="row tight">
                      <button className="btn ghost small" disabled={i.quantity <= 1}
                              onClick={() => run(() => api.setCartQuantity(i.productId, i.quantity - 1))}>-</button>
                      <span>{i.quantity}</span>
                      <button className="btn ghost small"
                              onClick={() => run(() => api.setCartQuantity(i.productId, i.quantity + 1))}>+</button>
                    </div>
                  </td>
                  <td>{money(Number(i.unitPrice) * i.quantity)}</td>
                  <td><button className="linkish danger" onClick={() => run(() => api.removeFromCart(i.productId))}>Remove</button></td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="summary">
            <span>Total</span><strong className="price">{money(total)}</strong>
            <Link to="/checkout" className="btn">Go to checkout</Link>
          </div>
        </>
      )}
    </section>
  );
}
