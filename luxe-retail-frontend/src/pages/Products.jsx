import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, money } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function Products() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([api.products(), api.categories()])
      .then(([p, c]) => { setProducts(p); setCategories(c); })
      .catch((e) => setError(e.message));
  }, []);

  const visible = useMemo(() => products.filter((p) =>
    p.stockQuantity > 0
    && (!category || String(p.categoryId) === category)
    && p.name.toLowerCase().includes(search.toLowerCase())), [products, search, category]);

  const add = async (p) => {
    if (!user) return navigate('/login');
    setError(''); setMessage('');
    try {
      await api.addToCart(p.id, 1);
      setMessage(`${p.name} was added to your cart.`);
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <section>
      <div className="page-head">
        <h1>The collection</h1>
        <div className="filters">
          <input placeholder="Search products" value={search} onChange={(e) => setSearch(e.target.value)} />
          <select value={category} onChange={(e) => setCategory(e.target.value)}>
            <option value="">All categories</option>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
        </div>
      </div>

      {message && <p className="notice" role="status">{message} <Link to="/cart">View cart</Link></p>}
      {error && <p className="error" role="alert">{error}</p>}
      {!error && visible.length === 0 && <p className="muted">No products match your search.</p>}

      <div className="grid">
        {visible.map((p) => (
          <article key={p.id} className="product">
            <Link to={`/products/${p.id}`} className="product-name">{p.name}</Link>
            <p className="muted small">{p.description || 'No description yet.'}</p>
            <div className="product-foot">
              <strong>{money(p.price)}</strong>
              <span className={p.stockQuantity <= (p.lowStockThreshold ?? 5) ? 'warn small' : 'muted small'}>
                {p.stockQuantity <= (p.lowStockThreshold ?? 5) ? `Only ${p.stockQuantity} left` : 'In stock'}
              </span>
            </div>
            <button className="btn small" onClick={() => add(p)}>Add to cart</button>
          </article>
        ))}
      </div>
    </section>
  );
}
