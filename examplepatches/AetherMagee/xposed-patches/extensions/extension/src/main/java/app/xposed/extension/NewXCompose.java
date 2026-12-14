package app.xposed.extension;

import android.graphics.Canvas;

import java.util.List;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

/**
 * Bridges into NewX's obfuscated Compose and model classes. Every method body here is replaced
 * at patch time by the NewX patch with direct bytecode calls to the resolved targets.
 */
@SuppressWarnings("unused")
public final class NewXCompose {
    private NewXCompose() {
    }

    /** Returns kotlin.Unit's obfuscated singleton instance. */
    public static Object unit() {
        return null;
    }

    /** Creates a Compose MutableIntState initialized to 0. */
    public static Object newIntState() {
        return null;
    }

    /** Reads a MutableIntState, subscribing the active Compose RecomposeScope. */
    public static int readIntState(Object state) {
        return 0;
    }

    /** Writes a MutableIntState, invalidating subscribed RecomposeScopes. */
    public static void writeIntState(Object state, int value) {
    }

    /** Returns Modifier.Companion. */
    public static Object modifierCompanion() {
        return null;
    }

    /** Modifier.size(widthDp.dp, heightDp.dp). */
    public static Object modifierSize(Object modifier, float widthDp, float heightDp) {
        return modifier;
    }

    public static Object modifierFillMaxWidth(Object modifier) {
        return modifier;
    }

    /** Modifier.clickable(onClick = onClick). */
    public static Object modifierClickable(Object modifier, String label, Function0<?> onClick) {
        return modifier;
    }

    /** Modifier.drawWithContent(onDraw). */
    public static Object modifierDrawWithContent(Object modifier, Function1<?, ?> onDraw) {
        return modifier;
    }

    /** ContentDrawScope.drawContent(). */
    public static void drawContent(Object contentDrawScope) {
    }

    /** Extracts the underlying android.graphics.Canvas from a LayoutNodeDrawScope. */
    public static Canvas nativeCanvas(Object contentDrawScope) {
        return null;
    }

    /** Extracts the packed (width, height) float pair from a LayoutNodeDrawScope. */
    public static long drawSize(Object contentDrawScope) {
        return 0L;
    }

    /** Emits androidx.compose.foundation.layout.Box(modifier). */
    public static void emitBox(Object modifier, Object composer) {
    }

    /** Converts a Java List into a kotlinx.collections.immutable.PersistentList. */
    public static Object toPersistentList(List<?> list) {
        return null;
    }

    /** Constructs NewX's ImageBadge(description, url, null). */
    public static Object newImageBadge(String description, String url) {
        return null;
    }

    /** Returns ImageBadge.url if badge is an ImageBadge, or null otherwise. */
    public static String imageBadgeUrl(Object badge) {
        return null;
    }

    /** Returns AvailablePost.author.id.userId, or 0 if postState is not an AvailablePost. */
    public static long postAuthorUserId(Object postState) {
        return 0L;
    }

    /** Returns AvailablePost.author.formattedUsername ("@handle"), or null if not AvailablePost. */
    public static String postAuthorHandle(Object postState) {
        return null;
    }

    public static String postEntryId(Object postState) {
        return null;
    }

    public static Object quotedPost(Object postState) {
        return null;
    }
}
