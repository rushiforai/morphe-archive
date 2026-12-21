package app.southstar21.extension.youtubemusic.settings;

/** A view on a patch's page that plays a setting's change as it's made (see {@link Art}). */
interface Changes {
    void changed(Setting setting);
}
