import { useCallback, useEffect, useMemo, useRef, useState } from 'react';

const SAMPLE_TEXT =
  'A keyboard should feel like yours — one key at a time. Try typing with the on-screen keys, or use your own keyboard.';

const LOCAL_WORDS = [
  'alchemy',
  'amazing',
  'beautiful',
  'better',
  'brilliant',
  'build',
  'custom',
  'customize',
  'design',
  'flow',
  'gesture',
  'glass',
  'glyphchemy',
  'keyboard',
  'keys',
  'make',
  'more',
  'personal',
  'preview',
  'smooth',
  'style',
  'test',
  'the',
  'their',
  'there',
  'this',
  'typing',
  'unique',
  'your',
];

const SYMBOL_MAP: Record<string, string> = {
  q: '1',
  w: '2',
  e: '3',
  r: '4',
  t: '5',
  y: '6',
  u: '7',
  i: '8',
  o: '9',
  p: '0',
  a: '@',
  s: '#',
  d: '$',
  f: '%',
  g: '&',
  h: '-',
  j: '+',
  k: '(',
  l: ')',
  z: '*',
  x: '"',
  c: "'",
  v: ':',
  b: ';',
  n: '!',
  m: '?',
};

const ROW_TOP = ['q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p'];
const ROW_MID = ['a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l'];
const ROW_BOT = ['z', 'x', 'c', 'v', 'b', 'n', 'm'];

export function LiveDemoSection() {
  const inputRef = useRef<HTMLTextAreaElement>(null);
  const pulseTimerRef = useRef<number | null>(null);
  const [text, setText] = useState('');
  const [shifted, setShifted] = useState(false);
  const [symbols, setSymbols] = useState(false);
  const [status, setStatus] = useState('Ready to type');
  const [pressedKey, setPressedKey] = useState<string | null>(null);

  useEffect(() => {
    return () => {
      if (pulseTimerRef.current !== null) {
        window.clearTimeout(pulseTimerRef.current);
      }
    };
  }, []);

  const pulseKey = useCallback((key: string) => {
    setPressedKey(key);
    if (pulseTimerRef.current !== null) {
      window.clearTimeout(pulseTimerRef.current);
    }
    pulseTimerRef.current = window.setTimeout(() => {
      setPressedKey((prev) => (prev === key ? null : prev));
    }, 150);
  }, []);

  const wordCount = useMemo(
    () => (text.trim().match(/\S+/g) || []).length,
    [text],
  );

  const currentToken = useMemo(
    () => (text.match(/[\p{L}\p{N}']+$/u) || [''])[0].toLowerCase(),
    [text],
  );

  const suggestions = useMemo(() => {
    if (!currentToken) return [];
    return LOCAL_WORDS.filter(
      (word) => word.startsWith(currentToken) && word !== currentToken,
    ).slice(0, 4);
  }, [currentToken]);

  const applyRangeEdit = useCallback(
    (replacement: string, start: number, end: number) => {
      const el = inputRef.current;
      const next = text.slice(0, start) + replacement + text.slice(end);
      setText(next);
      if (el) {
        const nextCursor = start + replacement.length;
        el.focus();
        window.requestAnimationFrame(() => {
          el.setSelectionRange(nextCursor, nextCursor);
        });
      }
    },
    [text],
  );

  const insertValue = useCallback(
    (value: string) => {
      const el = inputRef.current;
      const start = el?.selectionStart ?? text.length;
      const end = el?.selectionEnd ?? start;
      applyRangeEdit(value, start, end);
      pulseKey(value === '\n' ? 'enter' : value === ' ' ? 'space' : value.toLowerCase());
    },
    [applyRangeEdit, pulseKey, text.length],
  );

  const handleBackspace = useCallback(() => {
    const el = inputRef.current;
    const start = el?.selectionStart ?? text.length;
    const end = el?.selectionEnd ?? start;
    if (start === end && start > 0) {
      applyRangeEdit('', start - 1, end);
    } else {
      applyRangeEdit('', start, end);
    }
    pulseKey('backspace');
    setStatus('Deleted character');
  }, [applyRangeEdit, pulseKey, text.length]);

  const replaceLastWord = useCallback(
    (word: string) => {
      const el = inputRef.current;
      const cursor = el?.selectionStart ?? text.length;
      const before = text.slice(0, cursor);
      const match = before.match(/[\p{L}\p{N}']+$/u);
      if (!match) return;
      const start = cursor - match[0].length;
      applyRangeEdit(word, start, cursor);
      setStatus(`Inserted local suggestion: ${word}`);
    },
    [applyRangeEdit, text],
  );

  const handleKeyTap = useCallback(
    (key: string) => {
      if (key === 'shift') {
        setShifted((prev) => {
          const next = !prev;
          setStatus(next ? 'Shift enabled' : 'Shift disabled');
          return next;
        });
        return;
      }
      if (key === 'symbols') {
        setSymbols((prev) => {
          const next = !prev;
          setStatus(next ? 'Symbols and numbers enabled' : 'Letter keys enabled');
          return next;
        });
        setShifted(false);
        return;
      }
      if (key === 'backspace') {
        handleBackspace();
        return;
      }
      if (key === 'space') {
        insertValue(' ');
        setStatus('Space inserted');
        return;
      }
      if (key === 'enter') {
        insertValue('\n');
        setStatus('New line inserted');
        return;
      }
      if (key === ',' || key === '.') {
        insertValue(key);
        setStatus(`Typed “${key}”`);
        return;
      }
      const value = symbols
        ? SYMBOL_MAP[key] || key
        : shifted
          ? key.toUpperCase()
          : key;
      insertValue(value);
      pulseKey(key);
      if (shifted) setShifted(false);
      if (symbols) setSymbols(false);
      setStatus(`Typed “${value}”`);
    },
    [handleBackspace, insertValue, pulseKey, shifted, symbols],
  );

  const handleCopy = useCallback(async () => {
    if (!text) {
      setStatus('Nothing to copy yet');
      return;
    }
    try {
      if (navigator.clipboard && window.isSecureContext) {
        await navigator.clipboard.writeText(text);
      } else if (inputRef.current) {
        inputRef.current.focus();
        inputRef.current.select();
        const ok = document.execCommand('copy');
        inputRef.current.setSelectionRange(text.length, text.length);
        if (!ok) throw new Error('Clipboard unavailable');
      }
      setStatus('Copied to clipboard');
    } catch {
      setStatus('Copy was blocked by this browser. Select the text and copy it manually.');
    }
  }, [text]);

  const handleInsertSample = useCallback(() => {
    setText(SAMPLE_TEXT);
    setStatus('Sample inserted');
    if (inputRef.current) {
      inputRef.current.focus();
      window.requestAnimationFrame(() => {
        inputRef.current?.setSelectionRange(SAMPLE_TEXT.length, SAMPLE_TEXT.length);
      });
    }
  }, []);

  const handleClear = useCallback(() => {
    setText('');
    setStatus('Text cleared');
    inputRef.current?.focus();
  }, []);

  const renderLetterKey = (key: string) => {
    const label = symbols
      ? SYMBOL_MAP[key]
      : shifted
        ? key.toUpperCase()
        : key;
    return (
      <button
        key={key}
        type="button"
        data-key={key}
        className={pressedKey === key ? 'is-pressed' : undefined}
        onClick={() => handleKeyTap(key)}
      >
        {label}
      </button>
    );
  };

  return (
    <section className="section shell live-demo-section" id="live-demo">
      <div className="section-head demo-heading">
        <div>
          <p className="eyebrow">
            <span className="heading-emoji">⌨️</span> TRY IT BEFORE YOU PATCH IT
          </p>
          <h2>
            Type something.
            <br />
            <span className="gradient">Feel the flow.</span>
          </h2>
        </div>
        <p>
          A real, interactive typing sandbox inside this page. Type with your
          physical keyboard or tap the on-screen keys. Your text stays in this
          browser tab; this demo does not connect to Gboard or send keystrokes
          anywhere.
        </p>
      </div>

      <div className="live-demo">
        <div className="demo-editor-panel">
          <div className="demo-panel-top">
            <span>
              <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M4 5.5h16v13H4zM7 9h2m2 0h2m2 0h2M7 12h2m2 0h2m2 0h2M7 15h10" />
              </svg>{' '}
              LIVE TEXT INPUT
            </span>
            <b>
              <i /> LOCAL PREVIEW
            </b>
          </div>

          <label className="sr-only" htmlFor="demo-input">
            Type here to test the GLYPHCHEMY live demo
          </label>
          <textarea
            ref={inputRef}
            id="demo-input"
            value={text}
            spellCheck
            maxLength={5000}
            placeholder="Start typing here… Try the on-screen keys too."
            autoCapitalize="sentences"
            onChange={(e) => {
              setText(e.target.value);
              setStatus('Typing locally · not sent anywhere');
            }}
            onKeyDown={(e) => {
              const k = e.key.toLowerCase();
              if (k === 'backspace' || k === 'enter' || k === ' ') {
                pulseKey(k === ' ' ? 'space' : k);
              } else if (k.length === 1) {
                pulseKey(k);
              }
            }}
          />

          <div className="demo-suggestions-row">
            <span className="suggestion-label">LOCAL SUGGESTIONS</span>
            <div id="demo-suggestions" className="demo-suggestions">
              {!currentToken ? (
                <span className="suggestion-hint">
                  Start typing to see simple suggestions.
                </span>
              ) : suggestions.length === 0 ? (
                <span className="suggestion-hint">
                  No local match for “{currentToken}”.
                </span>
              ) : (
                suggestions.map((word) => (
                  <button
                    key={word}
                    type="button"
                    className="suggestion-chip"
                    onClick={() => replaceLastWord(word)}
                  >
                    {word}
                  </button>
                ))
              )}
            </div>
          </div>

          <div className="demo-editor-bottom">
            <span id="demo-count" className="tabular-nums">
              {text.length.toLocaleString()} character{text.length === 1 ? '' : 's'} ·{' '}
              {wordCount} word{wordCount === 1 ? '' : 's'}
            </span>
            <span id="demo-status" role="status" aria-live="polite">
              {status}
            </span>
          </div>

          <div className="demo-actions">
            <button
              type="button"
              className="demo-action"
              id="demo-sample"
              onClick={handleInsertSample}
            >
              <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M5 4h14v16H5zM8 8h8M8 12h8M8 16h5" />
              </svg>{' '}
              Insert sample
            </button>
            <button
              type="button"
              className="demo-action"
              id="demo-copy"
              onClick={handleCopy}
            >
              <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
                <rect x="8" y="8" width="11" height="12" rx="2" />
                <path d="M16 8V5a1 1 0 0 0-1-1H6a1 1 0 0 0-1 1v10a1 1 0 0 0 1 1h2" />
              </svg>{' '}
              Copy text
            </button>
            <button
              type="button"
              className="demo-action demo-clear"
              id="demo-clear"
              onClick={handleClear}
            >
              <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M4 7h16M9 7V4h6v3m-9 0 1 13h10l1-13M10 11v5m4-5v5" />
              </svg>{' '}
              Clear
            </button>
          </div>
        </div>

        <div className="demo-keyboard-panel">
          <div className="demo-device-top">
            <span>GLYPHCHEMY INPUT DECK</span>
            <span>INTERACTIVE DEMO</span>
          </div>
          <div
            className="demo-keyboard"
            id="demo-keyboard"
            aria-label="On-screen keyboard"
          >
            <div className="demo-key-suggestions">
              <span>◈</span>
              <b id="demo-predict-one">{currentToken || 'the'}</b>
              <b id="demo-predict-two">{currentToken ? '…' : 'your'}</b>
              <b id="demo-predict-three">{currentToken ? '↵' : 'keys'}</b>
              <span>•••</span>
            </div>
            <div className="demo-key-row">{ROW_TOP.map(renderLetterKey)}</div>
            <div className="demo-key-row inset">{ROW_MID.map(renderLetterKey)}</div>
            <div className="demo-key-row">
              <button
                type="button"
                className={`function-key${shifted ? ' is-latched' : ''}`}
                data-key="shift"
                aria-label="Toggle shift"
                onClick={() => handleKeyTap('shift')}
              >
                <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
                  <path d="m4 11 8-7 8 7h-4v8H8v-8z" />
                </svg>
              </button>
              {ROW_BOT.map(renderLetterKey)}
              <button
                type="button"
                className={`function-key backspace-key${pressedKey === 'backspace' ? ' is-pressed' : ''}`}
                data-key="backspace"
                aria-label="Backspace"
                onClick={() => handleKeyTap('backspace')}
              >
                <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M9 5H20v14H9l-6-7zM12 9l5 6m0-6-5 6" />
                </svg>
              </button>
            </div>
            <div className="demo-key-row demo-bottom-row">
              <button
                type="button"
                className={`function-key symbol-key${symbols ? ' is-latched' : ''}`}
                data-key="symbols"
                onClick={() => handleKeyTap('symbols')}
              >
                ?123
              </button>
              <button
                type="button"
                className={`function-key${pressedKey === ',' ? ' is-pressed' : ''}`}
                data-key=","
                aria-label="Comma"
                onClick={() => handleKeyTap(',')}
              >
                ,
              </button>
              <button
                type="button"
                className={`space-key${pressedKey === 'space' ? ' is-pressed' : ''}`}
                data-key="space"
                aria-label="Space"
                onClick={() => handleKeyTap('space')}
              >
                English (US)
              </button>
              <button
                type="button"
                className={`function-key${pressedKey === '.' ? ' is-pressed' : ''}`}
                data-key="."
                aria-label="Period"
                onClick={() => handleKeyTap('.')}
              >
                .
              </button>
              <button
                type="button"
                className={`enter-key${pressedKey === 'enter' ? ' is-pressed' : ''}`}
                data-key="enter"
                aria-label="Enter"
                onClick={() => handleKeyTap('enter')}
              >
                ↵
              </button>
            </div>
          </div>
          <p className="demo-help">
            <svg className="icon-svg" viewBox="0 0 24 24" aria-hidden="true">
              <circle cx="12" cy="12" r="9" />
              <path d="M12 11v5m0-8h.01" />
            </svg>{' '}
            Tap a key or focus the text box and type normally. Suggestions are
            illustrative and run locally.
          </p>
        </div>
      </div>
    </section>
  );
}
