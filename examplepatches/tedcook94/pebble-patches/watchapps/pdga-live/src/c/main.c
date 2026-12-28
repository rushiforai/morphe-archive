#include <pebble.h>

#include "comm.h"
#include "conflicts.h"
#include "hole_window.h"
#include "messages.h"
#include "notes.h"

int main(void) {
  messages_init();
  hole_window_push();
  comm_init((CommHandlers){
    .scorecard = hole_window_scorecard_updated,
    .no_round = hole_window_no_round,
    .score_not_saved = hole_window_score_not_saved,
    .players_moved = hole_window_players_moved,
    .score_dropped = hole_window_score_dropped,
    .app_closed = hole_window_app_closed,
    .hole_notes = notes_received,
    .messages = messages_received,
    .conflicts = conflicts_received,
    .status_changed = hole_window_status_changed,
  });
  app_event_loop();
  comm_deinit();
}
