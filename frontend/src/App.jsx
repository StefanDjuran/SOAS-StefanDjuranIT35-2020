import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import Home from './pages/Home.jsx';
import Login from './pages/Login.jsx';
import CurrencyExchange from './pages/CurrencyExchange.jsx';
import CryptoExchange from './pages/CryptoExchange.jsx';
import CurrencyConversion from './pages/CurrencyConversion.jsx';
import Trade from './pages/Trade.jsx';
import MyAccount from './pages/MyAccount.jsx';
import AccountsAdmin from './pages/AccountsAdmin.jsx';
import Users from './pages/Users.jsx';

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />

          <Route path="/currency-exchange" element={<CurrencyExchange />} />
          <Route path="/crypto-exchange" element={<CryptoExchange />} />

          <Route path="/my-account" element={<ProtectedRoute roles={['USER']}><MyAccount /></ProtectedRoute>} />
          <Route path="/currency-conversion" element={<ProtectedRoute roles={['USER']}><CurrencyConversion /></ProtectedRoute>} />
          <Route path="/trade" element={<ProtectedRoute roles={['USER']}><Trade /></ProtectedRoute>} />

          <Route path="/bank-accounts" element={<ProtectedRoute roles={['ADMIN']}><AccountsAdmin kind="bank" /></ProtectedRoute>} />
          <Route path="/crypto-wallets" element={<ProtectedRoute roles={['ADMIN']}><AccountsAdmin kind="crypto" /></ProtectedRoute>} />

          <Route path="/users" element={<ProtectedRoute roles={['OWNER', 'ADMIN']}><Users /></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
