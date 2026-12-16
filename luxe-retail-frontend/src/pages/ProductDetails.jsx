import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, money } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function ProductDetails() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    api.product(id).then(setProduct).catch((e) => setError(e.message));
  }, [id]);

  const add = async () => {
    if (!user) return navigate('/login');
    setError(''); setMessage('');
    try {
      await api.addToCart(product.id, Number(quantity));
      setMessage('Added to your cart.');
    } catch (e) {
      setError(e.message);
    }
  };

  if (error && !product) return <p className="error">{error}</p>;
  if (!product) return <p className="muted">Loading...</p>;

  return (
    <section className="detail">
      <Link to="/" className="muted">Back to the collection</Link>
      <h1>{product.name}</h1>
      <p className="muted small">SKU {product.sku}</p>
      <p>{product.description || 'No description yet.'}</p>
      <p className="price">{money(product.price)}</p>
      {product.stockQuantity > 0 ? (
        <div className="row">
          <input type="number" min="1" max={product.stockQuantity} value={quantity}
                 onChange={(e) => setQuantity(e.target.value)} className="qty" />
          <button className="btn" onClick={add}>Add to cart</button>
          <span className="muted small">{product.stockQuantity} available</span>
        </div>
      ) : <p className="warn">Out of stock</p>}
      {message && <p className="notice">{message} <Link to="/cart">View cart</Link></p>}
      {error && <p className="error">{error}</p>}
    </section>
  );
}
