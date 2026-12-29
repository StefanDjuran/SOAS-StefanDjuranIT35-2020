import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Alert from '../components/Alert.jsx';
import BalanceTable from '../components/BalanceTable.jsx';

export default function MyAccount() {
  const [account, setAccount] = useState(null);
  const [wallet, setWallet] = useState(null);
  const [error, setError] = useState('');

  async function load() {
    setError('');
    try {
      const [a, w] = await Promise.all([api('/bank-account/me'), api('/crypto-wallet/me')]);
      setAccount(a);
      setWallet(w);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => { load(); }, []);

  return (
    <div className="card">
      <div className="row-between">
        <h2>Moj racun</h2>
        <button className="btn btn-light" onClick={load}>Osvezi</button>
      </div>
      <Alert>{error}</Alert>
      <div className="grid-2">
        <BalanceTable title="Bankovni racun (fiat)" account={account} />
        <BalanceTable title="Crypto novcanik" account={wallet} />
      </div>
    </div>
  );
}
