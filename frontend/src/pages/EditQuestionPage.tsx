import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../api';
import { MarkdownPreview } from '../components/MarkdownPreview';

export function EditQuestionPage() {
  const { id } = useParams();
  const questionId = Number(id);
  const navigate = useNavigate();
  const [title, setTitle] = useState('');
  const [body, setBody] = useState('');
  const [tags, setTags] = useState('');
  const [allowed, setAllowed] = useState<boolean | null>(null);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    api.question(questionId).then((question) => {
      setAllowed(question.permissions.canEdit);
      setTitle(question.title);
      setBody(question.body);
      setTags(question.tags.join(' '));
    }).catch((requestError) => setError((requestError as Error).message));
  }, [questionId]);

  if (allowed === null) return <p className={error ? 'error' : 'muted'}>{error || '加载中…'}</p>;
  if (!allowed) return (
    <section className="state-message error" role="alert">
      <span>无权编辑该问题。只有问题作者或课程教师/助教可以编辑。</span>
      <Link to={`/questions/${questionId}`}>返回问题</Link>
    </section>
  );

  const submit = async () => {
    if (submitting) return;
    setSubmitting(true);
    setError('');
    try {
      await api.editQuestion(questionId, {
        title,
        body,
        tags: tags.split(/[,，\s]+/).filter(Boolean),
      });
      navigate(`/questions/${questionId}`);
    } catch (requestError) {
      setError((requestError as Error).message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="form-page" onSubmit={(event) => { event.preventDefault(); void submit(); }}>
      <h1>编辑问题</h1>
      <label>标题<input required maxLength={150} value={title} onChange={(event) => setTitle(event.target.value)} /></label>
      <label>正文<textarea required maxLength={30000} rows={12} value={body} onChange={(event) => setBody(event.target.value)} /></label>
      <MarkdownPreview source={body} />
      <label>标签（1–5 个）<input required value={tags} onChange={(event) => setTags(event.target.value)} /></label>
      {error && <p className="error" role="alert">{error}</p>}
      <div className="actions">
        <Link to={`/questions/${questionId}`}>取消</Link>
        <button className="primary" type="submit" disabled={submitting}>{submitting ? '保存中…' : '保存修改'}</button>
      </div>
    </form>
  );
}
