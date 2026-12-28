#pragma once

#include <pebble.h>

void hole_window_push(void);

// Comm events.
void hole_window_scorecard_updated(int phone_current_hole);
void hole_window_no_round(void);
void hole_window_app_closed(void);
void hole_window_score_not_saved(int player, int hole);
void hole_window_players_moved(const uint8_t *new_index);
void hole_window_score_dropped(int player, int hole);
void hole_window_status_changed(void);

// Menu actions.
int hole_window_current_hole(void);
void hole_window_go_to_hole(int hole);
// Also moves the cursor to this player.
void hole_window_go_to_score(int32_t player_id, int hole);
void hole_window_show_toast(const char *text);
// Shows the start of a message for a few seconds. Any button closes it.
void hole_window_show_banner(const char *text);
