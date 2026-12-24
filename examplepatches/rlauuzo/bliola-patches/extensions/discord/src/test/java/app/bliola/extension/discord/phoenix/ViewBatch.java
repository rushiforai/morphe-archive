// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix;

import app.reseam.discord.phoenix.WireValue;
import app.reseam.discord.phoenix.WireWriter;
import app.reseam.discord.phoenix.ui.EventBatch;
import app.reseam.discord.phoenix.ui.ViewEvent;
import app.reseam.discord.phoenix.ui.ViewOp;
import app.reseam.discord.phoenix.ui.ViewOpsKt;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Views Discord creates, encoded as the batch Phoenix renders, and the view events Phoenix sends back. Props and
 * events go by their names in FakeDiscord.VIEW_PROPS. It is Java because the runtime keeps its view codec internal to
 * Kotlin.
 */
public final class ViewBatch {
    private final WireWriter ops = new WireWriter();

    public ViewBatch create(int node, String kind, Map<String, ? extends WireValue> props) {
        Map<Integer, WireValue> indexed = new HashMap<>();
        props.forEach((name, value) -> indexed.put(index(name), value));
        ViewOpsKt.op(ops, new ViewOp.Create(node, kind, indexed));
        return this;
    }

    public ViewBatch children(int parent, List<Integer> children) {
        ViewOpsKt.op(ops, new ViewOp.Children(parent, children));
        return this;
    }

    public byte[] bytes() {
        byte[] header = ViewOpsKt.emptyViewBatch();
        byte[] body = ops.bytes();
        ByteArrayOutputStream batch = new ByteArrayOutputStream();
        batch.write(header, 0, header.length);
        batch.write(body, 0, body.length);
        return batch.toByteArray();
    }

    /** The props each view ends up with in a batch Phoenix rendered, by node. */
    public static Map<Integer, Map<String, WireValue>> props(byte[] rendered) {
        Map<Integer, Map<String, WireValue>> views = new HashMap<>();
        for (ViewOp op : ViewOpsKt.viewOps(rendered, rendered.length)) {
            if (op instanceof ViewOp.Create) {
                ViewOp.Create create = (ViewOp.Create) op;
                putAll(views, create.getNode(), create.getProps());
            } else if (op instanceof ViewOp.Update) {
                ViewOp.Update update = (ViewOp.Update) op;
                putAll(views, update.getNode(), update.getProps());
            }
        }
        return views;
    }

    /** The children the given view ends up with in a rendered batch, in order. */
    public static List<Integer> children(byte[] rendered, int parent) {
        List<Integer> children = List.of();
        for (ViewOp op : ViewOpsKt.viewOps(rendered, rendered.length)) {
            if (op instanceof ViewOp.Children && ((ViewOp.Children) op).getParent() == parent) {
                children = ((ViewOp.Children) op).getChildren();
            }
        }
        return children;
    }

    /** The views a frame of view input sends the given event to, in order. */
    public static List<Integer> eventNodes(byte[] frame, String event) {
        List<Integer> nodes = new ArrayList<>();
        for (byte[] element : EventBatch.Companion.parse(frame).getElements()) {
            ViewEvent viewEvent = ViewEvent.Companion.parse(element);
            if (viewEvent.getEvent() == index(event)) nodes.add(viewEvent.getNode());
        }
        return nodes;
    }

    /** The values a frame of view input sends with the given event, in order. */
    public static List<WireValue> eventValues(byte[] frame, String event) {
        List<WireValue> values = new ArrayList<>();
        for (byte[] element : EventBatch.Companion.parse(frame).getElements()) {
            ViewEvent viewEvent = ViewEvent.Companion.parse(element);
            if (viewEvent.getEvent() == index(event)) values.add(viewEvent.getValue());
        }
        return values;
    }

    private static void putAll(Map<Integer, Map<String, WireValue>> views, int node, Map<Integer, ? extends WireValue> props) {
        Map<String, WireValue> named = views.computeIfAbsent(node, id -> new HashMap<>());
        props.forEach((index, value) -> named.put(FakeDiscord.INSTANCE.getVIEW_PROPS().get(index), value));
    }

    private static int index(String name) {
        int index = FakeDiscord.INSTANCE.getVIEW_PROPS().indexOf(name);
        if (index < 0) throw new IllegalArgumentException("FakeDiscord.VIEW_PROPS lacks " + name);
        return index;
    }
}
