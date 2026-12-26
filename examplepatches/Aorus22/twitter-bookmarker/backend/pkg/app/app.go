// Package app exposes a thin public facade over internal/app so external
// entrypoints (such as Vercel's synthesized @vercel/go wrapper) can build the
// HTTP handler without importing an internal package directly.
package app

import (
	"net/http"
	"os"

	internalapp "twitter-bookmarker/internal/app"
	"twitter-bookmarker/internal/logging"
)

// BuildHandler initializes the configured runtime (SQLite or libSQL) and
// returns the ready-to-serve HTTP handler.
func BuildHandler() (http.Handler, error) {
	application, err := internalapp.Build(logging.New(os.Stderr))
	if err != nil {
		return nil, err
	}
	return application.Handler, nil
}
