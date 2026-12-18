export type AircraftType = 'PASSENGER' | 'CARGO' | 'REGIONAL';
export type AircraftStatus = 'ACTIVE' | 'MAINTENANCE' | 'RETIRED';

export interface Airline {
  id: number;
  name: string;
  iataCode: string;
  country: string;
  foundedYear: number;
  hubAirport: string;
}

export interface AirlinePayload {
  name: string;
  iataCode: string;
  country: string;
  foundedYear: number;
  hubAirport: string;
}

export interface Manufacturer {
  id: number;
  name: string;
  country: string;
  foundedYear: number;
}

export interface ManufacturerPayload {
  name: string;
  country: string;
  foundedYear: number;
}

export interface AircraftModel {
  id: number;
  manufacturerId: number;
  manufacturerName: string;
  modelName: string;
  aircraftType: AircraftType;
  passengerCapacity: number;
  cargoCapacityTons: number;
  flightRangeKm: number;
  fuelConsumptionLph: number;
  cruiseSpeedKmh: number;
}

export interface AircraftModelPayload {
  manufacturerId: number;
  modelName: string;
  aircraftType: AircraftType;
  passengerCapacity: number;
  cargoCapacityTons: number;
  flightRangeKm: number;
  fuelConsumptionLph: number;
  cruiseSpeedKmh: number;
}

export interface Aircraft {
  id: number;
  airlineId: number;
  airlineName: string;
  modelId: number;
  modelName: string;
  manufacturerName: string;
  aircraftType: AircraftType;
  registrationNumber: string;
  manufactureYear: number;
  status: AircraftStatus;
  flightHours: number;
  passengerCapacity: number;
  cargoCapacityTons: number;
  flightRangeKm: number;
  fuelConsumptionLph: number;
  cruiseSpeedKmh: number;
  businessSeats: number | null;
  maxPalletCount: number | null;
  shortRunwayCapable: boolean | null;
  specificationSummary: string;
}

export interface AircraftPayload {
  airlineId: number;
  modelId: number;
  registrationNumber: string;
  manufactureYear: number;
  status: AircraftStatus;
  flightHours: number;
  businessSeats: number | null;
  maxPalletCount: number | null;
  shortRunwayCapable: boolean | null;
}

export interface AircraftTypeBreakdown {
  aircraftType: AircraftType;
  count: number;
  totalPassengerCapacity: number;
  totalCargoCapacityTons: number;
}

export interface FleetSummary {
  airline: Airline;
  activeOnly: boolean;
  totalAircraftCount: number;
  activeAircraftCount: number;
  totalPassengerCapacity: number;
  totalCargoCapacityTons: number;
  averageFlightRangeKm: number;
  averageFuelConsumptionLph: number;
  breakdownByType: AircraftTypeBreakdown[];
  fleet: Aircraft[];
}

export const AIRCRAFT_TYPE_LABELS: Record<AircraftType, string> = {
  PASSENGER: 'Пассажирский',
  CARGO: 'Грузовой',
  REGIONAL: 'Региональный',
};

export const AIRCRAFT_STATUS_LABELS: Record<AircraftStatus, string> = {
  ACTIVE: 'В эксплуатации',
  MAINTENANCE: 'На ТО',
  RETIRED: 'Списан',
};

export type CharterStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  roles: string[];
  createdAt: string | null;
}

export interface LoginPayload {
  username: string;
  password: string;
}

export interface RegisterPayload {
  username: string;
  email: string;
  fullName: string;
  password: string;
  confirmPassword: string;
}

export interface CharterRequest {
  id: number;
  userId: number;
  username: string;
  userFullName: string;
  aircraftId: number;
  registrationNumber: string;
  modelName: string;
  airlineName: string;
  aircraftType: AircraftType;
  departureDate: string;
  passengerCount: number;
  cargoTons: number;
  routeFrom: string;
  routeTo: string;
  notes: string | null;
  status: CharterStatus;
  createdAt: string | null;
}

export interface CharterRequestPayload {
  aircraftId: number;
  departureDate: string;
  passengerCount: number;
  cargoTons: number;
  routeFrom: string;
  routeTo: string;
  notes?: string;
}

export const CHARTER_STATUS_LABELS: Record<CharterStatus, string> = {
  PENDING: 'Ожидает',
  APPROVED: 'Одобрена',
  REJECTED: 'Отклонена',
  CANCELLED: 'Отменена',
};
