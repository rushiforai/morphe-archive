package app.template.extension.zalo.update;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.zalo.media.CustomGalleryPicker;
import app.template.extension.zalo.media.GalleryPickerDialog;
import app.template.extension.zalo.ui.ZaloUi;

/** The media screens of the What's new carousel: the document viewer, the chat media picker, the gallery chooser. */
final class MediaMock extends MockScreen {
    MediaMock(Context context, boolean dark, boolean vietnamese, boolean modern) {
        super(context, dark, vietnamese, modern);
    }

    @Override
    void draw(WhatsNew.Mock mock, LinearLayout content) {
        switch (mock) {
            case VIEWER: viewer(content); break;
            case PICKER: picker(content); break;
            case GALLERY_CHOOSER: chooser(content); break;
            default: throw new IllegalArgumentException("not a media screen: " + mock);
        }
    }

    /** The document viewer on a PDF: header with share and open with, white pages on grey, the page counter. */
    private void viewer(LinearLayout content) {
        LinearLayout header = screenHeader(vietnamese ? "Báo cáo quý 4.pdf" : "Q4 report.pdf", false, null);
        int onHeader = headerInk();
        View share = zds("share", onHeader);
        header.addView(share, new LinearLayout.LayoutParams(px(40), px(40)));
        slots.put("share", share);
        View openWith = zds("open_out_app", onHeader);
        header.addView(openWith, new LinearLayout.LayoutParams(px(40), px(40)));
        slots.put("open_with", openWith);
        content.addView(header, matchWrap());

        FrameLayout body = new FrameLayout(context);
        body.setBackgroundColor(ZaloUi.section(context, dark));
        LinearLayout sheet = column();
        sheet.setBackgroundColor(0xFFFFFFFF);
        sheet.setPadding(px(18), px(16), px(18), px(16));
        sheet.addView(bar(150, 10, 0xFF1F3A8A, 200, 0));
        for (int line = 0; line < 6; line++) {
            sheet.addView(bar(line % 3 == 2 ? 140 : 220, 6, 0xFF3D4451, 110, line == 0 ? 14 : 8));
        }
        FrameLayout.LayoutParams sheetParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT);
        sheetParams.setMargins(px(8), px(8), px(8), 0);
        body.addView(sheet, sheetParams);
        slots.put("page", sheet);

        TextView counter = label("1/12", 13, ZaloUi.primaryText(context, dark));
        counter.setPadding(px(16), px(6), px(16), px(6));
        counter.setBackground(round(ZaloUi.surface(context, dark), 16));
        counter.setElevation(px(3));
        FrameLayout.LayoutParams counterParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        counterParams.bottomMargin = px(16);
        body.addView(counter, counterParams);
        slots.put("counter", counter);
        content.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
    }
    /** The chat media picker pulled up: title bar with the gallery button, the grid, Original and send. */
    private void picker(LinearLayout content) {
        int bar = dark ? ZaloUi.section(context, true) : 0xFFF9F9F9;
        root.setBackgroundColor(ZaloUi.surface(context, dark));
        LinearLayout header = row();
        header.setBackgroundColor(bar);
        header.setPadding(px(4), px(4), px(10), px(4));
        header.addView(zds("arrow_left", ZaloUi.primaryText(context, dark)), new LinearLayout.LayoutParams(px(40), px(40)));
        LinearLayout titles = column();
        titles.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout titleRow = row();
        TextView title = label(vietnamese ? "Tất cả" : "All", 16, ZaloUi.primaryText(context, dark));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleRow.addView(title, wrap());
        titleRow.addView(zds("chevron_down", ZaloUi.secondaryText(dark)), new LinearLayout.LayoutParams(px(20), px(16)));
        titles.addView(titleRow, wrap());
        titles.addView(label(vietnamese ? "Gửi cho Minh Anh" : "Send to Alex", 12, ZaloUi.secondaryText(dark)), wrap());
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView gallery = new ImageView(context);
        gallery.setImageDrawable(galleryIcon());
        gallery.setScaleType(ImageView.ScaleType.FIT_CENTER);
        header.addView(gallery, new LinearLayout.LayoutParams(px(30), px(30)));
        slots.put("header", header);
        slots.put("gallery", gallery);
        content.addView(header, matchWrap());

        FrameLayout body = new FrameLayout(context);
        LinearLayout grid = column();
        int[] tiles = { 0xFFB08D6E, 0xFF8E8F92, 0xFFDDE3EA, 0xFFE9EDF1, 0xFF7FA7D9, 0xFFCDD5DE };
        for (int rowIndex = 0; rowIndex < 2; rowIndex++) {
            LinearLayout line = row();
            for (int column = 0; column < 3; column++) {
                View cell = rowIndex == 0 && column == 0 ? cameraCell() : tile(tiles[rowIndex * 3 + column - 1]);
                LinearLayout.LayoutParams cellParams = new LinearLayout.LayoutParams(0, px(92), 1);
                cellParams.setMargins(column == 0 ? 0 : px(1), rowIndex == 0 ? 0 : px(1), 0, 0);
                line.addView(cell, cellParams);
            }
            grid.addView(line, matchWrap());
        }
        body.addView(grid, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        slots.put("grid", grid);

        LinearLayout actions = row();
        actions.setPadding(px(10), 0, px(10), px(8));
        TextView original = label("Original", 14, 0xFFFFFFFF);
        original.setPadding(px(10), px(4), px(10), px(4));
        GradientDrawable outline = round(0x99000000, 14);
        outline.setStroke(px(1.5f), ZaloUi.accentColor(dark));
        original.setBackground(outline);
        actions.addView(original, wrap());
        actions.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1));
        FrameLayout send = new FrameLayout(context);
        send.setBackground(oval(0xFFDCE4F2));
        send.addView(zds("arrow_right", 0xFFFFFFFF), new FrameLayout.LayoutParams(px(20), px(20), Gravity.CENTER));
        actions.addView(send, new LinearLayout.LayoutParams(px(40), px(40)));
        slots.put("send", send);
        body.addView(actions, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        content.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
    }
    private View cameraCell() {
        LinearLayout cell = column();
        cell.setGravity(Gravity.CENTER);
        cell.setBackgroundColor(ZaloUi.surface(context, dark));
        cell.addView(zds("camera", ZaloUi.primaryText(context, dark)), new LinearLayout.LayoutParams(px(28), px(28)));
        cell.addView(label(vietnamese ? "Chụp ảnh" : "Camera", 12, ZaloUi.primaryText(context, dark)), wrap());
        return cell;
    }
    /** A photo tile with its selection ring. */
    private View tile(int color) {
        FrameLayout tile = new FrameLayout(context);
        tile.setBackgroundColor(color);
        View ring = new View(context);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setStroke(px(1.5f), 0xFFFFFFFF);
        shape.setColor(0x33000000);
        ring.setBackground(shape);
        FrameLayout.LayoutParams ringParams = new FrameLayout.LayoutParams(px(20), px(20), Gravity.TOP | Gravity.END);
        ringParams.setMargins(0, px(6), px(6), 0);
        tile.addView(ring, ringParams);
        return tile;
    }
    /** The icon the real button shows: the chosen app's, else Google Photos', else the photo icon. */
    private Drawable galleryIcon() {
        try {
            return CustomGalleryPicker.buttonIcon(context.getPackageManager(), null);
        } catch (RuntimeException | LinkageError failure) {
            return ZaloUi.zdsIcon(context, "photo", dark);
        }
    }

    /** The real "Open media with" card ({@link GalleryPickerDialog#content}) over a dim, two apps shown. */
    private void chooser(LinearLayout content) {
        root.setBackgroundColor(0x66000000);
        content.setGravity(Gravity.CENTER);
        String chosen;
        try {
            chosen = CustomGalleryPicker.chosenPackage();
        } catch (RuntimeException | LinkageError failure) {
            chosen = null;
        }
        LinearLayout card = GalleryPickerDialog.content(context, chosen, 2, null);
        content.addView(card, new LinearLayout.LayoutParams(px(280), ViewGroup.LayoutParams.WRAP_CONTENT));
        slots.put("list", card.findViewWithTag(GalleryPickerDialog.ROWS_TAG));
    }
}
