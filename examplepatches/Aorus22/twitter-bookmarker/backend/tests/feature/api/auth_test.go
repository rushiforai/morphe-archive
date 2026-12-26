package api_test

import (
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"os"
	"strings"
	"testing"

	"twitter-bookmarker/internal/api"
	"twitter-bookmarker/internal/config"
	"twitter-bookmarker/internal/logging"
	"twitter-bookmarker/internal/model"
)

// TestMain clears $TWITTER_BOOKMARKER_TOKEN and $TWITTER_BOOKMARKER_BASIC_AUTH
// once for the whole test binary so developer env vars do not affect tests.
func TestMain(m *testing.M) {
	_ = os.Unsetenv(config.EnvToken)
	_ = os.Unsetenv(config.EnvBasicAuth)
	os.Exit(m.Run())
}

const (
	loopbackPeer = "127.0.0.1:51234"
	remotePeer   = "192.168.1.44:51234"
)

func TestBearerTokenMatching(t *testing.T) {
	const token = "s3cret-token"
	t.Setenv(config.EnvToken, token)
	handler := api.NewServer(emptyStore{}, logging.Discard())

	cases := []struct {
		name       string
		header     string
		wantStatus int
	}{
		{name: "exact", header: "Bearer s3cret-token", wantStatus: http.StatusOK},
		{name: "scheme is case insensitive", header: "bearer s3cret-token", wantStatus: http.StatusOK},
		{name: "surrounding space around the token", header: "Bearer   s3cret-token  ", wantStatus: http.StatusOK},
		{name: "missing scheme", header: "s3cret-token", wantStatus: http.StatusUnauthorized},
		{name: "empty header", header: "", wantStatus: http.StatusUnauthorized},
		{name: "scheme only", header: "Bearer ", wantStatus: http.StatusUnauthorized},
		{name: "wrong token", header: "Bearer s3cret-toke", wantStatus: http.StatusUnauthorized},
		{name: "prefix of the token", header: "Bearer s3cret", wantStatus: http.StatusUnauthorized},
		{name: "token plus suffix", header: "Bearer s3cret-token-x", wantStatus: http.StatusUnauthorized},
		{name: "basic scheme", header: "Basic s3cret-token", wantStatus: http.StatusUnauthorized},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			req := httptest.NewRequest(http.MethodGet, "/v1/index", nil)
			req.RemoteAddr = remotePeer
			if tc.header != "" {
				req.Header.Set("Authorization", tc.header)
			}
			rec := httptest.NewRecorder()
			handler.ServeHTTP(rec, req)
			if rec.Code != tc.wantStatus {
				t.Fatalf("header %q: status = %d, want %d (body %s)", tc.header, rec.Code, tc.wantStatus, rec.Body.String())
			}
		})
	}
}

func TestTokenProtectsAPISurfaces(t *testing.T) {
	const token = "s3cret-token"
	t.Setenv(config.EnvToken, token)
	handler := api.NewServer(emptyStore{}, logging.Discard())

	cases := []struct {
		name       string
		path       string
		peer       string
		header     string
		wantStatus int
	}{
		{name: "loopback needs no token", path: "/v1/index", peer: loopbackPeer, wantStatus: http.StatusOK},
		{name: "loopback ignores a wrong token", path: "/v1/index", peer: loopbackPeer, header: "Bearer nope", wantStatus: http.StatusOK},
		{name: "remote with the right token", path: "/v1/index", peer: remotePeer, header: "Bearer " + token, wantStatus: http.StatusOK},
		{name: "remote without a token", path: "/v1/index", peer: remotePeer, wantStatus: http.StatusUnauthorized},
		{name: "remote with a wrong token", path: "/v1/index", peer: remotePeer, header: "Bearer nope", wantStatus: http.StatusUnauthorized},
		{name: "remote write without a token", path: "/v1/bookmarks", peer: remotePeer, wantStatus: http.StatusUnauthorized},
		{name: "remote gallery without a token", path: "/api/gallery/collections", peer: remotePeer, wantStatus: http.StatusUnauthorized},
		{name: "health stays open", path: "/health", peer: remotePeer, wantStatus: http.StatusOK},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			req := httptest.NewRequest(http.MethodGet, tc.path, nil)
			req.RemoteAddr = tc.peer
			if tc.header != "" {
				req.Header.Set("Authorization", tc.header)
			}
			rec := httptest.NewRecorder()
			handler.ServeHTTP(rec, req)
			if rec.Code != tc.wantStatus {
				t.Fatalf("status = %d, want %d (body %s)", rec.Code, tc.wantStatus, rec.Body.String())
			}
		})
	}
}

func TestTokenDisabledIsTransparent(t *testing.T) {
	t.Setenv(config.EnvToken, "")
	handler := api.NewServer(emptyStore{}, logging.Discard())

	req := httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	req.RemoteAddr = remotePeer
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("status = %d, want 200 without configured token", rec.Code)
	}
}

func TestUnauthorizedResponseShape(t *testing.T) {
	t.Setenv(config.EnvToken, "s3cret-token")
	handler := api.NewServer(emptyStore{}, logging.Discard())

	req := httptest.NewRequest(http.MethodPost, "/v1/bookmarks", nil)
	req.RemoteAddr = remotePeer
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, req)

	if rec.Code != http.StatusUnauthorized {
		t.Fatalf("status = %d, want 401", rec.Code)
	}
	if got := rec.Header().Get("WWW-Authenticate"); !strings.Contains(got, "Bearer") {
		t.Errorf("WWW-Authenticate = %q, want a Bearer challenge", got)
	}

	var body model.ErrorResponse
	if err := json.Unmarshal(rec.Body.Bytes(), &body); err != nil {
		t.Fatalf("decode 401 body: %v", err)
	}
	if body.Status != "error" || body.Reason != "unauthorized" {
		t.Fatalf("401 body = %+v, want status=error reason=unauthorized", body)
	}
}

func TestServerTokenChainOrder(t *testing.T) {
	t.Setenv(config.EnvToken, "s3cret-token")
	handler := api.NewServer(nil, logging.Discard())

	preflight := httptest.NewRequest(http.MethodOptions, "/v1/bookmarks", nil)
	preflight.RemoteAddr = remotePeer
	preflight.Header.Set("Origin", "chrome-extension://abcdefghijklmnop")
	preflight.Header.Set("Access-Control-Request-Headers", "authorization,content-type")
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, preflight)

	if rec.Code != http.StatusNoContent {
		t.Fatalf("preflight status = %d, want 204 without a token", rec.Code)
	}
	if got := rec.Header().Get("Access-Control-Allow-Headers"); !strings.Contains(got, "Authorization") {
		t.Fatalf("Access-Control-Allow-Headers = %q, want it to allow Authorization", got)
	}

	without := httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	without.RemoteAddr = remotePeer
	withoutRec := httptest.NewRecorder()
	handler.ServeHTTP(withoutRec, without)
	if withoutRec.Code != http.StatusUnauthorized {
		t.Fatalf("remote GET /v1/index without a token = %d, want 401", withoutRec.Code)
	}

	with := httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	with.RemoteAddr = remotePeer
	with.Header.Set("Authorization", "Bearer s3cret-token")
	withRec := httptest.NewRecorder()
	handler.ServeHTTP(withRec, with)
	if withRec.Code != http.StatusInternalServerError {
		t.Fatalf("remote GET /v1/index with the token = %d, want 500 from the nil store (auth passed)", withRec.Code)
	}

	health := httptest.NewRequest(http.MethodGet, "/health", nil)
	health.RemoteAddr = remotePeer
	healthRec := httptest.NewRecorder()
	handler.ServeHTTP(healthRec, health)
	if healthRec.Code != http.StatusOK {
		t.Fatalf("remote GET /health = %d, want 200", healthRec.Code)
	}

	local := httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	local.RemoteAddr = loopbackPeer
	localRec := httptest.NewRecorder()
	handler.ServeHTTP(localRec, local)
	if localRec.Code != http.StatusInternalServerError {
		t.Fatalf("loopback GET /v1/index without a token = %d, want 500 from the nil store (auth skipped)", localRec.Code)
	}
}
