import React, { useState } from 'react';

function TaskList({ tasks, role, onApprove, onReject }) {
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [sortBy, setSortBy] = useState('DATE');

  const filtered = statusFilter === 'ALL' ? tasks : tasks.filter((task) => task.status === statusFilter);
  const filteredTasks = [...filtered].sort((a, b) => {
    if (sortBy === 'PRIORITY') {
      const rank = { HIGH: 0, MEDIUM: 1, LOW: 2 };
      return rank[a.priority] - rank[b.priority];
    }
    return new Date(a.dateTime) - new Date(b.dateTime);
  });

  return (
    <section className="panel">
      <div className="panel-header split">
        <h2>Task List</h2>
        <div className="toolbar">
          <select value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}>
            <option value="ALL">All statuses</option>
            <option value="PENDING">Pending</option>
            <option value="APPROVED">Approved</option>
            <option value="REJECTED">Rejected</option>
          </select>
          <select value={sortBy} onChange={(event) => setSortBy(event.target.value)}>
            <option value="DATE">Sort by date</option>
            <option value="PRIORITY">Sort by priority</option>
          </select>
        </div>
      </div>
      <div className="task-grid">
        {filteredTasks.map((task) => (
          <article className={`task-card status-${task.status.toLowerCase()}`} key={task.id}>
            <div className="task-card-header">
              <h3>{task.title}</h3>
              <span className="badge">{task.priority}</span>
            </div>
            <p>{task.description}</p>
            <dl>
              <div>
                <dt>Status</dt>
                <dd>{task.status}</dd>
              </div>
              <div>
                <dt>Assigned</dt>
                <dd>{task.assignedUsername}</dd>
              </div>
              <div>
                <dt>Due</dt>
                <dd>{new Date(task.dateTime).toLocaleString()}</dd>
              </div>
            </dl>
            {(role === 'MANAGER' || role === 'ADMIN') && task.status === 'PENDING' ? (
              <div className="actions">
                <button className="approve" onClick={() => onApprove(task.id)}>
                  Approve
                </button>
                <button className="reject" onClick={() => onReject(task.id)}>
                  Reject
                </button>
              </div>
            ) : null}
          </article>
        ))}
      </div>
    </section>
  );
}

export default TaskList;
