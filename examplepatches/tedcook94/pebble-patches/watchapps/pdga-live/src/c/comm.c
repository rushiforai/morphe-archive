#include "comm.h"

#include "round.h"

// Score edits merge per cell, so this only fills during a long disconnect.
#define QUEUE_SIZE 64
#define EDIT_COUNT 60
#define DEBOUNCE_MS 1000
#define RETRY_FAST_MS 1000
#define RETRY_SLOW_MS 10000
#define FAILURES_BEFORE_ALERT 5
#define REQUEST_RETRY_MS 10000
// How long PDGA Live gets to confirm a delivered score with a scorecard that contains it. Until then,
// older scorecards may still be in flight.
#define EDIT_HOLD_SECONDS 5
#define MAX_RESENDS 3
// The inbox holds 10 players x 36 holes on 6 layouts, and texts of TEXT_LIMIT bytes. The phone shortens
// longer texts. The original Pebble only has 24 KB for the app and its data.
#if defined(PBL_PLATFORM_APLITE)
#define INBOX_SIZE 1600
#define TEXT_LIMIT 400
#else
#define INBOX_SIZE 2304
#define TEXT_LIMIT 1600
#endif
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
  EDIT_ACKED,    // Delivered to the phone, but not confirmed by PDGA Live yet.
} EditState;

typedef struct {
  uint8_t player;
  uint8_t hole;
  uint8_t state : 4;
  uint8_t resends : 4;
  uint8_t score;
  uint16_t acked_at;  // Low bits of the time in seconds, to save memory.
} Edit;

static CommHandlers s_handlers;
static Message s_queue[QUEUE_SIZE];
static int s_queue_head;
static int s_queue_len;
static bool s_in_flight;
static int s_failures;
static bool s_connected;
// Scorecard that the queued changes belong to.
static int32_t s_round_id;
static Edit s_edits[EDIT_COUNT];
static AppTimer *s_debounce_timer;
static AppTimer *s_retry_timer;
static AppTimer *s_request_timer;
static AppTimer *s_confirm_timer;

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

// Scores that PDGA Live hasn't confirmed win over the phone's.
static int merge_score(int player, int hole, int phone_score) {
  Edit *edit = find_edit(player, hole);
  if (!edit) return phone_score;
  if (edit->state == EDIT_ACKED && phone_score == edit->score) edit->state = EDIT_FREE;
  return edit->score;
}

// Keeps unconfirmed scores with their player, and drops those of removed players.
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
    if (new_index[edit->player] == PLAYER_GONE) {
      s_handlers.score_dropped(edit->player, edit->hole);
      edit->state = EDIT_FREE;
    } else {
      edit->player = new_index[edit->player];
    }
  }
  s_handlers.players_moved(new_index);
}

static void enqueue(uint8_t type, int player, int hole) {
  // A newer score for the same cell replaces the queued one (the value is read when sending).
  for (int i = 0; i < s_queue_len; i++) {
    Message *m = &s_queue[(s_queue_head + i) % QUEUE_SIZE];
    bool sending = s_in_flight && i == 0;
    if (sending || m->type != type) continue;
    if (type == MSG_SET_SCORE) {
      if (m->player == player && m->hole == hole) return;
      continue;
    }
    // Moves to the end instead of being replaced in place, so it never overtakes a queued score.
    for (int j = i; j < s_queue_len - 1; j++) {
      s_queue[(s_queue_head + j) % QUEUE_SIZE] = s_queue[(s_queue_head + j + 1) % QUEUE_SIZE];
    }
    s_queue_len--;
    break;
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
    dict_write_int32(iter, MESSAGE_KEY_PLAYER_ID, g_round.player_id[m->player]);
    dict_write_uint8(iter, MESSAGE_KEY_SCORE, g_round.score[m->player][m->hole]);
  }
  if (m->type == MSG_REQUEST_SCORECARD) {
    dict_write_uint16(iter, MESSAGE_KEY_TEXT_LIMIT, TEXT_LIMIT);
  } else {
    dict_write_int32(iter, MESSAGE_KEY_ROUND_ID, s_round_id);
    dict_write_uint8(iter, MESSAGE_KEY_HOLE, m->hole);
  }
  if (app_message_outbox_send() == APP_MSG_OK) {
    s_in_flight = true;
  } else {
    s_retry_timer = app_timer_register(RETRY_FAST_MS, retry_timer_fired, NULL);
  }
}

static void start_confirm_timer(void);

// The phone got these scores, but PDGA Live hasn't shown them in a scorecard. Send them again, and give up
// with a warning if that doesn't help.
static void confirm_timer_fired(void *data) {
  s_confirm_timer = NULL;
  bool gave_up = false;
  for (int i = 0; i < EDIT_COUNT; i++) {
    Edit *edit = &s_edits[i];
    if (edit->state != EDIT_ACKED) continue;
    if ((uint16_t)(time(NULL) - edit->acked_at) < EDIT_HOLD_SECONDS) {
      start_confirm_timer();
    } else if (edit->resends < MAX_RESENDS) {
      edit->resends++;
      edit->state = EDIT_QUEUED;
      enqueue(MSG_SET_SCORE, edit->player, edit->hole);
    } else {
      edit->state = EDIT_FREE;
      gave_up = true;
      s_handlers.score_not_saved(edit->player, edit->hole);
    }
  }
  if (gave_up) comm_request_scorecard();
}

static void start_confirm_timer(void) {
  uint32_t delay = (EDIT_HOLD_SECONDS + 1) * 1000;
  if (!s_confirm_timer || !app_timer_reschedule(s_confirm_timer, delay)) {
    s_confirm_timer = app_timer_register(delay, confirm_timer_fired, NULL);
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
        edit->acked_at = (uint16_t)time(NULL);
        start_confirm_timer();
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

// Changes for one scorecard must never reach another one.
static void drop_changes(void) {
  memset(s_edits, 0, sizeof(s_edits));
  // The message being sent stays until its result arrives, but isn't sent again if that fails.
  s_queue_len = s_in_flight ? 1 : 0;
  s_queue[s_queue_head].type = MSG_DROPPED;
}

static void inbox_received(DictionaryIterator *iter, void *context) {
  s_connected = true;
  Tuple *type = dict_find(iter, MESSAGE_KEY_MSG_TYPE);
  if (!type) return;
  switch (type->value->uint8) {
    case MSG_SCORECARD: {
      int32_t id = round_tuple_int(iter, MESSAGE_KEY_ROUND_ID, 0);
      if (id != s_round_id) drop_changes();
      s_round_id = id;
      int current = round_apply_scorecard(iter, (ScorecardHooks){players_moved, merge_score});
      if (current >= 0) s_handlers.scorecard(current);
      break;
    }
    case MSG_NO_ROUND:
      // Unsent changes are kept, in case the same scorecard is opened again.
      g_round.has_round = false;
      s_handlers.no_round();
      break;
    case MSG_APP_CLOSED:
      s_handlers.app_closed();
      break;
    case MSG_HOLE_NOTES: {
      Tuple *text = dict_find(iter, MESSAGE_KEY_TEXT);
      if (text && round_tuple_int(iter, MESSAGE_KEY_ROUND_ID, 0) == s_round_id) {
        s_handlers.hole_notes(round_tuple_int(iter, MESSAGE_KEY_HOLE, 0), text->value->cstring);
      }
      break;
    }
    case MSG_MESSAGES:
      s_handlers.messages(iter);
      break;
    case MSG_CONFLICTS:
      s_handlers.conflicts(iter);
      break;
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

// Queues edits still waiting for their debounce now.
static void flush_edits(void) {
  if (!s_debounce_timer) return;
  app_timer_cancel(s_debounce_timer);
  debounce_timer_fired(NULL);
}

void comm_deinit(void) {
  flush_edits();
  app_message_deregister_callbacks();
}

void comm_score_edited(int player, int hole) {
  Edit *edit = alloc_edit(player, hole);
  edit->state = EDIT_WAITING;
  edit->score = g_round.score[player][hole];
  edit->resends = 0;
  if (s_debounce_timer) {
    app_timer_reschedule(s_debounce_timer, DEBOUNCE_MS);
  } else {
    s_debounce_timer = app_timer_register(DEBOUNCE_MS, debounce_timer_fired, NULL);
  }
}

void comm_change_hole(int hole) {
  // The phone uploads the scores of a hole when it leaves it, so they have to arrive first.
  flush_edits();
  enqueue(MSG_CHANGE_HOLE, 0, hole);
}

void comm_finish_on_phone(int hole) {
  flush_edits();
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
