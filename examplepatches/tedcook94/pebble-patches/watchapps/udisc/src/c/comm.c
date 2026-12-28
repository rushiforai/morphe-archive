#include "comm.h"

#include "round.h"

// Score edits merge per cell, so this only fills during a long disconnect.
#define QUEUE_SIZE 24
#define EDIT_COUNT 16
#define DEBOUNCE_MS 1000
#define RETRY_FAST_MS 1000
#define RETRY_SLOW_MS 10000
#define FAILURES_BEFORE_ALERT 5
#define REQUEST_RETRY_MS 10000
// After the phone acknowledged an edit, older snapshots may still be in flight.
#define EDIT_HOLD_SECONDS 5
// Large enough for 16 players x 54 holes with names and labels.
#define INBOX_SIZE 2304
#define OUTBOX_SIZE 64

// Queued message that must not be sent (again).
#define MSG_DROPPED 0

typedef struct {
  uint8_t type;
  uint8_t player;
  uint8_t hole;
} Message;

typedef enum {
  EDIT_FREE = 0,
  EDIT_WAITING,  // Debounce timer running.
  EDIT_QUEUED,   // In the outbox queue or being sent.
  EDIT_ACKED,    // Accepted by the phone; held for EDIT_HOLD_SECONDS.
} EditState;

typedef struct {
  uint8_t player;
  uint8_t hole;
  uint8_t state;
  uint8_t score;
  time_t acked_at;
} Edit;

static CommHandlers s_handlers;
static Message s_queue[QUEUE_SIZE];
static int s_queue_head;
static int s_queue_len;
static bool s_in_flight;
static int s_failures;
static bool s_connected;
static Edit s_edits[EDIT_COUNT];
static AppTimer *s_debounce_timer;
static AppTimer *s_retry_timer;
static AppTimer *s_request_timer;

static void send_next(void);

static Edit *find_edit(int player, int hole) {
  for (int i = 0; i < EDIT_COUNT; i++) {
    if (s_edits[i].state != EDIT_FREE && s_edits[i].player == player && s_edits[i].hole == hole) {
      return &s_edits[i];
    }
  }
  return NULL;
}

static Edit *alloc_edit(int player, int hole) {
  Edit *edit = find_edit(player, hole);
  if (edit) return edit;
  Edit *oldest_acked = NULL;
  for (int i = 0; i < EDIT_COUNT; i++) {
    if (s_edits[i].state == EDIT_FREE) {
      edit = &s_edits[i];
      break;
    }
    if (s_edits[i].state == EDIT_ACKED && (!oldest_acked || s_edits[i].acked_at < oldest_acked->acked_at)) {
      oldest_acked = &s_edits[i];
    }
  }
  if (!edit) edit = oldest_acked ? oldest_acked : &s_edits[0];
  edit->player = player;
  edit->hole = hole;
  return edit;
}

static int merge_score(int player, int hole, int phone_score) {
  Edit *edit = find_edit(player, hole);
  if (!edit) return phone_score;
  if (edit->state == EDIT_ACKED && time(NULL) - edit->acked_at > EDIT_HOLD_SECONDS) {
    edit->state = EDIT_FREE;
    return phone_score;
  }
  return edit->score;
}

static void drop_edit(Edit *edit) {
  if (edit->state == EDIT_WAITING || edit->state == EDIT_QUEUED) s_handlers.score_dropped();
  edit->state = EDIT_FREE;
}

// Changes for one round must never reach another one.
static void round_changed(void) {
  for (int i = 0; i < EDIT_COUNT; i++) drop_edit(&s_edits[i]);
  // The message being sent stays until its result arrives, but isn't sent again if that fails.
  s_queue_len = s_in_flight ? 1 : 0;
  s_queue[s_queue_head].type = MSG_DROPPED;
}

// Keeps unsent scores with their player, and drops those of removed players.
static void players_moved(const uint8_t *new_index) {
  for (int i = 0; i < s_queue_len; i++) {
    Message *m = &s_queue[(s_queue_head + i) % QUEUE_SIZE];
    if (m->type != MSG_SET_SCORE) continue;
    m->player = new_index[m->player];
    if (m->player == PLAYER_GONE) m->type = MSG_DROPPED;
  }
  for (int i = 0; i < EDIT_COUNT; i++) {
    Edit *edit = &s_edits[i];
    if (edit->state == EDIT_FREE) continue;
    edit->player = new_index[edit->player];
    if (edit->player == PLAYER_GONE) drop_edit(edit);
  }
  s_handlers.players_moved(new_index);
}

static void enqueue(uint8_t type, int player, int hole) {
  // A newer score for the same cell replaces the queued one (the value is read when sending).
  for (int i = 0; i < s_queue_len; i++) {
    Message *m = &s_queue[(s_queue_head + i) % QUEUE_SIZE];
    bool sending = s_in_flight && i == 0;
    if (!sending && m->type == type && (type != MSG_SET_SCORE || (m->player == player && m->hole == hole))) {
      m->player = player;
      m->hole = hole;
      return;
    }
  }
  if (s_queue_len == QUEUE_SIZE) {
    // Only reachable after a long disconnect; the phone's next snapshot shows what was lost.
    APP_LOG(APP_LOG_LEVEL_WARNING, "Outbox queue full, dropping message type %d", type);
    return;
  }
  s_queue[(s_queue_head + s_queue_len) % QUEUE_SIZE] = (Message){type, player, hole};
  s_queue_len++;
  send_next();
}

static void retry_timer_fired(void *data) {
  s_retry_timer = NULL;
  send_next();
}

static void send_next(void) {
  if (s_in_flight || s_retry_timer) return;
  while (s_queue_len > 0 && s_queue[s_queue_head].type == MSG_DROPPED) {
    s_queue_head = (s_queue_head + 1) % QUEUE_SIZE;
    s_queue_len--;
  }
  if (s_queue_len == 0) return;
  Message *m = &s_queue[s_queue_head];

  DictionaryIterator *iter;
  if (app_message_outbox_begin(&iter) != APP_MSG_OK) {
    s_retry_timer = app_timer_register(RETRY_FAST_MS, retry_timer_fired, NULL);
    return;
  }
  dict_write_uint8(iter, MESSAGE_KEY_MSG_TYPE, m->type);
  if (m->type == MSG_SET_SCORE) {
    // The position is for patches that don't know IDs.
    dict_write_uint8(iter, MESSAGE_KEY_PLAYER, m->player);
    if (g_round.has_ids) dict_write_int32(iter, MESSAGE_KEY_PLAYER_ID, g_round.player_id[m->player]);
    dict_write_uint8(iter, MESSAGE_KEY_SCORE, g_round.score[m->player][m->hole]);
  }
  if (m->type != MSG_REQUEST_SCORECARD) {
    dict_write_uint8(iter, MESSAGE_KEY_HOLE, m->hole);
    if (g_round.has_ids) dict_write_int32(iter, MESSAGE_KEY_ROUND_ID, g_round.id);
  }
  if (app_message_outbox_send() == APP_MSG_OK) {
    s_in_flight = true;
  } else {
    s_retry_timer = app_timer_register(RETRY_FAST_MS, retry_timer_fired, NULL);
  }
}

static void outbox_sent(DictionaryIterator *iter, void *context) {
  s_in_flight = false;
  if (s_queue_len > 0) {
    Message *m = &s_queue[s_queue_head];
    if (m->type == MSG_SET_SCORE) {
      Edit *edit = find_edit(m->player, m->hole);
      if (edit && edit->state == EDIT_QUEUED) {
        edit->state = EDIT_ACKED;
        edit->acked_at = time(NULL);
      }
    }
    s_queue_head = (s_queue_head + 1) % QUEUE_SIZE;
    s_queue_len--;
  }
  bool was_failing = s_failures > 0;
  s_failures = 0;
  if (was_failing && s_handlers.status_changed) s_handlers.status_changed();
  send_next();
}

static void outbox_failed(DictionaryIterator *iter, AppMessageResult reason, void *context) {
  s_in_flight = false;
  s_failures++;
  if (s_failures == 1 && s_handlers.status_changed) s_handlers.status_changed();
  if (s_failures == FAILURES_BEFORE_ALERT) vibes_short_pulse();
  s_retry_timer = app_timer_register(s_failures < FAILURES_BEFORE_ALERT ? RETRY_FAST_MS : RETRY_SLOW_MS,
                                     retry_timer_fired, NULL);
}

static void request_timer_fired(void *data) {
  s_request_timer = NULL;
  if (s_connected) return;
  enqueue(MSG_REQUEST_SCORECARD, 0, 0);
  s_request_timer = app_timer_register(REQUEST_RETRY_MS, request_timer_fired, NULL);
}

static void inbox_received(DictionaryIterator *iter, void *context) {
  s_connected = true;
  Tuple *type = dict_find(iter, MESSAGE_KEY_MSG_TYPE);
  if (!type) return;
  if (type->value->uint8 == MSG_SCORECARD) {
    int current = round_apply_scorecard(iter, (ScorecardHooks){round_changed, players_moved, merge_score});
    if (current >= 0 && s_handlers.scorecard) s_handlers.scorecard(current);
  } else if (type->value->uint8 == MSG_NO_ROUND) {
    g_round.has_round = false;
    if (s_handlers.no_round) s_handlers.no_round();
  }
}

static void debounce_timer_fired(void *data) {
  s_debounce_timer = NULL;
  for (int i = 0; i < EDIT_COUNT; i++) {
    if (s_edits[i].state == EDIT_WAITING) {
      s_edits[i].state = EDIT_QUEUED;
      enqueue(MSG_SET_SCORE, s_edits[i].player, s_edits[i].hole);
    }
  }
}

void comm_init(CommHandlers handlers) {
  s_handlers = handlers;
  app_message_register_inbox_received(inbox_received);
  app_message_register_outbox_sent(outbox_sent);
  app_message_register_outbox_failed(outbox_failed);
  uint32_t inbox = app_message_inbox_size_maximum();
  app_message_open(inbox < INBOX_SIZE ? inbox : INBOX_SIZE, OUTBOX_SIZE);
  request_timer_fired(NULL);
}

void comm_deinit(void) {
  // Flush edits still waiting for their debounce, so leaving the app doesn't lose them.
  if (s_debounce_timer) {
    app_timer_cancel(s_debounce_timer);
    debounce_timer_fired(NULL);
  }
  app_message_deregister_callbacks();
}

void comm_score_edited(int player, int hole) {
  Edit *edit = alloc_edit(player, hole);
  edit->state = EDIT_WAITING;
  edit->score = g_round.score[player][hole];
  if (s_debounce_timer) {
    app_timer_reschedule(s_debounce_timer, DEBOUNCE_MS);
  } else {
    s_debounce_timer = app_timer_register(DEBOUNCE_MS, debounce_timer_fired, NULL);
  }
}

void comm_change_hole(int hole) {
  enqueue(MSG_CHANGE_HOLE, 0, hole);
}

void comm_finish_on_phone(int hole) {
  enqueue(MSG_FINISH_ON_PHONE, 0, hole);
}

void comm_request_scorecard(void) {
  enqueue(MSG_REQUEST_SCORECARD, 0, 0);
}

void comm_resend(void) {
  if (s_retry_timer) {
    app_timer_cancel(s_retry_timer);
    s_retry_timer = NULL;
  }
  enqueue(MSG_REQUEST_SCORECARD, 0, 0);
  send_next();
}

bool comm_connected(void) {
  return s_connected;
}

bool comm_has_unsent(void) {
  return s_failures > 0 && s_queue_len > 0;
}
