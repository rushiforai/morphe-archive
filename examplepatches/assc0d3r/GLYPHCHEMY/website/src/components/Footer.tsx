import { GITHUB_URL, LICENSE_URL } from '../utils/manifest';

interface FooterProps {
  version: string;
}

export function Footer({ version }: FooterProps) {
  return (
    <footer className="site-footer">
      <div className="footer-main shell">
        <a className="brand-wordmark" href="#top">
          GLYPHCHEMY
        </a>
        <p className="footer-tagline">
          Alchemy for every key · Morphe patch collection for Gboard
        </p>
        <div className="footer-links">
          <a href={GITHUB_URL} target="_blank" rel="noreferrer">
            GitHub ↗
          </a>
          <a href={LICENSE_URL} target="_blank" rel="noreferrer">
            GPL-3.0 ↗
          </a>
          <a href="#top">Back to top ↑</a>
        </div>
      </div>
      <div className="footer-bottom shell">
        <span>© GLYPHCHEMY</span>
        <span>Built around the live repository manifest.</span>
        <span id="footer-manifest" className="tabular-nums">
          Manifest {version ? `v${version}` : '—'}
        </span>
      </div>
    </footer>
  );
}
