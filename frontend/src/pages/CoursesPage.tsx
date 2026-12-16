import { useEffect, useState } from 'react';
import { api } from '../api';
import { useAuth } from '../auth';
import type { Course } from '../types';

const roleLabel: Record<string, string> = {
  STUDENT: '学生',
  TA: '助教',
  TEACHER: '教师',
  ADMIN: '管理员',
};

export function CoursesPage() {
  const { me } = useAuth();
  const [courses, setCourses] = useState<Course[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    setLoading(true);
    setError('');
    api.courses()
      .then(setCourses)
      .catch((requestError: Error) => setError(requestError.message))
      .finally(() => setLoading(false));
  }, [reloadKey]);

  return (
    <section className="admin-page courses-page">
      <div className="section-head">
        <div>
          <h1>课程</h1>
          <p className="muted">查看本学期课程、授课教师和我的课程角色。</p>
        </div>
        <button onClick={() => setReloadKey((value) => value + 1)} disabled={loading}>
          刷新
        </button>
      </div>

      {loading && <p className="muted" role="status">正在加载课程…</p>}
      {error && (
        <div className="state-message error" role="alert">
          <span>{error}</span>
          <button onClick={() => setReloadKey((value) => value + 1)}>重试</button>
        </div>
      )}

      {!loading && !error && courses.length === 0 && (
        <p className="muted">当前还没有课程。</p>
      )}

      {!loading && !error && courses.length > 0 && (
        <>
          <p className="muted">共 {courses.length} 门课程。</p>
          <div className="table-scroll">
            <table className="board">
              <thead>
                <tr>
                  <th>课程代码</th>
                  <th>课程名称</th>
                  <th>学期</th>
                  <th>授课教师</th>
                  <th>我的角色</th>
                </tr>
              </thead>
              <tbody>
                {courses.map((course) => (
                  <tr key={course.id}>
                    <td>{course.code}</td>
                    <td>{course.name}</td>
                    <td>{course.term}</td>
                    <td>{course.teacherName}</td>
                    <td>
                      {course.myRole
                        ? roleLabel[course.myRole] ?? course.myRole
                        : me ? '未加入' : '登录后显示'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {!me && !loading && !error && courses.length > 0 && (
        <p className="muted">登录后可以查看自己加入的课程和课程角色。</p>
      )}
    </section>
  );
}
