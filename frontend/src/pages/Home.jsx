import { Link } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

export default function Home() {
  const { user } = useAuth();
  const role = user?.role;

  const tiles = [
    { to: '/currency-exchange', title: 'Kursna lista', text: 'Kursevi fiat valuta (EUR, USD, RSD...)', show: true },
    { to: '/crypto-exchange', title: 'Crypto kursevi', text: 'Kursevi crypto valuta (BTC, ETH...)', show: true },
    { to: '/my-account', title: 'Moj racun', text: 'Bankovni racun i crypto novcanik', show: role === 'USER' },
    { to: '/currency-conversion', title: 'Razmena valuta', text: 'Razmena fiat valuta na racunu', show: role === 'USER' },
    { to: '/trade', title: 'Trade', text: 'Kupovina i prodaja crypto valuta', show: role === 'USER' },
    { to: '/bank-accounts', title: 'Bankovni racuni', text: 'Pregled, dodavanje i izmena racuna', show: role === 'ADMIN' },
    { to: '/crypto-wallets', title: 'Crypto novcanici', text: 'Pregled, dodavanje i izmena novcanika', show: role === 'ADMIN' },
    { to: '/users', title: 'Korisnici', text: 'Upravljanje korisnicima sistema', show: role === 'OWNER' || role === 'ADMIN' },
  ];

  return (
    <div>
      <div className="hero">
        <h1>Aplikacija za razmenu fiat i crypto valuta</h1>
        <p>
          {user
            ? <>Prijavljeni ste kao <b>{user.email}</b> ({user.role}).</>
            : <>Kursne liste su dostupne svima. Za ostale funkcionalnosti se <Link to="/login">prijavite</Link>.</>}
        </p>
      </div>
      <div className="tiles">
        {tiles.filter((t) => t.show).map((t) => (
          <Link key={t.to} to={t.to} className="tile">
            <h3>{t.title}</h3>
            <p>{t.text}</p>
          </Link>
        ))}
      </div>
    </div>
  );
}
