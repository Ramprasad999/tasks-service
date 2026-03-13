import React, { useState } from 'react';
import { login } from '../services/api';

function LoginPage({ onLogin }) {
  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');

    try {
      const response = await login(form);
      onLogin(response);
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-shell">
      <div className="login-card">
        <div>
          <p className="eyebrow">tasks-service</p>
          <h1>Task approvals, queued and governed.</h1>
          <p className="muted">Use one of the seeded users to access the workflow dashboard.</p>
        </div>
        <form className="login-form" onSubmit={handleSubmit}>
          <label>
            Username
            <input name="username" value={form.username} onChange={handleChange} placeholder="manager" />
          </label>
          <label>
            Password
            <input
              name="password"
              type="password"
              value={form.password}
              onChange={handleChange}
              placeholder="manager123"
            />
          </label>
          {error ? <div className="error-banner">{error}</div> : null}
          <button type="submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>
        <div className="seed-users">
          <strong>Seed users</strong>
          <span>admin / admin123</span>
          <span>manager / manager123</span>
          <span>user / user123</span>
        </div>
      </div>
    </div>
  );
}

export default LoginPage;
