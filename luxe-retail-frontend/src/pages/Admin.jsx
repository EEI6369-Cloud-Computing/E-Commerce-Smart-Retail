import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import AdminProducts from '../components/admin/AdminProducts';
import AdminCategories from '../components/admin/AdminCategories';
import AdminOrders from '../components/admin/AdminOrders';
import AdminUsers from '../components/admin/AdminUsers';

const TABS = [
  ['products', 'Products and stock', AdminProducts],
  ['categories', 'Categories', AdminCategories],
  ['orders', 'Customer orders', AdminOrders],
  ['users', 'Users', AdminUsers],
];

export default function Admin() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [tab, setTab] = useState('products');
  const Current = TABS.find(([key]) => key === tab)[2];

  const leave = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="admin">
      <aside className="sidebar">
        <div className="brand">LuxeRetail <small>Back office</small></div>
        <nav>
          {TABS.map(([key, label]) => (
            <button key={key} className={tab === key ? 'active' : ''} onClick={() => setTab(key)}>{label}</button>
          ))}
        </nav>
        <div className="sidebar-foot">
          <span>{user.fullName}</span>
          <button className="linkish" onClick={leave}>Log out</button>
        </div>
      </aside>
      <main className="admin-main"><Current /></main>
    </div>
  );
}
