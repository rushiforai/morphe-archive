package gallery_test

import (
	"bytes"
	"testing"

	"twitter-bookmarker/internal/gallery"
	"twitter-bookmarker/internal/logging"
)

func newReader(t *testing.T, dir string) (*gallery.Reader, *bytes.Buffer) {
	t.Helper()
	var logs bytes.Buffer
	return gallery.New(dir, logging.New(&logs)), &logs
}

func itemIDs(page gallery.Page) []string {
	ids := make([]string, 0, len(page.Items))
	for _, item := range page.Items {
		ids = append(ids, item.TweetID)
	}
	return ids
}

func equalStrings(a, b []string) bool {
	if len(a) != len(b) {
		return false
	}
	for i := range a {
		if a[i] != b[i] {
			return false
		}
	}
	return true
}
