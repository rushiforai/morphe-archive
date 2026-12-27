package tw.maps;

/**
 * The place for a later check of a large motorcycle's route against roads closed to it. It does nothing:
 * there is no verified list of such roads yet, and an unverified one must not steer anybody.
 */
final class RouteCheck {
    private RouteCheck() {}

    /** Called with every answer (cqzm) to a large motorcycle's request, before Maps reads it. */
    static void received(Object response) {}
}
