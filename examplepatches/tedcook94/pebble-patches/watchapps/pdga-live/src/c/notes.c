#include "notes.h"

#include <pebble.h>

#include "round.h"
#include "text_window.h"

// The phone sends the current hole's notes ahead of time, so only those are kept.
static int s_hole = -1;
static char *s_text;
// Last opened notes window.
static int s_window_id;
static int s_shown_hole = -1;

static const char *body(int hole) {
  if (s_hole != hole || !s_text) return "Loading from the phone...";
  if (!s_text[0]) return "No notes in PDGA Live for this hole.\n\nCheck the caddie book or signs.";
  return s_text;
}

void notes_received(int hole, const char *text) {
  free(s_text);
  s_text = text_copy(text);
  s_hole = hole;
  if (s_shown_hole == hole) text_window_update(s_window_id, body(hole));
}

void notes_show(int hole) {
  char title[24];
  snprintf(title, sizeof(title), "Hole %s rules", round_hole_label(hole));
  s_window_id = text_window_push(title, body(hole), false);
  s_shown_hole = hole;
}
