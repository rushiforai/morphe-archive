#pragma once

#include <pebble.h>

typedef struct {
  // A scorecard arrived; current_hole is the phone's current hole.
  void (*scorecard)(int current_hole);
  // The phone has no active round (or no UDisc Pro access).
  void (*no_round)(void);
  // Players changed positions; see ScorecardHooks. A scorecard event follows.
  void (*players_moved)(const uint8_t *new_index);
  // A score that hadn't reached the phone was dropped, because its player or round is gone.
  void (*score_dropped)(void);
  // The unsent state changed (see comm_has_unsent).
  void (*status_changed)(void);
} CommHandlers;

void comm_init(CommHandlers handlers);
void comm_deinit(void);

// Queues the score in g_round for this cell. Sent about 1 second after the last edit.
void comm_score_edited(int player, int hole);
void comm_change_hole(int hole);
void comm_finish_on_phone(int hole);
void comm_request_scorecard(void);
// Sends queued messages again now and asks for a fresh scorecard.
void comm_resend(void);

// True once anything was received from the phone.
bool comm_connected(void);
// True while messages wait in the queue after a failed send.
bool comm_has_unsent(void);
