package api_test

import (
	"encoding/base64"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"

	"twitter-bookmarker/internal/api"
	"twitter-bookmarker/internal/config"
	"twitter-bookmarker/internal/logging"
	"twitter-bookmarker/internal/model"
)

const (
	testBasicUser = "aorus"
	testBasicPass = "correct-horse-battery"
)

func basicHeader(user, password string) string {
	return "Basic " + base64.StdEncoding.EncodeToString([]byte(user+":"+password))
}

func proxiedRequest(method, path string) *http.Request {
	req := httptest.NewRequest(method, path, nil)
	req.RemoteAddr = loopbackPeer
	req.Header.Set("X-Forwarded-For", "203.0.113.9")
	return req
}

type emptyStore struct{}

func (emptyStore) Save(model.SaveRequest) (model.SaveResponse, error) {
	return model.SaveResponse{}, nil
}

func (emptyStore) Index() (map[string]model.IndexEntry, error) {
	return map[string]model.IndexEntry{}, nil
}

func (emptyStore) Delete(string) error { return nil }

func (emptyStore) Reassign(string, string) error { return nil }

func TestBasicAuthDisabledLetsProxiedRequestsThrough(t *testing.T) {
	t.Setenv(config.EnvBasicAuth, "")
	handler := api.NewServer(emptyStore{}, logging.Discard())

	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, proxiedRequest(http.MethodGet, "/v1/index"))
	if rec.Code != http.StatusOK {
		t.Fatalf("status = %d, want 200 when no credential is configured", rec.Code)
	}
}

func TestBasicAuthDecidesByForwardingHeaders(t *testing.T) {
	const token = "s3cret-token"
	t.Setenv(config.EnvBasicAuth, testBasicUser+":"+testBasicPass)

	cases := []struct {
		name         string
		path         string
		peer         string
		cfConnecting string
		forwarded    bool
		header       string
		token        string
		wantStatus   int
	}{
		{name: "proxied API request without credentials", path: "/v1/index", peer: loopbackPeer, forwarded: true, wantStatus: http.StatusUnauthorized},
		{name: "proxied document without credentials", path: "/", peer: loopbackPeer, forwarded: true, wantStatus: http.StatusUnauthorized},
		{name: "proxied with the browser credentials", path: "/v1/index", peer: loopbackPeer, forwarded: true, header: basicHeader(testBasicUser, testBasicPass), wantStatus: http.StatusOK},
		{name: "proxied with the wrong password", path: "/v1/index", peer: loopbackPeer, forwarded: true, header: basicHeader(testBasicUser, "nope"), wantStatus: http.StatusUnauthorized},
		{name: "proxied with the wrong user", path: "/v1/index", peer: loopbackPeer, forwarded: true, header: basicHeader("someone-else", testBasicPass), wantStatus: http.StatusUnauthorized},
		{name: "proxied with a bearer token when one is configured", path: "/v1/index", peer: loopbackPeer, forwarded: true, header: "Bearer " + token, token: token, wantStatus: http.StatusOK},
		{name: "proxied with a bearer token when none is configured", path: "/v1/index", peer: loopbackPeer, forwarded: true, header: "Bearer " + token, wantStatus: http.StatusUnauthorized},
		{name: "proxied with a wrong bearer token", path: "/v1/index", peer: loopbackPeer, forwarded: true, header: "Bearer nope", token: token, wantStatus: http.StatusUnauthorized},
		{name: "straight from this machine", path: "/v1/index", peer: loopbackPeer, wantStatus: http.StatusOK},
		{name: "straight from this machine with CF-Connecting-IP", path: "/v1/index", peer: loopbackPeer, cfConnecting: "203.0.113.9", wantStatus: http.StatusUnauthorized},
		{name: "another host with no forwarding header", path: "/v1/index", peer: remotePeer, wantStatus: http.StatusUnauthorized},
		{name: "health through the tunnel", path: "/health", peer: loopbackPeer, forwarded: true, wantStatus: http.StatusOK},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			t.Setenv(config.EnvToken, tc.token)
			handler := api.NewServer(emptyStore{}, logging.Discard())

			req := httptest.NewRequest(http.MethodGet, tc.path, nil)
			req.RemoteAddr = tc.peer
			if tc.forwarded {
				req.Header.Set("X-Forwarded-For", "203.0.113.9")
			}
			if tc.cfConnecting != "" {
				req.Header.Set("CF-Connecting-IP", tc.cfConnecting)
			}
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

func TestBasicAuthChallengeIsBrowserShaped(t *testing.T) {
	t.Setenv(config.EnvBasicAuth, testBasicUser+":"+testBasicPass)
	handler := api.NewServer(emptyStore{}, logging.Discard())

	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, proxiedRequest(http.MethodGet, "/"))

	if rec.Code != http.StatusUnauthorized {
		t.Fatalf("status = %d, want 401", rec.Code)
	}
	challenge := rec.Header().Get("WWW-Authenticate")
	if !strings.HasPrefix(challenge, "Basic ") || !strings.Contains(challenge, `realm="twitter-bookmarker"`) {
		t.Fatalf("WWW-Authenticate = %q, want a Basic challenge with a realm", challenge)
	}

	var body model.ErrorResponse
	if err := json.Unmarshal(rec.Body.Bytes(), &body); err != nil {
		t.Fatalf("decode 401 body: %v", err)
	}
	if body.Status != "error" || body.Reason != "unauthorized" {
		t.Fatalf("401 body = %+v, want status=error reason=unauthorized", body)
	}
	if strings.Contains(rec.Body.String(), testBasicPass) {
		t.Fatal("401 body leaks the configured password")
	}
}

func TestMalformedBasicAuthFailsClosed(t *testing.T) {
	for _, tc := range []struct{ name, raw, user, password string }{
		{name: "empty user", raw: ":" + testBasicPass, user: "", password: testBasicPass},
		{name: "empty password", raw: testBasicUser + ":", user: testBasicUser, password: ""},
		{name: "colon only", raw: ":", user: "", password: ""},
	} {
		t.Run(tc.name, func(t *testing.T) {
			t.Setenv(config.EnvBasicAuth, tc.raw)
			handler := api.NewServer(emptyStore{}, logging.Discard())

			for _, header := range []string{"", basicHeader("", ""), basicHeader("", tc.password), basicHeader(tc.user, "")} {
				req := proxiedRequest(http.MethodGet, "/v1/index")
				if header != "" {
					req.Header.Set("Authorization", header)
				}
				rec := httptest.NewRecorder()
				handler.ServeHTTP(rec, req)
				if rec.Code != http.StatusUnauthorized {
					t.Fatalf("header %q: status = %d, want 401", header, rec.Code)
				}
			}
		})
	}
}

func TestBasicAuthWorksWhenLoopbackDisabledAndBearerConfigured(t *testing.T) {
	t.Setenv(config.EnvBasicAuth, testBasicUser+":"+testBasicPass)
	t.Setenv(config.EnvToken, "s3cret-token")
	trustLoopback := false
	handler := api.NewServerWithOptions(emptyStore{}, logging.Discard(), api.Options{
		TrustLoopback: &trustLoopback,
	})

	// Valid Basic Auth must pass even when TrustLoopback=false and Bearer token is set.
	req := httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	req.RemoteAddr = loopbackPeer
	req.Header.Set("Authorization", basicHeader(testBasicUser, testBasicPass))
	rec := httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("basic auth with TrustLoopback=false = %d, want 200 (WWW-Authenticate: %q)",
			rec.Code, rec.Header().Get("WWW-Authenticate"))
	}

	// Valid Bearer token must also pass.
	req = httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	req.RemoteAddr = loopbackPeer
	req.Header.Set("Authorization", "Bearer s3cret-token")
	rec = httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusOK {
		t.Fatalf("bearer auth with TrustLoopback=false = %d, want 200", rec.Code)
	}

	// No credentials must be rejected with Basic challenge.
	req = httptest.NewRequest(http.MethodGet, "/v1/index", nil)
	req.RemoteAddr = loopbackPeer
	rec = httptest.NewRecorder()
	handler.ServeHTTP(rec, req)
	if rec.Code != http.StatusUnauthorized {
		t.Fatalf("no auth with TrustLoopback=false = %d, want 401", rec.Code)
	}
}
