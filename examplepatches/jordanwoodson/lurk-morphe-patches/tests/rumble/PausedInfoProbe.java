import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Video info while paused (Remote control): runs the extension's bridged stubs against Rumble's real video and
 * player classes and a stand-in Media3 player, and its time texts.
 */
public final class PausedInfoProbe {
    private static final String INFO = "io.github.jordanwoodson.extension.shared.rumble.RumblePausedInfo";

    public static void main(String[] args) {
        ProbeSupport.run("paused info reads the player's video, its title and channel, and the Media3 position and duration",
            PausedInfoProbe::run);
    }

    private static Object info(String method, Class<?> type, Object argument) throws Exception {
        return ProbeSupport.call(INFO, method, new Class<?>[] {type}, argument);
    }

    private static void run() throws Exception {
        if (!ProbeSupport.registered("remote_paused_info")) {
            System.out.println("skipped: the APK has no Video info while paused");
            return;
        }
        // A video with a title and a channel name: the two String fields their getters read, found by setting each
        // String field in turn.
        Method titleGetter = ProbeSupport.method("rumble.remote_paused_info.title");
        Method channelGetter = ProbeSupport.method("rumble.remote_paused_info.channel");
        Class<?> videoType = ProbeSupport.type("rumble.remote_paused_info.video");
        ProbeSupport.check(titleGetter.getDeclaringClass() == videoType && channelGetter.getDeclaringClass() == videoType,
            "the title and channel getters belong to the video type");
        Object video = ProbeSupport.allocate(videoType);
        int set = 0;
        for (Field field : videoType.getDeclaredFields()) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            field.set(video, "probe");
            if ("probe".equals(titleGetter.invoke(video))) {
                field.set(video, "A title");
                set++;
            } else if ("probe".equals(channelGetter.invoke(video))) {
                field.set(video, "A channel");
                set++;
            } else {
                field.set(video, null);
            }
        }
        ProbeSupport.check(set == 2, "the video has a title field and a channel name field");
        ProbeSupport.check("A title".equals(info("title", Object.class, video)), "title() reads the video's title");
        ProbeSupport.check("A channel".equals(info("channel", Object.class, video)), "channel() reads its channel name");

        // The player's loaded video, through its plain getter.
        Method videoGetter = ProbeSupport.method("rumble.remote_paused_info.video_getter");
        Object player = ProbeSupport.allocate(videoGetter.getDeclaringClass());
        ProbeSupport.check(info("video", Object.class, player) == null, "a player without a video has none");
        int videoFields = 0;
        for (Field field : videoGetter.getDeclaringClass().getDeclaredFields()) {
            if (field.getType() != videoType || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            field.set(player, video);
            videoFields++;
        }
        ProbeSupport.check(videoFields == 1 && info("video", Object.class, player) == video, "video() reads the player's video");

        // Position and duration, on a Media3 player that answers only the two methods the patch matched.
        Method position = ProbeSupport.method("rumble.remote_paused_info.position");
        Method duration = ProbeSupport.method("rumble.remote_paused_info.duration");
        ProbeSupport.check(!position.equals(duration) && position.getDeclaringClass().isInterface(),
            "position and duration are two methods of the Media3 player interface");
        Method wants = ProbeSupport.method("rumble.remote_paused_info.play_when_ready");
        boolean[] wanted = {true};
        Object media = Proxy.newProxyInstance(PausedInfoProbe.class.getClassLoader(),
            new java.util.LinkedHashSet<>(java.util.Arrays.asList(position.getDeclaringClass(), duration.getDeclaringClass(),
                wants.getDeclaringClass()))
                .toArray(new Class<?>[0]), (proxy, method, arguments) -> {
                if (method.equals(position)) return 78_818L;
                if (method.equals(duration)) return 4_484_000L;
                if (method.equals(wants)) return wanted[0];
                throw new AssertionError("unexpected Media3 call " + method);
            });
        ProbeSupport.check(Long.valueOf(78_818L).equals(info("position", Object.class, media)), "position() asks the player's position");
        ProbeSupport.check(Long.valueOf(4_484_000L).equals(info("duration", Object.class, media)), "duration() asks its duration");
        ProbeSupport.check(Boolean.TRUE.equals(info("playWhenReady", Object.class, media)), "playWhenReady() of a stream that buffers");
        wanted[0] = false;
        ProbeSupport.check(Boolean.FALSE.equals(info("playWhenReady", Object.class, media)), "playWhenReady() of a paused one");
        ProbeSupport.check(info("position", Object.class, "not a player") == null
            && info("duration", Object.class, "not a player") == null, "anything else has neither");
        ProbeSupport.check(info("media", android.view.View.class, null) == null, "no view shows no Media3 player");

        // The texts: what the bar wrote for those two values on the emulator, and the edges.
        Class<?>[] two = {long.class, long.class};
        ProbeSupport.check("1:18 / 1:14:44".equals(ProbeSupport.call(INFO, "clock", two, 78_818L, 4_484_000L)), "1:18 / 1:14:44");
        ProbeSupport.check("0:07 / 1:43".equals(ProbeSupport.call(INFO, "clock", two, 7_999L, 103_000L)), "0:07 / 1:43");
        ProbeSupport.check("1:43 / 1:43".equals(ProbeSupport.call(INFO, "clock", two, 200_000L, 103_000L)), "a position past the end is the end");
        ProbeSupport.check("0:00 / 10:00".equals(ProbeSupport.call(INFO, "clock", two, -5L, 600_000L)), "a negative position is the start");
        // Media3's unset time is negative: no length, no clock and no progress line.
        ProbeSupport.check(ProbeSupport.call(INFO, "clock", two, 12_000L, Long.MIN_VALUE + 1) == null
            && ProbeSupport.call(INFO, "clock", two, 12_000L, 0L) == null, "no length, no clock");
        ProbeSupport.check("1:02:03".equals(ProbeSupport.call(INFO, "time", new Class<?>[] {long.class}, 3_723_000L)), "1:02:03");
        ProbeSupport.check(Integer.valueOf(17).equals(ProbeSupport.call(INFO, "progress", two, 78_818L, 4_484_000L))
            && Integer.valueOf(1000).equals(ProbeSupport.call(INFO, "progress", two, 9L, 9L))
            && Integer.valueOf(1000).equals(ProbeSupport.call(INFO, "progress", two, 10L, 9L))
            && Integer.valueOf(0).equals(ProbeSupport.call(INFO, "progress", two, 5L, 0L)), "progress in thousandths, within 0 and 1000");
    }
}
