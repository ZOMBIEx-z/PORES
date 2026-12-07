import type {
  Aircraft,
  AircraftModel,
  AircraftModelPayload,
  AircraftPayload,
  AircraftStatus,
  AircraftType,
  Airline,
  AirlinePayload,
  FleetSummary,
  Manufacturer,
  ManufacturerPayload,
} from '../types';

const API_BASE = '/api';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(init?.headers ?? {}) },
    ...init,
  });

  if (!response.ok) {
    let message = `HTTP ${response.status}`;
    try {
      const err = await response.json();
      if (err.details && Array.isArray(err.details) && err.details.length > 0) {
        message = `${err.message}: ${err.details.join('; ')}`;
      } else if (err.message) {
        message = err.message;
      }
    } catch {
      // keep default HTTP message
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

export const api = {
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
};
