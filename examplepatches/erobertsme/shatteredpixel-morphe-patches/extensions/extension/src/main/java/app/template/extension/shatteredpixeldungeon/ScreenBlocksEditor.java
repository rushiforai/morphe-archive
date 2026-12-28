package app.template.extension.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws screen blocks over the game screen, or the main menu's stand-in for it, with the tags in place. Drag on empty space to draw a
 * block. Tap a block to edit it: drag it to move it, or drag its corners to resize it. Tap and hold a block to remove it.
 */
final class ScreenBlocksEditor {

	private static final int DIM_COLOR = 0x77000000;
	private static final int FILL_COLOR = 0x5AFF3C3C;
	private static final int EDGE_COLOR = 0xE6FF5050;
	private static final int CHOSEN_EDGE_COLOR = 0xFFFFFFFF;
	private static final int HANDLE_COLOR = 0xFFFFFFFF;
	private static final int HINT_COLOR = 0xFFFF44;
	private static final int EDGE = 1;
	private static final int HANDLE = 6;
	private static final int HANDLE_REACH = 2 * HANDLE;
	private static final int MIN_SIZE = 4;
	private static final float TAP_SLOP = 4;
	private static final long HOLD_MS = 500;
	private static final int HOLD_VIBRATION_MS = 20;
	private static final int BUTTON_WIDTH = 50;
	private static final int BUTTON_HEIGHT = 20;
	private static final int MARGIN = 4;

	private static final List<Gizmo> parts = new ArrayList<>();
	private static final List<float[]> blocks = new ArrayList<>();
	private static int chosen = -1;
	private static Runnable onClose;

	private ScreenBlocksEditor() {
	}

	/**
	 * Opens the editor over the current screen. [whenDone] runs after Done.
	 */
	static void open(Runnable whenDone) {
		onClose = whenDone;
		blocks.clear();
		for (float[] block : ScreenBlocks.blocks()) blocks.add(block.clone());
		chosen = -1;
		build();
	}

	private static void build() {
		clear();
		Scene scene = Game.scene();
		if (scene == null) return;
		Camera ui = PixelScene.uiCamera;
		boolean inGame = scene instanceof GameScene;
		if (!inGame) MenuPreview.show(false);
		add(scene, new DrawArea(ui));
		if (inGame) add(scene, new ColorBlock(ui.width, ui.height, DIM_COLOR));
		for (IconTag tag : ScreenTags.standIns()) add(scene, tag);
		for (int i = 0; i < blocks.size(); i++) addBlock(scene, i);
		addHints(scene, ui);
		float buttons = ScreenLayout.aboveToolbar() - BUTTON_HEIGHT;
		float left = (ui.width - MARGIN) / 2f - BUTTON_WIDTH;
		add(scene, button("Clear all", left, buttons, ScreenBlocksEditor::clearAll));
		add(scene, button("Done", (ui.width + MARGIN) / 2f, buttons, ScreenBlocksEditor::close));
	}

	private static void addHints(Scene scene, Camera ui) {
		float y = ui.height / 2f;
		for (String hint : new String[] { "Drag to draw a block. Tap a block to edit it,", "and tap and hold a block to remove it." }) {
			RenderedTextBlock text = PixelScene.renderTextBlock(hint, 6);
			text.hardlight(HINT_COLOR);
			text.setPos((ui.width - text.width()) / 2f, y);
			PixelScene.align(text);
			add(scene, text);
			y = text.bottom() + 2;
		}
	}

	private static void clearAll() {
		if (blocks.isEmpty()) return;
		ConfirmPrompt.ask("Clear all", "Remove every screen block?", "Clear all", () -> {
			blocks.clear();
			chosen = -1;
			build();
		});
	}

	private static TintedButton button(String label, float x, float y, Runnable action) {
		TintedButton button = new TintedButton(label, null, 1f, 1f, 1f, action);
		button.setRect(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
		return button;
	}

	/**
	 * Block [index]: its fill and edges, the area that edits it, and its corner handles when it is the one being edited.
	 */
	private static void addBlock(Scene scene, int index) {
		BlockView view = new BlockView(index);
		for (Gizmo part : view.parts) add(scene, part);
		add(scene, new BlockArea(index, view));
		if (index != chosen) return;
		for (int corner = 0; corner < 4; corner++) add(scene, new HandleArea(index, corner, view));
	}

	/**
	 * Where block [block], in shares of the screen, is on the interface camera: left, top, width and height.
	 */
	private static float[] onScreen(float[] block) {
		Camera ui = PixelScene.uiCamera;
		return new float[] { block[0] * ui.width, block[1] * ui.height, (block[2] - block[0]) * ui.width, (block[3] - block[1]) * ui.height };
	}

	private static float[] toShares(float left, float top, float right, float bottom) {
		Camera ui = PixelScene.uiCamera;
		return new float[] { clamp(Math.min(left, right) / ui.width), clamp(Math.min(top, bottom) / ui.height), clamp(Math.max(left, right) / ui.width), clamp(Math.max(top, bottom) / ui.height) };
	}

	private static float clamp(float share) {
		return Math.max(0, Math.min(1, share));
	}

	private static boolean bigEnough(float[] shares) {
		float[] rect = onScreen(shares);
		return rect[2] >= MIN_SIZE && rect[3] >= MIN_SIZE;
	}

	/**
	 * The fill and edges of a block, kept so they follow it while it is dragged.
	 */
	private static final class BlockView {
		final int index;
		final ColorBlock fill = new ColorBlock(1, 1, FILL_COLOR);
		final ColorBlock[] edges = new ColorBlock[4];
		final ColorBlock[] handles = new ColorBlock[4];
		final List<Gizmo> parts = new ArrayList<>();

		BlockView(int index) {
			this.index = index;
			parts.add(fill);
			int edgeColor = index == chosen ? CHOSEN_EDGE_COLOR : EDGE_COLOR;
			for (int i = 0; i < 4; i++) {
				edges[i] = new ColorBlock(1, 1, edgeColor);
				parts.add(edges[i]);
			}
			if (index == chosen) {
				for (int i = 0; i < 4; i++) {
					handles[i] = new ColorBlock(HANDLE, HANDLE, HANDLE_COLOR);
					parts.add(handles[i]);
				}
			}
			place();
		}

		void place() {
			float[] rect = onScreen(blocks.get(index));
			set(fill, rect[0], rect[1], rect[2], rect[3]);
			set(edges[0], rect[0], rect[1], rect[2], EDGE);
			set(edges[1], rect[0], rect[1] + rect[3] - EDGE, rect[2], EDGE);
			set(edges[2], rect[0], rect[1], EDGE, rect[3]);
			set(edges[3], rect[0] + rect[2] - EDGE, rect[1], EDGE, rect[3]);
			if (handles[0] == null) return;
			for (int corner = 0; corner < 4; corner++) {
				float[] at = corner(rect, corner);
				set(handles[corner], at[0] - HANDLE / 2f, at[1] - HANDLE / 2f, HANDLE, HANDLE);
			}
		}

		private static void set(ColorBlock block, float x, float y, float width, float height) {
			block.x = x;
			block.y = y;
			block.size(width, height);
		}
	}

	/**
	 * Corner [corner] of [rect]: 0 top left, 1 top right, 2 bottom left, 3 bottom right.
	 */
	private static float[] corner(float[] rect, int corner) {
		return new float[] { rect[0] + (corner % 2 == 1 ? rect[2] : 0), rect[1] + (corner >= 2 ? rect[3] : 0) };
	}

	/**
	 * The whole screen below the blocks: dragging on it draws a new block, and tapping it stops editing a block.
	 */
	private static final class DrawArea extends PointerArea {
		private PointF start;
		private ColorBlock drawn;

		DrawArea(Camera ui) {
			super(0, 0, ui.width, ui.height);
			blockLevel = PointerArea.ALWAYS_BLOCK;
		}

		@Override
		public void onPointerDown(PointerEvent event) {
			start = ScreenLayout.toUi(event);
		}

		@Override
		public void onDrag(PointerEvent event) {
			if (start == null) return;
			PointF point = ScreenLayout.toUi(event);
			if (drawn == null && Math.abs(point.x - start.x) < TAP_SLOP && Math.abs(point.y - start.y) < TAP_SLOP) return;
			if (drawn == null) {
				drawn = new ColorBlock(1, 1, FILL_COLOR);
				add(Game.scene(), drawn);
			}
			drawn.x = Math.min(start.x, point.x);
			drawn.y = Math.min(start.y, point.y);
			drawn.size(Math.abs(point.x - start.x), Math.abs(point.y - start.y));
		}

		@Override
		public void onPointerUp(PointerEvent event) {
			if (start == null) return;
			PointF point = ScreenLayout.toUi(event);
			float[] shares = toShares(start.x, start.y, point.x, point.y);
			boolean drew = drawn != null;
			start = null;
			drawn = null;
			if (drew && bigEnough(shares)) {
				blocks.add(shares);
				chosen = blocks.size() - 1;
			} else if (!drew) {
				chosen = -1;
			}
			Game.runOnRenderThread(ScreenBlocksEditor::build);
		}
	}

	/**
	 * A block: tap to edit it, drag to move it, tap and hold to remove it.
	 */
	private static final class BlockArea extends PointerArea {
		private final int index;
		private final BlockView view;
		private PointF start;
		private float[] startShares;
		private long downAt;
		private boolean moved;
		private boolean removed;

		BlockArea(int index, BlockView view) {
			this(index, view, onScreen(blocks.get(index)));
		}

		private BlockArea(int index, BlockView view, float[] rect) {
			super(rect[0], rect[1], rect[2], rect[3]);
			this.index = index;
			this.view = view;
		}

		@Override
		public void onPointerDown(PointerEvent event) {
			start = ScreenLayout.toUi(event);
			startShares = blocks.get(index).clone();
			downAt = System.currentTimeMillis();
			moved = false;
			removed = false;
		}

		@Override
		public void update() {
			super.update();
			if (start == null || moved || removed || System.currentTimeMillis() - downAt < HOLD_MS) return;
			removed = true;
			start = null;
			Game.vibrate(HOLD_VIBRATION_MS);
			blocks.remove(index);
			chosen = -1;
			Game.runOnRenderThread(ScreenBlocksEditor::build);
		}

		@Override
		public void onDrag(PointerEvent event) {
			if (start == null) return;
			PointF point = ScreenLayout.toUi(event);
			if (!moved && Math.abs(point.x - start.x) < TAP_SLOP && Math.abs(point.y - start.y) < TAP_SLOP) return;
			moved = true;
			Camera ui = PixelScene.uiCamera;
			float dx = (point.x - start.x) / ui.width;
			float dy = (point.y - start.y) / ui.height;
			dx = Math.max(-startShares[0], Math.min(1 - startShares[2], dx));
			dy = Math.max(-startShares[1], Math.min(1 - startShares[3], dy));
			blocks.set(index, new float[] { startShares[0] + dx, startShares[1] + dy, startShares[2] + dx, startShares[3] + dy });
			view.place();
		}

		@Override
		public void onPointerUp(PointerEvent event) {
			if (start == null) return;
			start = null;
			chosen = index;
			Game.runOnRenderThread(ScreenBlocksEditor::build);
		}
	}

	/**
	 * A corner of the block being edited: drag it to resize the block.
	 */
	private static final class HandleArea extends PointerArea {
		private final int index;
		private final int corner;
		private final BlockView view;

		HandleArea(int index, int corner, BlockView view) {
			this(index, corner, view, corner(onScreen(blocks.get(index)), corner));
		}

		private HandleArea(int index, int corner, BlockView view, float[] at) {
			super(at[0] - HANDLE_REACH / 2f, at[1] - HANDLE_REACH / 2f, HANDLE_REACH, HANDLE_REACH);
			this.index = index;
			this.corner = corner;
			this.view = view;
		}

		@Override
		public void onDrag(PointerEvent event) {
			PointF point = ScreenLayout.toUi(event);
			float[] rect = onScreen(blocks.get(index));
			float left = corner % 2 == 0 ? point.x : rect[0];
			float right = corner % 2 == 1 ? point.x : rect[0] + rect[2];
			float top = corner < 2 ? point.y : rect[1];
			float bottom = corner >= 2 ? point.y : rect[1] + rect[3];
			float[] shares = toShares(left, top, right, bottom);
			if (!bigEnough(shares)) return;
			blocks.set(index, shares);
			view.place();
		}

		@Override
		public void onPointerUp(PointerEvent event) {
			Game.runOnRenderThread(ScreenBlocksEditor::build);
		}
	}

	private static void close() {
		ScreenBlocks.blocks(blocks);
		clear();
		Runnable after = onClose;
		onClose = null;
		if (after != null) after.run();
	}

	private static void clear() {
		MenuPreview.hide();
		for (Gizmo gizmo : parts) {
			gizmo.killAndErase();
			gizmo.destroy();
		}
		parts.clear();
	}

	private static void add(Scene scene, Gizmo gizmo) {
		gizmo.camera = PixelScene.uiCamera;
		scene.add(gizmo);
		parts.add(gizmo);
	}
}
