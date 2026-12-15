import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, ApiError } from '../api';
import { useAuth } from '../auth';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [form, setForm] = useState({
    username: '', password: '', displayName: '', email: '', college: '', className: '',
  });
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => {
    setForm({ ...form, [k]: e.target.value });
    setFieldErrors((current) => ({ ...current, [k]: '' }));
  };

  const validate = () => {
    if (mode === 'login') return {};
    const errors: Record<string, string> = {};
    if (!/^[A-Za-z0-9]{4,20}$/.test(form.username)) errors.username = '请输入 4–20 位英文字母或数字（学号可直接填写）。';
    if (form.password.length < 8 || form.password.length > 64 || !/[A-Za-z]/.test(form.password) || !/\d/.test(form.password)) {
      errors.password = '请输入 8–64 位密码，且至少包含一个字母和一个数字。';
    }
    if (form.displayName.length < 2 || form.displayName.length > 20 || /[@\s]/.test(form.displayName)) {
      errors.displayName = '昵称需为 2–20 个字符，不能包含空格或 @。';
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email) || form.email.length > 100) {
      errors.email = '请输入不超过 100 个字符的有效邮箱地址。';
    }
    if (form.college.length > 50) errors.college = '学院不能超过 50 个字符。';
    if (form.className.length > 50) errors.className = '班级不能超过 50 个字符。';
    return errors;
  };

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (submitting) return;
    const validationErrors = validate();
    setFieldErrors(validationErrors);
    if (Object.keys(validationErrors).length > 0) {
      setError('请先修正标出的注册信息。');
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      if (mode === 'register') {
        await api.register(form);
      }
      await login(form.username, form.password);
      navigate('/');
    } catch (e) {
      if (e instanceof ApiError) setFieldErrors(e.fieldErrors);
      setError((e as Error).message);
    } finally {
      setSubmitting(false);
    }
  };

  const switchMode = (next: 'login' | 'register') => {
    setMode(next);
    setError('');
    setFieldErrors({});
  };

  const input = (name: keyof typeof form, props: React.InputHTMLAttributes<HTMLInputElement> = {}) => (
    <>
      <input
        {...props}
        name={name}
        value={form[name]}
        onChange={set(name)}
        aria-invalid={!!fieldErrors[name]}
        aria-describedby={fieldErrors[name] ? `${name}-error` : undefined}
      />
      {fieldErrors[name] && <span className="field-error" id={`${name}-error`}>{fieldErrors[name]}</span>}
    </>
  );

  return (
    <form className="form-page narrow" onSubmit={(event) => void submit(event)} noValidate>
      <div className="tabs">
        <button type="button" className={mode === 'login' ? 'active' : ''} onClick={() => switchMode('login')}>登录</button>
        <button type="button" className={mode === 'register' ? 'active' : ''} onClick={() => switchMode('register')}>注册</button>
      </div>
      <label>学号 / 工号
        {input('username', { required: true, minLength: 4, maxLength: 20, autoComplete: 'username' })}
        {mode === 'register' && (
          <span className="field-hint">4–20 位英文字母或数字，学号可直接填写；同一学号只能注册一次。</span>
        )}
      </label>
      <label>密码
        {input('password', { type: 'password', required: true, minLength: 8, maxLength: 64, autoComplete: mode === 'login' ? 'current-password' : 'new-password' })}
        {mode === 'register' && <span className="field-hint">8–64 位，至少包含一个字母和一个数字。</span>}
      </label>
      {mode === 'register' && (
        <>
          <label>昵称
            {input('displayName', { required: true, minLength: 2, maxLength: 20, autoComplete: 'nickname' })}
            <span className="field-hint">2–20 个字符，不能包含空格或 @，且不能与现有昵称重复。</span>
          </label>
          <label>校园邮箱{input('email', { type: 'email', required: true, maxLength: 100, autoComplete: 'email' })}</label>
          <label>学院（选填）{input('college', { maxLength: 50, autoComplete: 'organization' })}</label>
          <label>班级（选填）{input('className', { maxLength: 50 })}</label>
        </>
      )}
      {error && <p className="error" role="alert">{error}</p>}
      {mode === 'register' && <p className="muted">已经注册过？切换到“登录”，不要重复注册。</p>}
      <button className="primary" type="submit" disabled={submitting}>
        {submitting ? '提交中…' : mode === 'login' ? '登录' : '注册并登录'}
      </button>
    </form>
  );
}
