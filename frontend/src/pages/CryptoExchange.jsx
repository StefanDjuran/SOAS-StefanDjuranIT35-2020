import { useState } from 'react';
import { api, CRYPTO, CRYPTO_FIAT } from '../api.js';
import Alert from '../components/Alert.jsx';

const OPTIONS = [...CRYPTO, ...CRYPTO_FIAT];

export default function CryptoExchange() {
  const [from, setFrom] = useState('BTC');
  const [to, setTo] = useState('EUR');
  const [amount, setAmount] = useState('1');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setResult(null);
    try {
      setResult(await api(`/crypto-exchange?from=${from}&to=${to}`));
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="card">
      <h2>Kursevi crypto valuta</h2>
      <form onSubmit={handleSubmit} className="form inline">
        <label>Iz valute
          <select value={from} onChange={(e) => setFrom(e.target.value)}>
            {OPTIONS.map((c) => <option key={c}>{c}</option>)}
          </select>
        </label>
        <label>U valutu
          <select value={to} onChange={(e) => setTo(e.target.value)}>
            {OPTIONS.map((c) => <option key={c}>{c}</option>)}
          </select>
        </label>
        <label>Iznos (za preracun)
          <input type="number" min="0" step="any" value={amount} onChange={(e) => setAmount(e.target.value)} />
        </label>
        <button className="btn">Prikazi kurs</button>
      </form>
      <Alert>{error}</Alert>
      {result && (
        <div className="result">
          <p className="big">1 {result.from} = {String(result.conversionMultiple)} {result.to}</p>
          {amount && (
            <p>{amount} {result.from} = <b>{(Number(amount) * Number(result.conversionMultiple)).toPrecision(8)} {result.to}</b></p>
          )}
        </div>
      )}
    </div>
  );
}
