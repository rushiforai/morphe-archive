package db

import (
	"database/sql"
	"fmt"
	"strings"
	"sync"
)

// DriverOptions describes how to open a database connection independently of
// whether it lives on local disk (sqlite) or behind a remote endpoint (libsql).
type DriverOptions struct {
	Driver string
	Dir    string
	Path   string
	URL    string
	Token  string
}

// Opener opens a writable *sql.DB using DriverOptions.
type Opener func(opts DriverOptions) (*sql.DB, error)

var (
	driversMu sync.RWMutex
	drivers   = map[string]Opener{}
)

// RegisterDriver registers a named database opener (for example "libsql" in a
// deployment-specific build file). Built-in "sqlite" is always available.
func RegisterDriver(name string, open Opener) {
	key := normalizeDriver(name)
	driversMu.Lock()
	defer driversMu.Unlock()
	if open == nil {
		delete(drivers, key)
		return
	}
	drivers[key] = open
}

// Open opens a writable database handle according to opts.Driver.
// When opts.Driver is empty or "sqlite", it uses the local OpenRW path.
func Open(opts DriverOptions) (*sql.DB, error) {
	name := normalizeDriver(opts.Driver)
	if name == "" || name == "sqlite" {
		if opts.Path == "" {
			return nil, fmt.Errorf("sqlite driver requires a database path")
		}
		return OpenRW(opts.Path)
	}

	driversMu.RLock()
	opener, ok := drivers[name]
	driversMu.RUnlock()
	if !ok {
		return nil, fmt.Errorf("database driver %q is not registered", name)
	}
	return opener(opts)
}

// EnsureSchema validates or initializes the database schema on an already-open
// *sql.DB handle. Remote drivers can call this during migrations or startup.
func EnsureSchema(conn *sql.DB) error {
	return ensureSchema(conn)
}

func normalizeDriver(name string) string {
	return strings.ToLower(strings.TrimSpace(name))
}
