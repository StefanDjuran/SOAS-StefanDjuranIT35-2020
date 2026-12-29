import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

export default function ProtectedRoute({ roles, children }) {
  const { user } = useAuth();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  if (roles && !roles.includes(user.role)) {
    return (
      <div className="card">
        <h2>Nemate pristup</h2>
        <p>Korisnik sa ulogom <b>{user.role}</b> nema pristup ovoj stranici.</p>
      </div>
    );
  }
  return children;
}
