import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * My Feed list view: My Feed itself needs an account, so this runs what the patch changed around it. The view model
 * notes the video in view (from which it starts the preview) only while My Feed isn't a list, and the class of the
 * card passes ART's verifier with the added method, which hands one card's arguments to the other card's composable.
 */
public final class MyFeedProbe {
    public static void main(String[] args) {
        ProbeSupport.run("the video in view with My Feed as cards and as a list; the card's added method", MyFeedProbe::run);
    }

    private static void run() throws Exception {
        Method inView = ProbeSupport.method("rumble.my_feed_list.in_view");
        Method card = ProbeSupport.method("rumble.my_feed_list.card");
        Class<?> video = card.getParameterTypes()[2];
        ProbeSupport.check(inView.getParameterTypes()[0].isAssignableFrom(video),
                "The card draws a " + video + ", which the view model's " + inView + " doesn't take");
        Field noted = null;
        Object viewModel = ProbeSupport.allocate(inView.getDeclaringClass());
        Object first = ProbeSupport.allocate(video);

        list(false);
        inView.invoke(viewModel, first);
        for (Field field : inView.getDeclaringClass().getDeclaredFields()) {
            if (field.getType() != video || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            if (field.get(viewModel) != first) continue;
            ProbeSupport.check(noted == null, "The video in view is in two fields");
            noted = field;
        }
        ProbeSupport.check(noted != null, "Cards: the view model must note the video in view");

        list(true);
        noted.set(viewModel, null);
        inView.invoke(viewModel, first);
        ProbeSupport.check(noted.get(viewModel) == null, "List: no video may be noted, or its preview would play unseen");
    }

    private static void list(boolean on) throws Exception {
        ProbeSupport.setting("my_feed_list", String.valueOf(on));
        // Read once per start of the app.
        Class<?> hooks = Class.forName("io.github.jordanwoodson.extension.shared.rumble.RumbleInterface");
        ProbeSupport.field(hooks, "myFeedList").set(null, null);
        ProbeSupport.check(Boolean.valueOf(on).equals(ProbeSupport.call(hooks.getName(), "myFeedList", new Class<?>[0])),
                "My Feed as a list reads " + !on);
    }
}
