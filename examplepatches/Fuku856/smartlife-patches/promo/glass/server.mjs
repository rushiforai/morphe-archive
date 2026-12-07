// Serves the Liquid Glass lab and stores exported frames in promo/out/<name>/frames/.
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.dirname(fileURLToPath(import.meta.url));
const out = path.resolve(root, '..', 'out');
const port = Number(process.env.PORT || 5178);
const types = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript',
    '.png': 'image/png', '.jpg': 'image/jpeg', '.webp': 'image/webp', '.json': 'application/json',
    '.mp4': 'video/mp4' };

function clipDir(url) {
    const name = (url.searchParams.get('name') || 'clip').replace(/[^\w-]/g, '');
    return path.join(out, name, 'frames');
}

http.createServer((req, res) => {
    const url = new URL(req.url, 'http://localhost');
    if (req.method === 'POST' && url.pathname === '/reset') {
        const dir = clipDir(url);
        fs.rmSync(dir, { recursive: true, force: true });
        fs.mkdirSync(dir, { recursive: true });
        res.end('ok');
        return;
    }
    if (req.method === 'POST' && url.pathname === '/frame') {
        const dir = clipDir(url);
        const index = String(parseInt(url.searchParams.get('i'), 10) || 0).padStart(5, '0');
        const chunks = [];
        req.on('data', (c) => chunks.push(c));
        req.on('end', () => {
            fs.mkdirSync(dir, { recursive: true });
            fs.writeFileSync(path.join(dir, `f_${index}.png`), Buffer.concat(chunks));
            res.end('ok');
        });
        return;
    }
    // /clips/... serves the exported footage (promo/out/clips), for the scene compositions.
    const clips = path.join(out, 'clips');
    const file = url.pathname.startsWith('/clips/')
        ? path.resolve(clips, '.' + decodeURIComponent(url.pathname.slice(6)))
        : path.resolve(root, '.' + decodeURIComponent(url.pathname === '/' ? '/index.html' : url.pathname));
    if (!(file.startsWith(root) || file.startsWith(clips)) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        res.statusCode = 404;
        res.end('not found');
        return;
    }
    res.setHeader('Content-Type', types[path.extname(file)] || 'application/octet-stream');
    res.setHeader('Cache-Control', 'no-store');
    fs.createReadStream(file).pipe(res);
}).listen(port, '127.0.0.1', () => console.log(`Liquid Glass lab on http://localhost:${port}`));
