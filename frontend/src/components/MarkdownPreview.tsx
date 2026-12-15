import { useEffect, useRef } from 'react';
import hljs from 'highlight.js/lib/common';
import Markdown, { defaultUrlTransform } from 'react-markdown';

export function MarkdownPreview({ source }: { source: string }) {
  const root = useRef<HTMLDivElement>(null);

  useEffect(() => {
    root.current?.querySelectorAll<HTMLElement>('pre code[class*="language-"]').forEach((block) => {
      block.removeAttribute('data-highlighted');
      hljs.highlightElement(block);
    });
  }, [source]);

  return (
    <section className="markdown-preview" aria-label="Markdown 预览">
      <h3>预览</h3>
      {source.trim() ? (
        <div ref={root} className="markdown-body">
          <Markdown skipHtml urlTransform={defaultUrlTransform}>{source}</Markdown>
        </div>
      ) : (
        <p className="muted">输入内容后将在这里实时预览。</p>
      )}
    </section>
  );
}
