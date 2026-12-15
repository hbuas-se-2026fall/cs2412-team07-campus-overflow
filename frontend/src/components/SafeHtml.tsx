import { useEffect, useMemo, useRef } from 'react';
import DOMPurify from 'dompurify';
import hljs from 'highlight.js/lib/common';

/** 后端已净化正文；这里再次按浏览器端白名单净化，并只高亮显式语言代码块。 */
export function SafeHtml({ html }: { html: string }) {
  const root = useRef<HTMLDivElement>(null);
  const clean = useMemo(() => DOMPurify.sanitize(html, {
    USE_PROFILES: { html: true },
    ADD_ATTR: ['class'],
  }), [html]);

  useEffect(() => {
    root.current?.querySelectorAll<HTMLElement>('pre code[class*="language-"]').forEach((block) => {
      block.removeAttribute('data-highlighted');
      hljs.highlightElement(block);
    });
  }, [clean]);

  return <div ref={root} className="markdown-body" dangerouslySetInnerHTML={{ __html: clean }} />;
}
