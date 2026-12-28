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

int round_tuple_int(DictionaryIterator *iter, uint32_t key, int fallback) {
  Tuple *t = dict_find(iter, key);
  if (!t) return fallback;
  switch (t->length) {
    case 1: return t->type == TUPLE_INT ? t->value->int8 : t->value->uint8;
    case 2: return t->type == TUPLE_INT ? t->value->int16 : t->value->uint16;
    default: return t->type == TUPLE_INT ? (int)t->value->int32 : (int)t->value->uint32;
  }
}

// Bytes of an array entry, or NULL if it's missing or too short.
static const uint8_t *tuple_bytes(DictionaryIterator *iter, uint32_t key, int length) {
  Tuple *t = dict_find(iter, key);
  return t && t->length >= length ? t->value->data : NULL;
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
  int holes = round_tuple_int(iter, MESSAGE_KEY_HOLE_COUNT, 0);
  int players = round_tuple_int(iter, MESSAGE_KEY_PLAYER_COUNT, 0);
  int layouts = round_tuple_int(iter, MESSAGE_KEY_LAYOUT_COUNT, 0);
  if (holes <= 0 || players <= 0 || layouts <= 0 || holes > MAX_HOLES || players > MAX_PLAYERS
      || layouts > MAX_LAYOUTS) {
    return -1;
  }
  const uint8_t *pars = tuple_bytes(iter, MESSAGE_KEY_PARS, layouts * holes);
  const uint8_t *distances = tuple_bytes(iter, MESSAGE_KEY_DISTANCES, layouts * holes * 2);
  const uint8_t *scores = tuple_bytes(iter, MESSAGE_KEY_PLAYER_SCORES, players * holes);
  const uint8_t *player_layouts = tuple_bytes(iter, MESSAGE_KEY_PLAYER_LAYOUTS, players);
  const uint8_t *player_flags = tuple_bytes(iter, MESSAGE_KEY_PLAYER_FLAGS, players);
  const uint8_t *notes = tuple_bytes(iter, MESSAGE_KEY_HOLE_NOTES, holes);
  const uint8_t *id_bytes = tuple_bytes(iter, MESSAGE_KEY_PLAYER_IDS, players * sizeof(int32_t));
  if (!pars || !distances || !scores || !player_layouts || !player_flags || !notes || !id_bytes) return -1;

  int32_t ids[MAX_PLAYERS];
  memcpy(ids, id_bytes, players * sizeof(int32_t));
  move_players(ids, players, hooks);
  memcpy(g_round.player_id, ids, players * sizeof(int32_t));

  g_round.id = round_tuple_int(iter, MESSAGE_KEY_ROUND_ID, 0);
  g_round.hole_count = holes;
  g_round.player_count = players;
  g_round.flags = round_tuple_int(iter, MESSAGE_KEY_FLAGS, 0);
  int starting = round_tuple_int(iter, MESSAGE_KEY_STARTING_HOLE, 0);
  g_round.starting_hole = starting < holes ? starting : 0;

  for (int l = 0; l < layouts; l++) {
    for (int h = 0; h < holes; h++) {
      int i = l * holes + h;
      g_round.par[l][h] = pars[i];
      g_round.distance[l][h] = distances[i * 2] | (distances[i * 2 + 1] << 8);
    }
  }
  for (int h = 0; h < holes; h++) g_round.has_notes[h] = notes[h];

  Tuple *labels = dict_find(iter, MESSAGE_KEY_HOLE_LABELS);
  split_lines(labels ? labels->value->cstring : NULL, &g_round.label[0][0], MAX_LABEL_BYTES, holes);
  Tuple *names = dict_find(iter, MESSAGE_KEY_PLAYER_NAMES);
  split_lines(names ? names->value->cstring : NULL, &g_round.name[0][0], MAX_NAME_BYTES, players);

  for (int p = 0; p < players; p++) {
    g_round.layout[p] = player_layouts[p] < layouts ? player_layouts[p] : 0;
    g_round.player_flags[p] = player_flags[p];
    for (int h = 0; h < holes; h++) {
      g_round.score[p][h] = hooks.merge_score(p, h, scores[p * holes + h]);
    }
  }

  g_round.has_round = true;
  int current = round_tuple_int(iter, MESSAGE_KEY_CURRENT_HOLE, 0);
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

int round_missing_player(int hole) {
  for (int p = 0; p < g_round.player_count; p++) {
    if (g_round.score[p][hole] == SCORE_NONE) return p;
  }
  return -1;
}

bool round_is_partly_scored(int hole) {
  int scored = 0;
  for (int p = 0; p < g_round.player_count; p++) {
    if (g_round.score[p][hole] != SCORE_NONE) scored++;
  }
  return scored > 0 && scored < g_round.player_count;
}

int round_first_incomplete_hole(void) {
  for (int i = 0; i < g_round.hole_count; i++) {
    int hole = (g_round.starting_hole + i) % g_round.hole_count;
    if (round_missing_player(hole) >= 0) return hole;
  }
  return -1;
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

int round_par(int player, int hole) {
  return g_round.par[g_round.layout[player]][hole];
}

bool round_is_locked(int player) {
  return g_round.player_flags[player] & PLAYER_FLAG_LOCKED;
}

int round_relative_score(int player) {
  int relative = 0;
  for (int h = 0; h < g_round.hole_count; h++) {
    if (g_round.score[player][h] != SCORE_NONE) {
      relative += g_round.score[player][h] - round_par(player, h);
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

void round_format_hole_info(int player, int hole, char *buffer, size_t size) {
  int par = round_par(player, hole);
  int distance = g_round.distance[g_round.layout[player]][hole];
  if (distance > 0) {
    snprintf(buffer, size, "Par %d   %d %s", par, distance,
             (g_round.flags & FLAG_DISTANCES_IN_FEET) ? "ft" : "m");
  } else {
    snprintf(buffer, size, "Par %d", par);
  }
}
