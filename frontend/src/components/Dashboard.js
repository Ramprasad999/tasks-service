import React, { useEffect, useState } from 'react';
import TaskForm from './TaskForm';
import TaskList from './TaskList';
import { approveTask, exportTasks, getTasks, rejectTask } from '../services/api';

function Dashboard({ session, onLogout }) {
  const [tasks, setTasks] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const fetchTasks = async () => {
    setLoading(true);
    setError('');
    try {
      const response = await getTasks(session.token);
      setTasks(response);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load tasks');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTasks();
  }, []);

  const groupedCounts = {
    PENDING: tasks.filter((task) => task.status === 'PENDING').length,
    APPROVED: tasks.filter((task) => task.status === 'APPROVED').length,
    REJECTED: tasks.filter((task) => task.status === 'REJECTED').length
  };

  const handleApprove = async (taskId) => {
    try {
      await approveTask(session.token, taskId);
      fetchTasks();
    } catch (err) {
      setError(err.response?.data?.message || 'Approval failed');
    }
  };

  const handleReject = async (taskId) => {
    try {
      await rejectTask(session.token, taskId);
      fetchTasks();
    } catch (err) {
      setError(err.response?.data?.message || 'Rejection failed');
    }
  };

  const handleExport = async () => {
    const blob = await exportTasks(session.token);
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'tasks.csv';
    link.click();
    window.URL.revokeObjectURL(url);
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">workflow console</p>
          <h1>Tasks Service</h1>
        </div>
        <div className="topbar-actions">
          <span className="user-pill">
            {session.name} | {session.role}
          </span>
          <button className="secondary" onClick={handleExport}>
            Export CSV
          </button>
          <button className="secondary" onClick={onLogout}>
            Logout
          </button>
        </div>
      </header>

      <section className="summary-grid">
        <div className="summary-card pending">
          <span>Pending</span>
          <strong>{groupedCounts.PENDING}</strong>
        </div>
        <div className="summary-card approved">
          <span>Approved</span>
          <strong>{groupedCounts.APPROVED}</strong>
        </div>
        <div className="summary-card rejected">
          <span>Rejected</span>
          <strong>{groupedCounts.REJECTED}</strong>
        </div>
      </section>

      {error ? <div className="error-banner">{error}</div> : null}

      <div className="content-grid">
        <TaskForm token={session.token} session={session} onTaskCreated={fetchTasks} />
        {loading ? <section className="panel">Loading tasks...</section> : null}
        {!loading ? (
          <TaskList tasks={tasks} role={session.role} onApprove={handleApprove} onReject={handleReject} />
        ) : null}
      </div>
    </div>
  );
}

export default Dashboard;
