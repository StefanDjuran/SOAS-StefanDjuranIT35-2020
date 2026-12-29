const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8765';

export async function api(path, { method = 'GET', body, token } = {}) {
  const headers = { 'X-Requested-With': 'XMLHttpRequest' };
  const auth = token ?? sessionStorage.getItem('authToken');
  if (auth) headers.Authorization = 'Basic ' + auth;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let response;
  try {
    response = await fetch(BASE_URL + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error('Server nije dostupan - proverite da li je API Gateway pokrenut (localhost:8765)');
  }

  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }
  if (!response.ok) {
    const message = data && data.message ? data.message : `Greska ${response.status}`;
    throw new Error(message);
  }
  return data;
}

export const CRYPTO = ['BTC', 'ETH', 'USDT', 'BNB', 'SOL', 'XRP', 'ADA', 'DOGE', 'LTC', 'DOT'];
export const CRYPTO_FIAT = ['USD', 'EUR'];
