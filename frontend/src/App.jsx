import React, { useState, useEffect } from 'react';
import {
  LayoutDashboard,
  Camera,
  Database
} from 'lucide-react';
import Sidebar from './components/Sidebar';
import Dashboard from './pages/Dashboard';
import Scanning from './pages/Scanning';
import DatabaseView from './pages/Database';
import Login from './pages/Login';
import Signup from './pages/Signup';
import { api } from './utils/api';
import { getToken, clearToken } from './utils/auth';
import { initializeProducts } from './utils/productDatabase';

export default function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [token, setToken] = useState(getToken());       // null = not logged in
  const [authPage, setAuthPage] = useState('login');    // 'login' or 'signup' when logged out
  const [userName, setUserName] = useState('');

  // When logged in: load products and the user's name. Also listen for forced logouts (401 from the backend)
  useEffect(() => {
    const handleLogout = () => setToken(null);
    window.addEventListener('shelfies-logout', handleLogout);

    if (token) {
      initializeProducts().catch((err) => console.warn('Could not load products:', err.message));
      api.getCurrentUser()
        .then((user) => setUserName(user.fullName))
        .catch(() => setUserName(''));
    }

    return () => window.removeEventListener('shelfies-logout', handleLogout);
  }, [token]);

  // Called by Login/Signup after the token is saved
  const handleLoggedIn = () => {
    setActiveTab('dashboard');
    setToken(getToken());
  };

  // Revokes the token on the backend (if it fails we still log out locally), then shows the login page
  const handleLogout = async () => {
    try {
      await api.logout();
    } catch (err) {
      console.warn('Logout request failed:', err.message);
    }
    clearToken();
  };

  // Not logged in -> only the login / sign up pages are reachable
  if (!token) {
    return authPage === 'login'
      ? <Login onLoggedIn={handleLoggedIn} onGoToSignup={() => setAuthPage('signup')} />
      : <Signup onLoggedIn={handleLoggedIn} onGoToLogin={() => setAuthPage('login')} />;
  }

  const renderContent = () => {
    switch (activeTab) {
      case 'dashboard':
        return <Dashboard />;
      case 'scanning':
        return <Scanning />;
      case 'database':
        return <DatabaseView />;
      default:
        return <Dashboard />;
    }
  };

  return (
    <div className="flex h-screen bg-gray-100">
      <Sidebar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        userName={userName}
        onLogout={handleLogout}
        items={[
          { id: 'dashboard', icon: LayoutDashboard, label: 'Dashboard' },
          { id: 'scanning', icon: Camera, label: 'Scanning' },
          { id: 'database', icon: Database, label: 'Database' }
        ]}
      />

      <main className="flex-1 overflow-auto">
        <div className="max-w-6xl mx-auto p-6">
          {renderContent()}
        </div>
      </main>
    </div>
  );
}
