package tw.maps;

import android.content.Context;

/**
 * The place ahead that has just been announced while there is no destination, and until when it is shown: on the car's
 * screen as a card (CruiseCard), on the phone as a notification (CruiseNotice). No Maps in here. On the main thread.
 */
final class CruiseAlert {
    /** What is to be read. */
    static final class Text {
        final long id;
        final CameraPlace.Kind kind;
        final String title, limit, where;

        Text(long id, CameraPlace.Kind kind, String title, String limit, String where) {
            this.id = id; this.kind = kind; this.title = title; this.limit = limit; this.where = where;
        }

        String line() { return limit.isEmpty() ? where : where.isEmpty() ? limit : limit + " · " + where; }

        boolean same(Text other) {
            return other != null && id == other.id && title.equals(other.title) && limit.equals(other.limit) && where.equals(other.where);
        }
    }

    private CruiseAlert() {}

    /** [road] says on which of two roads it is, or is "". */
    static Text text(CameraAhead.Item item, int metres, String road, boolean chinese) {
        String away = CameraAhead.text(metres, chinese);
        return new Text(item.id, item.place.kind, item.place.name(chinese), item.place.limited(chinese), road.isEmpty() ? away : away + " · " + road);
    }

    static Text text(CameraAhead.Item item, int metres, Context app, boolean chinese) {
        return text(item, metres, RoadLevels.get(app).words(item.place, chinese), chinese);
    }
}
