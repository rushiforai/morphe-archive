package app.southstar21.extension.shared.community;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.List;

/** An app with one patch and nothing stored, to make a report without a phone. */
final class TestCommunity extends CommunityApp {
    private final String id, name;

    TestCommunity(String id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String patchesVersion() {
        return "1.9.0";
    }

    @Override
    public Context context() {
        return null;
    }

    @Override
    public SharedPreferences state() {
        return null;
    }

    @Override
    public List<Subject> subjects() {
        return Collections.singletonList(new Subject("Navigation bar", true));
    }
}
