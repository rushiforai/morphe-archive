package app.southstar21.extension.shared.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SurfaceFinderTest {
    private static final class Node {
        final List<Node> children = new ArrayList<>();
        final boolean surface;
        Node parent;
        boolean visible = true;

        Node(boolean surface) {
            this.surface = surface;
        }

        Node add(Node child) {
            children.add(child);
            child.parent = this;
            return child;
        }

        void remove(Node child) {
            children.remove(child);
            child.parent = null;
        }
    }

    private int looked;
    private final SurfaceFinder<Node> finder = new SurfaceFinder<>(new SurfaceFinder.Tree<Node>() {
        @Override
        public boolean isSurface(Node view) {
            return view.surface;
        }

        @Override
        public int childCount(Node view) {
            looked++;
            return view.children.size();
        }

        @Override
        public Node childAt(Node view, int index) {
            return view.children.get(index);
        }

        @Override
        public Node parent(Node view) {
            return view.parent;
        }

        @Override
        public boolean isVisible(Node view) {
            return view.visible;
        }
    });
    private final Node root = new Node(false);
    private final Node page = root.add(new Node(false));
    private final Node other = root.add(new Node(false));

    @Test
    public void aVideoThatArrivesIsKnownInTheSameFrame() {
        int before = finder.changes(root);
        assertFalse(finder.holds(root, page));
        page.add(new Node(true));
        finder.laidOut();
        assertTrue(finder.holds(root, page));
        assertFalse(finder.holds(root, other));
        assertEquals(before + 1, finder.changes(root));
    }

    @Test
    public void noWalkOnAQuietFrame() {
        page.add(new Node(true));
        finder.changes(root);
        int walks = finder.walks, seen = looked, changes = finder.changes(root);
        for (int frame = 0; frame < 100; frame++) {
            assertTrue(finder.holds(root, page));
            assertEquals(changes, finder.changes(root));
        }
        assertEquals(walks, finder.walks);
        assertEquals(seen, looked);
    }

    @Test
    public void nothingIsWalkedUntilSomethingAsks() {
        finder.laidOut();
        finder.laidOut();
        assertEquals(0, finder.walks);
        finder.holds(root, page);
        finder.changes(root);
        assertEquals(1, finder.walks);
    }

    @Test
    public void shownHiddenAndGoneWithoutALayout() {
        page.visible = false;
        Node video = page.add(new Node(true));
        int hidden = finder.changes(root);
        assertFalse(finder.holds(root, page));
        page.visible = true;
        assertTrue(finder.holds(root, page));
        assertEquals(hidden + 1, finder.changes(root));
        page.remove(video);
        assertFalse(finder.holds(root, page));
        assertEquals(hidden + 2, finder.changes(root));
        assertEquals(1, finder.walks);
    }

    @Test
    public void holdersAreTheVideoAndWhatItIsIn() {
        Node video = page.add(new Node(false)).add(new Node(true));
        Set<Node> holders = new HashSet<>();
        finder.holders(root, holders);
        assertEquals(new HashSet<>(java.util.Arrays.asList(video, video.parent, page, root)), holders);
    }
}
