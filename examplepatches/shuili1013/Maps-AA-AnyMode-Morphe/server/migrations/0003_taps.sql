-- One press inside of Google Maps, apart from the reports people write. No time, no way driven and nothing about who it was.
-- "id" only keeps an answer that is sent twice from counting twice. "part" is the suggestion that has used it.
CREATE TABLE taps (
  id TEXT PRIMARY KEY, answer TEXT NOT NULL, point TEXT, lat REAL, lng REAL, heading INTEGER, kind TEXT, day TEXT NOT NULL, app TEXT NOT NULL, part INTEGER,
  CHECK (answer IN ('still', 'gone', 'new'))
);
CREATE INDEX taps_part ON taps (part, day);

-- What the taps come to, made anew every second night as long as nobody has decided. "facts" are the numbers.
CREATE TABLE suggestions (
  n INTEGER PRIMARY KEY AUTOINCREMENT, what TEXT NOT NULL, point TEXT, facts TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'open', at TEXT,
  CHECK (what IN ('gone', 'new')), CHECK (status IN ('open', 'applied', 'dropped'))
);
CREATE INDEX suggestions_status ON suggestions (status);

-- Its number never comes back, so that a page that is open since yesterday cannot decide about today's.
CREATE TABLE digests (n INTEGER PRIMARY KEY AUTOINCREMENT, day TEXT NOT NULL, facts TEXT NOT NULL, words TEXT);
