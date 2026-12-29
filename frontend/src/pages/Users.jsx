import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import Alert from '../components/Alert.jsx';

const EMPTY = { id: null, email: '', password: '', role: 'USER' };

export default function Users() {
  const { user } = useAuth();
  const isOwner = user.role === 'OWNER';
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const roleOptions = isOwner ? ['USER', 'ADMIN'] : ['USER'];

  async function load() {
    setError('');
    try {
      setUsers(await api('/users'));
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => { load(); }, []);

  function canEdit(u) {
    return isOwner || u.role === 'USER';
  }

  async function handleSave(e) {
    e.preventDefault();
    setError('');
    setSuccess('');
    try {
      if (form.id == null) {
        const created = await api('/users', { method: 'POST', body: { email: form.email, password: form.password, role: form.role } });
        setSuccess(`Korisnik ${created.email} je dodat` + (created.role === 'USER' ? ' (automatski su kreirani bankovni racun sa 0 EUR i novcanik sa 0 ETH)' : ''));
      } else {
        const body = { email: form.email, role: form.role };
        if (form.password) body.password = form.password;
        await api(`/users/${form.id}`, { method: 'PUT', body });
        setSuccess(`Korisnik ${form.email} je azuriran`);
      }
      setForm(null);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDelete(u) {
    if (!window.confirm(`Da li sigurno zelite da obrisete korisnika ${u.email}?`)) return;
    setError('');
    setSuccess('');
    try {
      const res = await api(`/users/${u.id}`, { method: 'DELETE' });
      setSuccess(res.message);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="card">
      <div className="row-between">
        <h2>Korisnici</h2>
        <button className="btn" onClick={() => setForm({ ...EMPTY })}>+ Dodaj korisnika</button>
      </div>

      <Alert>{error}</Alert>
      <Alert type="success">{success}</Alert>

      {form && (
        <form onSubmit={handleSave} className="form editor">
          <h3>{form.id == null ? 'Novi korisnik' : `Izmena korisnika #${form.id}`}</h3>
          <div className="form inline">
            <label>Email
              <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
            </label>
            <label>{form.id == null ? 'Lozinka' : 'Nova lozinka (opciono)'}
              <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required={form.id == null} />
            </label>
            <label>Uloga
              <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })} disabled={form.role === 'OWNER'}>
                {form.role === 'OWNER' && <option>OWNER</option>}
                {roleOptions.map((r) => <option key={r}>{r}</option>)}
              </select>
            </label>
          </div>
          <div className="form inline">
            <button className="btn">Sacuvaj</button>
            <button type="button" className="btn btn-light" onClick={() => setForm(null)}>Otkazi</button>
          </div>
        </form>
      )}

      <table>
        <thead>
          <tr><th>ID</th><th>Email</th><th>Uloga</th><th></th></tr>
        </thead>
        <tbody>
          {users.map((u) => (
            <tr key={u.id}>
              <td>{u.id}</td>
              <td>{u.email}</td>
              <td><span className={`badge badge-${u.role.toLowerCase()}`}>{u.role}</span></td>
              <td className="num actions">
                {canEdit(u) && (
                  <button className="btn btn-light" onClick={() => setForm({ id: u.id, email: u.email, password: '', role: u.role })}>Izmeni</button>
                )}
                {isOwner && u.role !== 'OWNER' && (
                  <button className="btn btn-danger" onClick={() => handleDelete(u)}>Obrisi</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
