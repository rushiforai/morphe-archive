#pragma once

#include <pebble.h>

typedef struct {
  // A scorecard arrived; current_hole is the phone's current hole.
  void (*scorecard)(int current_hole);
  // The phone has no open scorecard.
  void (*no_round)(void);
  // PDGA Live never confirmed this score, so the phone's value is shown again.
  void (*score_not_saved)(int player, int hole);
  // Players changed positions; see ScorecardHooks. A scorecard event follows.
  void (*players_moved)(const uint8_t *new_index);
  // This score can't be saved, because the player was removed from the card.
  void (*score_dropped)(int player, int hole);
  // PDGA Live isn't running on the phone.
  void (*app_closed)(void);
  // Text is only valid during the call.
  void (*hole_notes)(int hole, const char *text);
  void (*messages)(DictionaryIterator *iter);
  void (*conflicts)(DictionaryIterator *iter);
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
