import { useState } from 'react';
import { MORPHE_ADD_URL } from '../utils/manifest';

const NAV_LINKS = [
  { href: '#vibes', label: 'Vibes' },
  { href: '#live-demo', label: 'Playground' },
  { href: '#library', label: 'Patches' },
  { href: '#roadmap', label: 'Roadmap' },
  { href: '#install', label: 'Install' },
];

export function Header() {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <header className="site-header">
      <div className="nav-shell">
        <a className="brand-wordmark" href="#top">
          GLYPHCHEMY
        </a>

        <nav
          id="primary-nav"
          aria-label="Main navigation"
          className={menuOpen ? 'open' : undefined}
        >
          {NAV_LINKS.map((link) => (
            <a
              key={link.href}
              href={link.href}
              onClick={() => setMenuOpen(false)}
            >
              {link.label}
            </a>
          ))}
        </nav>

        <div className="nav-cta-zone">
          <a
            className="nav-cta"
            href={MORPHE_ADD_URL}
            target="_blank"
            rel="noreferrer"
          >
            Add to Morphe ↗
          </a>
          <button
            id="menu-toggle"
            className="menu-toggle"
            type="button"
            aria-expanded={menuOpen}
            aria-controls="primary-nav"
            aria-label={menuOpen ? 'Close navigation' : 'Open navigation'}
            onClick={() => setMenuOpen((prev) => !prev)}
          >
            <i />
            <i />
          </button>
        </div>
      </div>
    </header>
  );
}
