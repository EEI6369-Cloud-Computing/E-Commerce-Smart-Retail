import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, money } from '../api/client';

export const StatusBadge = ({ status }) => <span className={`badge ${String(status).toLowerCase()}`}>{status}</span>;

export default function MyOrders() {
  const [orders, setOrders] = useState([]);
  const [loaded, setLoaded] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api.myOrders().then(setOrders).catch((e) => setError(e.message)).finally(() => setLoaded(true));
  }, []);

  if (!loaded) return <p className="muted">Loading...</p>;

  return (
    <section>
      <h1>My orders</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {!error && orders.length === 0 && <p className="muted">No orders yet. <Link to="/">Start shopping</Link></p>}
      {orders.map((o) => (
        <article key={o.id} className="order">
          <div className="split">
            <strong>Order #{o.id}</strong>
            <StatusBadge status={o.status} />
          </div>
          <p className="muted small">{new Date(o.createdAt).toLocaleString()} - delivering to {o.shippingAddress}</p>
          <table className="table compact">
            <tbody>
              {o.items.map((i) => (
                <tr key={i.id}>
                  <td>{i.productName} <span className="muted small">{i.sku}</span></td>
                  <td>{i.quantity} x {money(i.unitPrice)}</td>
                  <td className="right">{money(i.lineTotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <p className="right"><strong>Total {money(o.totalPrice)}</strong></p>
        </article>
      ))}
    </section>
  );
}
