INSERT INTO airlines (name, iata_code, country, founded_year, hub_airport)
SELECT 'Belavia', 'B2', 'Belarus', 1996, 'MSQ'
WHERE NOT EXISTS (SELECT 1 FROM airlines WHERE iata_code = 'B2');

INSERT INTO airlines (name, iata_code, country, founded_year, hub_airport)
SELECT 'Lufthansa', 'LH', 'Germany', 1953, 'FRA'
WHERE NOT EXISTS (SELECT 1 FROM airlines WHERE iata_code = 'LH');

INSERT INTO airlines (name, iata_code, country, founded_year, hub_airport)
SELECT 'CargoLux', 'CV', 'Luxembourg', 1970, 'LUX'
WHERE NOT EXISTS (SELECT 1 FROM airlines WHERE iata_code = 'CV');

INSERT INTO manufacturers (name, country, founded_year)
SELECT 'Boeing', 'USA', 1916
WHERE NOT EXISTS (SELECT 1 FROM manufacturers WHERE name = 'Boeing');

INSERT INTO manufacturers (name, country, founded_year)
SELECT 'Airbus', 'France', 1970
WHERE NOT EXISTS (SELECT 1 FROM manufacturers WHERE name = 'Airbus');

INSERT INTO manufacturers (name, country, founded_year)
SELECT 'Embraer', 'Brazil', 1969
WHERE NOT EXISTS (SELECT 1 FROM manufacturers WHERE name = 'Embraer');

INSERT INTO aircraft_models (
    manufacturer_id, model_name, aircraft_type, passenger_capacity,
    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
)
SELECT (SELECT id FROM manufacturers WHERE name = 'Boeing'),
       'Boeing 737-800', 'PASSENGER', 189, 20.5, 5436, 2600.0, 842
WHERE NOT EXISTS (SELECT 1 FROM aircraft_models WHERE model_name = 'Boeing 737-800');

INSERT INTO aircraft_models (
    manufacturer_id, model_name, aircraft_type, passenger_capacity,
    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
)
SELECT (SELECT id FROM manufacturers WHERE name = 'Airbus'),
       'Airbus A320neo', 'PASSENGER', 180, 19.2, 6300, 2350.0, 828
WHERE NOT EXISTS (SELECT 1 FROM aircraft_models WHERE model_name = 'Airbus A320neo');

INSERT INTO aircraft_models (
    manufacturer_id, model_name, aircraft_type, passenger_capacity,
    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
)
SELECT (SELECT id FROM manufacturers WHERE name = 'Airbus'),
       'Airbus A350-900', 'PASSENGER', 315, 36.0, 15000, 5800.0, 903
WHERE NOT EXISTS (SELECT 1 FROM aircraft_models WHERE model_name = 'Airbus A350-900');

INSERT INTO aircraft_models (
    manufacturer_id, model_name, aircraft_type, passenger_capacity,
    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
)
SELECT (SELECT id FROM manufacturers WHERE name = 'Boeing'),
       'Boeing 747-8F', 'CARGO', 0, 137.7, 7630, 10600.0, 908
WHERE NOT EXISTS (SELECT 1 FROM aircraft_models WHERE model_name = 'Boeing 747-8F');

INSERT INTO aircraft_models (
    manufacturer_id, model_name, aircraft_type, passenger_capacity,
    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
)
SELECT (SELECT id FROM manufacturers WHERE name = 'Boeing'),
       'Boeing 777F', 'CARGO', 0, 102.0, 9200, 7400.0, 896
WHERE NOT EXISTS (SELECT 1 FROM aircraft_models WHERE model_name = 'Boeing 777F');

INSERT INTO aircraft_models (
    manufacturer_id, model_name, aircraft_type, passenger_capacity,
    cargo_capacity_tons, flight_range_km, fuel_consumption_lph, cruise_speed_kmh
)
SELECT (SELECT id FROM manufacturers WHERE name = 'Embraer'),
       'Embraer E195-E2', 'REGIONAL', 125, 13.5, 4815, 1850.0, 870
WHERE NOT EXISTS (SELECT 1 FROM aircraft_models WHERE model_name = 'Embraer E195-E2');

INSERT INTO aircrafts (
    airline_id, model_id, registration_number, manufacture_year,
    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
)
SELECT (SELECT id FROM airlines WHERE iata_code = 'B2'),
       (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 737-800'),
       'EW-455PA', 2018, 'ACTIVE', 14200, 12, NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM aircrafts WHERE registration_number = 'EW-455PA');

INSERT INTO aircrafts (
    airline_id, model_id, registration_number, manufacture_year,
    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
)
SELECT (SELECT id FROM airlines WHERE iata_code = 'B2'),
       (SELECT id FROM aircraft_models WHERE model_name = 'Embraer E195-E2'),
       'EW-555PO', 2020, 'ACTIVE', 8600, NULL, NULL, TRUE
WHERE NOT EXISTS (SELECT 1 FROM aircrafts WHERE registration_number = 'EW-555PO');

INSERT INTO aircrafts (
    airline_id, model_id, registration_number, manufacture_year,
    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
)
SELECT (SELECT id FROM airlines WHERE iata_code = 'B2'),
       (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 777F'),
       'EW-777CR', 2019, 'MAINTENANCE', 11300, NULL, 27, NULL
WHERE NOT EXISTS (SELECT 1 FROM aircrafts WHERE registration_number = 'EW-777CR');

INSERT INTO aircrafts (
    airline_id, model_id, registration_number, manufacture_year,
    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
)
SELECT (SELECT id FROM airlines WHERE iata_code = 'LH'),
       (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A320neo'),
       'D-AINA', 2019, 'ACTIVE', 12900, 16, NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM aircrafts WHERE registration_number = 'D-AINA');

INSERT INTO aircrafts (
    airline_id, model_id, registration_number, manufacture_year,
    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
)
SELECT (SELECT id FROM airlines WHERE iata_code = 'LH'),
       (SELECT id FROM aircraft_models WHERE model_name = 'Airbus A350-900'),
       'D-AIXA', 2021, 'ACTIVE', 9400, 48, NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM aircrafts WHERE registration_number = 'D-AIXA');

INSERT INTO aircrafts (
    airline_id, model_id, registration_number, manufacture_year,
    status, flight_hours, business_seats, max_pallet_count, short_runway_capable
)
SELECT (SELECT id FROM airlines WHERE iata_code = 'CV'),
       (SELECT id FROM aircraft_models WHERE model_name = 'Boeing 747-8F'),
       'LX-VCA', 2017, 'ACTIVE', 21500, NULL, 34, NULL
WHERE NOT EXISTS (SELECT 1 FROM aircrafts WHERE registration_number = 'LX-VCA');

INSERT INTO roles (name)
SELECT 'ROLE_USER'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_USER');

INSERT INTO roles (name)
SELECT 'ROLE_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_ADMIN');
