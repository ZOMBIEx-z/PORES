import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { useAuth } from '../auth/AuthContext';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [fullName, setFullName] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const validateClient = () => {
    const errs: Record<string, string> = {};
    if (username.trim().length < 3 || username.trim().length > 60) {
      errs.username = 'Логин должен содержать от 3 до 60 символов';
    } else if (!/^[a-zA-Z0-9._-]+$/.test(username.trim())) {
      errs.username = 'Допустимы только латинские буквы, цифры и . _ -';
    }
    if (!email.trim()) {
      errs.email = 'Email обязателен';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      errs.email = 'Некорректный формат email';
    }
    if (fullName.trim().length < 2) {
      errs.fullName = 'Введите имя (минимум 2 символа)';
    }
    if (password.length < 6) {
      errs.password = 'Пароль должен содержать минимум 6 символов';
    }
    if (password !== confirmPassword) {
      errs.confirmPassword = 'Пароли не совпадают';
    }
    return errs;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    const clientErrors = validateClient();
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      return;
    }
    setFieldErrors({});
    setSubmitting(true);
    try {
      await register({
        username: username.trim(),
        email: email.trim(),
        fullName: fullName.trim(),
        password,
        confirmPassword,
      });
      navigate('/charters', { replace: true });
    } catch (err) {
      if (err instanceof ApiError) {
        setFieldErrors(err.fieldErrors);
        setError(err.message);
      } else {
        setError('Ошибка регистрации');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="card auth-card">
      <h1>Регистрация</h1>
      <p className="page-subtitle">Создайте учётную запись клиента (роль USER)</p>

      {error && <div className="alert alert-error" style={{ marginTop: 14 }}>{error}</div>}

      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        <div className="field">
          <label htmlFor="reg-username">Логин</label>
          <input
            id="reg-username"
            type="text"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
            minLength={3}
            maxLength={60}
            pattern="^[a-zA-Z0-9._-]+$"
            className={fieldErrors.username ? 'input-invalid' : ''}
            placeholder="ivan.ivanov"
          />
          {fieldErrors.username && <span className="field-error">{fieldErrors.username}</span>}
        </div>

        <div className="field">
          <label htmlFor="reg-email">Email</label>
          <input
            id="reg-email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
            maxLength={120}
            className={fieldErrors.email ? 'input-invalid' : ''}
            placeholder="ivan@example.com"
          />
          {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
        </div>

        <div className="field">
          <label htmlFor="reg-fullname">Имя и фамилия</label>
          <input
            id="reg-fullname"
            type="text"
            value={fullName}
            onChange={(e) => setFullName(e.target.value)}
            required
            minLength={2}
            maxLength={120}
            className={fieldErrors.fullName ? 'input-invalid' : ''}
            placeholder="Иван Иванов"
          />
          {fieldErrors.fullName && <span className="field-error">{fieldErrors.fullName}</span>}
        </div>

        <div className="field">
          <label htmlFor="reg-password">Пароль</label>
          <input
            id="reg-password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={6}
            className={fieldErrors.password ? 'input-invalid' : ''}
            placeholder="Минимум 6 символов"
          />
          {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
        </div>

        <div className="field">
          <label htmlFor="reg-confirm">Подтверждение пароля</label>
          <input
            id="reg-confirm"
            type="password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            required
            className={fieldErrors.confirmPassword ? 'input-invalid' : ''}
            placeholder="Повторите пароль"
          />
          {fieldErrors.confirmPassword && <span className="field-error">{fieldErrors.confirmPassword}</span>}
        </div>

        <button className="btn btn-primary" type="submit" disabled={submitting}>
          {submitting ? 'Регистрация...' : 'Создать аккаунт'}
        </button>
      </form>

      <div className="auth-footer">
        Уже есть аккаунт? <Link to="/login">Войти</Link>
      </div>
    </div>
  );
}
