
import { BrowserRouter, Routes, Route, Navigate, Link } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext.jsx";
import { useAuth } from "./context/useAuth.js";
import ProtectedRoute from "./components/ProtectedRoute";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Events from "./pages/Events";
import Bookings from "./pages/Bookings";
import AdminDashboard from "./pages/AdminDashboard";

function Navbar() {
  const { user, logout } = useAuth();

  return (
    <nav className="navbar">
      <Link to="/events" className="brand">Event Booking</Link>

      <div>
        {user ? (
          <>
            <span>{user.name}</span>
            <Link to="/events">Events</Link>
            <Link to="/bookings">My Bookings</Link>
            {user.role === "ADMIN" && <Link to="/admin">Admin</Link>}
            <button onClick={logout}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link to="/register">Register</Link>
          </>
        )}
      </div>
    </nav>
  );
}


function AppContent() {
  return (
    <>
      <Navbar />

      <Routes>
        <Route path="/" element={<Navigate to="/events" replace />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route element={<ProtectedRoute />}>
          <Route path="/events" element={<Events />} />
          <Route path="/bookings" element={<Bookings />} />
        </Route>

        <Route element={<ProtectedRoute adminOnly />}>
  <Route path="/admin" element={<AdminDashboard />} />
</Route>

        <Route path="*" element={<Navigate to="/events" replace />} />
      </Routes>
    </>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppContent />
      </AuthProvider>
    </BrowserRouter>
  );
}
