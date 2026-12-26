// Package app is the shared composition root for both the standalone HTTP
// server (cmd/server) and serverless entrypoints.
package app

import (
	"fmt"
	"net/http"

	"twitter-bookmarker/internal/api"
	"twitter-bookmarker/internal/config"
	"twitter-bookmarker/internal/db"
	"twitter-bookmarker/internal/gallery"
	"twitter-bookmarker/internal/logging"
	"twitter-bookmarker/internal/storage"
)

// App holds the assembled HTTP handler and persistence handles for one runtime.
type App struct {
	Handler http.Handler
	Store   *storage.Store
	Dir     string
}

// Close releases the underlying database handle.
func (a *App) Close() error {
	if a == nil || a.Store == nil {
		return nil
	}
	return a.Store.Close()
}

// Build resolves database/runtime configuration from the environment, opens the
// configured driver, and returns the ready-to-serve HTTP handler.
//
// For the default "sqlite" driver it creates StorageDir when missing and opens
// tw-bookmarker.db with the existing local read/write setup. For registered
// remote drivers (e.g. "libsql") it skips local directory creation and shares
// the single *sql.DB handle between the store and the gallery reader.
func Build(log *logging.Logger) (*App, error) {
	if log == nil {
		log = logging.Discard()
	}

	driver := config.DBDriver()
	var (
		dir    string
		store  *storage.Store
		reader api.GalleryReader
	)

	if driver == "sqlite" {
		ensured, err := config.EnsureStorageDir()
		if err != nil {
			return nil, fmt.Errorf("storage directory: %w", err)
		}
		dir = ensured
		s, err := storage.NewStore(dir, log)
		if err != nil {
			return nil, err
		}
		store = s
		reader = gallery.New(dir, log)
	} else {
		conn, err := db.Open(db.DriverOptions{
			Driver: driver,
			URL:    config.DatabaseURL(),
			Token:  config.DatabaseToken(),
		})
		if err != nil {
			return nil, err
		}
		store = storage.NewStoreWithDB(conn, log)
		reader = gallery.NewFromDB(conn, log)
	}

	trustLoopback := config.TrustLoopback()
	serveStatic := config.ServeStatic()
	handler := api.NewServerWithOptions(store, log, api.Options{
		Gallery:       reader,
		TrustLoopback: &trustLoopback,
		ServeStatic:   &serveStatic,
	})

	return &App{
		Handler: handler,
		Store:   store,
		Dir:     dir,
	}, nil
}
