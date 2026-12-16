import { useCallback, useEffect, useState } from 'react';
import { api } from '../../api/client';
import { useAuth } from '../../context/AuthContext';

export default function AdminUsers() {
  const { user: me } = useAuth();
  const [users, setUsers] = useState([]);
  const [error, setError] = useState('');

  const load = useCallback(() => api.users().then(setUsers).catch((e) => setError(e.message)), []);
  useEffect(() => { load(); }, [load]);

  const run = async (action) => {
    setError('');
    try { await action(); load(); } catch (err) { setError(err.message); }
  };

  return (
    <section>
      <h1>Users</h1>
      {error && <p className="error" role="alert">{error}</p>}
      <div className="scroll">
        <table className="table">
          <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead>
          <tbody>
            {users.map((u) => {
              const isMe = u.id === me.id;
              return (
                <tr key={u.id}>
                  <td>{u.fullName}{isMe && <span className="muted small"> (you)</span>}</td>
                  <td>{u.email}</td>
                  <td>
                    <select value={u.role} disabled={isMe} onChange={(e) => run(() => api.setUserRole(u.id, e.target.value))}>
                      <option value="CUSTOMER">Customer</option>
                      <option value="SUPER_ADMIN">Super Admin</option>
                    </select>
                  </td>
                  <td>
                    <span className={`badge ${u.status === 'ACTIVE' ? 'confirmed' : 'low'}`}>{u.status}</span>{' '}
                    {!isMe && (
                      <button className="linkish" onClick={() => run(() => api.setUserStatus(u.id, u.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'))}>
                        {u.status === 'ACTIVE' ? 'Disable' : 'Enable'}
                      </button>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </section>
  );
}
