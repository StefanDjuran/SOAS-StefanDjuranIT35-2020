import { useEffect, useState } from 'react';
import { api, CRYPTO } from '../api.js';
import Alert from '../components/Alert.jsx';
import BalanceTable from '../components/BalanceTable.jsx';

export default function Trade() {
  const [account, setAccount] = useState(null);
  const [wallet, setWallet] = useState(null);
  const [fiatList, setFiatList] = useState(['EUR', 'USD', 'RSD']);
  const [from, setFrom] = useState('EUR');
  const [to, setTo] = useState('BTC');
  const [quantity, setQuantity] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function loadBalances() {
    try {
      const [a, w] = await Promise.all([api('/bank-account/me'), api('/crypto-wallet/me')]);
      setAccount(a);
      setWallet(w);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadBalances();
    api('/currency-exchange/currencies').then(setFiatList).catch(() => {});
  }, []);

  const fromOptions = [
    ...(wallet ? Object.keys(wallet.balances) : []),
    ...(account ? Object.keys(account.balances) : []),
  ];
  const toOptions = [...CRYPTO, ...fiatList];

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setResult(null);
    setLoading(true);
    try {
      const res = await api(`/trade-service?from=${from}&to=${to}&quantity=${quantity}`);
      setResult(res);
      await loadBalances();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="card">
      <h2>Trade - razmena fiat i crypto valuta</h2>
      <div className="grid-3">
        <form onSubmit={handleSubmit} className="form">
          <label>Dajem valutu
            <select value={from} onChange={(e) => setFrom(e.target.value)}>
              {[...new Set(fromOptions)].map((c) => <option key={c}>{c}</option>)}
            </select>
          </label>
          <label>Kolicina
            <input type="number" min="0" step="any" value={quantity} onChange={(e) => setQuantity(e.target.value)} required />
          </label>
          <label>Dobijam valutu
            <select value={to} onChange={(e) => setTo(e.target.value)}>
              {[...new Set(toOptions)].map((c) => <option key={c} value={c}>{c}{CRYPTO.includes(c) ? ' (crypto)' : ''}</option>)}
            </select>
          </label>
          <button className="btn" disabled={loading}>{loading ? 'Razmena...' : 'Razmeni'}</button>
          <Alert>{error}</Alert>
          {result && <Alert type="success">{result.message}</Alert>}
        </form>
        <BalanceTable title="Bankovni racun" account={result?.bankAccount || account} highlight={result?.bankAccount ? [from, to] : []} />
        <BalanceTable title="Crypto novcanik" account={result?.cryptoWallet || wallet} highlight={result?.cryptoWallet ? [from, to] : []} />
      </div>
    </div>
  );
}
