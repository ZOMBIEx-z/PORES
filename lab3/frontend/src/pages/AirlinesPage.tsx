import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Airline, AirlinePayload } from '../types';

const EMPTY_FORM: AirlinePayload = {
  name: '',
  iataCode: '',
  country: '',
  foundedYear: 2000,
  hubAirport: '',
};

export default function AirlinesPage() {
  const [items, setItems] = useState<Airline[]>([]);
  const [form, setForm] = useState<AirlinePayload>(EMPTY_FORM);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setError(null);
      setItems(await api.getAirlines());
    } catch (e) {
      setError((e as Error).message);
    }
  };

  useEffect(() => {
    void load();
  }, []);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      setError(null);
      if (editingId === null) {
        await api.createAirline(form);
      } else {
        await api.updateAirline(editingId, form);
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const startEdit = (item: Airline) => {
    setEditingId(item.id);
    setForm({
      name: item.name,
      iataCode: item.iataCode,
      country: item.country,
      foundedYear: item.foundedYear,
      hubAirport: item.hubAirport,
    });
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Удалить авиакомпанию?')) return;
    try {
      setError(null);
      await api.deleteAirline(id);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Авиакомпании</h1>
          <p className="page-subtitle">Управление таблицей airlines (CRUD)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>{editingId === null ? 'Добавить авиакомпанию' : `Редактирование авиакомпании #${editingId}`}</h2>
        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="field">
            <label>Название</label>
            <input
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label>Код IATA (2–3 симв.)</label>
            <input
              value={form.iataCode}
              maxLength={3}
              onChange={(e) => setForm({ ...form, iataCode: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label>Страна</label>
            <input
              value={form.country}
              onChange={(e) => setForm({ ...form, country: e.target.value })}
              required
            />
          </div>
          <div className="field">
            <label>Год основания</label>
            <input
              type="number"
              min={1900}
              max={2100}
              value={form.foundedYear}
              onChange={(e) => setForm({ ...form, foundedYear: Number(e.target.value) })}
              required
            />
          </div>
          <div className="field">
            <label>Базовый аэропорт</label>
            <input
              value={form.hubAirport}
              onChange={(e) => setForm({ ...form, hubAirport: e.target.value })}
              required
            />
          </div>
          <div className="actions">
            <button type="submit" className="btn btn-primary">
              {editingId === null ? 'Создать' : 'Сохранить'}
            </button>
            {editingId !== null && (
              <button
                type="button"
                className="btn"
                onClick={() => {
                  setEditingId(null);
                  setForm(EMPTY_FORM);
                }}
              >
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
                <th>Название</th>
                <th>IATA</th>
                <th>Страна</th>
                <th>Год</th>
                <th>Хаб</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {items.map((a) => (
                <tr key={a.id}>
                  <td>{a.id}</td>
                  <td><strong>{a.name}</strong></td>
                  <td>{a.iataCode}</td>
                  <td>{a.country}</td>
                  <td>{a.foundedYear}</td>
                  <td>{a.hubAirport}</td>
                  <td>
                    <div className="actions">
                      <button className="btn btn-sm" onClick={() => startEdit(a)}>
                        Изменить
                      </button>
                      <button className="btn btn-sm btn-danger" onClick={() => void handleDelete(a.id)}>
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
