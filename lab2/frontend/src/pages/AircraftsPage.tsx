import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import {
  AIRCRAFT_STATUS_LABELS,
  AIRCRAFT_TYPE_LABELS,
  type Aircraft,
  type AircraftModel,
  type AircraftPayload,
  type AircraftStatus,
  type Airline,
} from '../types';

export default function AircraftsPage() {
  const [aircrafts, setAircrafts] = useState<Aircraft[]>([]);
  const [airlines, setAirlines] = useState<Airline[]>([]);
  const [models, setModels] = useState<AircraftModel[]>([]);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const [form, setForm] = useState<AircraftPayload>({
    airlineId: 0,
    modelId: 0,
    registrationNumber: '',
    manufactureYear: 2022,
    status: 'ACTIVE',
    flightHours: 0,
    businessSeats: 12,
    maxPalletCount: null,
    shortRunwayCapable: null,
  });

  const selectedModel = models.find((m) => m.id === form.modelId);

  const load = async () => {
    try {
      setError(null);
      const [acList, alList, modList] = await Promise.all([
        api.getAircrafts(),
        api.getAirlines(),
        api.getModels(),
      ]);
      setAircrafts(acList);
      setAirlines(alList);
      setModels(modList);
      setForm((prev) => ({
        ...prev,
        airlineId: prev.airlineId || alList[0]?.id || 0,
        modelId: prev.modelId || modList[0]?.id || 0,
      }));
    } catch (e) {
      setError((e as Error).message);
    }
  };

  useEffect(() => {
    void load();
  }, []);

  const resetForm = () => {
    setEditingId(null);
    setForm({
      airlineId: airlines[0]?.id || 0,
      modelId: models[0]?.id || 0,
      registrationNumber: '',
      manufactureYear: 2022,
      status: 'ACTIVE',
      flightHours: 0,
      businessSeats: 12,
      maxPalletCount: null,
      shortRunwayCapable: null,
    });
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      setError(null);
      const payload: AircraftPayload = {
        ...form,
        businessSeats: selectedModel?.aircraftType === 'PASSENGER' ? form.businessSeats ?? 0 : null,
        maxPalletCount: selectedModel?.aircraftType === 'CARGO' ? form.maxPalletCount ?? 0 : null,
        shortRunwayCapable:
          selectedModel?.aircraftType === 'REGIONAL' ? Boolean(form.shortRunwayCapable) : null,
      };
      if (editingId === null) {
        await api.createAircraft(payload);
      } else {
        await api.updateAircraft(editingId, payload);
      }
      resetForm();
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const startEdit = (ac: Aircraft) => {
    setEditingId(ac.id);
    setForm({
      airlineId: ac.airlineId,
      modelId: ac.modelId,
      registrationNumber: ac.registrationNumber,
      manufactureYear: ac.manufactureYear,
      status: ac.status,
      flightHours: ac.flightHours,
      businessSeats: ac.businessSeats,
      maxPalletCount: ac.maxPalletCount,
      shortRunwayCapable: ac.shortRunwayCapable,
    });
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Удалить самолёт из флота?')) return;
    try {
      setError(null);
      await api.deleteAircraft(id);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Самолёты (флот)</h1>
          <p className="page-subtitle">Управление таблицей aircrafts (CRUD + полиморфные атрибуты подтипов)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>{editingId === null ? 'Добавить самолёт в флот' : `Редактирование борта #${editingId}`}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="field">
            <label>Авиакомпания</label>
            <select
              value={form.airlineId}
              onChange={(e) => setForm({ ...form, airlineId: Number(e.target.value) })}
              required
            >
              {airlines.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.name} ({a.iataCode})
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Модель самолёта</label>
            <select
              value={form.modelId}
              onChange={(e) => setForm({ ...form, modelId: Number(e.target.value) })}
              required
            >
              {models.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.modelName} ({AIRCRAFT_TYPE_LABELS[m.aircraftType]})
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Бортовой номер</label>
            <input
              placeholder="например, EW-512PA"
              value={form.registrationNumber}
              onChange={(e) => setForm({ ...form, registrationNumber: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label>Год выпуска</label>
            <input
              type="number"
              min={1950}
              max={2100}
              value={form.manufactureYear}
              onChange={(e) => setForm({ ...form, manufactureYear: Number(e.target.value) })}
              required
            />
          </div>
          <div className="field">
            <label>Статус</label>
            <select
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value as AircraftStatus })}
            >
              <option value="ACTIVE">{AIRCRAFT_STATUS_LABELS.ACTIVE}</option>
              <option value="MAINTENANCE">{AIRCRAFT_STATUS_LABELS.MAINTENANCE}</option>
              <option value="RETIRED">{AIRCRAFT_STATUS_LABELS.RETIRED}</option>
            </select>
          </div>
          <div className="field">
            <label>Налёт (часов)</label>
            <input
              type="number"
              min={0}
              value={form.flightHours}
              onChange={(e) => setForm({ ...form, flightHours: Number(e.target.value) })}
              required
            />
          </div>

          {selectedModel?.aircraftType === 'PASSENGER' && (
            <div className="field">
              <label>Мест бизнес-класса (PassengerAircraft)</label>
              <input
                type="number"
                min={0}
                max={selectedModel.passengerCapacity}
                value={form.businessSeats ?? 0}
                onChange={(e) => setForm({ ...form, businessSeats: Number(e.target.value) })}
              />
            </div>
          )}

          {selectedModel?.aircraftType === 'CARGO' && (
            <div className="field">
              <label>Макс. кол-во паллет (CargoAircraft)</label>
              <input
                type="number"
                min={0}
                value={form.maxPalletCount ?? 0}
                onChange={(e) => setForm({ ...form, maxPalletCount: Number(e.target.value) })}
              />
            </div>
          )}

          {selectedModel?.aircraftType === 'REGIONAL' && (
            <label className="checkbox-row">
              <input
                type="checkbox"
                checked={Boolean(form.shortRunwayCapable)}
                onChange={(e) => setForm({ ...form, shortRunwayCapable: e.target.checked })}
              />
              Короткая ВПП / STOL (RegionalAircraft)
            </label>
          )}

          <div className="actions">
            <button type="submit" className="btn btn-primary">
              {editingId === null ? 'Создать' : 'Сохранить'}
            </button>
            {editingId !== null && (
              <button type="button" className="btn" onClick={resetForm}>
                Отмена
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Борт</th>
                <th>Авиакомпания</th>
                <th>Модель и спецификация</th>
                <th>Тип</th>
                <th>Статус</th>
                <th>Налёт (ч)</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {aircrafts.map((ac) => (
                <tr key={ac.id}>
                  <td>{ac.id}</td>
                  <td><strong>{ac.registrationNumber}</strong></td>
                  <td>{ac.airlineName}</td>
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
                  <td>
                    <span className={`badge badge-${ac.status}`}>
                      {AIRCRAFT_STATUS_LABELS[ac.status]}
                    </span>
                  </td>
                  <td>{ac.flightHours}</td>
                  <td>
                    <div className="actions">
                      <button className="btn btn-sm" onClick={() => startEdit(ac)}>
                        Изменить
                      </button>
                      <button className="btn btn-sm btn-danger" onClick={() => void handleDelete(ac.id)}>
                        Удалить
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
