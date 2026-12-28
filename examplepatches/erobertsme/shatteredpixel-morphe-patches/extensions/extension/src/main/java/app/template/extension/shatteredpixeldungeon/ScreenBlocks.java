package app.template.extension.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parts of the screen where a tap doesn't reach the dungeon: the toolbar's area, and the blocks the player draws, such as behind tags
 * at the screen's edge, so a tap that just misses a button doesn't walk or attack. Dragging the view still works everywhere.
 */
public final class ScreenBlocks {

	private static final String KEY = "qol_screen_blocks";
	private static final String BLOCK_SEPARATOR = ";";
	private static final String EDGE_SEPARATOR = ",";

	private static List<float[]> cached;

	private ScreenBlocks() {
	}

	/**
	 * The blocks the player drew, each as its left, top, right and bottom edge, as shares of the screen's width and height so they keep
	 * their place when the screen turns.
	 */
	static synchronized List<float[]> blocks() {
		if (cached != null) return cached;
		List<float[]> found = new ArrayList<>();
		String stored = CloverlordSettings.getString(KEY);
		if (stored != null) {
			for (String block : stored.split(BLOCK_SEPARATOR)) {
				String[] edges = block.split(EDGE_SEPARATOR);
				if (edges.length != 4) continue;
				try {
					found.add(new float[] { Float.parseFloat(edges[0]), Float.parseFloat(edges[1]), Float.parseFloat(edges[2]), Float.parseFloat(edges[3]) });
				} catch (NumberFormatException ignored) {
				}
			}
		}
		cached = found;
		return found;
	}

	static synchronized void blocks(List<float[]> blocks) {
		StringBuilder stored = new StringBuilder();
		for (float[] block : blocks) {
			if (stored.length() > 0) stored.append(BLOCK_SEPARATOR);
			stored.append(String.format(Locale.US, "%.4f,%.4f,%.4f,%.4f", block[0], block[1], block[2], block[3]));
		}
		CloverlordSettings.setString(KEY, stored.toString());
		cached = new ArrayList<>(blocks);
	}

	/**
	 * Whether [point], on the interface camera, is inside a block the player drew.
	 */
	static boolean blocks(PointF point) {
		Camera ui = PixelScene.uiCamera;
		float x = point.x / ui.width;
		float y = point.y / ui.height;
		for (float[] block : blocks()) {
			if (x >= block[0] && x <= block[2] && y >= block[1] && y <= block[3]) return true;
		}
		return false;
	}

	/**
	 * Called at the start of CellSelector.onClick. Returns true to ignore a tap from the top of the quickslot bar down, or inside a block. A
	 * tap that ends a drag of the map is left to the game, which uses it to finish the drag.
	 */
	public static boolean ignoreTap(Object selector, Object event) {
		if (!QolSettings.isAvailable() || !(event instanceof PointerEvent)) return false;
		try {
			if ((Boolean) Reflect.get(selector.getClass(), selector, "dragging")) return false;
			PointF point = ScreenLayout.toUi((PointerEvent) event);
			return point.y >= ScreenLayout.toolbarTop() || blocks(point);
		} catch (Throwable e) {
			return false;
		}
	}
}
