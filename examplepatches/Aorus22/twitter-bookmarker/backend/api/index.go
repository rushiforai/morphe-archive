package handler

import (
	"net/http"
	"sync"

	"twitter-bookmarker/pkg/app"
)

var (
	once    sync.Once
	handler http.Handler
	initErr error
)

// Handler is the Vercel Go serverless entrypoint. It builds the shared app once
// per warm instance and forwards every API request to it.
func Handler(w http.ResponseWriter, r *http.Request) {
	once.Do(func() {
		handler, initErr = app.BuildHandler()
	})
	if initErr != nil {
		http.Error(w, "service initialization failed", http.StatusInternalServerError)
		return
	}
	handler.ServeHTTP(w, r)
}
