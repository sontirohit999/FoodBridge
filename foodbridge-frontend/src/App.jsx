import { Navigate, Route, Routes } from "react-router-dom";
import AppShell from "./components/AppShell";
import ProtectedRoute, { GuestRoute } from "./components/ProtectedRoute";
import { useAuth } from "./context/AuthContext";
import AdminDashboard from "./pages/AdminDashboard";
import DonorDashboard from "./pages/DonorDashboard";
import ListingsPage from "./pages/ListingsPage";
import Login from "./pages/Login";
import MembersPage from "./pages/MembersPage";
import ModerationPage from "./pages/ModerationPage";
import NotFound from "./pages/NotFound";
import NotificationsPage from "./pages/NotificationsPage";
import OrganizationsPage from "./pages/OrganizationsPage";
import PickupsPage from "./pages/PickupsPage";
import RecipientDashboard from "./pages/RecipientDashboard";
import Register from "./pages/Register";
import ReservationsPage from "./pages/ReservationsPage";
import UsersPage from "./pages/UsersPage";
import VerificationsPage from "./pages/VerificationsPage";
import VolunteerDashboard from "./pages/VolunteerDashboard";
import { getDashboardPath } from "./utils/format";

function HomeRedirect() {
  const { user, isAuthenticated } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <Navigate to={getDashboardPath(user.role)} replace />;
}

function shell(element, roles) {
  return (
    <ProtectedRoute roles={roles}>
      {element}
    </ProtectedRoute>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route
        path="/login"
        element={
          <GuestRoute>
            <Login />
          </GuestRoute>
        }
      />
      <Route
        path="/register"
        element={
          <GuestRoute>
            <Register />
          </GuestRoute>
        }
      />

      <Route
        element={
          <ProtectedRoute>
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/donor-dashboard" element={shell(<DonorDashboard />, ["DONOR", "ADMIN"])} />
        <Route path="/recipient-dashboard" element={shell(<RecipientDashboard />, ["RECIPIENT", "ADMIN"])} />
        <Route path="/volunteer-dashboard" element={shell(<VolunteerDashboard />, ["VOLUNTEER", "ADMIN"])} />
        <Route path="/admin-dashboard" element={shell(<AdminDashboard />, ["ADMIN"])} />
        <Route path="/listings" element={shell(<ListingsPage />, ["DONOR", "RECIPIENT", "ADMIN"])} />
        <Route path="/reservations" element={shell(<ReservationsPage />, ["DONOR", "RECIPIENT", "ADMIN"])} />
        <Route path="/pickups" element={shell(<PickupsPage />, ["DONOR", "RECIPIENT", "VOLUNTEER", "ADMIN"])} />
        <Route path="/notifications" element={<NotificationsPage />} />
        <Route path="/organizations" element={shell(<OrganizationsPage />, ["DONOR", "RECIPIENT", "ADMIN"])} />
        <Route path="/members" element={shell(<MembersPage />, ["DONOR", "RECIPIENT", "ADMIN"])} />
        <Route path="/users" element={shell(<UsersPage />, ["ADMIN"])} />
        <Route path="/moderation" element={shell(<ModerationPage />, ["ADMIN"])} />
        <Route path="/verifications" element={shell(<VerificationsPage />, ["DONOR", "RECIPIENT", "ADMIN"])} />
      </Route>

      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}
