import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../auth';

const roleLabel: Record<string, string> = {
  STUDENT: '学生',
  TA: '助教',
  TEACHER: '教师',
  ADMIN: '管理员',
};

const courseRoleLabel: Record<string, string> = {
  STUDENT: '学生',
  TA: '助教',
  TEACHER: '教师',
};

export function ProfilePage() {
  const { me, loading, refresh } = useAuth();
  const [refreshing, setRefreshing] = useState(false);

  if (loading) return <p className="muted">正在加载资料…</p>;
  if (!me) return <Navigate to="/login" replace />;

  const reload = async () => {
    setRefreshing(true);
    try {
      await refresh();
    } finally {
      setRefreshing(false);
    }
  };

  return (
    <section className="admin-page profile-page">
      <div className="profile-head">
        <div className="avatar" aria-hidden="true">{me.displayName.slice(0, 1)}</div>
        <div>
          <h1>我的资料</h1>
          <p className="muted">
            {me.displayName}
            <span className="role">{roleLabel[me.role] ?? me.role}</span>
            {me.verified && <span className="verified">已认证</span>}
          </p>
        </div>
        <button onClick={() => void reload()} disabled={refreshing}>
          {refreshing ? '刷新中…' : '刷新资料'}
        </button>
      </div>

      <dl className="profile-grid">
        <div><dt>学号 / 工号</dt><dd>{me.username}</dd></div>
        <div><dt>昵称</dt><dd>{me.displayName}</dd></div>
        <div><dt>角色</dt><dd>{roleLabel[me.role] ?? me.role}</dd></div>
        <div><dt>认证状态</dt><dd>{me.verified ? '已认证' : '待认证'}</dd></div>
        <div><dt>校园邮箱</dt><dd>{me.email || '—'}</dd></div>
        <div><dt>学院</dt><dd>{me.college || '—'}</dd></div>
        <div><dt>班级</dt><dd>{me.className || '—'}</dd></div>
      </dl>

      <h2>我的课程</h2>
      {me.courses.length === 0 ? (
        <p className="muted">还没有加入课程。</p>
      ) : (
        <div className="table-scroll">
          <table className="board">
            <thead>
              <tr><th>课程代码</th><th>课程名称</th><th>学期</th><th>授课教师</th><th>我的角色</th></tr>
            </thead>
            <tbody>
              {me.courses.map((course) => (
                <tr key={course.id}>
                  <td>{course.code}</td>
                  <td>{course.name}</td>
                  <td>{course.term}</td>
                  <td>{course.teacherName}</td>
                  <td>{course.myRole ? courseRoleLabel[course.myRole] ?? course.myRole : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <p className="muted profile-note">
        资料来源于注册信息和管理员认证；如需修改学院、班级等信息，请联系课程管理员。
      </p>
    </section>
  );
}
