import type {
  Aircraft,
  AircraftModel,
  AircraftModelPayload,
  AircraftPayload,
  AircraftStatus,
  AircraftType,
  Airline,
  AirlinePayload,
  CharterRequest,
  CharterRequestPayload,
  CharterStatus,
  FleetSummary,
  LoginPayload,
  Manufacturer,
  ManufacturerPayload,
  RegisterPayload,
  User,
} from '../types';

const API_BASE = '/api';

export class ApiError extends Error {
  status: number;
  fieldErrors: Record<string, string>;

  constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

function readCookie(name: string): string | null {
  const match = document.cookie
    .split('; ')
    .find((row) => row.startsWith(`${name}=`));
  return match ? decodeURIComponent(match.split('=').slice(1).join('=')) : null;
}

async function ensureCsrfCookie(): Promise<string | null> {
  const existing = readCookie('XSRF-TOKEN');
  if (existing) {
    return existing;
  }
  await fetch(`${API_BASE}/auth/csrf`, { credentials: 'include' });
  return readCookie('XSRF-TOKEN');
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const method = (init?.method ?? 'GET').toUpperCase();
  const headers = new Headers(init?.headers);
  if (!headers.has('Content-Type') && init?.body) {
    headers.set('Content-Type', 'application/json');
  }

  if (method !== 'GET' && method !== 'HEAD' && method !== 'OPTIONS') {
    const csrfToken = await ensureCsrfCookie();
    if (csrfToken) {
      headers.set('X-XSRF-TOKEN', csrfToken);
    }
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...init,
    headers,
    credentials: 'include',
  });

  if (!response.ok) {
    let message = `HTTP ${response.status}`;
    let fieldErrors: Record<string, string> = {};
    try {
      const err = await response.json();
      if (err.fieldErrors && typeof err.fieldErrors === 'object') {
        fieldErrors = err.fieldErrors as Record<string, string>;
      }
      if (err.details && Array.isArray(err.details) && err.details.length > 0 && Object.keys(fieldErrors).length === 0) {
        message = `${err.message}: ${err.details.join('; ')}`;
      } else if (err.message) {
        message = err.message;
      }
    } catch {
      // keep default HTTP message
    }
    throw new ApiError(response.status, message, fieldErrors);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

export const api = {
  // Auth & Session
  getCurrentUser: async (): Promise<User | null> => {
    const response = await fetch(`${API_BASE}/auth/me`, { credentials: 'include' });
    if (response.status === 204 || response.status === 401) {
      return null;
    }
    if (!response.ok) {
      throw new ApiError(response.status, `HTTP ${response.status}`);
    }
    return (await response.json()) as User;
  },
  login: (body: LoginPayload) =>
    request<User>('/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  register: (body: RegisterPayload) =>
    request<User>('/auth/register', { method: 'POST', body: JSON.stringify(body) }),
  logout: () => request<void>('/auth/logout', { method: 'POST' }),

  // Airlines
  getAirlines: () => request<Airline[]>('/airlines'),
  createAirline: (body: AirlinePayload) =>
    request<Airline>('/airlines', { method: 'POST', body: JSON.stringify(body) }),
  updateAirline: (id: number, body: AirlinePayload) =>
    request<Airline>(`/airlines/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteAirline: (id: number) =>
    request<void>(`/airlines/${id}`, { method: 'DELETE' }),

  // Manufacturers
  getManufacturers: () => request<Manufacturer[]>('/manufacturers'),
  createManufacturer: (body: ManufacturerPayload) =>
    request<Manufacturer>('/manufacturers', { method: 'POST', body: JSON.stringify(body) }),
  updateManufacturer: (id: number, body: ManufacturerPayload) =>
    request<Manufacturer>(`/manufacturers/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteManufacturer: (id: number) =>
    request<void>(`/manufacturers/${id}`, { method: 'DELETE' }),

  // Aircraft Models
  getModels: () => request<AircraftModel[]>('/models'),
  createModel: (body: AircraftModelPayload) =>
    request<AircraftModel>('/models', { method: 'POST', body: JSON.stringify(body) }),
  updateModel: (id: number, body: AircraftModelPayload) =>
    request<AircraftModel>(`/models/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteModel: (id: number) =>
    request<void>(`/models/${id}`, { method: 'DELETE' }),

  // Aircrafts (Fleet)
  getAircrafts: () => request<Aircraft[]>('/aircrafts'),
  createAircraft: (body: AircraftPayload) =>
    request<Aircraft>('/aircrafts', { method: 'POST', body: JSON.stringify(body) }),
  updateAircraft: (id: number, body: AircraftPayload) =>
    request<Aircraft>(`/aircrafts/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteAircraft: (id: number) =>
    request<void>(`/aircrafts/${id}`, { method: 'DELETE' }),

  // Variant 9 Business Scenarios
  getFleetSummary: (airlineId: number, activeOnly: boolean) =>
    request<FleetSummary>(`/airlines/${airlineId}/fleet/summary?activeOnly=${activeOnly}`),
  getFleetSortedByRange: (airlineId: number, direction: 'asc' | 'desc', activeOnly: boolean) =>
    request<Aircraft[]>(
      `/airlines/${airlineId}/fleet/sorted-by-range?direction=${direction}&activeOnly=${activeOnly}`
    ),
  searchFleetByFuel: (
    airlineId: number,
    minFuel: number,
    maxFuel: number,
    type?: AircraftType | ''
  ) => {
    const params = new URLSearchParams({
      minFuel: String(minFuel),
      maxFuel: String(maxFuel),
    });
    if (type) params.set('type', type);
    return request<Aircraft[]>(`/airlines/${airlineId}/fleet/search-fuel?${params.toString()}`);
  },
  updateAircraftStatus: (id: number, status: AircraftStatus) =>
    request<Aircraft>(`/aircrafts/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
  transferAircraft: (id: number, targetAirlineId: number) =>
    request<Aircraft>(`/aircrafts/${id}/transfer`, {
      method: 'POST',
      body: JSON.stringify({ targetAirlineId }),
    }),

  // Charter requests (Lab 3 user scenario)
  getMyCharters: () => request<CharterRequest[]>('/charters/my'),
  createCharter: (body: CharterRequestPayload) =>
    request<CharterRequest>('/charters', { method: 'POST', body: JSON.stringify(body) }),
  cancelCharter: (id: number) =>
    request<CharterRequest>(`/charters/${id}/cancel`, { method: 'POST' }),

  // Admin endpoints
  getAllCharters: () => request<CharterRequest[]>('/charters'),
  updateCharterStatus: (id: number, status: CharterStatus) =>
    request<CharterRequest>(`/charters/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
  deleteCharter: (id: number) =>
    request<void>(`/charters/${id}`, { method: 'DELETE' }),
  getUsers: () => request<User[]>('/admin/users'),
};
