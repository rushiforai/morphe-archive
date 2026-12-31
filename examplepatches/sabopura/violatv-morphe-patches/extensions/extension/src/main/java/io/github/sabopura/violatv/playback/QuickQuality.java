package io.github.sabopura.violatv.playback;

import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/** Use the existing IVS bridge when video renditions are available. Otherwise leave quality to Twitch. */
final class QuickQuality {
    private QuickQuality() {
    }

    static boolean show(View from) {
        if (!PlayerEvents.applied(Features.PLAYBACK_AUDIO_ONLY) || Guard.failed(Features.PLAYBACK_AUDIO_ONLY)) return false;
        Object presenter = Tools.presenter();
        Object media = OnScreen.media(presenter);
        if (media == null || AudioOnly.active()) return false;
        Set<?> choices = AudioOnly.qualities(media);
        Object playing = AudioOnly.quality(media);
        if (choices == null || playing == null || AudioOnly.height(playing) <= 0) return false;
        List<String> names = new ArrayList<>();
        names.add(Notice.text("Auto", "自動"));
        List<Object> video = new ArrayList<>();
        for (Object quality : choices) {
            if (quality != null && AudioOnly.height(quality) > 0) video.add(quality);
        }
        video.sort((a, b) -> Integer.compare(AudioOnly.height(b), AudioOnly.height(a)));
        for (Object quality : video) {
            String name = AudioOnly.name(quality);
            if (name != null && !name.trim().isEmpty() && name.length() <= 24 && !names.contains(name)) names.add(name);
        }
        if (names.size() == 1) return false;
        int current = AudioOnly.autoQuality(media) ? 0 : names.indexOf(AudioOnly.name(playing));
        PickSheet.show(from.getContext(), Features.PLAYBACK_AUDIO_ONLY, Tools.title(Tools.QUALITY),
                names.toArray(new String[0]), current, which -> {
                    try {
                        if (Tools.presenter() != presenter || OnScreen.media(presenter) != media || AudioOnly.active()) return;
                        if (which == 0) {
                            AudioOnly.setAutoQuality(media, true);
                        } else {
                            Set<?> now = AudioOnly.qualities(media);
                            Object selected = now == null ? null : AudioOnly.named(now, names.get(which));
                            if (selected == null || AudioOnly.height(selected) <= 0) return;
                            AudioOnly.setAutoQuality(media, false);
                            AudioOnly.setQuality(media, selected, true);
                        }
                    } catch (Throwable error) {
                        Guard.failed(Features.PLAYBACK_AUDIO_ONLY, error);
                    }
                });
        return true;
    }
}
