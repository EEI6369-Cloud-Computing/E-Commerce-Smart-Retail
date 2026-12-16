import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// role: only this role may open the page.  allowGuest: visitors who are not logged in may open it too.
export default function ProtectedRoute({ role, allowGuest, children }) {
  const { user } = useAuth();
  if (!user) return allowGuest ? children : <Navigate to="/login" replace />;
  if (role && user.role !== role) {
    return <Navigate to={user.role === 'SUPER_ADMIN' ? '/admin' : '/'} replace />;
  }
  return children;
}
