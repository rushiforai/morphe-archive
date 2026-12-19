#include "menus.h"

#include <pebble.h>

#include "comm.h"
#include "hole_window.h"
#include "round.h"

#define HIGHLIGHT_COLOR PBL_IF_COLOR_ELSE(GColorOrange, GColorBlack)

typedef enum {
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
  }
  return 0;
}

static void draw_row(GContext *ctx, const Layer *cell, MenuIndex *index, void *context) {
  int row = index->row;
  switch (((MenuWindow *)context)->kind) {
    case MENU_MAIN: {
      static const char *titles[] = {"Go to hole", "Round summary", "Finish on phone", "Resend"};
      menu_cell_basic_draw(ctx, cell, titles[main_item(row)], NULL, NULL);
      break;
    }
    case MENU_HOLES: {
      char title[16];
      char info[32];
      snprintf(title, sizeof(title), "Hole %s", round_hole_label(row));
      round_format_hole_info(row, info, sizeof(info));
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
  }
}

static void select_row(MenuLayer *menu, MenuIndex *index, void *context) {
  switch (((MenuWindow *)context)->kind) {
    case MENU_MAIN:
      switch (main_item(index->row)) {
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
    case MENU_HOLES:
      menus_close_all();
      hole_window_go_to_hole(index->row);
      break;
    case MENU_SUMMARY:
      break;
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
  push(&s_main);
}

void menus_close_all(void) {
  // Removing a window unloads it, which clears its slot.
  MenuWindow *windows[] = {&s_summary, &s_holes, &s_main};
  for (unsigned i = 0; i < ARRAY_LENGTH(windows); i++) {
    if (windows[i]->window) window_stack_remove(windows[i]->window, false);
  }
}
