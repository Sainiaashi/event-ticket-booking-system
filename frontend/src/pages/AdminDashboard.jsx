
import { useEffect, useState } from "react";
import api from "../services/api";

const emptyForm = {
  eventCode: "",
  name: "",
  venue: "",
  category: "",
  dateTime: "",
  ticketPrice: "",
  availableSeats: "",
};

export default function AdminDashboard() {
  const [events, setEvents] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [seatInputs, setSeatInputs] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const fetchEvents = async () => {
    try {

      const response = await api.get("/events", {
        params: { page: 0, size: 100 },
      });

      const data = response.data;
      setEvents(Array.isArray(data) ? data : data.content || []);
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to load events."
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
        const data = response.data;
        setEvents(Array.isArray(data) ? data : data.content || []);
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

  const handleChange = (e) => {
    const { name, value } = e.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const resetForm = () => {
    setForm(emptyForm);
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    setError("");
    setMessage("");

    const payload = {
      ...form,
      ticketPrice: Number(form.ticketPrice),
      availableSeats: Number(form.availableSeats),
    };

    try {
      if (editingId) {
        await api.put(`/events/${editingId}`, payload);
        setMessage("Event updated successfully.");
      } else {
        await api.post("/events", payload);
        setMessage("Event created successfully.");
      }

      resetForm();
      await fetchEvents();
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to save event."
      );
    }
  };

  const handleEdit = (event) => {
    setEditingId(event.id);

    setForm({
      eventCode: event.eventCode,
      name: event.name,
      venue: event.venue,
      category: event.category,
      dateTime: event.dateTime.slice(0, 16),
      ticketPrice: String(event.ticketPrice),
      availableSeats: String(event.availableSeats),
    });

    setMessage("");
    setError("");

    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const handleDelete = async (eventId) => {
    if (
      !window.confirm(
        "Are you sure you want to delete this event?"
      )
    ) {
      return;
    }

    try {
      setError("");
      setMessage("");

      await api.delete(`/events/${eventId}`);

      setMessage("Event deleted successfully.");
      await fetchEvents();
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to delete event. It may have existing bookings."
      );
    }
  };

  const handleAddSeats = async (eventId) => {
    const seats = Number(seatInputs[eventId]);

    if (!Number.isInteger(seats) || seats < 1) {
      setError("Enter a valid number of seats (minimum 1).");
      return;
    }

    try {
      setError("");
      setMessage("");

      await api.post(`/events/${eventId}/add-seats`, {
        seats,
      });

      setMessage(`${seats} seats added successfully.`);
      setSeatInputs((previous) => ({
        ...previous,
        [eventId]: "",
      }));

      await fetchEvents();
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Unable to add seats."
      );
    }
  };

  return (
    <main className="container admin-container">
      <h1>Admin Dashboard</h1>
      <p>Manage events, availability and ticket inventory.</p>

      {message && (
        <p className="success-message">{message}</p>
      )}

      {error && (
        <p className="error-message">{error}</p>
      )}

      <section className="admin-form-section">
        <h2>{editingId ? "Update Event" : "Create New Event"}</h2>

        <form onSubmit={handleSubmit} className="admin-form">
          <label>
            Event Code
            <input
              name="eventCode"
              value={form.eventCode}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Event Name
            <input
              name="name"
              value={form.name}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Venue
            <input
              name="venue"
              value={form.venue}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Category
            <input
              name="category"
              value={form.category}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Date and Time
            <input
              type="datetime-local"
              name="dateTime"
              value={form.dateTime}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Ticket Price (₹)
            <input
              type="number"
              name="ticketPrice"
              min="0"
              step="0.01"
              value={form.ticketPrice}
              onChange={handleChange}
              required
            />
          </label>

          <label>
            Available Seats
            <input
              type="number"
              name="availableSeats"
              min="0"
              step="1"
              value={form.availableSeats}
              onChange={handleChange}
              required
            />
          </label>

          <div className="admin-form-actions">
            <button type="submit">
              {editingId ? "Update Event" : "Create Event"}
            </button>

            {editingId && (
              <button type="button" onClick={resetForm}>
                Cancel Edit
              </button>
            )}
          </div>
        </form>
      </section>

      <section className="admin-events-section">
        <h2>Manage Events</h2>

        {loading ? (
          <p>Loading events...</p>
        ) : events.length === 0 ? (
          <p>No events found.</p>
        ) : (
          <div className="admin-event-list">
            {events.map((event) => (
              <article className="admin-event-card" key={event.id}>
                <div>
                  <h3>{event.name}</h3>
                  <p>Code: {event.eventCode}</p>
                  <p>Venue: {event.venue}</p>
                  <p>Category: {event.category}</p>
                  <p>
                    Date: {new Date(event.dateTime).toLocaleString()}
                  </p>
                  <p>Price: ₹{event.ticketPrice}</p>
                  <p>Available seats: {event.availableSeats}</p>
                </div>

                <div className="admin-event-actions">
                  <button onClick={() => handleEdit(event)}>
                    Edit
                  </button>

                  <button
                    className="delete-button"
                    onClick={() => handleDelete(event.id)}
                  >
                    Delete
                  </button>

                  <div className="add-seats-control">
                    <input
                      type="number"
                      min="1"
                      step="1"
                      placeholder="Number of seats"
                      value={seatInputs[event.id] ?? ""}
                      onChange={(e) =>
                        setSeatInputs((previous) => ({
                          ...previous,
                          [event.id]: e.target.value,
                        }))
                      }
                    />

                    <button
                      onClick={() => handleAddSeats(event.id)}
                    >
                      Add Seats
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}
