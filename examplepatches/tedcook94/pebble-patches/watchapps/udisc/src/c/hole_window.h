#pragma once

#include <pebble.h>

void hole_window_push(void);

// Comm events.
void hole_window_scorecard_updated(int phone_current_hole);
void hole_window_no_round(void);
void hole_window_players_moved(const uint8_t *new_index);
void hole_window_score_dropped(void);
void hole_window_status_changed(void);

// Menu actions.
int hole_window_current_hole(void);
void hole_window_go_to_hole(int hole);
void hole_window_show_toast(const char *text);
