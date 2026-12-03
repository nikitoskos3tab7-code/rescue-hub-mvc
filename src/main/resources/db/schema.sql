PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS reports (
 id INTEGER PRIMARY KEY AUTOINCREMENT,
 kind TEXT NOT NULL CHECK(kind IN ('LOST','FOUND')),
 species TEXT NOT NULL CHECK(species IN ('DOG','CAT','OTHER')),
 size TEXT NOT NULL CHECK(size IN ('SMALL','MEDIUM','LARGE')),
 color TEXT NOT NULL CHECK(color IN ('BLACK','WHITE','GRAY','BROWN','MIXED','OTHER')),
 district TEXT NOT NULL CHECK(district IN ('CENTER','NORTH','SOUTH','EAST','WEST')),
 event_date TEXT NOT NULL,
 description TEXT NOT NULL CHECK(length(trim(description)) BETWEEN 10 AND 500),
 contact TEXT NOT NULL CHECK(length(trim(contact)) BETWEEN 3 AND 80),
 status TEXT NOT NULL DEFAULT 'OPEN' CHECK(status IN ('OPEN','RESOLVED','ARCHIVED')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_reports_kind_status ON reports(kind,status);
CREATE INDEX IF NOT EXISTS idx_reports_species ON reports(species);
CREATE TABLE IF NOT EXISTS matches (
 id INTEGER PRIMARY KEY AUTOINCREMENT,
 lost_id INTEGER NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
 found_id INTEGER NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
 score INTEGER NOT NULL CHECK(score BETWEEN 0 AND 100),
 status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','REJECTED','CONFIRMED')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
 decided_at TEXT,
 CHECK(lost_id <> found_id),
 UNIQUE(lost_id,found_id)
);
CREATE INDEX IF NOT EXISTS idx_matches_status ON matches(status);
