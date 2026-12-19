#include <pebble.h>

#include "comm.h"
#include "hole_window.h"

int main(void) {
  hole_window_push();
  comm_init((CommHandlers){
    .scorecard = hole_window_scorecard_updated,
    .no_round = hole_window_no_round,
    .status_changed = hole_window_status_changed,
  });
  app_event_loop();
  comm_deinit();
}
