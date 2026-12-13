import { Link } from "react-router-dom";
import { ShoppingCart, Search, User, Menu } from "lucide-react";
import { useCart } from "../context/CartContext";

function Navbar() {
    const { cartCount } = useCart();
  return (
    <header className="navbar">
      <div className="nav-container">
        <Link to="/" className="logo">
          LUXE<span>RETAIL</span>
        </Link>

        <nav className="nav-links">
          <Link to="/">Home</Link>
          <Link to="/products">Products</Link>
          <Link to="/orders">Order History</Link>
        </nav>

        <div className="nav-actions">
          <button aria-label="Search">
            <Search size={20} />
          </button>

          <Link to="/cart" className="cart-link" aria-label="Shopping cart">
            <ShoppingCart size={21} />
            <span>Cart</span>
            {cartCount > 0 && (
            <span className="cart-count">{cartCount}</span>
            )}
          </Link>

          <Link to="/admin" aria-label="Admin dashboard">
            <User size={21} />
          </Link>
        </div>

        <button className="mobile-menu" aria-label="Menu">
          <Menu size={23} />
        </button>
      </div>
    </header>
  );
}

export default Navbar;
