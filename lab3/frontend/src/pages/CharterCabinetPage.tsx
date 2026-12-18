import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { ApiError, api } from '../api/client';
import {
  AIRCRAFT_TYPE_LABELS,
  CHARTER_STATUS_LABELS,
  type Aircraft,
  type CharterRequest,
} from '../types';

function todayIso() {
  const now = new Date();
  const tzOffset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - tzOffset).toISOString().slice(0, 10);
}

export default function CharterCabinetPage() {
  const [aircrafts, setAircrafts] = useState<Aircraft[]>([]);
  const [charters, setCharters] = useState<CharterRequest[]>([]);
  const [aircraftId, setAircraftId] = useState<string>('');
  const [departureDate, setDepartureDate] = useState<string>(todayIso());
  const [passengerCount, setPassengerCount] = useState<string>('10');
  const [cargoTons, setCargoTons] = useState<string>('0');
  const [routeFrom, setRouteFrom] = useState<string>('MSQ');
  const [routeTo, setRouteTo] = useState<string>('IST');
  const [notes, setNotes] = useState<string>('');

  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [allAircraft, myCharters] = await Promise.all([
        api.getAircrafts(),
        api.getMyCharters(),
      ]);
      const active = allAircraft.filter((a) => a.status === 'ACTIVE');
      setAircrafts(active);
      setCharters(myCharters);
      if (active.length > 0 && !aircraftId) {
        setAircraftId(String(active[0].id));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось загрузить данные');
    } finally {
      setLoading(false);
    }
  }, [aircraftId]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const selectedAircraft = aircrafts.find((a) => String(a.id) === aircraftId) ?? null;

  const validateClient = () => {
    const errs: Record<string, string> = {};
    if (!aircraftId) errs.aircraftId = 'Выберите доступный борт';
    if (!departureDate) {
      errs.departureDate = 'Укажите дату вылета';
    } else if (departureDate < todayIso()) {
      errs.departureDate = 'Дата вылета не может быть в прошлом';
    }
    const pax = Number(passengerCount);
    const cargo = Number(cargoTons);
    if (Number.isNaN(pax) || pax < 0 || !Number.isInteger(pax)) {
      errs.passengerCount = 'Количество пассажиров должно быть целым неотрицательным числом';
    }
    if (Number.isNaN(cargo) || cargo < 0) {
      errs.cargoTons = 'Масса груза не может быть отрицательной';
    }
    if (!errs.passengerCount && !errs.cargoTons && pax === 0 && cargo <= 0) {
      errs.passengerCount = 'Укажите количество пассажиров или массу груза больше 0';
    }
    if (selectedAircraft && pax > selectedAircraft.passengerCapacity) {
      errs.passengerCount = `Максимум для выбранного борта: ${selectedAircraft.passengerCapacity} пасс.`;
    }
    if (selectedAircraft && cargo > selectedAircraft.cargoCapacityTons) {
      errs.cargoTons = `Максимум для выбранного борта: ${selectedAircraft.cargoCapacityTons} т`;
    }
    if (!routeFrom.trim()) errs.routeFrom = 'Укажите аэропорт отправления';
    if (!routeTo.trim()) errs.routeTo = 'Укажите аэропорт назначения';
    if (routeFrom.trim() && routeTo.trim() && routeFrom.trim().toUpperCase() === routeTo.trim().toUpperCase()) {
      errs.routeTo = 'Аэропорт назначения должен отличаться от отправления';
    }
    if (notes.length > 500) errs.notes = 'Не более 500 символов';
    return errs;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    const clientErrors = validateClient();
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      return;
    }

    setFieldErrors({});
    try {
      await api.createCharter({
        aircraftId: Number(aircraftId),
        departureDate,
        passengerCount: Number(passengerCount),
        cargoTons: Number(cargoTons),
        routeFrom: routeFrom.trim().toUpperCase(),
        routeTo: routeTo.trim().toUpperCase(),
        notes: notes.trim() || undefined,
      });
      setSuccess('Заявка на чартер успешно создана и отправлена на согласование.');
      setNotes('');
      const updated = await api.getMyCharters();
      setCharters(updated);
    } catch (err) {
      if (err instanceof ApiError) {
        setFieldErrors(err.fieldErrors);
        setError(err.message);
      } else {
        setError('Не удалось создать заявку');
      }
    }
  };

  const handleCancel = async (id: number) => {
    setError(null);
    setSuccess(null);
    try {
      await api.cancelCharter(id);
      setSuccess('Заявка отменена.');
      setCharters(await api.getMyCharters());
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось отменить заявку');
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Личный кабинет — Заявки на чартер</h1>
          <p className="page-subtitle">Оформление аренды самолётов и история ваших заявок</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <h2>Новая заявка на чартер</h2>
        <form onSubmit={handleSubmit} noValidate>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="ch-aircraft">Самолёт (только ACTIVE)</label>
              <select
                id="ch-aircraft"
                value={aircraftId}
                onChange={(e) => setAircraftId(e.target.value)}
                required
                className={fieldErrors.aircraftId ? 'input-invalid' : ''}
              >
                {aircrafts.map((a) => (
                  <option key={a.id} value={a.id}>
                    {a.registrationNumber} — {a.modelName} ({AIRCRAFT_TYPE_LABELS[a.aircraftType]})
                  </option>
                ))}
              </select>
              {fieldErrors.aircraftId && <span className="field-error">{fieldErrors.aircraftId}</span>}
            </div>

            <div className="field">
              <label htmlFor="ch-date">Дата вылета</label>
              <input
                id="ch-date"
                type="date"
                min={todayIso()}
                value={departureDate}
                onChange={(e) => setDepartureDate(e.target.value)}
                required
                className={fieldErrors.departureDate ? 'input-invalid' : ''}
              />
              {fieldErrors.departureDate && <span className="field-error">{fieldErrors.departureDate}</span>}
            </div>

            <div className="field">
              <label htmlFor="ch-pax">
                Пассажиры {selectedAircraft ? `(до ${selectedAircraft.passengerCapacity})` : ''}
              </label>
              <input
                id="ch-pax"
                type="number"
                min={0}
                step={1}
                value={passengerCount}
                onChange={(e) => setPassengerCount(e.target.value)}
                required
                className={fieldErrors.passengerCount ? 'input-invalid' : ''}
              />
              {fieldErrors.passengerCount && <span className="field-error">{fieldErrors.passengerCount}</span>}
            </div>

            <div className="field">
              <label htmlFor="ch-cargo">
                Груз, т {selectedAircraft ? `(до ${selectedAircraft.cargoCapacityTons})` : ''}
              </label>
              <input
                id="ch-cargo"
                type="number"
                min={0}
                step={0.1}
                value={cargoTons}
                onChange={(e) => setCargoTons(e.target.value)}
                required
                className={fieldErrors.cargoTons ? 'input-invalid' : ''}
              />
              {fieldErrors.cargoTons && <span className="field-error">{fieldErrors.cargoTons}</span>}
            </div>

            <div className="field">
              <label htmlFor="ch-from">Откуда (код/город)</label>
              <input
                id="ch-from"
                type="text"
                maxLength={80}
                value={routeFrom}
                onChange={(e) => setRouteFrom(e.target.value)}
                required
                className={fieldErrors.routeFrom ? 'input-invalid' : ''}
              />
              {fieldErrors.routeFrom && <span className="field-error">{fieldErrors.routeFrom}</span>}
            </div>

            <div className="field">
              <label htmlFor="ch-to">Куда (код/город)</label>
              <input
                id="ch-to"
                type="text"
                maxLength={80}
                value={routeTo}
                onChange={(e) => setRouteTo(e.target.value)}
                required
                className={fieldErrors.routeTo ? 'input-invalid' : ''}
              />
              {fieldErrors.routeTo && <span className="field-error">{fieldErrors.routeTo}</span>}
            </div>
          </div>

          <div className="field" style={{ marginTop: 12 }}>
            <label htmlFor="ch-notes">Комментарий (необязательно)</label>
            <textarea
              id="ch-notes"
              rows={2}
              maxLength={500}
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              className={fieldErrors.notes ? 'input-invalid' : ''}
              placeholder="Пожелания по рейсу или грузу"
            />
            {fieldErrors.notes && <span className="field-error">{fieldErrors.notes}</span>}
          </div>

          <div className="actions" style={{ marginTop: 14 }}>
            <button className="btn btn-primary" type="submit">Отправить заявку</button>
          </div>
        </form>
      </div>

      <div className="card">
        <h2>История моих заявок</h2>
        {loading ? (
          <div className="empty">Загрузка...</div>
        ) : charters.length === 0 ? (
          <div className="empty">У вас пока нет чартерных заявок</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Борт</th>
                  <th>Маршрут</th>
                  <th>Дата вылета</th>
                  <th>Пассажиры</th>
                  <th>Груз, т</th>
                  <th>Статус</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                {charters.map((c) => (
                  <tr key={c.id}>
                    <td>#{c.id}</td>
                    <td>
                      <strong>{c.registrationNumber}</strong>
                      <div className="page-subtitle">{c.modelName} ({c.airlineName})</div>
                    </td>
                    <td>{c.routeFrom} → {c.routeTo}</td>
                    <td>{c.departureDate}</td>
                    <td>{c.passengerCount}</td>
                    <td>{c.cargoTons.toFixed(1)}</td>
                    <td>
                      <span className={`badge badge-${c.status}`}>
                        {CHARTER_STATUS_LABELS[c.status]}
                      </span>
                    </td>
                    <td>
                      {c.status === 'PENDING' && (
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => void handleCancel(c.id)}
                        >
                          Отменить
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
