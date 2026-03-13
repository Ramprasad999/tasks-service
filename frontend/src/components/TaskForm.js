import React, { useEffect, useState } from 'react';
import { createTask, getUsers } from '../services/api';

const defaultState = {
  title: '',
  description: '',
  dateTime: '',
  priority: 'MEDIUM',
  assignedUserId: ''
};

function TaskForm({ token, session, onTaskCreated }) {
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState(defaultState);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [loadingUsers, setLoadingUsers] = useState(true);

  useEffect(() => {
    const loadUsers = async () => {
      setLoadingUsers(true);
      try {
        const response = await getUsers(token);
        const mergedUsers = response.length > 0 ? response : [session];
        setUsers(mergedUsers);
        setForm((current) => ({
          ...current,
          assignedUserId: current.assignedUserId || mergedUsers[0].id
        }));
      } catch (err) {
        const fallbackUser = {
          id: session.id,
          name: session.name,
          username: session.username,
          role: session.role
        };
        setUsers([fallbackUser]);
        setForm((current) => ({
          ...current,
          assignedUserId: current.assignedUserId || fallbackUser.id
        }));
        setError(err.response?.data?.message || 'Failed to load users. Defaulting to your account.');
      } finally {
        setLoadingUsers(false);
      }
    };

    loadUsers();
  }, [session, token]);

  const handleChange = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setSaving(true);
    setError('');

    try {
      await createTask(token, {
        ...form,
        assignedUserId: Number(form.assignedUserId)
      });
      setForm({
        ...defaultState,
        assignedUserId: users[0]?.id || ''
      });
      onTaskCreated();
    } catch (err) {
      setError(err.response?.data?.message || 'Task creation failed');
    } finally {
      setSaving(false);
    }
  };

  return (
    <section className="panel">
      <div className="panel-header">
        <h2>Create Task</h2>
      </div>
      <form className="task-form" onSubmit={handleSubmit}>
        <label>
          Title
          <input name="title" value={form.title} onChange={handleChange} required />
        </label>
        <label>
          Description
          <textarea name="description" value={form.description} onChange={handleChange} rows="4" required />
        </label>
        <label>
          DateTime
          <input name="dateTime" type="datetime-local" value={form.dateTime} onChange={handleChange} required />
        </label>
        <label>
          Priority
          <select name="priority" value={form.priority} onChange={handleChange}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </label>
        <label>
          Assigned User
          <select
            name="assignedUserId"
            value={form.assignedUserId}
            onChange={handleChange}
            required
            disabled={loadingUsers || users.length === 0}
          >
            {users.map((user) => (
              <option key={user.id} value={user.id}>
                {user.name} ({user.role})
              </option>
            ))}
          </select>
        </label>
        {error ? <div className="error-banner">{error}</div> : null}
        <button type="submit" disabled={saving}>
          {saving ? 'Saving...' : 'Create Task'}
        </button>
      </form>
    </section>
  );
}

export default TaskForm;
