-- What only the reviewer sees, away from the body that is exported. Both are deleted 30 days after the decision.
ALTER TABLE reports ADD COLUMN contact TEXT;
CREATE TABLE photos (report TEXT NOT NULL, n INTEGER NOT NULL, jpeg TEXT NOT NULL, PRIMARY KEY (report, n)) WITHOUT ROWID;
