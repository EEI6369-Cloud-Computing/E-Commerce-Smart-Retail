import { ShoppingCart, SlidersHorizontal } from "lucide-react";
import { useCart } from "../context/CartContext";
import { useProducts } from "../context/ProductContext";
import { useState } from "react";

function Products() {
  const { addToCart } = useCart();
  const { products } = useProducts();

  const [message, setMessage] = useState("");

  const handleAddToCart = (product) => {
    addToCart(product);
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
          <button className="filter-btn">
            <SlidersHorizontal size={17} />
            Filter Products
          </button>
        </div>

        {message && (
          <p className="cart-message">
            ✓ {message}
          </p>
        )}

        <div className="product-grid">
          {products.map((product) => (
            <article className="product-card" key={product.id}>
              <div className="product-image">
                <img src={product.image} alt={product.name} />
              </div>

              <div className="product-info">
                <span className="product-category">
                  {product.category}
                </span>

                <h3>{product.name}</h3>

                <div className="product-prices">
                  <strong>
                    Rs. {product.price.toLocaleString()}
                  </strong>

                  {product.oldPrice > product.price && (
                    <del>
                      Rs. {product.oldPrice.toLocaleString()}
                    </del>
                  )}
                </div>

                <button
                  className="add-cart-btn"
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
