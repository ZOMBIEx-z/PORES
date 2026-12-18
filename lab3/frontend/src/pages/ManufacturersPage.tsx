import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Manufacturer, ManufacturerPayload } from '../types';

const EMPTY_FORM: ManufacturerPayload = {
  name: '',
  country: '',
  foundedYear: 1960,
};

export default function ManufacturersPage() {
  const [items, setItems] = useState<Manufacturer[]>([]);
  const [form, setForm] = useState<ManufacturerPayload>(EMPTY_FORM);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setError(null);
      setItems(await api.getManufacturers());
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
        await api.createManufacturer(form);
      } else {
        await api.updateManufacturer(editingId, form);
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const startEdit = (item: Manufacturer) => {
    setEditingId(item.id);
    setForm({
      name: item.name,
      country: item.country,
      foundedYear: item.foundedYear,
    });
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Удалить производителя?')) return;
    try {
      setError(null);
      await api.deleteManufacturer(id);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Производители</h1>
          <p className="page-subtitle">Управление таблицей manufacturers (CRUD)</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <h2>{editingId === null ? 'Добавить производителя' : `Редактирование производителя #${editingId}`}</h2>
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
                <th>Страна</th>
                <th>Год основания</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {items.map((m) => (
                <tr key={m.id}>
                  <td>{m.id}</td>
                  <td><strong>{m.name}</strong></td>
                  <td>{m.country}</td>
                  <td>{m.foundedYear}</td>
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
