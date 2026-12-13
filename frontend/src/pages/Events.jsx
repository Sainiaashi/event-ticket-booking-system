
import { useEffect, useState } from "react";
import api from "../services/api";

const initialFilters = {
  name: "",
  venue: "",
  category: "",
  dateFrom: "",
  dateTo: "",
  minPrice: "",
  maxPrice: "",
};

export default function Events() {
  const [events, setEvents] = useState([]);
  const [filters, setFilters] = useState(initialFilters);
  const [quantities, setQuantities] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [bookingMessage, setBookingMessage] = useState("");
  const [bookingError, setBookingError] = useState("");

  const fetchEvents = async (searchFilters = null) => {
    try {

      let response;

      if (searchFilters) {
        const params = Object.fromEntries(
          Object.entries(searchFilters).filter(
            ([, value]) => value !== ""
          )
        );

        response = await api.get("/events/search", {
          params: { ...params, page: 0, size: 50 },
        });
      } else {
        response = await api.get("/events", {
          params: { page: 0, size: 50 },
        });
      }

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

  const handleFilterChange = (e) => {
    const { name, value } = e.target;

    setFilters((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const handleSearch = (e) => {
    e.preventDefault();

    if (
      filters.minPrice !== "" &&
      filters.maxPrice !== "" &&
      Number(filters.minPrice) > Number(filters.maxPrice)
    ) {
      setError("Minimum price cannot exceed maximum price.");
      return;
    }

    if (
      filters.dateFrom &&
      filters.dateTo &&
      filters.dateFrom > filters.dateTo
    ) {
      setError("Start date cannot be after end date.");
      return;
    }

    setBookingMessage("");
    setBookingError("");
    fetchEvents(filters);
  };

  const clearFilters = () => {
    setFilters(initialFilters);
    setBookingMessage("");
    setBookingError("");
    fetchEvents();
  };

  const handleBooking = async (eventId) => {
    try {
      setBookingMessage("");
      setBookingError("");

      const tickets = Number(quantities[eventId] ?? 1);

      if (!Number.isInteger(tickets) || tickets < 1) {
        setBookingError("Please enter a valid ticket quantity.");
        return;
      }

      const response = await api.post(`/events/${eventId}/book`, {
        tickets,
      });

      const booking = response.data;

      setBookingMessage(
        `Booking confirmed! ${booking.tickets} ticket(s) for ${booking.eventName}. Total: ₹${booking.totalPrice}. Booking ID: ${booking.id}`
      );

      setQuantities((previous) => ({
        ...previous,
        [eventId]: 1,
      }));

      await fetchEvents(filters === initialFilters ? null : filters);
    } catch (err) {
      setBookingError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        "Booking failed. Please try again."
      );
    }
  };

  return (
    <main className="container">
      <h1>Upcoming Events</h1>

      {/* Search and filters */}
      <section className="filter-section">
        <h2>Find Your Event</h2>

        <form onSubmit={handleSearch} className="filter-form">
          <input
            name="name"
            placeholder="Search event name"
            value={filters.name}
            onChange={handleFilterChange}
          />

          <input
            name="venue"
            placeholder="Search venue"
            value={filters.venue}
            onChange={handleFilterChange}
          />

          <input
            name="category"
            placeholder="Category"
            value={filters.category}
            onChange={handleFilterChange}
          />

          <label>
            From date and time
            <input
              type="datetime-local"
              name="dateFrom"
              value={filters.dateFrom}
              onChange={handleFilterChange}
            />
          </label>

          <label>
            To date and time
            <input
              type="datetime-local"
              name="dateTo"
              value={filters.dateTo}
              onChange={handleFilterChange}
            />
          </label>

          <input
            type="number"
            name="minPrice"
            min="0"
            step="0.01"
            placeholder="Minimum price"
            value={filters.minPrice}
            onChange={handleFilterChange}
          />

          <input
            type="number"
            name="maxPrice"
            min="0"
            step="0.01"
            placeholder="Maximum price"
            value={filters.maxPrice}
            onChange={handleFilterChange}
          />

          <div className="filter-actions">
            <button type="submit">Search Events</button>
            <button type="button" onClick={clearFilters}>
              Clear Filters
            </button>
          </div>
        </form>
      </section>

      {bookingMessage && (
        <p className="success-message">{bookingMessage}</p>
      )}

      {bookingError && (
        <p className="error-message">{bookingError}</p>
      )}

      {error && (
        <p className="error-message">{error}</p>
      )}

      {loading ? (
        <p>Loading events...</p>
      ) : events.length === 0 ? (
        <p>No matching upcoming events found.</p>
      ) : (
        <div className="event-grid">
          {events.map((event) => {
            const started = new Date(event.dateTime) <= new Date();
            const soldOut = event.availableSeats <= 0;

            return (
              <article className="event-card" key={event.id}>
                <h2>{event.name}</h2>

                <p><strong>Event code:</strong> {event.eventCode}</p>
                <p><strong>Venue:</strong> {event.venue}</p>
                <p><strong>Category:</strong> {event.category}</p>

                <p>
                  <strong>Date:</strong>{" "}
                  {new Date(event.dateTime).toLocaleString()}
                </p>

                <p><strong>Price:</strong> ₹{event.ticketPrice}</p>
                <p>
                  <strong>Available seats:</strong>{" "}
                  {event.availableSeats}
                </p>

                {started || soldOut ? (
                  <button disabled>
                    {started ? "Event Started" : "Sold Out"}
                  </button>
                ) : (
                  <>
                    <label>
                      Number of tickets
                      <input
                        type="number"
                        min="1"
                        max={event.availableSeats}
                        value={quantities[event.id] ?? 1}
                        onChange={(e) =>
                          setQuantities((previous) => ({
                            ...previous,
                            [event.id]: e.target.value,
                          }))
                        }
                      />
                    </label>

                    <button
                      onClick={() => handleBooking(event.id)}
                    >
                      Book Tickets
                    </button>
                  </>
                )}
              </article>
            );
          })}
        </div>
      )}
    </main>
  );
}
