#include "round.h"

Round g_round;

// Copies at most size-1 bytes, without cutting a UTF-8 character in half.
static void copy_utf8(char *dest, size_t size, const char *src, size_t src_len) {
  size_t len = src_len < size - 1 ? src_len : size - 1;
  while (len > 0 && len < src_len && ((uint8_t)src[len] & 0xC0) == 0x80) {
    len--;
  }
  memcpy(dest, src, len);
  dest[len] = '\0';
}

// Splits a '\n'-separated string into fixed-size slots.
static void split_lines(const char *text, char *slots, size_t slot_size, int slot_count) {
  for (int i = 0; i < slot_count; i++) {
    slots[i * slot_size] = '\0';
  }
  if (!text) return;
  const char *start = text;
  for (int i = 0; i < slot_count && *start; i++) {
    const char *end = strchr(start, '\n');
    size_t len = end ? (size_t)(end - start) : strlen(start);
    copy_utf8(&slots[i * slot_size], slot_size, start, len);
    if (!end) break;
    start = end + 1;
  }
}

static int tuple_uint(DictionaryIterator *iter, uint32_t key, int fallback) {
  Tuple *t = dict_find(iter, key);
  if (!t) return fallback;
  switch (t->length) {
    case 1: return t->type == TUPLE_INT ? t->value->int8 : t->value->uint8;
    case 2: return t->type == TUPLE_INT ? t->value->int16 : t->value->uint16;
    default: return t->type == TUPLE_INT ? (int)t->value->int32 : (int)t->value->uint32;
  }
}

// Tells the hooks which index each current player has in the new scorecard.
static void move_players(const int32_t *new_ids, int new_count, ScorecardHooks hooks) {
  uint8_t new_index[MAX_PLAYERS];
  bool moved = false;
  for (int p = 0; p < g_round.player_count; p++) {
    new_index[p] = PLAYER_GONE;
    for (int n = 0; n < new_count; n++) {
      if (new_ids[n] == g_round.player_id[p]) new_index[p] = n;
    }
    if (new_index[p] != p) moved = true;
  }
  if (moved) hooks.players_moved(new_index);
}

int round_apply_scorecard(DictionaryIterator *iter, ScorecardHooks hooks) {
  int holes = tuple_uint(iter, MESSAGE_KEY_HOLE_COUNT, 0);
  int players = tuple_uint(iter, MESSAGE_KEY_PLAYER_COUNT, 0);
  Tuple *pars = dict_find(iter, MESSAGE_KEY_PARS);
  Tuple *scores = dict_find(iter, MESSAGE_KEY_PLAYER_SCORES);
  if (holes <= 0 || players <= 0 || holes > MAX_HOLES || players > MAX_PLAYERS || !pars || !scores
      || pars->length < holes || scores->length < holes * players) {
    return -1;
  }

  Tuple *id_tuple = dict_find(iter, MESSAGE_KEY_PLAYER_IDS);
  bool has_ids = id_tuple && id_tuple->length >= players * sizeof(int32_t) && dict_find(iter, MESSAGE_KEY_ROUND_ID);
  int32_t id = tuple_uint(iter, MESSAGE_KEY_ROUND_ID, 0);
  int32_t ids[MAX_PLAYERS];
  if (has_ids) memcpy(ids, id_tuple->value->data, players * sizeof(int32_t));

  // Without IDs, a different layout or number of players is the only sign of a different round.
  bool same_round = g_round.has_ids == has_ids && g_round.hole_count == holes
      && (has_ids ? g_round.id == id : g_round.has_round && g_round.player_count == players);
  if (!same_round) {
    hooks.round_changed();
  } else if (has_ids) {
    move_players(ids, players, hooks);
  }
  g_round.has_ids = has_ids;
  g_round.id = id;
  if (has_ids) memcpy(g_round.player_id, ids, players * sizeof(int32_t));

  g_round.hole_count = holes;
  g_round.player_count = players;
  g_round.flags = tuple_uint(iter, MESSAGE_KEY_FLAGS, 0);
  int starting = tuple_uint(iter, MESSAGE_KEY_STARTING_HOLE, 0);
  g_round.starting_hole = starting < holes ? starting : 0;
  memcpy(g_round.par, pars->value->data, holes);

  // Tuple data is a zero-length array member; read it through pointers.
  Tuple *distances = dict_find(iter, MESSAGE_KEY_DISTANCES);
  const uint8_t *distance_bytes = distances ? distances->value->data : NULL;
  for (int h = 0; h < holes; h++) {
    g_round.distance[h] = (distance_bytes && distances->length >= (h + 1) * 2)
        ? distance_bytes[h * 2] | (distance_bytes[h * 2 + 1] << 8)
        : 0;
  }

  Tuple *labels = dict_find(iter, MESSAGE_KEY_HOLE_LABELS);
  split_lines(labels ? labels->value->cstring : NULL, &g_round.label[0][0], MAX_LABEL_BYTES, holes);

  Tuple *names = dict_find(iter, MESSAGE_KEY_PLAYER_NAMES);
  split_lines(names ? names->value->cstring : NULL, &g_round.name[0][0], MAX_NAME_BYTES, players);

  Tuple *starts = dict_find(iter, MESSAGE_KEY_PLAYER_START);
  const uint8_t *start_bytes = starts ? starts->value->data : NULL;
  const uint8_t *score_bytes = scores->value->data;
  for (int p = 0; p < players; p++) {
    g_round.starting_score[p] = (start_bytes && starts->length > p) ? (int8_t)start_bytes[p] : 0;
    for (int h = 0; h < holes; h++) {
      g_round.score[p][h] = hooks.merge_score(p, h, score_bytes[p * holes + h]);
    }
  }

  Tuple *course = dict_find(iter, MESSAGE_KEY_COURSE_NAME);
  if (course) {
    copy_utf8(g_round.course, sizeof(g_round.course), course->value->cstring, strlen(course->value->cstring));
  } else {
    g_round.course[0] = '\0';
  }

  g_round.has_round = true;
  int current = tuple_uint(iter, MESSAGE_KEY_CURRENT_HOLE, 0);
  return current < holes ? current : 0;
}

int round_next_hole(int hole) {
  return (hole + 1) % g_round.hole_count;
}

int round_previous_hole(int hole) {
  return (hole + g_round.hole_count - 1) % g_round.hole_count;
}

bool round_is_last_hole(int hole) {
  return round_next_hole(hole) == g_round.starting_hole;
}

void round_player_order(int hole, uint8_t *order) {
  int players = g_round.player_count;
  for (int p = 0; p < players; p++) order[p] = p;
  if (!(g_round.flags & FLAG_ORDER_BY_TEE_ORDER)) return;

  // Tee order: after each hole, the lowest score tees first. Ties and unscored players keep
  // their previous order (stable sort), with unscored players after scored ones.
  for (int h = g_round.starting_hole; h != hole; h = round_next_hole(h)) {
    for (int i = 1; i < players; i++) {
      uint8_t player = order[i];
      int key = g_round.score[player][h] == SCORE_NONE ? 256 : g_round.score[player][h];
      int j = i - 1;
      while (j >= 0) {
        int other = g_round.score[order[j]][h] == SCORE_NONE ? 256 : g_round.score[order[j]][h];
        if (other <= key) break;
        order[j + 1] = order[j];
        j--;
      }
      order[j + 1] = player;
    }
  }
}

int round_relative_score(int player) {
  int relative = g_round.starting_score[player];
  for (int h = 0; h < g_round.hole_count; h++) {
    if (g_round.score[player][h] != SCORE_NONE) {
      relative += g_round.score[player][h] - g_round.par[h];
    }
  }
  return relative;
}

int round_total_strokes(int player) {
  int total = 0;
  for (int h = 0; h < g_round.hole_count; h++) total += g_round.score[player][h];
  return total;
}

int round_holes_played(int player) {
  int played = 0;
  for (int h = 0; h < g_round.hole_count; h++) {
    if (g_round.score[player][h] != SCORE_NONE) played++;
  }
  return played;
}

void round_format_relative(int relative, char *buffer, size_t size) {
  if (relative == 0) {
    snprintf(buffer, size, "E");
  } else {
    snprintf(buffer, size, relative > 0 ? "+%d" : "%d", relative);
  }
}

const char *round_hole_label(int hole) {
  static char number[12];
  if (g_round.label[hole][0]) return g_round.label[hole];
  snprintf(number, sizeof(number), "%d", hole + 1);
  return number;
}

void round_format_hole_info(int hole, char *buffer, size_t size) {
  if (g_round.distance[hole] > 0) {
    snprintf(buffer, size, "Par %d   %d %s", g_round.par[hole], g_round.distance[hole],
             (g_round.flags & FLAG_DISTANCES_IN_FEET) ? "ft" : "m");
  } else {
    snprintf(buffer, size, "Par %d", g_round.par[hole]);
  }
}
