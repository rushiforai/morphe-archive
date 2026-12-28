#include "text_window.h"

// Text area. On round screens it's the largest box that fits inside the circle below the status bar, so
// the edge never hides a word.
#if defined(PBL_ROUND)
#define AREA(size) GRect((size).w * 14 / 100, (size).h * 16 / 100, (size).w * 72 / 100, (size).h * 68 / 100)
#else
#define AREA(size) GRect(6, STATUS_BAR_LAYER_HEIGHT, (size).w - 12, (size).h - STATUS_BAR_LAYER_HEIGHT)
#endif

static Window *s_window;
static StatusBarLayer *s_status_bar;
static ScrollLayer *s_scroll;
static TextLayer *s_title_layer;
static TextLayer *s_body_layer;
static char s_title[32];
static char *s_body;
static bool s_urgent;
static int s_id;

char *text_copy(const char *text) {
  char *copy = malloc(strlen(text) + 1);
  if (copy) strcpy(copy, text);
  return copy;
}

static void set_body(const char *body) {
  char *copy = text_copy(body);
  if (!copy) return;
  // The layer may still point to the old text, so replace it there before freeing it.
  if (s_body_layer) text_layer_set_text(s_body_layer, copy);
  free(s_body);
  s_body = copy;
}

static void layout(void) {
  GRect frame = layer_get_bounds(scroll_layer_get_layer(s_scroll));
  int width = frame.size.w;
  layer_set_frame(text_layer_get_layer(s_title_layer), GRect(0, 0, width, 2000));
  int title_height = text_layer_get_content_size(s_title_layer).h + 4;
  layer_set_frame(text_layer_get_layer(s_title_layer), GRect(0, 0, width, title_height));
  layer_set_frame(text_layer_get_layer(s_body_layer), GRect(0, title_height + 2, width, 4000));
  int body_height = text_layer_get_content_size(s_body_layer).h + 12;
  layer_set_frame(text_layer_get_layer(s_body_layer), GRect(0, title_height + 2, width, body_height));
  scroll_layer_set_content_size(s_scroll, GSize(width, title_height + body_height + 8));
}

static TextLayer *add_text(const char *text, const char *font, GColor color) {
  GRect frame = layer_get_bounds(scroll_layer_get_layer(s_scroll));
  TextLayer *layer = text_layer_create(GRect(0, 0, frame.size.w, 4000));
  text_layer_set_font(layer, fonts_get_system_font(font));
  text_layer_set_background_color(layer, GColorClear);
  text_layer_set_text_color(layer, color);
  text_layer_set_text_alignment(layer, PBL_IF_ROUND_ELSE(GTextAlignmentCenter, GTextAlignmentLeft));
  text_layer_set_overflow_mode(layer, GTextOverflowModeWordWrap);
  text_layer_set_text(layer, text);
  scroll_layer_add_child(s_scroll, text_layer_get_layer(layer));
  return layer;
}

static void window_load(Window *window) {
  Layer *root = window_get_root_layer(window);
  GRect bounds = layer_get_bounds(root);
  GColor background = s_urgent ? PBL_IF_COLOR_ELSE(GColorDarkCandyAppleRed, GColorBlack) : GColorWhite;
  GColor foreground = s_urgent ? GColorWhite : GColorBlack;
  window_set_background_color(window, background);

  s_scroll = scroll_layer_create(AREA(bounds.size));
  scroll_layer_set_shadow_hidden(s_scroll, true);
  layer_add_child(root, scroll_layer_get_layer(s_scroll));
  bool large = PBL_DISPLAY_WIDTH >= 200;
  s_title_layer = add_text(s_title, large ? FONT_KEY_GOTHIC_28_BOLD : FONT_KEY_GOTHIC_24_BOLD, foreground);
  s_body_layer = add_text(s_body, large ? FONT_KEY_GOTHIC_28 : FONT_KEY_GOTHIC_24, foreground);
  layout();
  scroll_layer_set_click_config_onto_window(s_scroll, window);

  s_status_bar = status_bar_layer_create();
  status_bar_layer_set_colors(s_status_bar, background, foreground);
  layer_add_child(root, status_bar_layer_get_layer(s_status_bar));
}

static void window_unload(Window *window) {
  status_bar_layer_destroy(s_status_bar);
  text_layer_destroy(s_title_layer);
  text_layer_destroy(s_body_layer);
  s_title_layer = NULL;
  s_body_layer = NULL;
  scroll_layer_destroy(s_scroll);
  s_scroll = NULL;
  free(s_body);
  s_body = NULL;
  window_destroy(window);
  s_window = NULL;
}

int text_window_push(const char *title, const char *body, bool urgent) {
  text_window_close();
  s_urgent = urgent;
  strncpy(s_title, title, sizeof(s_title) - 1);
  s_title[sizeof(s_title) - 1] = '\0';
  set_body(body);
  if (!s_body) return 0;
  s_window = window_create();
  window_set_window_handlers(s_window, (WindowHandlers){.load = window_load, .unload = window_unload});
  window_stack_push(s_window, true);
  return ++s_id;
}

void text_window_update(int id, const char *body) {
  if (!s_window || id != s_id) return;
  set_body(body);
  if (!s_scroll) return;
  layout();
  scroll_layer_set_content_offset(s_scroll, GPointZero, false);
}

void text_window_close(void) {
  if (s_window) window_stack_remove(s_window, false);
}
