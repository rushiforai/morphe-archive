package app.voidhack.extension.applemusic.shared;

import java.io.IOException;

public final class LibraryFailure extends IOException {
    public final String resource;
    public final Object[] arguments;

    public LibraryFailure(String resource, Object... arguments) {
        super(resource);
        this.resource = resource;
        this.arguments = arguments.clone();
    }
}
