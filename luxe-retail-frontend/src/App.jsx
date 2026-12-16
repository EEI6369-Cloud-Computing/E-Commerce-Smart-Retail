import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import Login from './pages/Login';
import Register from './pages/Register';
import Products from './pages/Products';
import ProductDetails from './pages/ProductDetails';
import Cart from './pages/Cart';
import Checkout from './pages/Checkout';
import MyOrders from './pages/MyOrders';
import Profile from './pages/Profile';
import Admin from './pages/Admin';
import './App.css';

const customer = (page, guest = false) => (
  <ProtectedRoute role="CUSTOMER" allowGuest={guest}>{page}</ProtectedRoute>
);

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Navbar />
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Customer area (browsing is open to visitors, the rest needs a customer login) */}
          <Route path="/" element={<main className="page">{customer(<Products />, true)}</main>} />
          <Route path="/products/:id" element={<main className="page">{customer(<ProductDetails />, true)}</main>} />
          <Route path="/cart" element={<main className="page">{customer(<Cart />)}</main>} />
          <Route path="/checkout" element={<main className="page">{customer(<Checkout />)}</main>} />
          <Route path="/orders" element={<main className="page">{customer(<MyOrders />)}</main>} />
          <Route path="/profile" element={<main className="page">{customer(<Profile />)}</main>} />

          {/* Super Admin area */}
          <Route path="/admin" element={<ProtectedRoute role="SUPER_ADMIN"><Admin /></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
