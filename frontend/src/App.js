import React, { useState } from 'react';
import Dashboard from './components/Dashboard';
import LoginPage from './components/LoginPage';

function App() {
  const [session, setSession] = useState(() => {
    const stored = localStorage.getItem('tasks-service-session');
    return stored ? JSON.parse(stored) : null;
  });

  const handleLogin = (loginResponse) => {
    localStorage.setItem('tasks-service-session', JSON.stringify(loginResponse));
    setSession(loginResponse);
  };

  const handleLogout = () => {
    localStorage.removeItem('tasks-service-session');
    setSession(null);
  };

  if (!session) {
    return <LoginPage onLogin={handleLogin} />;
  }

  return <Dashboard session={session} onLogout={handleLogout} />;
}

export default App;
