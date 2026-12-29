import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Alert from '../components/Alert.jsx';
import BalanceTable from '../components/BalanceTable.jsx';

export default function CurrencyConversion() {
  const [account, setAccount] = useState(null);
  const [currencies, setCurrencies] = useState([]);
  const [from, setFrom] = useState('EUR');
  const [to, setTo] = useState('RSD');
  const [quantity, setQuantity] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api('/bank-account/me').then(setAccount).catch((e) => setError(e.message));
    api('/currency-exchange/currencies').then(setCurrencies).catch(() => setCurrencies(['EUR', 'USD', 'RSD']));
  }, []);

  const ownCurrencies = account ? Object.keys(account.balances) : ['EUR'];

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setResult(null);
    setLoading(true);
    try {
      const res = await api(`/currency-conversion?from=${from}&to=${to}&quantity=${quantity}`);
      setResult(res);
      setAccount(res.bankAccount);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="card">
      <h2>Razmena fiat valuta</h2>
      <div className="grid-2">
        <form onSubmit={handleSubmit} className="form">
          <label>Dajem valutu (sa mog racuna)
            <select value={from} onChange={(e) => setFrom(e.target.value)}>
              {ownCurrencies.map((c) => <option key={c}>{c}</option>)}
            </select>
          </label>
          <label>Kolicina
            <input type="number" min="0.01" step="0.01" value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
          </label>
          <label>Dobijam valutu
            <select value={to} onChange={(e) => setTo(e.target.value)}>
              {currencies.map((c) => <option key={c}>{c}</option>)}
            </select>
          </label>
          <button className="btn" disabled={loading}>{loading ? 'Razmena...' : 'Razmeni'}</button>
          <Alert>{error}</Alert>
          {result && <Alert type="success">{result.message}</Alert>}
        </form>
        <BalanceTable title="Stanje bankovnog racuna" account={account} highlight={result ? [result.from, result.to] : []} />
      </div>
    </div>
  );
}
