/** A step of an item's lifecycle, as the pipeline and Safe Offload take it, for walking test entries. */
enum Step {
    START,
    DOWNLOADED,
    FAIL,
    RETRY,
    REQUEST_VERIFY,
    VERIFY_CONFIRMED,
    TRASH_CONFIRMED,
    ORIGINAL_GONE,
    COPY_DELETED,
    BOTH_GONE,
}
