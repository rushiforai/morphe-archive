#include "conflicts.h"

#include "hole_window.h"
#include "menus.h"
#include "round.h"

// Matches pebble-bridge.js.
#define MAX_CONFLICTS 8
#define RECORD_SEPARATOR '\x1E'

static int32_t s_round_id;
static int s_count;
static uint8_t s_hole[MAX_CONFLICTS];
// Tells whether a conflict is new, which takes less memory than keeping the previous texts.
static uint16_t s_hash[MAX_CONFLICTS];

#ifdef CONFLICT_LIST
static int32_t s_player_id[MAX_CONFLICTS];
// "title\nscores" records, split in place.
static char *s_text;
static char *s_title[MAX_CONFLICTS];

static void store_list(const char *text, const uint8_t *player_ids) {
  free(s_text);
  s_text = malloc(strlen(text) + 1);
  if (!s_text) {
    s_count = 0;
    return;
  }
  strcpy(s_text, text);
  memcpy(s_player_id, player_ids, s_count * sizeof(int32_t));
  char *record = s_text;
  for (int i = 0; i < s_count; i++) {
    s_title[i] = record;
    record = strchr(record, '\n');
    *record++ = '\0';
    record = strchr(record, RECORD_SEPARATOR);
    if (record) *record++ = '\0';
  }
}
#endif

void conflicts_received(DictionaryIterator *iter) {
  Tuple *holes = dict_find(iter, MESSAGE_KEY_CONFLICT_HOLES);
  Tuple *text = dict_find(iter, MESSAGE_KEY_TEXT);
  if (!holes || !text) return;
  int32_t round_id = round_tuple_int(iter, MESSAGE_KEY_ROUND_ID, 0);
  int old_count = round_id == s_round_id ? s_count : 0;
  s_round_id = round_id;

  uint16_t hashes[MAX_CONFLICTS];
  bool is_new = false;
  int count = 0;
  const char *record = text->value->cstring;
  while (*record && count < MAX_CONFLICTS && count < holes->length) {
    uint16_t hash = 0;
    const char *end = record;
    while (*end && *end != RECORD_SEPARATOR) hash = hash * 31 + *end++;
    bool known = false;
    for (int i = 0; i < old_count; i++) known |= s_hash[i] == hash;
    if (!known && !is_new) {
      is_new = true;
      // "Hole 4 conflict", then the name and the scores.
      const char *name = strchr(record, ':');
      if (!name) return;
      char banner[96];
      snprintf(banner, sizeof(banner), "%.*s conflict\n%.*s", (int)(name - record), record, (int)(end - name - 2),
               name + 2);
      vibes_double_pulse();
      hole_window_show_banner(banner);
    }
    hashes[count++] = hash;
    record = *end ? end + 1 : end;
  }
  memcpy(s_hash, hashes, count * sizeof(hashes[0]));
  memcpy(s_hole, holes->value->data, count);
  s_count = count;
#ifdef CONFLICT_LIST
  Tuple *ids = dict_find(iter, MESSAGE_KEY_PLAYER_IDS);
  if (!ids || ids->length < count * 4) s_count = 0;
  else store_list(text->value->cstring, ids->value->data);
  menus_conflicts_changed();
#endif
  hole_window_status_changed();
}

bool conflicts_on_hole(int hole) {
  if (s_round_id != g_round.id) return false;
  for (int i = 0; i < s_count; i++) {
    if (s_hole[i] == hole) return true;
  }
  return false;
}

#ifdef CONFLICT_LIST
int conflicts_count(void) {
  return s_round_id == g_round.id ? s_count : 0;
}

const char *conflicts_title(int index) {
  return s_title[index];
}

const char *conflicts_scores(int index) {
  return s_title[index] + strlen(s_title[index]) + 1;
}

void conflicts_open(int index) {
  hole_window_go_to_score(s_player_id[index], s_hole[index]);
}
#endif
