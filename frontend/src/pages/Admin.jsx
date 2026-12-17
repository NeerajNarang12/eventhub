import { useEffect, useState } from 'react';
import api, { msg } from '../api';

const empty = { title: '', description: '', venue: '', eventDate: '', price: '', capacity: '' };

export default function Admin() {
  const [stats, setStats] = useState(null);
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState(empty);
  const [note, setNote] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const load = () => {
    api.get('/bookings/admin/stats').then((r) => setStats(r.data));
    api.get('/bookings/admin/all').then((r) => setRows(r.data));
  };
  useEffect(() => { load(); }, []);

  const create = async (e) => {
    e.preventDefault();
    try {
      await api.post('/events', { ...form, price: Number(form.price), capacity: Number(form.capacity) });
      setForm(empty);
      setNote('Event published.');
    } catch (err) {
      setNote(msg(err));
    }
  };

  return (
    <>
      {stats && (
        <div className="stats">
          <div><b>{stats.confirmed}</b> confirmed bookings</div>
          <div><b>{stats.cancelled}</b> cancelled</div>
          <div><b>₹{stats.revenue}</b> revenue</div>
        </div>
      )}
      <form className="panel" onSubmit={create}>
        <h1>Publish an event</h1>
        <input placeholder="Title" value={form.title} onChange={set('title')} required />
        <input placeholder="Venue" value={form.venue} onChange={set('venue')} required />
        <input placeholder="Description" value={form.description} onChange={set('description')} />
        <input type="datetime-local" value={form.eventDate} onChange={set('eventDate')} required />
        <input type="number" min="0" placeholder="Ticket price (₹)" value={form.price} onChange={set('price')} required />
        <input type="number" min="1" placeholder="Capacity" value={form.capacity} onChange={set('capacity')} required />
        {note && <p className="note">{note}</p>}
        <button className="primary">Publish event</button>
      </form>
      <div className="panel">
        <h1>All bookings</h1>
        <table>
          <tbody>
            {rows.map((b) => (
              <tr key={b.id}>
                <td>{b.userEmail}</td><td>{b.eventTitle}</td><td>{b.quantity}</td><td>₹{b.totalPrice}</td>
                <td className={b.status === 'CANCELLED' ? 'sold' : ''}>{b.status.toLowerCase()}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
