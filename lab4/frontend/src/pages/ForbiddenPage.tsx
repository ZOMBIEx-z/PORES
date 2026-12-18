import { Link } from 'react-router-dom';

export default function ForbiddenPage() {
  return (
    <div className="card forbidden-card">
      <div className="forbidden-code">403</div>
      <h1>Доступ запрещён (Forbidden)</h1>
      <p className="page-subtitle" style={{ marginTop: 10, marginBottom: 20 }}>
        У вашей учётной записи недостаточно прав для просмотра этого раздела.
        Управление справочниками и панелью администратора доступно только пользователям с ролью <strong>ADMIN</strong>.
      </p>
      <div className="actions" style={{ justifyContent: 'center' }}>
        <Link className="btn btn-primary" to="/">На главную</Link>
        <Link className="btn" to="/charters">Личный кабинет</Link>
      </div>
    </div>
  );
}
