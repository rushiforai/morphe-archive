#pragma once

#include <pebble.h>

// Limits match the phone-side encoder (ScorecardEncoder.java).
#define MAX_PLAYERS 16
#define MAX_HOLES 54
#define MAX_NAME_BYTES 32
#define MAX_LABEL_BYTES 6
#define MAX_COURSE_BYTES 48

// Stands for a player who is no longer on the scorecard.
#define PLAYER_GONE 0xff

#define SCORE_NONE 0
#define SCORE_MAX 99

// Phone to watch message types.
#define MSG_SCORECARD 1
#define MSG_NO_ROUND 3

// Watch to phone message types.
#define MSG_SET_SCORE 10
#define MSG_CHANGE_HOLE 11
#define MSG_REQUEST_SCORECARD 12
#define MSG_FINISH_ON_PHONE 13

#define FLAG_DISTANCES_IN_FEET (1 << 0)
#define FLAG_HIDE_OVERALL_SCORE (1 << 1)
#define FLAG_ORDER_BY_TEE_ORDER (1 << 2)

typedef struct {
  bool has_round;
  // Patches up to v1.1.0 don't send IDs, only positions.
  bool has_ids;
  int32_t id;
  int32_t player_id[MAX_PLAYERS];
  char course[MAX_COURSE_BYTES];
  uint8_t hole_count;
  uint8_t player_count;
  uint8_t starting_hole;
  uint8_t flags;
  uint8_t par[MAX_HOLES];
  uint16_t distance[MAX_HOLES];
  char label[MAX_HOLES][MAX_LABEL_BYTES];
  char name[MAX_PLAYERS][MAX_NAME_BYTES];
  int8_t starting_score[MAX_PLAYERS];
  uint8_t score[MAX_PLAYERS][MAX_HOLES];
} Round;

extern Round g_round;

typedef struct {
  // The first two are called before anything changes.
  void (*round_changed)(void);
  // new_index[old player index] is the player's new index, or PLAYER_GONE.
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

// Fills order[0..player_count) with player indexes in display order for `hole`.
void round_player_order(int hole, uint8_t *order);

// Score relative to par over all scored holes, plus the starting score.
int round_relative_score(int player);
int round_total_strokes(int player);
int round_holes_played(int player);

// "E", "+3", "-2".
void round_format_relative(int relative, char *buffer, size_t size);
// "7", or the custom label such as "7A".
const char *round_hole_label(int hole);
// "Par 3   312 ft" (distance omitted when unknown).
void round_format_hole_info(int hole, char *buffer, size_t size);
