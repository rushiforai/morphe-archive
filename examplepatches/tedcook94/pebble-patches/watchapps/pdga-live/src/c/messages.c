#include "messages.h"

#include "hole_window.h"
#include "menus.h"
#include "round.h"
#include "text_window.h"

#define MAX_MESSAGES 8
#define RECORD_SEPARATOR '\x1E'

#define MESSAGE_FLAG_ALERT (1 << 0)
#define MESSAGE_FLAG_EMERGENCY (1 << 1)
#define MESSAGE_FLAG_UNREAD (1 << 2)

#define PERSIST_ALERTED_IDS 1
#define PERSIST_READ_IDS 2
#define ID_COUNT 16

static int s_count;
static int32_t s_ids[MAX_MESSAGES];
static uint8_t s_flags[MAX_MESSAGES];
// "time\ntext" records.
static char *s_text;
static char *s_record[MAX_MESSAGES];

// Messages that the watch already vibrated for, and those that were opened on it.
static int32_t s_alerted_ids[ID_COUNT];
static int32_t s_read_ids[ID_COUNT];

void messages_init(void) {
  persist_read_data(PERSIST_ALERTED_IDS, s_alerted_ids, sizeof(s_alerted_ids));
  persist_read_data(PERSIST_READ_IDS, s_read_ids, sizeof(s_read_ids));
}

static bool has_id(const int32_t *ids, int32_t id) {
  for (int i = 0; i < ID_COUNT; i++) {
    if (ids[i] == id) return true;
  }
  return false;
}

static void remember_id(int32_t *ids, uint32_t persist_key, int32_t id) {
  if (has_id(ids, id)) return;
  // Replaces the oldest entry. Only a few messages exist per event.
  int oldest = 0;
  for (int i = 1; i < ID_COUNT; i++) {
    if (ids[i] < ids[oldest]) oldest = i;
  }
  ids[oldest] = id;
  persist_write_data(persist_key, ids, ID_COUNT * sizeof(*ids));
}

static const char *message_text(int index) {
  char *newline = strchr(s_record[index], '\n');
  return newline ? newline + 1 : s_record[index];
}

static void alert_for(int index) {
  if (s_flags[index] & MESSAGE_FLAG_EMERGENCY) {
    static const uint32_t pattern[] = {800, 300, 800, 300, 800, 300, 800};
    vibes_enqueue_custom_pattern((VibePattern){.durations = pattern, .num_segments = ARRAY_LENGTH(pattern)});
    light_enable_interaction();
    messages_show(index);
  } else if (s_flags[index] & MESSAGE_FLAG_ALERT) {
    vibes_double_pulse();
    hole_window_show_banner(message_text(index));
  } else {
    vibes_short_pulse();
  }
}

void messages_received(DictionaryIterator *iter) {
  Tuple *ids = dict_find(iter, MESSAGE_KEY_MESSAGE_IDS);
  Tuple *flags = dict_find(iter, MESSAGE_KEY_MESSAGE_FLAGS);
  Tuple *text = dict_find(iter, MESSAGE_KEY_TEXT);
  free(s_text);
  s_text = NULL;
  s_count = 0;
  if (ids && flags && text && flags->length > 0) {
    s_text = text_copy(text->value->cstring);
    if (s_text) {
      const uint8_t *id_bytes = ids->value->data;
      const uint8_t *flag_bytes = flags->value->data;
      char *record = s_text;
      while (record && s_count < MAX_MESSAGES && s_count < flags->length && (s_count + 1) * 4 <= ids->length) {
        memcpy(&s_ids[s_count], id_bytes + s_count * 4, 4);
        s_flags[s_count] = flag_bytes[s_count];
        s_record[s_count++] = record;
        record = strchr(record, RECORD_SEPARATOR);
        if (record) *record++ = '\0';
      }
    }
  }
  menus_messages_changed();

  // Alert once, for the most important new message.
  int alert = -1;
  for (int i = 0; i < s_count; i++) {
    if (has_id(s_alerted_ids, s_ids[i])) continue;
    remember_id(s_alerted_ids, PERSIST_ALERTED_IDS, s_ids[i]);
    if (!messages_is_unread(i)) continue;
    int importance = s_flags[i] & (MESSAGE_FLAG_EMERGENCY | MESSAGE_FLAG_ALERT);
    if (alert < 0 || importance > (s_flags[alert] & (MESSAGE_FLAG_EMERGENCY | MESSAGE_FLAG_ALERT))) alert = i;
  }
  if (alert >= 0) alert_for(alert);
  hole_window_status_changed();
}

int messages_count(void) {
  return s_count;
}

bool messages_is_unread(int index) {
  return (s_flags[index] & MESSAGE_FLAG_UNREAD) && !has_id(s_read_ids, s_ids[index]);
}

UnreadType messages_unread_type(void) {
  UnreadType most_urgent = UNREAD_NONE;
  for (int i = 0; i < s_count; i++) {
    if (!messages_is_unread(i)) continue;
    UnreadType type = s_flags[i] & MESSAGE_FLAG_EMERGENCY ? UNREAD_EMERGENCY
                      : s_flags[i] & MESSAGE_FLAG_ALERT   ? UNREAD_ALERT
                                                          : UNREAD_INFO;
    if (type > most_urgent) most_urgent = type;
  }
  return most_urgent;
}

static void copy_line(char *dest, size_t size, const char *line) {
  size_t length = strcspn(line, "\n");
  if (length > size - 1) {
    length = size - 1;
    // Don't cut a UTF-8 character in half.
    while (length > 0 && ((uint8_t)line[length] & 0xC0) == 0x80) length--;
  }
  memcpy(dest, line, length);
  dest[length] = '\0';
}

void messages_format_row(int index, char *title, size_t title_size, char *time, size_t time_size) {
  copy_line(title, title_size, message_text(index));
  copy_line(time, time_size, s_record[index]);
}

void messages_show(int index) {
  char title[32];
  if (s_flags[index] & MESSAGE_FLAG_EMERGENCY) {
    snprintf(title, sizeof(title), "EMERGENCY");
  } else {
    copy_line(title, sizeof(title), s_record[index]);
  }
  text_window_push(title, message_text(index), s_flags[index] & MESSAGE_FLAG_EMERGENCY);
  remember_id(s_read_ids, PERSIST_READ_IDS, s_ids[index]);
  hole_window_status_changed();
}
