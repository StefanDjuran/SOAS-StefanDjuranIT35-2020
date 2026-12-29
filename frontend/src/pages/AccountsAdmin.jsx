import { useEffect, useState } from 'react';
import { api, CRYPTO } from '../api.js';
import Alert from '../components/Alert.jsx';

const CONFIG = {
  bank: {
    title: 'Bankovni racuni',
    service: 'bank-account',
    path: '/bank-account',
    hint: 'Fiat valute - kod od 3 slova (EUR, USD, RSD...)',
    defaultCurrency: 'EUR',
  },
  crypto: {
    title: 'Crypto novcanici',
    service: 'crypto-wallet',
    path: '/crypto-wallet',
    hint: 'Podrzane crypto valute: ' + CRYPTO.join(', '),
    defaultCurrency: 'ETH',
  },
};

const toRows = (balances) => Object.entries(balances || {}).map(([currency, amount]) => ({ currency, amount: String(amount) }));
const toBalances = (rows) => Object.fromEntries(
  rows.filter((r) => r.currency.trim()).map((r) => [r.currency.trim().toUpperCase(), Number(r.amount || 0)])
);

export default function AccountsAdmin({ kind }) {
  const cfg = CONFIG[kind];
  const [items, setItems] = useState([]);
  const [search, setSearch] = useState('');
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  async function load() {
    setError('');
    try {
      setItems(await api(cfg.path));
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    setEditing(null);
    setSuccess('');
    load();
  }, [kind]);

  async function handleSearch(e) {
    e.preventDefault();
    setError('');
    if (!search.trim()) return load();
    try {
      setItems([await api(`${cfg.path}/${encodeURIComponent(search.trim())}`)]);
    } catch (err) {
      setItems([]);
      setError(err.message);
    }
  }

  async function handleSave(e) {
    e.preventDefault();
    setError('');
    setSuccess('');
    try {
      const balances = toBalances(editing.rows);
      if (editing.isNew) {
        await api(cfg.path, { method: 'POST', body: { email: editing.email, balances } });
        setSuccess(`Dodat je novi zapis za ${editing.email}`);
      } else {
        await api(`${cfg.path}/${encodeURIComponent(editing.email)}`, { method: 'PUT', body: { balances } });
        setSuccess(`Azurirano stanje za ${editing.email}`);
      }
      setEditing(null);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  function updateRow(index, field, value) {
    const rows = editing.rows.map((r, i) => (i === index ? { ...r, [field]: value } : r));
    setEditing({ ...editing, rows });
  }

  return (
    <div className="card">
      <div className="row-between">
        <h2>{cfg.title}</h2>
        <button className="btn" onClick={() => setEditing({ email: '', rows: [{ currency: cfg.defaultCurrency, amount: '0' }], isNew: true })}>
          + Dodaj
        </button>
      </div>

      <form onSubmit={handleSearch} className="form inline">
        <label>Pretraga po email-u
          <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="user1@soas.com" />
        </label>
        <button className="btn btn-light">Trazi</button>
        <button type="button" className="btn btn-light" onClick={() => { setSearch(''); load(); }}>Prikazi sve</button>
      </form>

      <Alert>{error}</Alert>
      <Alert type="success">{success}</Alert>

      {editing && (
        <form onSubmit={handleSave} className="form editor">
          <h3>{editing.isNew ? 'Novi zapis' : `Izmena: ${editing.email}`}</h3>
          {editing.isNew && (
            <label>Email korisnika (mora postojati u users-service-u i imati ulogu USER)
              <input type="email" value={editing.email} onChange={(e) => setEditing({ ...editing, email: e.target.value })} required />
            </label>
          )}
          {editing.rows.map((row, i) => (
            <div key={i} className="form inline">
              <label>Valuta
                <input value={row.currency} onChange={(e) => updateRow(i, 'currency', e.target.value)} required />
              </label>
              <label>Kolicina
                <input type="number" min="0" step="any" value={row.amount} onChange={(e) => updateRow(i, 'amount', e.target.value)} required />
              </label>
              <button type="button" className="btn btn-danger" onClick={() => setEditing({ ...editing, rows: editing.rows.filter((_, j) => j !== i) })}>
                Ukloni
              </button>
            </div>
          ))}
          <div className="form inline">
            <button type="button" className="btn btn-light" onClick={() => setEditing({ ...editing, rows: [...editing.rows, { currency: '', amount: '0' }] })}>
              + Valuta
            </button>
            <button className="btn">Sacuvaj</button>
            <button type="button" className="btn btn-light" onClick={() => setEditing(null)}>Otkazi</button>
          </div>
        </form>
      )}

      <table>
        <thead>
          <tr><th>ID</th><th>Email</th><th>Stanje</th><th></th></tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr key={item.email}>
              <td>{item.id}</td>
              <td>{item.email}</td>
              <td>
                {Object.entries(item.balances).map(([c, a]) => (
                  <span key={c} className="chip">{c}: {String(a)}</span>
                ))}
              </td>
              <td className="num">
                <button className="btn btn-light" onClick={() => setEditing({ email: item.email, rows: toRows(item.balances), isNew: false })}>
                  Izmeni
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
