import { useEffect, useState } from 'react';
import { BrowserRouter, Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth';
import { api } from './api';
import { QuestionListPage } from './pages/QuestionListPage';
import { QuestionDetailPage } from './pages/QuestionDetailPage';
import { AskPage } from './pages/AskPage';
import { LoginPage } from './pages/LoginPage';
import { LeaderboardPage } from './pages/LeaderboardPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { EditQuestionPage } from './pages/EditQuestionPage';
import { AdminPage } from './pages/AdminPage';
import { CoursesPage } from './pages/CoursesPage';
import { ProfilePage } from './pages/ProfilePage';

function Header() {
  const { me, logout } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);
  const [unreadError, setUnreadError] = useState(false);

  useEffect(() => {
    if (!me) return;
    let active = true;
    const load = () => api.unreadCount()
      .then((r) => {
        if (!active) return;
        setUnread(r.count);
        setUnreadError(false);
      })
      .catch(() => {
        if (active) setUnreadError(true);
      });
    load();
    const timer = setInterval(load, 30_000);
    window.addEventListener('notifications:changed', load);
    return () => {
      active = false;
      clearInterval(timer);
      window.removeEventListener('notifications:changed', load);
    };
  }, [me]);

  return (
    <header className="topbar">
      <Link className="brand" to="/">CampusOverflow</Link>
      <nav>
        <Link to="/">问题</Link>
        <Link to="/courses">课程</Link>
        <Link to="/leaderboard">排行榜</Link>
        {me && <Link to="/profile">我的资料</Link>}
        {me?.role === 'ADMIN' && <Link to="/admin">管理台</Link>}
        {me && (
          <Link to="/notifications" title={unreadError ? '未读数量更新失败，稍后将自动重试' : undefined}>
            通知{unread > 0 && <span className="badge">{unread}</span>}
            {unreadError && <span className="status-dot" aria-label="未读数量更新失败">!</span>}
          </Link>
        )}
      </nav>
      <div className="spacer" />
      {me ? (
        <div className="user">
          <span>{me.displayName}</span>
          <span className="role">{me.role}</span>
          <button onClick={() => logout().then(() => navigate('/'))}>退出</button>
        </div>
      ) : (
        <Link className="primary" to="/login">登录 / 注册</Link>
      )}
    </header>
  );
}

function RequireAuth({ children }: { children: JSX.Element }) {
  const { me, loading } = useAuth();
  if (loading) return <p className="muted">加载中…</p>;
  return me ? children : <Navigate to="/login" replace />;
}

export function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Header />
        <main>
          <Routes>
            <Route path="/" element={<QuestionListPage />} />
            <Route path="/courses" element={<CoursesPage />} />
            <Route path="/profile" element={<RequireAuth><ProfilePage /></RequireAuth>} />
            <Route path="/questions/:id" element={<QuestionDetailPage />} />
            <Route path="/questions/:id/edit" element={<RequireAuth><EditQuestionPage /></RequireAuth>} />
            <Route path="/ask" element={<RequireAuth><AskPage /></RequireAuth>} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/leaderboard" element={<LeaderboardPage />} />
            <Route path="/notifications" element={<RequireAuth><NotificationsPage /></RequireAuth>} />
            <Route path="/admin" element={<RequireAuth><AdminPage /></RequireAuth>} />
          </Routes>
        </main>
      </AuthProvider>
    </BrowserRouter>
  );
}
