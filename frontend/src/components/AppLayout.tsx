import { NavLink, Outlet } from "react-router-dom";

const navigation = [
  { to: "/", label: "Dashboard", icon: "⌂", end: true },
  { to: "/beneficiaries", label: "Bénéficiaires", icon: "♧" },
  { to: "/transfers", label: "Virements", icon: "⇄" },
  { to: "/assistant", label: "Assistant IA", icon: "✳" },
];

export default function AppLayout() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <NavLink className="brand" to="/" aria-label="Banque, accueil">
          <span className="brand-mark">b.</span>
          <span className="brand-name">banque<span>espace client</span></span>
        </NavLink>

        <p className="sidebar-label">MENU</p>
        <nav className="primary-nav" aria-label="Navigation principale">
          {navigation.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-link${isActive ? " active" : ""}`}
            >
              <span className="nav-icon" aria-hidden="true">{item.icon}</span>
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <span className="connection-dot" />
          <span>Portail bancaire</span>
        </div>
      </aside>

      <div className="main-column">
        <header className="topbar">
          <span className="topbar-title">Espace client</span>
          <span className="topbar-caption">Vos informations bancaires</span>
        </header>
        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}