import { Link, NavLink, Route, Routes, useNavigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth/AuthContext';
import ProtectedRoute from './auth/ProtectedRoute';
import FleetDashboardPage from './pages/FleetDashboardPage';
import AirlinesPage from './pages/AirlinesPage';
import AircraftsPage from './pages/AircraftsPage';
import ModelsPage from './pages/ModelsPage';
import ManufacturersPage from './pages/ManufacturersPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import CharterCabinetPage from './pages/CharterCabinetPage';
import AdminPanelPage from './pages/AdminPanelPage';
import ForbiddenPage from './pages/ForbiddenPage';

function AppShell() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  return (
    <div className="layout">
      <header className="topbar">
        <div className="brand">
          PORES · Авиакомпания
          <span>Вариант 9 · ЛР №4</span>
        </div>

        <nav className="nav">
          <NavLink to="/" end>Каталог и аналитика</NavLink>
          {user && <NavLink to="/charters">Личный кабинет</NavLink>}
          {isAdmin && (
            <>
              <NavLink to="/admin">Админ-панель</NavLink>
              <NavLink to="/airlines">Авиакомпании</NavLink>
              <NavLink to="/aircrafts">Самолёты</NavLink>
              <NavLink to="/models">Модели</NavLink>
              <NavLink to="/manufacturers">Производители</NavLink>
            </>
          )}
        </nav>

        <div className="topbar-right">
          {user ? (
            <>
              <span className="user-pill">
                {user.fullName}
                <span className={`role-chip ${isAdmin ? 'role-chip-ADMIN' : ''}`}>
                  {isAdmin ? 'ADMIN' : 'USER'}
                </span>
              </span>
              <button className="btn btn-sm" onClick={() => void handleLogout()}>
                Выйти ({user.username})
              </button>
            </>
          ) : (
            <>
              <Link className="btn btn-sm" to="/login">Войти</Link>
              <Link className="btn btn-primary btn-sm" to="/register">Регистрация</Link>
            </>
          )}
        </div>
      </header>

      <main className="main">
        <Routes>
          <Route path="/" element={<FleetDashboardPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/403" element={<ForbiddenPage />} />

          <Route
            path="/charters"
            element={
              <ProtectedRoute>
                <CharterCabinetPage />
              </ProtectedRoute>
            }
          />

          <Route
            path="/admin"
            element={
              <ProtectedRoute requireAdmin>
                <AdminPanelPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/airlines"
            element={
              <ProtectedRoute requireAdmin>
                <AirlinesPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/aircrafts"
            element={
              <ProtectedRoute requireAdmin>
                <AircraftsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/models"
            element={
              <ProtectedRoute requireAdmin>
                <ModelsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/manufacturers"
            element={
              <ProtectedRoute requireAdmin>
                <ManufacturersPage />
              </ProtectedRoute>
            }
          />
        </Routes>
      </main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AppShell />
    </AuthProvider>
  );
}
