package config_test

import (
	"os"
	"path/filepath"
	"testing"

	"twitter-bookmarker/internal/config"
)

// mkWebDist creates <base>/web/dist and returns base, so ResolveWebDir can be
// exercised against real directories without touching the process cwd.
func mkWebDist(t *testing.T, base string) string {
	t.Helper()
	if err := os.MkdirAll(filepath.Join(base, config.WebDirName), 0o700); err != nil {
		t.Fatalf("mkdir %s: %v", filepath.Join(base, config.WebDirName), err)
	}
	return base
}

func TestResolveWebDirEnvOverrideWins(t *testing.T) {
	override := mkWebDist(t, t.TempDir())
	cwd := mkWebDist(t, t.TempDir())

	got, ok := config.ResolveWebDir(override, cwd, "")
	if !ok {
		t.Fatalf("ResolveWebDir(%q) ok = false, want true", override)
	}
	if got != override {
		t.Fatalf("ResolveWebDir() = %q, want the override %q", got, override)
	}
}

func TestResolveWebDirEnvOverrideDoesNotFallBack(t *testing.T) {
	cwd := mkWebDist(t, t.TempDir())
	missing := filepath.Join(t.TempDir(), "not-built")

	got, ok := config.ResolveWebDir(missing, cwd, "")
	if ok {
		t.Fatalf("ResolveWebDir(%q) ok = true, want false despite %q existing", missing, cwd)
	}
	if got != missing {
		t.Fatalf("ResolveWebDir() = %q, want the missing override %q", got, missing)
	}
}

func TestResolveWebDirPrefersCwdThenExecutable(t *testing.T) {
	cwdRoot := t.TempDir()
	exeRoot := t.TempDir()

	got, ok := config.ResolveWebDir("", cwdRoot, exeRoot)
	if ok {
		t.Fatalf("ResolveWebDir() ok = true with no dist present")
	}
	if want := filepath.Join(cwdRoot, config.WebDirName); got != want {
		t.Fatalf("ResolveWebDir() = %q, want the primary candidate %q", got, want)
	}

	exeDir := filepath.Join(exeRoot, "backend", "bin")
	mkWebDist(t, exeRoot)
	got, ok = config.ResolveWebDir("", cwdRoot, exeDir)
	if !ok {
		t.Fatalf("ResolveWebDir() ok = false, want the executable-relative candidate")
	}
	if want := filepath.Join(exeRoot, config.WebDirName); got != want {
		t.Fatalf("ResolveWebDir() = %q, want %q", got, want)
	}

	mkWebDist(t, cwdRoot)
	got, ok = config.ResolveWebDir("", cwdRoot, exeDir)
	if !ok || got != filepath.Join(cwdRoot, config.WebDirName) {
		t.Fatalf("ResolveWebDir() = %q (ok=%v), want the cwd candidate", got, ok)
	}
}

func TestResolveWebDirExecutableAtRepoRoot(t *testing.T) {
	exeRoot := mkWebDist(t, t.TempDir())
	got, ok := config.ResolveWebDir("", "", exeRoot)
	if !ok || got != filepath.Join(exeRoot, config.WebDirName) {
		t.Fatalf("ResolveWebDir() = %q (ok=%v), want %q", got, ok, filepath.Join(exeRoot, config.WebDirName))
	}
}

func TestResolveWebDirNoBases(t *testing.T) {
	got, ok := config.ResolveWebDir("", "", "")
	if ok {
		t.Fatalf("ResolveWebDir() ok = true with no bases")
	}
	if got != config.WebDirName {
		t.Fatalf("ResolveWebDir() = %q, want %q", got, config.WebDirName)
	}
}

func TestWebDirHonoursEnvOverride(t *testing.T) {
	dir := mkWebDist(t, t.TempDir())
	t.Setenv(config.EnvWebDir, dir)

	got, ok := config.WebDir()
	if !ok {
		t.Fatalf("WebDir() ok = false, want true for %q", dir)
	}
	if got != dir {
		t.Fatalf("WebDir() = %q, want %q", got, dir)
	}
}

func TestWebDirMissingOverrideIsReported(t *testing.T) {
	missing := filepath.Join(t.TempDir(), "no-such-dist")
	t.Setenv(config.EnvWebDir, missing)

	got, ok := config.WebDir()
	if ok {
		t.Fatalf("WebDir() ok = true for a missing override")
	}
	if got != missing {
		t.Fatalf("WebDir() = %q, want %q", got, missing)
	}
}
