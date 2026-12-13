import { ArrowRight, Zap, Truck, ShieldCheck, Headphones } from "lucide-react";

import { useProducts } from "../context/ProductContext";
import { useCart } from "../context/CartContext";

function Home() {
 const {products,error,loading}=useProducts();
 const {addToCart}=useCart();
  return (
    <main>
      <section className="hero">
        <div className="hero-content">
          <span className="hero-tag">
            <Zap size={16} /> EXPLORE OUR STORE
          </span>

          <h1>Technology.<br />Redefined.</h1>

          <p>
            Discover premium electronics at current prices.
            Your next favourite gadget is waiting.
          </p>

          <a href="/products" className="primary-btn">
            Shop Now <ArrowRight size={18} />
          </a>
        </div>

        <div className="hero-decoration">
          <span>SHOP</span>
          <strong>TECH</strong>
          <span>EXPLORE PRODUCTS</span>
        </div>
      </section>

      <section className="benefits">
        <div><Truck /><span>Product Catalogue</span></div>
        <div><ShieldCheck /><span>Stock Management</span></div>
        <div><Headphones /><span>Order History</span></div>
      </section>

      <section className="products-section">
        <div className="section-heading">
          <div>
            <span className="eyebrow">HANDPICKED FOR YOU</span>
            <h2>Featured Products</h2>
          </div>
          <a href="/products">View All <ArrowRight size={16} /></a>
        </div>

        {error && <p role="alert">{error}</p>}{loading && <p>Loading products…</p>}
        <div className="product-grid">
          {products.slice(0,4).map((product) => (
            <article className="product-card" key={product.id}>
              <div className="product-image">
                
                <img src={product.image} alt={product.name} />
              </div>

              <div className="product-info">
                <span className="product-category">{product.description}</span>
                <h3>{product.name}</h3>
                <div className="product-prices">
                  <strong>Rs. {product.price.toLocaleString()}</strong>
                  
                </div>
                <button className="add-cart-btn" disabled={!product.stockQuantity} onClick={()=>addToCart(product)}>
                  Add to Cart
                </button>
              </div>
            </article>
          ))}
        </div>
      </section>
    </main>
  );
}

export default Home;
