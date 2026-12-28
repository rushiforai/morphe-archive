package app.spotifybyd.extension.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.os.Bundle;

/** The widgets as Android knows them: one class each. [MusicWidgets] draws them. */
public abstract class MusicWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        MusicWidgets.changed(context, true);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        MusicWidgets.changed(context, false);
    }

    @Override
    public void onDeleted(Context context, int[] ids) {
        MusicWidgets.changed(context, false);
    }

    public static final class SongStrip extends MusicWidget {
    }

    public static final class Player extends MusicWidget {
    }

    public static final class BigCover extends MusicWidget {
    }

    public static final class TallCover extends MusicWidget {
    }

    public static final class SongAndKeys extends MusicWidget {
    }

    public static final class LyricsAndKeys extends MusicWidget {
    }

    public static final class KaraokeBar extends MusicWidget {
    }

    public static final class UpNext extends MusicWidget {
    }

    public static final class PlayerAndUpNext extends MusicWidget {
    }

    public static final class QuickPicks extends MusicWidget {
    }

    public static final class Dashboard extends MusicWidget {
    }
}
