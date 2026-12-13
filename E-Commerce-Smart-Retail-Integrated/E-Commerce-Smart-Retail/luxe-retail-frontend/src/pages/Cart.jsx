import { Link } from "react-router-dom";
import { useCart } from "../context/CartContext";
import {
  Trash2,
  Plus,
  Minus,
  ShoppingBag,
  ArrowRight
} from "lucide-react";

function Cart() {
  const {
    cartItems,
    removeFromCart,
    updateQuantity,
    cartTotal
  } = useCart();

  if (cartItems.length === 0) {
    return (
      <main className="cart-page">
        <div className="empty-cart">
          <ShoppingBag size={65} />
          <h1>Your cart is empty</h1>
          <p>You haven't added any products to your cart yet.</p>
          <Link to="/products" className="primary-btn">
            Continue Shopping <ArrowRight size={18} />
          </Link>
        </div>
      </main>
    );
  }

  return (
    <main className="cart-page">
      <div className="cart-heading">
        <span className="eyebrow">YOUR SHOPPING BAG</span>
        <h1>Shopping Cart</h1>
        <p>{cartItems.length} different product(s) in your cart</p>
      </div>

      <div className="cart-layout">
        <section className="cart-items">
          {cartItems.map((item) => (
            <article className="cart-item" key={item.id}>
              <img src={item.image} alt={item.name} />

              <div className="cart-item-details">
                <span>{item.description}</span>
                <h3>{item.name}</h3>
                <strong>
                  Rs. {item.price.toLocaleString()}
                </strong>

                <div className="quantity-control">
                  <button
                    onClick={() =>
                      updateQuantity(item.id, item.quantity - 1)
                    }
                    disabled={item.quantity === 1}
                    aria-label="Decrease quantity"
                  >
                    <Minus size={15} />
                  </button>

                  <span>{item.quantity}</span>

                  <button
                    onClick={() =>
                      updateQuantity(item.id, item.quantity + 1)
                    }
                    disabled={item.quantity >= item.stockQuantity}
                    aria-label="Increase quantity"
                  >
                    <Plus size={15} />
                  </button>
                </div>
              </div>

              <div className="cart-item-right">
                <strong>
                  Rs. {(item.price * item.quantity).toLocaleString()}
                </strong>

                <button
                  className="remove-btn"
                  onClick={() => removeFromCart(item.id)}
                  aria-label={`Remove ${item.name}`}
                >
                  <Trash2 size={18} />
                  Remove
                </button>
              </div>
            </article>
          ))}
        </section>

        <aside className="cart-summary">
          <h2>Order Summary</h2>

          <div className="summary-row">
            <span>Subtotal</span>
            <strong>Rs. {cartTotal.toLocaleString()}</strong>
          </div>

          <div className="summary-row">
            <span>Delivery</span>
            <strong>Not supported by current API</strong>
          </div>

          <div className="summary-total">
            <span>Total</span>
            <strong>Rs. {cartTotal.toLocaleString()}</strong>
          </div>

          <Link to="/checkout" className="checkout-btn">
            Proceed to Checkout <ArrowRight size={18} />
          </Link>

          <Link to="/products" className="continue-shopping">
            Continue Shopping
          </Link>
        </aside>
      </div>
    </main>
  );
}

export default Cart;
