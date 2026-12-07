import { NavLink, Route, Routes } from 'react-router-dom';
import FleetDashboardPage from './pages/FleetDashboardPage';
import AirlinesPage from './pages/AirlinesPage';
import AircraftsPage from './pages/AircraftsPage';
import ModelsPage from './pages/ModelsPage';
import ManufacturersPage from './pages/ManufacturersPage';

export default function App() {
  return (
    <div className="layout">
      <header className="topbar">
        <div className="brand">
          PORES · Авиакомпания
          <span>Вариант 9 · ЛР №2</span>
        </div>
        <nav className="nav">
          <NavLink to="/" end>
            Аналитика флота
          </NavLink>
          <NavLink to="/airlines">Авиакомпании</NavLink>
          <NavLink to="/aircrafts">Самолёты</NavLink>
          <NavLink to="/models">Модели</NavLink>
          <NavLink to="/manufacturers">Производители</NavLink>
        </nav>
      </header>

      <main className="main">
        <Routes>
          <Route path="/" element={<FleetDashboardPage />} />
          <Route path="/airlines" element={<AirlinesPage />} />
          <Route path="/aircrafts" element={<AircraftsPage />} />
          <Route path="/models" element={<ModelsPage />} />
          <Route path="/manufacturers" element={<ManufacturersPage />} />
        </Routes>
      </main>
    </div>
  );
}
