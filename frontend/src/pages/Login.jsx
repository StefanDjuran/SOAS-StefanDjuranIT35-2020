import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth.jsx';
import Alert from '../components/Alert.jsx';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email, password);
      navigate(location.state?.from || '/', { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="card narrow">
      <h2>Prijava</h2>
      <form onSubmit={handleSubmit} className="form">
        <label>Email
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoFocus />
        </label>
        <label>Lozinka
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </label>
        <button className="btn" disabled={loading}>{loading ? 'Prijava...' : 'Prijavi se'}</button>
      </form>
      <Alert>{error}</Alert>
      <details className="hint">
        <summary>Test nalozi</summary>
        <ul>
          <li>owner@soas.com / owner123 (OWNER)</li>
          <li>admin@soas.com / admin123 (ADMIN)</li>
          <li>user1@soas.com / user123 (USER)</li>
          <li>user2@soas.com / user123 (USER)</li>
        </ul>
      </details>
    </div>
  );
}
