#include "menus.h"

#include <pebble.h>

#include "comm.h"
#include "conflicts.h"
#include "hole_window.h"
#include "messages.h"
#include "notes.h"
#include "round.h"

#define HIGHLIGHT_COLOR PBL_IF_COLOR_ELSE(GColorJaegerGreen, GColorBlack)

typedef enum {
  MAIN_RULES,
  MAIN_MESSAGES,
#ifdef CONFLICT_LIST
  MAIN_CONFLICTS,
#endif
  MAIN_GO_TO_HOLE,
  MAIN_SUMMARY,
  MAIN_FINISH,
  MAIN_RESEND,
  MAIN_ITEM_COUNT,
} MainItem;

typedef enum {
  MENU_MAIN,
  MENU_HOLES,
  MENU_SUMMARY,
  MENU_MESSAGES,
#ifdef CONFLICT_LIST
  MENU_CONFLICTS,
#endif
} MenuKind;

// Each window owns one MenuLayer; the kind decides its content.
typedef struct {
  Window *window;
  MenuLayer *menu;
  MenuKind kind;
} MenuWindow;

static MenuWindow s_main;
static MenuWindow s_holes;
static MenuWindow s_summary;
static MenuWindow s_messages;
#ifdef CONFLICT_LIST
static MenuWindow s_conflicts;
#endif

static void push(MenuWindow *menu_window);

static uint16_t main_row_count(void) {
  // Without a round only "Resend" is useful.
  return g_round.has_round ? MAIN_ITEM_COUNT : 1;
}

static MainItem main_item(int row) {
  return g_round.has_round ? (MainItem)row : MAIN_RESEND;
}

static uint16_t get_num_rows(MenuLayer *menu, uint16_t section, void *context) {
  switch (((MenuWindow *)context)->kind) {
    case MENU_MAIN: return main_row_count();
    case MENU_HOLES: return g_round.has_round ? g_round.hole_count : 0;
    case MENU_SUMMARY: return g_round.has_round ? g_round.player_count : 0;
    case MENU_MESSAGES: return messages_count() > 0 ? messages_count() : 1;
#ifdef CONFLICT_LIST
    case MENU_CONFLICTS: return conflicts_count() > 0 ? conflicts_count() : 1;
#endif
  }
  return 0;
}

static void draw_row(GContext *ctx, const Layer *cell, MenuIndex *index, void *context) {
  int row = index->row;
  switch (((MenuWindow *)context)->kind) {
    case MENU_MAIN: {
      static const char *titles[] = {
        [MAIN_RULES] = "Hole rules",
        [MAIN_MESSAGES] = "Messages",
#ifdef CONFLICT_LIST
        [MAIN_CONFLICTS] = "Score conflicts",
#endif
        [MAIN_GO_TO_HOLE] = "Go to hole",
        [MAIN_SUMMARY] = "Round summary",
        [MAIN_FINISH] = "Finish on phone",
        [MAIN_RESEND] = "Resend",
      };
      MainItem item = main_item(row);
      const char *subtitle = NULL;
      if (item == MAIN_MESSAGES && messages_unread_type() != UNREAD_NONE) subtitle = "New message";
      if (item == MAIN_RULES && !g_round.has_notes[hole_window_current_hole()]) subtitle = "No hole notes";
#ifdef CONFLICT_LIST
      char count[12];
      if (item == MAIN_CONFLICTS && conflicts_count() > 0) {
        snprintf(count, sizeof(count), "%d open", conflicts_count());
        subtitle = count;
      }
#endif
      menu_cell_basic_draw(ctx, cell, titles[item], subtitle, NULL);
      break;
    }
    case MENU_HOLES: {
      char title[16];
      char info[32];
      snprintf(title, sizeof(title), "Hole %s", round_hole_label(row));
      round_format_hole_info(0, row, info, sizeof(info));
      menu_cell_basic_draw(ctx, cell, title, info, NULL);
      break;
    }
    case MENU_SUMMARY: {
      char info[32];
      int played = round_holes_played(row);
      if (played == 0) {
        snprintf(info, sizeof(info), "No scores yet");
      } else {
        char relative[8];
        round_format_relative(round_relative_score(row), relative, sizeof(relative));
        snprintf(info, sizeof(info), "%s  (%d)  thru %d", relative, round_total_strokes(row), played);
      }
      menu_cell_basic_draw(ctx, cell, g_round.name[row], info, NULL);
      break;
    }
    case MENU_MESSAGES: {
      if (messages_count() == 0) {
        menu_cell_basic_draw(ctx, cell, "No messages", NULL, NULL);
        break;
      }
      char title[40];
      char time[28];
      messages_format_row(row, title, sizeof(title), time, sizeof(time));
      char info[36];
      snprintf(info, sizeof(info), "%s%s", messages_is_unread(row) ? "New - " : "", time);
      menu_cell_basic_draw(ctx, cell, title, info, NULL);
      break;
    }
#ifdef CONFLICT_LIST
    case MENU_CONFLICTS:
      if (conflicts_count() == 0) {
        menu_cell_basic_draw(ctx, cell, "No conflicts", NULL, NULL);
      } else {
        menu_cell_basic_draw(ctx, cell, conflicts_title(row), conflicts_scores(row), NULL);
      }
      break;
#endif
  }
}

static void select_row(MenuLayer *menu, MenuIndex *index, void *context) {
  switch (((MenuWindow *)context)->kind) {
    case MENU_MAIN: {
      MainItem item = main_item(index->row);
#if defined(PBL_PLATFORM_APLITE)
      // Two menus and a text don't fit in the original Pebble's memory together. Back then returns to the
      // hole instead of this menu.
      menus_close_all();
#endif
      switch (item) {
        case MAIN_RULES:
          notes_show(hole_window_current_hole());
          break;
        case MAIN_MESSAGES:
          push(&s_messages);
          break;
#ifdef CONFLICT_LIST
        case MAIN_CONFLICTS:
          push(&s_conflicts);
          break;
#endif
        case MAIN_GO_TO_HOLE:
          push(&s_holes);
          break;
        case MAIN_SUMMARY:
          push(&s_summary);
          break;
        case MAIN_FINISH:
          comm_finish_on_phone(hole_window_current_hole());
          menus_close_all();
          hole_window_show_toast("Opened on phone");
          break;
        case MAIN_RESEND:
          comm_resend();
          menus_close_all();
          hole_window_show_toast("Resending");
          break;
        default:
          break;
      }
      break;
    }
    case MENU_HOLES:
      menus_close_all();
      hole_window_go_to_hole(index->row);
      break;
    case MENU_SUMMARY:
      break;
    case MENU_MESSAGES:
      if (messages_count() > 0) messages_show(index->row);
      break;
#ifdef CONFLICT_LIST
    case MENU_CONFLICTS:
      if (conflicts_count() == 0) break;
      menus_close_all();
      conflicts_open(index->row);
      break;
#endif
  }
}

static void window_load(Window *window) {
  MenuWindow *menu_window = window_get_user_data(window);
  Layer *root = window_get_root_layer(window);
  menu_window->menu = menu_layer_create(layer_get_bounds(root));
  menu_layer_set_callbacks(menu_window->menu, menu_window, (MenuLayerCallbacks){
    .get_num_rows = get_num_rows,
    .draw_row = draw_row,
    .select_click = select_row,
  });
#if defined(PBL_COLOR)
  menu_layer_set_highlight_colors(menu_window->menu, HIGHLIGHT_COLOR, GColorWhite);
#endif
  if (menu_window->kind == MENU_HOLES && g_round.has_round) {
    menu_layer_set_selected_index(menu_window->menu,
                                  (MenuIndex){0, hole_window_current_hole()}, MenuRowAlignCenter, false);
  }
  menu_layer_set_click_config_onto_window(menu_window->menu, window);
  layer_add_child(root, menu_layer_get_layer(menu_window->menu));
}

static void window_unload(Window *window) {
  MenuWindow *menu_window = window_get_user_data(window);
  menu_layer_destroy(menu_window->menu);
  menu_window->menu = NULL;
  window_destroy(window);
  menu_window->window = NULL;
}

static void push(MenuWindow *menu_window) {
  if (menu_window->window) return;
  menu_window->window = window_create();
  window_set_user_data(menu_window->window, menu_window);
  window_set_window_handlers(menu_window->window, (WindowHandlers){
    .load = window_load,
    .unload = window_unload,
  });
  window_stack_push(menu_window->window, true);
}

void menus_push_main(void) {
  s_main.kind = MENU_MAIN;
  s_holes.kind = MENU_HOLES;
  s_summary.kind = MENU_SUMMARY;
  s_messages.kind = MENU_MESSAGES;
#ifdef CONFLICT_LIST
  s_conflicts.kind = MENU_CONFLICTS;
#endif
  push(&s_main);
}

void menus_close_all(void) {
  // Removing a window unloads it, which clears its slot.
  MenuWindow *windows[] = {
#ifdef CONFLICT_LIST
    &s_conflicts,
#endif
    &s_messages, &s_summary, &s_holes, &s_main,
  };
  for (unsigned i = 0; i < ARRAY_LENGTH(windows); i++) {
    if (windows[i]->window) window_stack_remove(windows[i]->window, false);
  }
}

#ifdef CONFLICT_LIST
void menus_conflicts_changed(void) {
  if (s_conflicts.menu) menu_layer_reload_data(s_conflicts.menu);
  if (s_main.menu) layer_mark_dirty(menu_layer_get_layer(s_main.menu));
}
#endif

void menus_messages_changed(void) {
  if (s_messages.menu) menu_layer_reload_data(s_messages.menu);
  if (s_main.menu) layer_mark_dirty(menu_layer_get_layer(s_main.menu));
}
