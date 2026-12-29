import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth.jsx';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const role = user?.role;

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <header className="navbar">
      <NavLink to="/" className="brand">SOAS Menjacnica</NavLink>
      <nav>
        <NavLink to="/currency-exchange">Kursna lista</NavLink>
        <NavLink to="/crypto-exchange">Crypto kursevi</NavLink>
        {role === 'USER' && (
          <>
            <NavLink to="/my-account">Moj racun</NavLink>
            <NavLink to="/currency-conversion">Razmena valuta</NavLink>
            <NavLink to="/trade">Trade</NavLink>
          </>
        )}
        {role === 'ADMIN' && (
          <>
            <NavLink to="/bank-accounts">Bankovni racuni</NavLink>
            <NavLink to="/crypto-wallets">Crypto novcanici</NavLink>
          </>
        )}
        {(role === 'OWNER' || role === 'ADMIN') && <NavLink to="/users">Korisnici</NavLink>}
      </nav>
      <div className="user-box">
        {user ? (
          <>
            <span className="user-info">{user.email} <span className={`badge badge-${role.toLowerCase()}`}>{role}</span></span>
            <button className="btn btn-light" onClick={handleLogout}>Odjava</button>
          </>
        ) : (
          <NavLink to="/login" className="btn btn-light">Prijava</NavLink>
        )}
      </div>
    </header>
  );
}
