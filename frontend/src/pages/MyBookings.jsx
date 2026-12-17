import { useEffect, useState } from 'react';
import api, { msg } from '../api';

export default function MyBookings() {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState('');
  const load = () => api.get('/bookings/my').then((r) => setRows(r.data)).catch((e) => setError(msg(e)));
  useEffect(() => { load(); }, []);

  const cancel = async (id) => {
    try { await api.delete(`/bookings/${id}`); load(); } catch (e) { setError(msg(e)); }
  };

  return (
    <div className="panel">
      <h1>My bookings</h1>
      {error && <p className="error">{error}</p>}
      {rows.length === 0 && <p className="muted">You haven't booked anything yet. Pick an event on the Events page.</p>}
      <table>
        <tbody>
          {rows.map((b) => (
            <tr key={b.id}>
              <td>{b.eventTitle}</td>
              <td>{b.quantity} ticket(s)</td>
              <td>₹{b.totalPrice}</td>
              <td className={b.status === 'CANCELLED' ? 'sold' : ''}>{b.status.toLowerCase()}</td>
              <td>{b.status === 'CONFIRMED' && <button className="link" onClick={() => cancel(b.id)}>Cancel</button>}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
