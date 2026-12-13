
import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../context/useAuth.js";

export default function ProtectedRoute({ adminOnly = false }) {
  const { user } = useAuth();

  if (!user || !localStorage.getItem("token")) {
    return <Navigate to="/login" replace />;
  }

  if (adminOnly && user.role !== "ADMIN") {
    return <Navigate to="/events" replace />;
  }

  return <Outlet />;
}
