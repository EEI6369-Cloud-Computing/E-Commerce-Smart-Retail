import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();
  if (isAdmin) return null;   // the admin area has its own sidebar

  const leave = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="topbar">
      <Link to="/" className="brand">LuxeRetail</Link>
      <nav>
        <NavLink to="/" end>Shop</NavLink>
        {user && <NavLink to="/cart">Cart</NavLink>}
        {user && <NavLink to="/orders">My orders</NavLink>}
        {user && <NavLink to="/profile">Profile</NavLink>}
        {!user && <NavLink to="/login">Log in</NavLink>}
        {!user && <Link to="/register" className="btn small">Create account</Link>}
        {user && <button className="linkish" onClick={leave}>Log out ({user.fullName})</button>}
      </nav>
    </header>
  );
}
