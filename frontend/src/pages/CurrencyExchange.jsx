import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Alert from '../components/Alert.jsx';

export default function CurrencyExchange() {
  const [currencies, setCurrencies] = useState(['EUR', 'USD', 'RSD']);
  const [from, setFrom] = useState('EUR');
  const [to, setTo] = useState('RSD');
  const [amount, setAmount] = useState('1');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('/currency-exchange/currencies').then(setCurrencies).catch((e) => setError(e.message));
  }, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setResult(null);
    try {
      setResult(await api(`/currency-exchange?from=${from}&to=${to}`));
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="card">
      <h2>Kursna lista fiat valuta</h2>
      <form onSubmit={handleSubmit} className="form inline">
        <label>Iz valute
          <select value={from} onChange={(e) => setFrom(e.target.value)}>
            {currencies.map((c) => <option key={c}>{c}</option>)}
          </select>
        </label>
        <label>U valutu
          <select value={to} onChange={(e) => setTo(e.target.value)}>
            {currencies.map((c) => <option key={c}>{c}</option>)}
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
            <p>{amount} {result.from} = <b>{(Number(amount) * Number(result.conversionMultiple)).toFixed(2)} {result.to}</b></p>
          )}
        </div>
      )}
    </div>
  );
}
