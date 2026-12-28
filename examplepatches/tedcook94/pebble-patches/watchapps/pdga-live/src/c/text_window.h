#pragma once

#include <pebble.h>

// Heap copy of the text, or NULL if there isn't enough memory.
char *text_copy(const char *text);

// Scrollable full-screen text. Copies the title and the body. Replaces an open text window.
// Returns an ID for text_window_update.
int text_window_push(const char *title, const char *body, bool urgent);
// Replaces the body. Does nothing if that window was closed or replaced.
void text_window_update(int id, const char *body);
void text_window_close(void);
