import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { msg } from '../api';

export default function Events({ user }) {
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [qty, setQty] = useState({});
  const [note, setNote] = useState('');

  const load = () =>
    api.get('/events', { params: { q, page, size: 6 } })
      .then((r) => setData(r.data))
      .catch((e) => setNote(msg(e)));

  useEffect(() => { load(); }, [page]);

  const search = (e) => {
    e.preventDefault();
    page === 0 ? load() : setPage(0);
  };

  const book = async (id) => {
    try {
      await api.post('/bookings', { eventId: id, quantity: Number(qty[id] || 1) });
      setNote('Booked. Find it under My bookings.');
      load();
    } catch (e) {
      setNote(msg(e));
    }
  };

  return (
    <>
      <form className="search" onSubmit={search}>
        <input placeholder="Search by event or venue" value={q} onChange={(e) => setQ(e.target.value)} />
        <button className="primary">Search</button>
      </form>
      {note && <p className="note">{note}</p>}
      <ul className="events">
        {data.content.map((ev) => {
          const d = new Date(ev.eventDate);
          return (
            <li key={ev.id}>
              <div className="date">
                <b>{d.getDate()}</b>
                <span>{d.toLocaleString('en', { month: 'short' })}</span>
              </div>
              <div className="info">
                <h2>{ev.title}</h2>
                <p>{ev.venue} · {d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</p>
                <p className="muted">{ev.description}</p>
              </div>
              <div className="buy">
                <strong>{Number(ev.price) === 0 ? 'Free' : `₹${ev.price}`}</strong>
                {ev.availableSeats === 0 ? (
                  <span className="sold">Sold out</span>
                ) : user ? (
                  <>
                    <span className="muted">{ev.availableSeats} left</span>
                    <select value={qty[ev.id] || 1} onChange={(e) => setQty({ ...qty, [ev.id]: e.target.value })}>
                      {[1, 2, 3, 4, 5].map((n) => <option key={n}>{n}</option>)}
                    </select>
                    <button className="primary" onClick={() => book(ev.id)}>Book</button>
                  </>
                ) : (
                  <Link to="/login">Log in to book</Link>
                )}
              </div>
            </li>
          );
        })}
      </ul>
      {data.content.length === 0 && <p className="muted">No events match your search.</p>}
      <div className="pager">
        <button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
        <span>Page {page + 1} of {Math.max(data.totalPages, 1)}</span>
        <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
      </div>
    </>
  );
}
