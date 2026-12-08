import { ArrowRight, Zap, Truck, ShieldCheck, Headphones } from "lucide-react";

const products = [
  {
    id: 1,
    name: "Wireless Headphones",
    category: "Audio",
    price: 12500,
    oldPrice: 15900,
    image: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600",
    badge: "BEST SELLER"
  },
  {
    id: 2,
    name: "Smart Watch",
    category: "Wearables",
    price: 18900,
    oldPrice: 22900,
    image: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600",
    badge: "SALE"
  },
  {
    id: 3,
    name: "Premium Camera",
    category: "Photography",
    price: 45900,
    oldPrice: 52900,
    image: "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=600",
    badge: "POPULAR"
  },
  {
    id: 4,
    name: "Modern Laptop",
    category: "Computers",
    price: 125000,
    oldPrice: 139000,
    image: "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=600",
    badge: "NEW"
  }
];

function Home() {
  return (
    <main>
      <section className="hero">
        <div className="hero-content">
          <span className="hero-tag">
            <Zap size={16} /> 24-HOUR GLOBAL FLASH SALE
          </span>

          <h1>Technology.<br />Redefined.</h1>

          <p>
            Discover premium electronics at exceptional prices.
            Your next favourite gadget is waiting.
          </p>

          <a href="/products" className="primary-btn">
            Shop Now <ArrowRight size={18} />
          </a>
        </div>

        <div className="hero-decoration">
          <span>UP TO</span>
          <strong>40%</strong>
          <span>OFF SELECTED ITEMS</span>
        </div>
      </section>

      <section className="benefits">
        <div><Truck /><span>Fast Delivery</span></div>
        <div><ShieldCheck /><span>Secure Shopping</span></div>
        <div><Headphones /><span>Customer Support</span></div>
      </section>

      <section className="products-section">
        <div className="section-heading">
          <div>
            <span className="eyebrow">HANDPICKED FOR YOU</span>
            <h2>Featured Products</h2>
          </div>
          <a href="/products">View All <ArrowRight size={16} /></a>
        </div>

        <div className="product-grid">
          {products.map((product) => (
            <article className="product-card" key={product.id}>
              <div className="product-image">
                <span className="product-badge">{product.badge}</span>
                <img src={product.image} alt={product.name} />
              </div>

              <div className="product-info">
                <span className="product-category">{product.category}</span>
                <h3>{product.name}</h3>
                <div className="product-prices">
                  <strong>Rs. {product.price.toLocaleString()}</strong>
                  <del>Rs. {product.oldPrice.toLocaleString()}</del>
                </div>
                <button className="add-cart-btn">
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
