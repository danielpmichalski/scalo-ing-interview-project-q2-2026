const BASE = '/api/templates';

async function request(path, options = {}) {
  const response = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (!response.ok) {
    throw new Error(`API error ${response.status}: ${await response.text()}`);
  }
  if (response.status === 204) return undefined;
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
