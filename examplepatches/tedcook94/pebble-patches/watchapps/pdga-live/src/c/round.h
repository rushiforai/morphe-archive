#pragma once

#include <pebble.h>

// Limits match pebble-bridge.js.
#define MAX_PLAYERS 10
#define MAX_HOLES 36
#define MAX_LAYOUTS 6
// The original Pebble has little memory, and its screen only fits about 10 characters.
#if defined(PBL_PLATFORM_APLITE)
#define MAX_NAME_BYTES 22
#else
#define MAX_NAME_BYTES 32
#endif
#define MAX_LABEL_BYTES 6

// Stands for a player who is no longer on the card.
#define PLAYER_GONE 0xff

#define SCORE_NONE 0
#define SCORE_MAX 99

// Phone to watch message types.
#define MSG_SCORECARD 1
#define MSG_NO_ROUND 3
#define MSG_APP_CLOSED 4
#define MSG_HOLE_NOTES 5
#define MSG_MESSAGES 6
#define MSG_CONFLICTS 7

// Watch to phone message types.
#define MSG_SET_SCORE 10
#define MSG_CHANGE_HOLE 11
#define MSG_REQUEST_SCORECARD 12
#define MSG_FINISH_ON_PHONE 13

#define FLAG_DISTANCES_IN_FEET (1 << 0)
#define FLAG_HIDE_OVERALL_SCORE (1 << 1)
#define FLAG_ORDER_BY_TEE_ORDER (1 << 2)
// Playoffs allow missing scores, because players drop out.
#define FLAG_PLAYOFF (1 << 3)

// The score can only be changed on the phone (Full Stats scoring, or already confirmed).
#define PLAYER_FLAG_LOCKED (1 << 0)

typedef struct {
  bool has_round;
  int32_t id;
  uint8_t hole_count;
  uint8_t player_count;
  uint8_t starting_hole;
  uint8_t flags;
  // Players from different divisions can play different layouts on the same card.
  uint8_t par[MAX_LAYOUTS][MAX_HOLES];
  uint16_t distance[MAX_LAYOUTS][MAX_HOLES];
  char label[MAX_HOLES][MAX_LABEL_BYTES];
  bool has_notes[MAX_HOLES];
  // PDGA Live's ID of each player or team. Their positions change when someone leaves the card.
  int32_t player_id[MAX_PLAYERS];
  char name[MAX_PLAYERS][MAX_NAME_BYTES];
  uint8_t layout[MAX_PLAYERS];
  uint8_t player_flags[MAX_PLAYERS];
  uint8_t score[MAX_PLAYERS][MAX_HOLES];
} Round;

extern Round g_round;

int round_tuple_int(DictionaryIterator *iter, uint32_t key, int fallback);

typedef struct {
  // Called before anything changes. new_index[old player index] is the player's new index, or PLAYER_GONE.
  void (*players_moved)(const uint8_t *new_index);
  // Returns the score to show for a cell, using the new player indexes.
  int (*merge_score)(int player, int hole, int phone_score);
} ScorecardHooks;

// Applies a MSG_SCORECARD dictionary. Returns the phone's current hole, or -1 if invalid.
int round_apply_scorecard(DictionaryIterator *iter, ScorecardHooks hooks);

// Hole that comes after `hole` in play order (wrapping around), and the one before it.
int round_next_hole(int hole);
int round_previous_hole(int hole);
// True if `hole` is the last hole in play order.
bool round_is_last_hole(int hole);
// First player without a score on `hole`, or -1.
int round_missing_player(int hole);
// True if some, but not all, players have a score on `hole`.
bool round_is_partly_scored(int hole);
// First hole in play order with a missing score, or -1.
int round_first_incomplete_hole(void);

// Fills order[0..player_count) with player indexes in display order for `hole`.
void round_player_order(int hole, uint8_t *order);

int round_par(int player, int hole);
bool round_is_locked(int player);
// Score relative to par over all scored holes.
int round_relative_score(int player);
int round_total_strokes(int player);
int round_holes_played(int player);

// "E", "+3", "-2".
void round_format_relative(int relative, char *buffer, size_t size);
// "7", or the custom label such as "7A".
const char *round_hole_label(int hole);
// "Par 3   312 ft" on the player's layout (distance omitted when unknown).
void round_format_hole_info(int player, int hole, char *buffer, size_t size);
