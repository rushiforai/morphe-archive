// Shows the game's own skip button as soon as a spell can be traced, instead of after "timeUntilSkipButton".
// Replaces duDebugDrawTileCacheLayerRegions, an unused debug routine.
#define H __attribute__((visibility("hidden")))
extern H void showSkip(char *vc, int show);
extern H void resetCallback(void *callback, const void *function, char *vc);

// Replaces the SafeCallback::reset call of GestureCheckVC::onPreEventsFinished, reached for every gesture.
__attribute__((used, section(".text.a"))) void tracing(void *callback, const void *function, char *vc) {
    // Skipping needs the tracing node: without it GestureCheckVC::onGesturePassed raises an error.
    if (*(void **)(vc + 0x158)) showSkip(vc, 1);
    resetCallback(callback, function, vc);
}
