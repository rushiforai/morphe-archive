// Writes points.sql from the files that the phones get:  npm run seed [-- points.json] && npx wrangler d1 execute DB --local --file points.sql
import { readFileSync, writeFileSync } from "node:fs";
import { gunzipSync } from "node:zlib";

const from = new URL("../patch/patches/src/main/resources/tw_points/", import.meta.url);
const quote = s => `'${s.replaceAll("'", "''")}'`;
// Which are elevated is not in those files, but in the points.json they are made from.
const levels = new Map(process.argv[2] ? JSON.parse(readFileSync(process.argv[2])).points.filter(p => p.level !== "unknown").map(p => [p.id, p.level]) : []);
const rows = ["official", "community"].flatMap(name => {
  const file = JSON.parse(gunzipSync(readFileSync(new URL(`${name}.points`, from))));
  return file.points.map(p => {
    const { id, kind, items, lat, lng, limit, limit_slow, lane, address, status, dir } = p;
    return `(${quote(id)},${lat},${lng},${quote(JSON.stringify({ id, layer: name, kind, items, lat, lng, limit, limit_slow, lane, address, status, dir, level: levels.get(id) }))})`;
  });
});
let sql = "DELETE FROM points;\n";
for (let i = 0; i < rows.length; i += 100) sql += `INSERT INTO points (id, lat, lng, json) VALUES\n${rows.slice(i, i + 100).join(",\n")};\n`;
writeFileSync(new URL("points.sql", import.meta.url), sql);
console.log(`${rows.length} points`);
