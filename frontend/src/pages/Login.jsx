import { useState } from 'react';
import api, { msg } from '../api';

export default function Login({ onLogin }) {
  const [signup, setSignup] = useState(false);
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const { data } = await api.post(signup ? '/auth/register' : '/auth/login', form);
      onLogin(data);
    } catch (err) {
      setError(msg(err));
    }
  };

  return (
    <form className="panel narrow" onSubmit={submit}>
      <h1>{signup ? 'Create your account' : 'Log in'}</h1>
      {signup && <input placeholder="Full name" value={form.name} onChange={set('name')} required />}
      <input type="email" placeholder="Email" value={form.email} onChange={set('email')} required />
      <input type="password" placeholder="Password (min 6 characters)" value={form.password} onChange={set('password')} required />
      {error && <p className="error">{error}</p>}
      <button className="primary">{signup ? 'Create account' : 'Log in'}</button>
      <button type="button" className="link" onClick={() => setSignup(!signup)}>
        {signup ? 'I already have an account' : 'I need an account'}
      </button>
    </form>
  );
}
