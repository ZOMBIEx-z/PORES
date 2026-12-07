import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import {
  AIRCRAFT_TYPE_LABELS,
  type AircraftModel,
  type AircraftModelPayload,
  type AircraftType,
  type Manufacturer,
} from '../types';

export default function ModelsPage() {
  const [models, setModels] = useState<AircraftModel[]>([]);
  const [manufacturers, setManufacturers] = useState<Manufacturer[]>([]);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const [form, setForm] = useState<AircraftModelPayload>({
    manufacturerId: 0,
    modelName: '',
    aircraftType: 'PASSENGER',
    passengerCapacity: 150,
    cargoCapacityTons: 18,
    flightRangeKm: 5000,
    fuelConsumptionLph: 2400,
    cruiseSpeedKmh: 840,
  });

  const load = async () => {
    try {
      setError(null);
      const [modelList, mfgList] = await Promise.all([api.getModels(), api.getManufacturers()]);
      setModels(modelList);
      setManufacturers(mfgList);
      setForm((prev) => ({
        ...prev,
        manufacturerId: prev.manufacturerId || mfgList[0]?.id || 0,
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
      manufacturerId: manufacturers[0]?.id || 0,
      modelName: '',
      aircraftType: 'PASSENGER',
      passengerCapacity: 150,
      cargoCapacityTons: 18,
      flightRangeKm: 5000,
      fuelConsumptionLph: 2400,
      cruiseSpeedKmh: 840,
    });
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      setError(null);
      if (editingId === null) {
        await api.createModel(form);
      } else {
        await api.updateModel(editingId, form);
      }
      resetForm();
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const startEdit = (m: AircraftModel) => {
    setEditingId(m.id);
    setForm({
      manufacturerId: m.manufacturerId,
      modelName: m.modelName,
      aircraftType: m.aircraftType,
      passengerCapacity: m.passengerCapacity,
      cargoCapacityTons: m.cargoCapacityTons,
      flightRangeKm: m.flightRangeKm,
      fuelConsumptionLph: m.fuelConsumptionLph,
      cruiseSpeedKmh: m.cruiseSpeedKmh,
    });
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Удалить модель самолёта?')) return;
    try {
      setError(null);
      await api.deleteModel(id);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Модели самолётов</h1>
          <p className="page-subtitle">Управление таблицей aircraft_models (CRUD + характеристики иерархии)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>{editingId === null ? 'Добавить модель самолёта' : `Редактирование модели #${editingId}`}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="field">
            <label>Производитель</label>
            <select
              value={form.manufacturerId}
              onChange={(e) => setForm({ ...form, manufacturerId: Number(e.target.value) })}
              required
            >
              {manufacturers.map((mf) => (
                <option key={mf.id} value={mf.id}>
                  {mf.name}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Название модели</label>
            <input
              value={form.modelName}
              onChange={(e) => setForm({ ...form, modelName: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label>Тип в иерархии</label>
            <select
              value={form.aircraftType}
              onChange={(e) => setForm({ ...form, aircraftType: e.target.value as AircraftType })}
            >
              <option value="PASSENGER">Пассажирский</option>
              <option value="CARGO">Грузовой</option>
              <option value="REGIONAL">Региональный</option>
            </select>
          </div>
          <div className="field">
            <label>Вместимость (пасс.)</label>
            <input
              type="number"
              min={0}
              value={form.passengerCapacity}
              onChange={(e) => setForm({ ...form, passengerCapacity: Number(e.target.value) })}
              required
            />
          </div>
          <div className="field">
            <label>Грузоподъёмность (т)</label>
            <input
              type="number"
              min={0}
              step="0.1"
              value={form.cargoCapacityTons}
              onChange={(e) => setForm({ ...form, cargoCapacityTons: Number(e.target.value) })}
              required
            />
          </div>
          <div className="field">
            <label>Дальность полёта (км)</label>
            <input
              type="number"
              min={1}
              value={form.flightRangeKm}
              onChange={(e) => setForm({ ...form, flightRangeKm: Number(e.target.value) })}
              required
            />
          </div>
          <div className="field">
            <label>Расход горючего (л/ч)</label>
            <input
              type="number"
              min={1}
              step="10"
              value={form.fuelConsumptionLph}
              onChange={(e) => setForm({ ...form, fuelConsumptionLph: Number(e.target.value) })}
              required
            />
          </div>
          <div className="field">
            <label>Крейсерская скорость (км/ч)</label>
            <input
              type="number"
              min={1}
              value={form.cruiseSpeedKmh}
              onChange={(e) => setForm({ ...form, cruiseSpeedKmh: Number(e.target.value) })}
              required
            />
          </div>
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
                <th>Модель</th>
                <th>Производитель</th>
                <th>Тип</th>
                <th>Пасс.</th>
                <th>Груз (т)</th>
                <th>Дальность (км)</th>
                <th>Расход (л/ч)</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {models.map((m) => (
                <tr key={m.id}>
                  <td>{m.id}</td>
                  <td><strong>{m.modelName}</strong></td>
                  <td>{m.manufacturerName}</td>
                  <td>
                    <span className={`badge badge-${m.aircraftType}`}>
                      {AIRCRAFT_TYPE_LABELS[m.aircraftType]}
                    </span>
                  </td>
                  <td>{m.passengerCapacity}</td>
                  <td>{m.cargoCapacityTons}</td>
                  <td>{m.flightRangeKm}</td>
                  <td>{m.fuelConsumptionLph}</td>
                  <td>
                    <div className="actions">
                      <button className="btn btn-sm" onClick={() => startEdit(m)}>
                        Изменить
                      </button>
                      <button className="btn btn-sm btn-danger" onClick={() => void handleDelete(m.id)}>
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
