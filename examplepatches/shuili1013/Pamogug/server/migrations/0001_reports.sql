-- The points people report about, so that a report can be checked against them. Filled by seed.mjs.
CREATE TABLE points (id TEXT PRIMARY KEY, lat REAL NOT NULL, lng REAL NOT NULL, json TEXT NOT NULL) WITHOUT ROWID;
CREATE INDEX points_lat ON points (lat);

-- body is what was sent and never changes. Nothing here says who sent it.
CREATE TABLE reports (
  id TEXT PRIMARY KEY, point TEXT, type TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'pending', received TEXT NOT NULL, body TEXT NOT NULL,
  CHECK (status IN ('pending', 'approved', 'rejected', 'published'))
);
CREATE INDEX reports_status ON reports (status, received);
CREATE INDEX reports_point ON reports (point);

-- Only ever added to. "changed" is the report as the reviewer corrected it.
CREATE TABLE reviews (n INTEGER PRIMARY KEY, report TEXT NOT NULL, action TEXT NOT NULL, changed TEXT, reason TEXT, at TEXT NOT NULL);
CREATE INDEX reviews_report ON reviews (report);
