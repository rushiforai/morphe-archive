#pragma once

#include <pebble.h>

// Messages from the tournament director.
void messages_init(void);
void messages_received(DictionaryIterator *iter);

// Sorted by urgency.
typedef enum {
  UNREAD_NONE,
  UNREAD_INFO,
  UNREAD_ALERT,
  UNREAD_EMERGENCY,
} UnreadType;

int messages_count(void);
// Type of the most urgent unread message.
UnreadType messages_unread_type(void);
bool messages_is_unread(int index);
// First line of the message, and when it was sent.
void messages_format_row(int index, char *title, size_t title_size, char *time, size_t time_size);
// Opens the message and marks it as read on the watch. It stays unread on the phone.
void messages_show(int index);
