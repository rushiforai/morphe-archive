package app.template.extension.zalo.metab;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

/** The layout below is the Me tab body of Zalo 26.12.01, cut down to the nodes the search looks at. */
public class MeTabTest {
    static final class Rect { int left, top, right, bottom; }
    static final class Click { boolean mClickable = true; String mData; }
    static final class Span { String text; }
    static final class Button {
        final String a, f;
        Button(String data, String title) { a = data; f = title; }
    }
    static final class Document {
        Node mZOMRoot;
    }
    static final class Node {
        Rect mBound = new Rect();
        Rect mContentBound = new Rect();
        int mHeight;
        int mVisibility;
        int mRelativeVisibility;
        int dirty;
        public void onPropertyChange(int flags) { dirty |= flags; }
        Click mClick;
        Span[] mParagraph;
        Node[] mChildren;
    }

    private static Node node(int left, int top, int right, int bottom, Node... children) {
        Node node = new Node();
        node.mBound.left = left;
        node.mBound.top = top;
        node.mBound.right = right;
        node.mBound.bottom = bottom;
        node.mContentBound.left = left;
        node.mContentBound.top = top;
        node.mContentBound.right = right;
        node.mContentBound.bottom = bottom;
        node.mHeight = bottom - top;
        node.mChildren = children;
        return node;
    }

    private static Node text(String text, int left, int top, int right, int bottom) {
        Node node = node(left, top, right, bottom);
        node.mParagraph = new Span[] {new Span()};
        node.mParagraph[0].text = text;
        return node;
    }

    /** A row: icon, text column, and two hidden badges, closed by a 1px divider. */
    private static Node row(String title, int top) {
        Node column = node(210, top + 60, 1380, top + 230,
            node(210, top + 60, 1380, top + 144, text(title, 210, top + 60, 970, top + 144)),
            node(210, top + 163, 1380, top + 230));
        Node content = node(0, top, 1440, top + 290, node(60, top + 100, 150, top + 190), column, node(0, 0, 0, 0), node(0, 0, 0, 0));
        return node(0, top, 1440, top + 291, content, node(210, top + 290, 1650, top + 291));
    }

    private static Node body(Node... rows) {
        return node(0, 0, 1440, 1642, node(0, 0, 1440, 1642, node(0, 0, 1440, 1642, rows)));
    }

    private static void assertRow(Node root, Node list, int index) throws Exception {
        List<Object> path = new ArrayList<>();
        assertEquals(index, MeTab.findZStyleRow(root, path));
        assertSame(list, path.get(path.size() - 1));
    }

    @Test
    public void textGivesTheWholeRow() throws Exception {
        Node root = body(row("zStyle – Nổi bật trên Zalo", 0), node(0, 291, 1440, 321), row("My Documents", 321));
        assertRow(root, root.mChildren[0].mChildren[0], 0);
    }

    @Test
    public void linkInsideTheRowGivesTheWholeRow() throws Exception {
        Node style = row("Trang trí", 291);
        Click click = new Click();
        click.mData = "https://zalo.me/s/zstyle/fitting-room";
        style.mChildren[0].mChildren[1].mClick = click;
        Node root = body(row("My Documents", 0), style);
        assertRow(root, root.mChildren[0].mChildren[0], 1);
    }

    @Test
    public void rowInsideAGroupLeavesTheGroup() throws Exception {
        Node group = node(0, 0, 1440, 582, row("My Documents", 0), row("zStyle", 291));
        assertRow(body(group, row("QR", 600)), group, 1);
    }

    @Test
    public void noRowWithoutZStyle() throws Exception {
        assertEquals(-1, MeTab.findZStyleRow(body(row("My Documents", 0)), new ArrayList<>()));
    }

    @Test
    public void zStyleButtonIsFoundByLinkOrTitle() throws Exception {
        assertTrue(MeTab.isZStyleButton(new Button("{\"url\":\"https:\\/\\/zalo.me\\/s\\/zstyle\\/fitting-room\"}", "Trang trí")));
        assertTrue(MeTab.isZStyleButton(new Button("", "Cài zStyle")));
        assertFalse(MeTab.isZStyleButton(new Button("{\"user_id\":1}", "Ảnh của tôi")));
        assertFalse(MeTab.isZStyleButton(new Button(null, null)));
    }

    private static Node threeRows() {
        Node style = row("zStyle", 291);
        style.mClick = new Click();
        return body(row("My Documents", 0), style, row("QR", 582));
    }

    private static Document document(Node root) {
        Document document = new Document();
        document.mZOMRoot = root;
        return document;
    }

    private static Node rowList(Node root) {
        return root.mChildren[0].mChildren[0];
    }

    private static String layout(Node node) {
        StringBuilder sb = new StringBuilder();
        sb.append(node.mVisibility).append('/').append(node.mRelativeVisibility).append(' ').append(node.mHeight);
        for (Rect r : new Rect[] {node.mBound, node.mContentBound}) {
            sb.append(' ').append(r.top).append('-').append(r.bottom);
        }
        if (node.mClick != null) sb.append(' ').append(node.mClick.mClickable);
        sb.append('(');
        if (node.mChildren != null) {
            for (Node kid : node.mChildren) sb.append(layout(kid));
        }
        return sb.append(')').toString();
    }

    /** What Zalo's new layout does to a node it sees as changed: new objects with the original values. */
    private static void relayout(Node node, Node original) {
        node.mBound = original.mBound;
        node.mContentBound = original.mContentBound;
        node.mHeight = original.mHeight;
        node.mVisibility = original.mVisibility;
        node.mRelativeVisibility = original.mRelativeVisibility;
        node.mClick = original.mClick;
        if (node.mChildren == null) return;
        for (int i = 0; i < node.mChildren.length; i++) relayout(node.mChildren[i], original.mChildren[i]);
    }

    @Test
    public void removalHidesTheRowMovesTheRestAndShortensTheBody() throws Exception {
        Node root = threeRows();
        assertTrue(MeTab.editDocument(document(root), true));
        Node[] rows = rowList(root).mChildren;
        assertEquals(8, rows[1].mVisibility);
        assertFalse(rows[1].mClick.mClickable);
        assertEquals(291, rows[2].mBound.top);
        assertEquals(1351, root.mBound.bottom);
        assertEquals(1351, rowList(root).mHeight);
    }

    @Test
    public void newLayoutIsEditedOnceAndMarkedDirty() throws Exception {
        Node root = threeRows();
        Document document = document(root);
        MeTab.editDocument(document, true);
        String edited = layout(root);

        // The rows are sent again; their ancestors keep the shrunk values.
        Node original = threeRows();
        for (int i = 0; i < 3; i++) relayout(rowList(root).mChildren[i], rowList(original).mChildren[i]);
        MeTab.updateDocument(document, true);

        assertEquals(edited, layout(root));
        assertTrue(root.dirty != 0);
        assertTrue(rowList(root).dirty != 0);
        assertTrue(rowList(root).mChildren[1].dirty != 0);
        assertTrue(rowList(root).mChildren[2].dirty != 0);
        assertEquals(0, rowList(root).mChildren[0].dirty);
    }

    @Test
    public void updateWithNothingSentKeepsTheEdit() throws Exception {
        Node root = threeRows();
        Document document = document(root);
        MeTab.editDocument(document, true);
        String edited = layout(root);

        assertFalse(MeTab.editDocument(document, true));
        MeTab.updateDocument(document, true);

        assertEquals(edited, layout(root));
    }

    @Test
    public void updateWithTheOptionOffGivesTheRowBack() throws Exception {
        Node root = threeRows();
        Document document = document(root);
        MeTab.editDocument(document, true);

        MeTab.updateDocument(document, false);

        assertEquals(layout(threeRows()), layout(root));
        assertTrue(rowList(root).mChildren[1].dirty != 0);
    }
}
