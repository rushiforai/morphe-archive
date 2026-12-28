#pragma once

#include <pebble.h>

// Scores that differ from another scorekeeper's card.

// The original Pebble doesn't have enough memory for the list. It only gets the alert and the icon.
#if !defined(PBL_PLATFORM_APLITE)
#define CONFLICT_LIST 1
#endif

void conflicts_received(DictionaryIterator *iter);

bool conflicts_on_hole(int hole);

#ifdef CONFLICT_LIST
int conflicts_count(void);
// "Hole 4: Ann" and "You 3, Dee 4".
const char *conflicts_title(int index);
const char *conflicts_scores(int index);
// Goes to the hole and player of this conflict.
void conflicts_open(int index);
#endif
