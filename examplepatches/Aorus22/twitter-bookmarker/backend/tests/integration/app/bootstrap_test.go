package app_test

import (
	"database/sql"
	"net/http"
	"net/http/httptest"
	"path/filepath"
	"testing"

	"twitter-bookmarker/internal/app"
	"twitter-bookmarker/internal/config"
	"twitter-bookmarker/internal/db"
	"twitter-bookmarker/internal/logging"
)

func TestBuild_SQLiteDefault(t *testing.T) {
	dir := t.TempDir()
	t.Setenv(config.EnvDir, dir)
	t.Setenv(config.EnvDBDriver, "")
	t.Setenv(config.EnvToken, "")
	t.Setenv(config.EnvBasicAuth, "")
	t.Setenv(config.EnvTrustLoopback, "")
	t.Setenv(config.EnvServeStatic, "")

	application, err := app.Build(logging.Discard())
	if err != nil {
		t.Fatalf("app.Build() error = %v", err)
	}
	defer func() { _ = application.Close() }()

	if application.Dir != dir {
		t.Fatalf("application.Dir = %q, want %q", application.Dir, dir)
	}

	req := httptest.NewRequest(http.MethodGet, "/health", nil)
	rec := httptest.NewRecorder()
	application.Handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("GET /health status = %d, want 200", rec.Code)
	}
}

func TestBuild_CustomDriverAndServerlessFlags(t *testing.T) {
	const driverName = "test-remote"
	dbPath := filepath.Join(t.TempDir(), "remote.db")

	db.RegisterDriver(driverName, func(opts db.DriverOptions) (*sql.DB, error) {
		if opts.URL != "libsql://example.turso.io" || opts.Token != "db-secret" {
			t.Errorf("unexpected driver opts: %+v", opts)
		}
		return db.OpenRW(dbPath)
	})
	t.Cleanup(func() { db.RegisterDriver(driverName, nil) })

	t.Setenv(config.EnvDBDriver, driverName)
	t.Setenv(config.EnvDatabaseURL, "libsql://example.turso.io")
	t.Setenv(config.EnvDatabaseToken, "db-secret")
	t.Setenv(config.EnvToken, "api-secret")
	t.Setenv(config.EnvTrustLoopback, "false")
	t.Setenv(config.EnvServeStatic, "false")

	application, err := app.Build(logging.Discard())
	if err != nil {
		t.Fatalf("app.Build() error = %v", err)
	}
	defer func() { _ = application.Close() }()

	if application.Dir != "" {
		t.Fatalf("application.Dir = %q, want empty for remote driver", application.Dir)
	}

	// Loopback must NOT bypass auth when TWITTER_BOOKMARKER_TRUST_LOOPBACK=false.
	req := httptest.NewRequest(http.MethodGet, "/api/gallery/collections", nil)
	req.RemoteAddr = "127.0.0.1:54321"
	rec := httptest.NewRecorder()
	application.Handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusUnauthorized {
		t.Fatalf("unauthenticated loopback GET /api/gallery/collections = %d, want 401", rec.Code)
	}

	// With bearer token, the shared *sql.DB gallery reader responds cleanly.
	req = httptest.NewRequest(http.MethodGet, "/api/gallery/collections", nil)
	req.RemoteAddr = "127.0.0.1:54321"
	req.Header.Set("Authorization", "Bearer api-secret")
	rec = httptest.NewRecorder()
	application.Handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("authenticated GET /api/gallery/collections = %d, want 200", rec.Code)
	}

	// Static SPA serving is disabled when TWITTER_BOOKMARKER_SERVE_STATIC=false.
	req = httptest.NewRequest(http.MethodGet, "/", nil)
	rec = httptest.NewRecorder()
	application.Handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusNotFound {
		t.Fatalf("GET / with ServeStatic=false = %d, want 404", rec.Code)
	}
}
