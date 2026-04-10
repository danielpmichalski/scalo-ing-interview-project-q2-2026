const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';
const BASE = `${API_BASE}/api/templates`;

async function request(path, options = {}) {
  const headers = options.body ? { 'Content-Type': 'application/json' } : {};
  const response = await fetch(path, { headers, ...options });
  if (!response.ok) {
    throw new Error(`API error ${response.status}: ${await response.text()}`);
  }
  if (!response.headers.get('content-type')?.includes('application/json')) return undefined;
  return response.json();
}

export function fetchAll() {
  return request(BASE);
}

export function fetchOne(id) {
  return request(`${BASE}/${id}`);
}

export function create(dto) {
  return request(BASE, { method: 'POST', body: JSON.stringify(dto) });
}

export function update(id, dto) {
  return request(`${BASE}/${id}`, { method: 'PUT', body: JSON.stringify(dto) });
}

export function remove(id) {
  return request(`${BASE}/${id}`, { method: 'DELETE' });
}

export function sendPriceSignal(itemType, price) {
  return request(`${API_BASE}/api/new-price`, {
    method: 'POST',
    body: JSON.stringify({ itemType, price }),
  });
}
