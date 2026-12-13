import { ShoppingCart } from "lucide-react";
import { useCart } from "../context/CartContext";
import { useProducts } from "../context/ProductContext";
import { useState } from "react";

function Products() {
  const { addToCart } = useCart();
  const { products, error, loading, refreshProducts } = useProducts();

  const [message, setMessage] = useState("");

  const handleAddToCart = (product) => {
    if (!addToCart(product)) return;
    setMessage(`${product.name} added to cart!`);
  };

  return (
    <main className="products-page">
      <section className="products-page-heading">
        <div>
          <span className="eyebrow">EXPLORE OUR COLLECTION</span>
          <h1>All Products</h1>
          <p>Discover quality technology for your everyday life.</p>
        </div>
      </section>

      <section className="products-page-content">
        <div className="products-toolbar">
          <span>{products.length} Products</span>
          <button className="filter-btn" onClick={refreshProducts}>Refresh Products</button>
        </div>

        {message && (
          <p className="cart-message">
            ✓ {message}
          </p>
        )}

        {error && <p role="alert">{error}</p>}{loading && <p>Loading products…</p>}
        <div className="product-grid">
          {products.map((product) => (
            <article className="product-card" key={product.id}>
              <div className="product-image">
                <img src={product.image} alt={product.name} />
              </div>

              <div className="product-info">
                <span className="product-category">
                  {product.description}
                </span>

                <h3>{product.name}</h3><p>Stock: {product.stockQuantity}</p>

                <div className="product-prices">
                  <strong>
                    Rs. {product.price.toLocaleString()}
                  </strong>

                </div>

                <button
                  className="add-cart-btn"
                  disabled={!product.stockQuantity}
                  onClick={() => handleAddToCart(product)}
                >
                  <ShoppingCart size={16} />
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

export default Products;
