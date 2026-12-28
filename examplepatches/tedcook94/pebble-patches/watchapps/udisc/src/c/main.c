#include <pebble.h>

#include "comm.h"
#include "hole_window.h"

int main(void) {
  hole_window_push();
  comm_init((CommHandlers){
    .scorecard = hole_window_scorecard_updated,
    .no_round = hole_window_no_round,
    .players_moved = hole_window_players_moved,
    .score_dropped = hole_window_score_dropped,
    .status_changed = hole_window_status_changed,
  });
  app_event_loop();
  comm_deinit();
}
