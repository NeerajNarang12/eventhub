import { useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import Events from './pages/Events.jsx';
import Login from './pages/Login.jsx';
import MyBookings from './pages/MyBookings.jsx';
import Admin from './pages/Admin.jsx';

export default function App() {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));
  const navigate = useNavigate();

  const login = (res) => {
    localStorage.setItem('token', res.token);
    localStorage.setItem('user', JSON.stringify({ name: res.name, role: res.role }));
    setUser({ name: res.name, role: res.role });
    navigate('/');
  };
  const logout = () => {
    localStorage.clear();
    setUser(null);
    navigate('/');
  };

  return (
    <>
      <header className="bar">
        <Link to="/" className="brand">EventHub</Link>
        <nav>
          <Link to="/">Events</Link>
          {user && <Link to="/bookings">My bookings</Link>}
          {user?.role === 'ADMIN' && <Link to="/admin">Admin</Link>}
          {user ? <button className="link" onClick={logout}>Log out ({user.name})</button> : <Link to="/login">Log in</Link>}
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Events user={user} />} />
          <Route path="/login" element={<Login onLogin={login} />} />
          <Route path="/bookings" element={user ? <MyBookings /> : <Navigate to="/login" />} />
          <Route path="/admin" element={user?.role === 'ADMIN' ? <Admin /> : <Navigate to="/" />} />
        </Routes>
      </main>
    </>
  );
}
