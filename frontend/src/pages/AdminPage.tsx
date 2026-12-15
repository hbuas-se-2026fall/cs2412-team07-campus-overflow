import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Navigate } from 'react-router-dom';
import { api, ApiError } from '../api';
import { useAuth } from '../auth';
import type { AdminUser, Page, Role } from '../types';

const STAFF_ROLES: Role[] = ['TEACHER', 'TA', 'ADMIN'];

/** 管理员最小工作台：待认证学生审批 + 创建教职工账号。 */
export function AdminPage() {
  const { me } = useAuth();
  const [users, setUsers] = useState<Page<AdminUser> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<number | null>(null);
  const [notice, setNotice] = useState('');

  const load = useCallback(() => {
    setLoading(true);
    api.adminUnverified()
      .then((result) => {
        setUsers(result);
        setError('');
      })
      .catch((requestError: Error) => setError(requestError.message))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => { load(); }, [load]);

  if (me?.role !== 'ADMIN') return <Navigate to="/" replace />;

  const verify = async (user: AdminUser) => {
    if (busyId !== null) return;
    setBusyId(user.id);
    setError('');
    setNotice('');
    try {
      await api.verifyUser(user.id);
      setNotice(`已通过 ${user.displayName} 的校园身份认证。`);
      load();
    } catch (requestError) {
      setError((requestError as Error).message);
    } finally {
      setBusyId(null);
    }
  };

  return (
    <section className="admin-page">
      <h1>管理台 · 身份审批</h1>
      <p className="muted">这里只显示待认证学生。认证后学生可在排行榜与回答中显示认证标记。</p>

      {notice && <p className="success" role="status">{notice}</p>}
      {error && <p className="error" role="alert">{error}</p>}
      {loading && <p className="muted">正在加载待认证学生…</p>}

      {!loading && users && users.items.length === 0 && (
        <p className="muted">当前没有待认证学生。</p>
      )}

      {users && users.items.length > 0 && (
        <div className="table-scroll">
          <table className="board">
            <thead>
              <tr><th>学号（脱敏）</th><th>昵称</th><th>学院 / 班级</th><th>注册时间</th><th>操作</th></tr>
            </thead>
            <tbody>
              {users.items.map((user) => (
                <tr key={user.id}>
                  <td>{user.maskedUsername}</td>
                  <td>{user.displayName}</td>
                  <td>{user.college || '—'}{user.className ? ` / ${user.className}` : ''}</td>
                  <td>{new Date(user.createdAt).toLocaleString('zh-CN')}</td>
                  <td>
                    <button className="primary" disabled={busyId !== null} onClick={() => void verify(user)}>
                      {busyId === user.id ? '认证中…' : '通过认证'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <CreateStaffForm onCreated={() => { setNotice('教职工账号已创建，可直接用该工号登录。'); setError(''); }} />
    </section>
  );
}

function CreateStaffForm({ onCreated }: { onCreated: () => void }) {
  const [form, setForm] = useState({
    username: '', displayName: '', email: '', password: '', role: 'TEACHER' as Role, college: '',
  });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const set = (key: keyof typeof form) => (event: { target: { value: string } }) => {
    setForm({ ...form, [key]: event.target.value });
    setFieldErrors((current) => ({ ...current, [key]: '' }));
  };

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (submitting) return;
    setSubmitting(true);
    setError('');
    try {
      await api.createStaff({
        username: form.username.trim(),
        displayName: form.displayName.trim(),
        email: form.email.trim(),
        password: form.password,
        role: form.role,
        college: form.college.trim() || undefined,
      });
      setForm({ username: '', displayName: '', email: '', password: '', role: 'TEACHER', college: '' });
      setFieldErrors({});
      onCreated();
    } catch (requestError) {
      if (requestError instanceof ApiError) setFieldErrors(requestError.fieldErrors);
      setError((requestError as Error).message);
    } finally {
      setSubmitting(false);
    }
  };

  const field = (key: keyof typeof form, props: React.InputHTMLAttributes<HTMLInputElement> = {}) => (
    <>
      <input {...props} value={form[key]} onChange={set(key)} aria-invalid={!!fieldErrors[key]} />
      {fieldErrors[key] && <span className="field-error">{fieldErrors[key]}</span>}
    </>
  );

  return (
    <form className="form-page narrow staff-form" onSubmit={(event) => void submit(event)} noValidate>
      <h2>创建教职工账号</h2>
      <p className="muted">教师、助教、管理员账号只能由管理员创建；创建后即视为已认证。</p>
      <label>工号{field('username', { required: true, minLength: 4, maxLength: 20, autoComplete: 'off' })}</label>
      <label>姓名 / 昵称{field('displayName', { required: true, minLength: 2, maxLength: 20 })}</label>
      <label>校园邮箱{field('email', { type: 'email', required: true, maxLength: 100 })}</label>
      <label>初始密码
        {field('password', { type: 'password', required: true, minLength: 8, maxLength: 64, autoComplete: 'new-password' })}
        <span className="field-hint">8–64 位，至少包含一个字母和一个数字。</span>
      </label>
      <label>角色
        <select value={form.role} onChange={set('role')}>
          {STAFF_ROLES.map((role) => <option key={role} value={role}>{role}</option>)}
        </select>
      </label>
      <label>学院 / 部门{field('college', { maxLength: 50 })}</label>
      {error && <p className="error" role="alert">{error}</p>}
      <button className="primary" type="submit" disabled={submitting}>{submitting ? '创建中…' : '创建账号'}</button>
    </form>
  );
}
