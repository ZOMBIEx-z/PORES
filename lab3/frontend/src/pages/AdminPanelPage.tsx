import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { CHARTER_STATUS_LABELS, type CharterRequest, type CharterStatus, type User } from '../types';

export default function AdminPanelPage() {
  const [charters, setCharters] = useState<CharterRequest[]>([]);
  const [users, setUsers] = useState<User[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [allCharters, allUsers] = await Promise.all([
        api.getAllCharters(),
        api.getUsers(),
      ]);
      setCharters(allCharters);
      setUsers(allUsers);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Ошибка загрузки данных админ-панели');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const handleStatusChange = async (id: number, status: CharterStatus) => {
    setError(null);
    setSuccess(null);
    try {
      await api.updateCharterStatus(id, status);
      setSuccess(`Статус заявки #${id} обновлён на «${CHARTER_STATUS_LABELS[status]}».`);
      setCharters(await api.getAllCharters());
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось обновить статус');
    }
  };

  const handleDelete = async (id: number) => {
    setError(null);
    setSuccess(null);
    try {
      await api.deleteCharter(id);
      setSuccess(`Заявка #${id} удалена.`);
      setCharters(await api.getAllCharters());
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Не удалось удалить заявку');
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Панель администратора</h1>
          <p className="page-subtitle">Управление справочниками, заявками клиентов и учётными записями</p>
        </div>
        <div className="actions">
          <Link className="btn btn-primary btn-sm" to="/airlines">Авиакомпании</Link>
          <Link className="btn btn-primary btn-sm" to="/aircrafts">Самолёты</Link>
          <Link className="btn btn-primary btn-sm" to="/models">Модели</Link>
          <Link className="btn btn-primary btn-sm" to="/manufacturers">Производители</Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <h2>Все чартерные заявки</h2>
        {loading ? (
          <div className="empty">Загрузка...</div>
        ) : charters.length === 0 ? (
          <div className="empty">Заявок пока нет</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Клиент</th>
                  <th>Борт</th>
                  <th>Маршрут</th>
                  <th>Дата</th>
                  <th>Пасс. / Груз</th>
                  <th>Статус</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                {charters.map((c) => (
                  <tr key={c.id}>
                    <td>#{c.id}</td>
                    <td>
                      <strong>{c.userFullName}</strong>
                      <div className="page-subtitle">@{c.username}</div>
                    </td>
                    <td>{c.registrationNumber} ({c.modelName})</td>
                    <td>{c.routeFrom} → {c.routeTo}</td>
                    <td>{c.departureDate}</td>
                    <td>{c.passengerCount} / {c.cargoTons.toFixed(1)} т</td>
                    <td>
                      <span className={`badge badge-${c.status}`}>
                        {CHARTER_STATUS_LABELS[c.status]}
                      </span>
                    </td>
                    <td>
                      <div className="actions">
                        {c.status !== 'CANCELLED' && (
                          <select
                            className="inline-select"
                            value={c.status}
                            onChange={(e) => void handleStatusChange(c.id, e.target.value as CharterStatus)}
                          >
                            <option value="PENDING">Ожидает</option>
                            <option value="APPROVED">Одобрена</option>
                            <option value="REJECTED">Отклонена</option>
                          </select>
                        )}
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => void handleDelete(c.id)}
                        >
                          Удалить
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="card">
        <h2>Пользователи системы</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Логин</th>
                <th>Email</th>
                <th>Имя</th>
                <th>Роли</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.id}</td>
                  <td><strong>{u.username}</strong></td>
                  <td>{u.email}</td>
                  <td>{u.fullName}</td>
                  <td>
                    <div className="actions">
                      {u.roles.map((r) => (
                        <span
                          key={r}
                          className={`role-chip ${r === 'ROLE_ADMIN' ? 'role-chip-ADMIN' : ''}`}
                        >
                          {r.replace('ROLE_', '')}
                        </span>
                      ))}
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
