import { useCallback, useEffect, useState } from 'react';
import { api, money } from '../../api/client';

const STATUSES = ['CONFIRMED', 'PROCESSING', 'SHIPPED', 'DELIVERED'];

export default function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [error, setError] = useState('');

  const load = useCallback(() => api.allOrders().then(setOrders).catch((e) => setError(e.message)), []);
  useEffect(() => { load(); }, [load]);

  const changeStatus = async (id, status) => {
    setError('');
    try { await api.setOrderStatus(id, status); load(); } catch (err) { setError(err.message); }
  };

  return (
    <section>
      <h1>Customer orders</h1>
      {error && <p className="error" role="alert">{error}</p>}
      {orders.length === 0 && !error && <p className="muted">No orders yet.</p>}
      {orders.map((o) => (
        <details key={o.id} className="order">
          <summary className="split">
            <span><strong>#{o.id}</strong> {o.customerEmail ?? `user ${o.userId}`} <span className="muted small">{new Date(o.createdAt).toLocaleString()}</span></span>
            <span>{money(o.totalPrice)}</span>
          </summary>
          <p className="muted small">Deliver to: {o.shippingAddress}</p>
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
          <label className="row tight">Status
            <select value={o.status} onChange={(e) => changeStatus(o.id, e.target.value)}>
              {STATUSES.map((s) => <option key={s}>{s}</option>)}
            </select>
          </label>
        </details>
      ))}
    </section>
  );
}
