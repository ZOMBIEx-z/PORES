import { FormEvent, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import {
  AIRCRAFT_STATUS_LABELS,
  AIRCRAFT_TYPE_LABELS,
  type Aircraft,
  type AircraftStatus,
  type AircraftType,
  type Airline,
  type FleetSummary,
} from '../types';

export default function FleetDashboardPage() {
  const { user, isAdmin } = useAuth();
  const [airlines, setAirlines] = useState<Airline[]>([]);
  const [selectedAirlineId, setSelectedAirlineId] = useState<number | null>(null);
  const [activeOnly, setActiveOnly] = useState(false);

  const [summary, setSummary] = useState<FleetSummary | null>(null);
  const [sortedFleet, setSortedFleet] = useState<Aircraft[]>([]);
  const [sortDirection, setSortDirection] = useState<'asc' | 'desc'>('desc');

  const [minFuel, setMinFuel] = useState('1500');
  const [maxFuel, setMaxFuel] = useState('6000');
  const [fuelType, setFuelType] = useState<AircraftType | ''>('');
  const [fuelResults, setFuelResults] = useState<Aircraft[] | null>(null);

  const [transferTargets, setTransferTargets] = useState<Record<number, number>>({});
  const [error, setError] = useState<string | null>(null);
  const [info, setInfo] = useState<string | null>(null);

  useEffect(() => {
    api
      .getAirlines()
      .then((list) => {
        setAirlines(list);
        if (list.length > 0) {
          setSelectedAirlineId(list[0].id);
        }
      })
      .catch((e: Error) => setError(e.message));
  }, []);

  const refreshAirlineData = async (
    airlineId: number,
    onlyActive: boolean,
    dir: 'asc' | 'desc'
  ) => {
    try {
      setError(null);
      const [sum, sorted] = await Promise.all([
        api.getFleetSummary(airlineId, onlyActive),
        api.getFleetSortedByRange(airlineId, dir, onlyActive),
      ]);
      setSummary(sum);
      setSortedFleet(sorted);
    } catch (e) {
      setError((e as Error).message);
    }
  };

  useEffect(() => {
    if (selectedAirlineId !== null) {
      setFuelResults(null);
      void refreshAirlineData(selectedAirlineId, activeOnly, sortDirection);
    }
  }, [selectedAirlineId, activeOnly, sortDirection]);

  const handleFuelSearch = async (e: FormEvent) => {
    e.preventDefault();
    if (selectedAirlineId === null) return;
    try {
      setError(null);
      setInfo(null);
      const list = await api.searchFleetByFuel(
        selectedAirlineId,
        Number(minFuel),
        Number(maxFuel),
        fuelType
      );
      setFuelResults(list);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const handleStatusChange = async (aircraftId: number, status: AircraftStatus) => {
    if (selectedAirlineId === null) return;
    try {
      setError(null);
      await api.updateAircraftStatus(aircraftId, status);
      setInfo(`Статус борта #${aircraftId} обновлён на «${AIRCRAFT_STATUS_LABELS[status]}».`);
      await refreshAirlineData(selectedAirlineId, activeOnly, sortDirection);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const handleTransfer = async (aircraft: Aircraft) => {
    if (selectedAirlineId === null) return;
    const otherAirlines = airlines.filter((a) => a.id !== aircraft.airlineId);
    const targetId = transferTargets[aircraft.id] ?? otherAirlines[0]?.id;
    if (!targetId) return;
    try {
      setError(null);
      await api.transferAircraft(aircraft.id, targetId);
      const targetName = airlines.find((a) => a.id === targetId)?.name ?? `#${targetId}`;
      setInfo(`Борт ${aircraft.registrationNumber} передан в авиакомпанию «${targetName}».`);
      await refreshAirlineData(selectedAirlineId, activeOnly, sortDirection);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Аналитика и управление флотом авиакомпании</h1>
          <p className="page-subtitle">
            Вариант 9: общая вместимость и грузоподъёмность, сортировка по дальности полёта, поиск по расходу горючего
          </p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {info && <div className="alert alert-info">{info}</div>}

      <div className="card">
        <div className="toolbar">
          <div className="field" style={{ minWidth: 260 }}>
            <label htmlFor="airline-select">Авиакомпания</label>
            <select
              id="airline-select"
              value={selectedAirlineId ?? ''}
              onChange={(e) => setSelectedAirlineId(Number(e.target.value))}
            >
              {airlines.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.name} ({a.iataCode}) — {a.country}
                </option>
              ))}
            </select>
          </div>

          <label className="checkbox-row" style={{ marginTop: 18 }}>
            <input
              type="checkbox"
              checked={activeOnly}
              onChange={(e) => setActiveOnly(e.target.checked)}
            />
            Учитывать только борты в эксплуатации (ACTIVE)
          </label>
        </div>
      </div>

      {summary && (
        <>
          <div className="kpi-grid">
            <div className="kpi">
              <div className="label">Общая пассажировместимость</div>
              <div className="value">{summary.totalPassengerCapacity.toLocaleString('ru-RU')} чел.</div>
              <div className="hint">Суммарно по выбранному флоту</div>
            </div>
            <div className="kpi">
              <div className="label">Общая грузоподъёмность</div>
              <div className="value">{summary.totalCargoCapacityTons.toFixed(1)} т</div>
              <div className="hint">Суммарная полезная нагрузка</div>
            </div>
            <div className="kpi">
              <div className="label">Самолётов во флоте</div>
              <div className="value">{summary.totalAircraftCount}</div>
              <div className="hint">В эксплуатации: {summary.activeAircraftCount}</div>
            </div>
            <div className="kpi">
              <div className="label">Средняя дальность / расход</div>
              <div className="value">{Math.round(summary.averageFlightRangeKm)} км</div>
              <div className="hint">{Math.round(summary.averageFuelConsumptionLph)} л/ч в среднем</div>
            </div>
          </div>

          <div className="card">
            <h2>Разбивка флота по иерархии самолётов</h2>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Класс иерархии</th>
                    <th>Количество бортов</th>
                    <th>Вместимость (пасс.)</th>
                    <th>Грузоподъёмность (т)</th>
                  </tr>
                </thead>
                <tbody>
                  {summary.breakdownByType.map((item) => (
                    <tr key={item.aircraftType}>
                      <td>
                        <span className={`badge badge-${item.aircraftType}`}>
                          {AIRCRAFT_TYPE_LABELS[item.aircraftType]}
                        </span>
                      </td>
                      <td>{item.count}</td>
                      <td>{item.totalPassengerCapacity}</td>
                      <td>{item.totalCargoCapacityTons.toFixed(1)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="page-header" style={{ marginBottom: 12 }}>
              <h2 style={{ margin: 0 }}>Сортировка самолётов по дальности полёта</h2>
              <div className="actions">
                <button
                  className={`btn btn-sm ${sortDirection === 'desc' ? 'btn-primary' : ''}`}
                  onClick={() => setSortDirection('desc')}
                >
                  По убыванию дальности ↓
                </button>
                <button
                  className={`btn btn-sm ${sortDirection === 'asc' ? 'btn-primary' : ''}`}
                  onClick={() => setSortDirection('asc')}
                >
                  По возрастанию дальности ↑
                </button>
              </div>
            </div>

            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Бортовой №</th>
                    <th>Модель</th>
                    <th>Тип</th>
                    <th>Дальность (км)</th>
                    <th>Расход (л/ч)</th>
                    <th>Места / Груз</th>
                    <th>Статус</th>
                    {isAdmin && <th>Перевод в другую а/к</th>}
                  </tr>
                </thead>
                <tbody>
                  {sortedFleet.length === 0 ? (
                    <tr>
                      <td colSpan={isAdmin ? 8 : 7} className="empty">
                        Нет самолётов для выбранных параметров
                      </td>
                    </tr>
                  ) : (
                    sortedFleet.map((ac) => {
                      const otherAirlines = airlines.filter((a) => a.id !== ac.airlineId);
                      return (
                        <tr key={ac.id}>
                          <td><strong>{ac.registrationNumber}</strong></td>
                          <td>
                            {ac.modelName}
                            <div style={{ fontSize: '0.78rem', color: '#64748b' }}>
                              {ac.specificationSummary}
                            </div>
                          </td>
                          <td>
                            <span className={`badge badge-${ac.aircraftType}`}>
                              {AIRCRAFT_TYPE_LABELS[ac.aircraftType]}
                            </span>
                          </td>
                          <td><strong>{ac.flightRangeKm.toLocaleString('ru-RU')}</strong></td>
                          <td>{ac.fuelConsumptionLph}</td>
                          <td>{ac.passengerCapacity} / {ac.cargoCapacityTons} т</td>
                          <td>
                            {isAdmin ? (
                              <select
                                className="inline-select"
                                value={ac.status}
                                onChange={(e) =>
                                  void handleStatusChange(ac.id, e.target.value as AircraftStatus)
                                }
                              >
                                <option value="ACTIVE">{AIRCRAFT_STATUS_LABELS.ACTIVE}</option>
                                <option value="MAINTENANCE">{AIRCRAFT_STATUS_LABELS.MAINTENANCE}</option>
                                <option value="RETIRED">{AIRCRAFT_STATUS_LABELS.RETIRED}</option>
                              </select>
                            ) : (
                              <span className={`badge badge-${ac.status}`}>
                                {AIRCRAFT_STATUS_LABELS[ac.status]}
                              </span>
                            )}
                          </td>
                          {isAdmin && (
                            <td>
                              {otherAirlines.length > 0 && (
                                <div className="actions">
                                  <select
                                    className="inline-select"
                                    value={transferTargets[ac.id] ?? otherAirlines[0].id}
                                    onChange={(e) =>
                                      setTransferTargets((prev) => ({
                                        ...prev,
                                        [ac.id]: Number(e.target.value),
                                      }))
                                    }
                                  >
                                    {otherAirlines.map((a) => (
                                      <option key={a.id} value={a.id}>
                                        {a.name}
                                      </option>
                                    ))}
                                  </select>
                                  <button
                                    className="btn btn-sm"
                                    onClick={() => void handleTransfer(ac)}
                                  >
                                    Перевести
                                  </button>
                                </div>
                              )}
                            </td>
                          )}
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
            {!isAdmin && (
              <div style={{ marginTop: 14 }}>
                <Link className="btn btn-primary btn-sm" to={user ? '/charters' : '/login'}>
                  {user ? 'Оформить заявку на чартер' : 'Войти для оформления заявки на чартер'}
                </Link>
              </div>
            )}
          </div>

          <div className="card">
            <h2>Поиск самолёта в компании по диапазону потребления горючего</h2>
            <form className="form-grid" onSubmit={handleFuelSearch}>
              <div className="field">
                <label>Мин. расход (л/ч)</label>
                <input
                  type="number"
                  min={0}
                  step="50"
                  value={minFuel}
                  onChange={(e) => setMinFuel(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label>Макс. расход (л/ч)</label>
                <input
                  type="number"
                  min={0}
                  step="50"
                  value={maxFuel}
                  onChange={(e) => setMaxFuel(e.target.value)}
                  required
                />
              </div>
              <div className="field">
                <label>Тип самолёта (необязательно)</label>
                <select
                  value={fuelType}
                  onChange={(e) => setFuelType(e.target.value as AircraftType | '')}
                >
                  <option value="">Все типы</option>
                  <option value="PASSENGER">Пассажирский</option>
                  <option value="CARGO">Грузовой</option>
                  <option value="REGIONAL">Региональный</option>
                </select>
              </div>
              <div className="actions">
                <button type="submit" className="btn btn-primary">
                  Найти самолёты
                </button>
              </div>
            </form>

            {fuelResults !== null && (
              <div className="table-wrap" style={{ marginTop: 16 }}>
                <table>
                  <thead>
                    <tr>
                      <th>Бортовой №</th>
                      <th>Модель</th>
                      <th>Тип</th>
                      <th>Расход (л/ч)</th>
                      <th>Дальность (км)</th>
                      <th>Статус</th>
                    </tr>
                  </thead>
                  <tbody>
                    {fuelResults.length === 0 ? (
                      <tr>
                        <td colSpan={6} className="empty">
                          В заданном диапазоне расхода горючего самолёты не найдены
                        </td>
                      </tr>
                    ) : (
                      fuelResults.map((ac) => (
                        <tr key={ac.id}>
                          <td><strong>{ac.registrationNumber}</strong></td>
                          <td>{ac.modelName}</td>
                          <td>
                            <span className={`badge badge-${ac.aircraftType}`}>
                              {AIRCRAFT_TYPE_LABELS[ac.aircraftType]}
                            </span>
                          </td>
                          <td><strong>{ac.fuelConsumptionLph} л/ч</strong></td>
                          <td>{ac.flightRangeKm} км</td>
                          <td>
                            <span className={`badge badge-${ac.status}`}>
                              {AIRCRAFT_STATUS_LABELS[ac.status]}
                            </span>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
