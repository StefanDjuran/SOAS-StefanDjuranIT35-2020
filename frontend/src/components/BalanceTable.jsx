export default function BalanceTable({ title, account, highlight }) {
  if (!account) return null;
  const entries = Object.entries(account.balances || {});
  return (
    <div className="balance">
      {title && <h3>{title}</h3>}
      <p className="muted">{account.email}</p>
      <table>
        <thead>
          <tr><th>Valuta</th><th className="num">Kolicina</th></tr>
        </thead>
        <tbody>
          {entries.length === 0 && (
            <tr><td colSpan="2" className="muted">Nema sredstava</td></tr>
          )}
          {entries.map(([currency, amount]) => (
            <tr key={currency} className={highlight?.includes(currency) ? 'highlight' : ''}>
              <td><b>{currency}</b></td>
              <td className="num">{String(amount)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
