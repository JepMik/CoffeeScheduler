import './Navbar.css';
import { Link, useLocation } from 'react-router-dom';

// Define the props for the Navbar component


export function Navbar() {
    const location = useLocation();
  return (
    <nav className="navbar">
      <div className="navbar-brand">CoffeeScheduler</div>
      <div className="navbar-menu">
        <Link to="/users" className={location.pathname == "/users" ? "active" : ""} >Users</Link>
        <Link to="/meetings" className={location.pathname == "/meetings" ? "active" : ""}>Meetings</Link>
      </div>
    </nav>
  );
}
