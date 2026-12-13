
import { useEffect, useState } from "react";
import api from "../services/api";

export default function Bookings() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const fetchBookings = async () => {
    try {

      const response = await api.get("/bookings/me");
      setBookings(response.data);
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to load bookings."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
  let ignore = false;

  const loadEvents = async () => {
    try {
      const response = await api.get("/events", {
        params: { page: 0, size: 50 },
      });

      if (!ignore) {
        setBookings(response.data);
        setError("");
      }
    } catch (err) {
      if (!ignore) {
        setError(
          err.response?.data?.detail ||
          err.response?.data?.message ||
          "Unable to load events."
        );
      }
    } finally {
      if (!ignore) {
        setLoading(false);
      }
    }
  };

  loadEvents();

  return () => {
    ignore = true;
  };
}, []);

  const cancelBooking = async (bookingId) => {
    const confirmed = window.confirm(
      "Are you sure you want to cancel this booking?"
    );

    if (!confirmed) return;

    try {
      setMessage("");
      setError("");

      await api.post(`/bookings/${bookingId}/cancel`);

      setMessage("Booking cancelled successfully.");
      await fetchBookings();
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to cancel booking."
      );
    }
  };

  if (loading) return <p>Loading your bookings...</p>;

  return (
    <main className="container">
      <h1>My Bookings</h1>

      {message && <p className="success-message">{message}</p>}
      {error && <p className="error-message">{error}</p>}

      {bookings.length === 0 ? (
        <p>You haven't made any bookings yet.</p>
      ) : (
        <div className="event-grid">
          {bookings.map((booking) => (
            <article className="event-card" key={booking.id}>
              <h2>{booking.eventName}</h2>

              <p><strong>Booking ID:</strong> {booking.id}</p>
              <p><strong>Tickets:</strong> {booking.tickets}</p>
              <p><strong>Total:</strong> ₹{booking.totalPrice}</p>

              <p>
                <strong>Booked on:</strong>{" "}
                {new Date(booking.bookingTime).toLocaleString()}
              </p>

              <p>
                <strong>Status:</strong> {booking.status}
              </p>

              {booking.status === "CONFIRMED" && (
                <button
                  onClick={() => cancelBooking(booking.id)}
                >
                  Cancel Booking
                </button>
              )}
            </article>
          ))}
        </div>
      )}
    </main>
  );
}
