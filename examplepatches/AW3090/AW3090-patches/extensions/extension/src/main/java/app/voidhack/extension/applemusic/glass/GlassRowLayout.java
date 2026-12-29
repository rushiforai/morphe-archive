package app.voidhack.extension.applemusic.glass;

import java.util.List;

/** Bridge implemented on Compose NodeCoordinator to measure Row children in row-local pixels. */
public interface GlassRowLayout {
    List<?> glassRowChildren();
    long glassChildOffset(Object childNode);
    long glassChildSize(Object childNode);
}
