package app.schweizerle.extension.beeper;

import android.app.Activity;
import com.beeper.avatars.TestPortrait;
import android.graphics.Bitmap;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import android.os.Bundle;
import android.widget.Button;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Optional test-only launcher. Exercises the same callbacks without a signed-in chat account. */
public final class StudioHost extends Activity {
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        InboxFlow.touch(event);
        return super.dispatchTouchEvent(event);
    }
    private static int generation;

    private static final class Contact {
        final TestPortrait r;
        boolean s, x;
        int a, t;

        Contact(File dir, int index, int lead, int echo) {
            a = index;
            String id = "test" + index;
            r = new TestPortrait(id);
            t = index == 0 ? 1 : 0;
            Bitmap image = Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888);
            for (int y=0;y<72;y++) for (int i=0;i<72;i++) {
                image.setPixel(i,y,(i < 44 ? lead : echo) + (i*37+y*41)%15);
            }
            try (FileOutputStream stream = new FileOutputStream(new File(dir,id+".jpg"))) {
                image.compress(Bitmap.CompressFormat.JPEG,96,stream);
            } catch (IOException e) {
                throw new AssertionError(e);
            }
        }
    }

    /** Same key and visibility fields as the 4.64.0 list. Long press to advance. */
    private static final class Item {
        final String l;
        int p, q = 76;
        Item(String key, int offset) { l = key; p = offset; }
    }

    private static final class TestList {
        final Object q = new Object() { final Object c = new Object(); };
        final int m = 0, n = 228;
        final java.util.List<Item> l = new java.util.ArrayList<>();
        private TestList h() { return this; }
        void shift() {
            for (Item item : l) item.p -= 76;
        }
    }

    private static final class Variant {
        final boolean own;
        Variant(boolean own) { this.own = own; }
    }

    /** Exercise both intercepted Canvas calls with synthetic Beeper-style colors. */
    private final class Samples extends View {
        private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path outline = new Path();

        private android.graphics.RuntimeShader chat;
        private final Contact[] contacts;
        private final TestList list = new TestList();
        private final Paint under = new Paint();

        Samples() {
            super(StudioHost.this);
            File dir = new File(getCacheDir(),"avatars");
            if (!dir.exists() && !dir.mkdirs()) throw new AssertionError();
            contacts = new Contact[]{
                new Contact(dir,0,0xffe66824,0xff3388d4),
                new Contact(dir,1,0xff27ba87,0xffe0b858),
                new Contact(dir,getIntent().getBooleanExtra("late",false) ? 7 : 2,0xff9967de,0xffe86a45)
            };
            if (getIntent().getBooleanExtra("late",false)) {
                // All reads start before the third file is available. The retained row must
                // change colour without re-opening the host or recomposing this View.
                File photo = new File(dir,"test7.jpg");
                File delayed = new File(getCacheDir(),"incoming.jpg");
                if (!photo.renameTo(delayed)) throw new AssertionError();
                postDelayed(() -> {
                    if (!delayed.renameTo(photo)) throw new AssertionError();
                },1600);
            }
            list.l.add(new Item("pinnedChats",0));
            for (int i=0;i<contacts.length;i++) list.l.add(new Item("inbox_"+contacts[i].a,i*76));
            InboxFlow.observe(list);
            setOnLongClickListener(v -> {
                list.shift();
                invalidate();
                return true;
            });
            setOnClickListener(v -> {
                if (chat == null) {
                    Object source = AvatarBackdrop.shaderSource(null);
                    if (!(source instanceof String)) return;
                    chat = new android.graphics.RuntimeShader((String) source);
                    AvatarBackdrop.onShaderSetup(chat);
                } else {
                    chat = null;
                }
                invalidate();
            });
        }

        @Override protected void onDraw(Canvas c) {
            float dp = getResources().getDisplayMetrics().density;
            if (chat != null) {
                AvatarBackdrop.onDraw(chat);
                postInvalidateDelayed(50);
            }
            for (int i = 0; chat == null && i < 3; i++) {
                RowTint.remember(contacts[i]);
                brush.setColor((int) (RowTint.tint(0L) >>> 32));
                float rowY = (506 + 76*i)*dp;
                long bg = RowTint.settledColor(SchemeColors.fromArgb(0x99533d4b));
                c.save();
                c.translate(0,rowY);
                under.setColor((int)(bg >>> 32));
                c.drawRect(0,0,getWidth(),76*dp,under);
                RowGlass.drawRect(c,0,0,getWidth(),76*dp,brush);
                c.restore();
            }
            float x = 25 * dp, y = 116 * dp, r = 18 * dp;
            float w = 166 * dp, h = 47 * dp;
            long fill = SchemeColors.fromArgb(0xff4c3844);
            brush.setColor((int) (Bubbles.background(new Variant(false), fill) >>> 32));
            outline.rewind();
            outline.addRoundRect(x, y, x + w, y + h, r, r, Path.Direction.CW);
            RowGlass.drawPath(c, outline, brush);
            brush.setColor((int) (Bubbles.background(new Variant(true), SchemeColors.fromArgb(0xffffb1d5)) >>> 32));
            float right = getWidth() - x;
            y += 65 * dp;
            RowGlass.drawRoundRect(c, right - w, y, right, y + h, r, r, brush);
        }
    }

    private void verifyMenus() {
        long color = SchemeColors.fromArgb(0xff365981);
        long popup = MenuSurface.popup(color);
        boolean original = MenuSurface.ORIGINAL.equals(PatchSettings.preferences(this)
                .getString(PatchSettings.KEY_POPUP,MenuSurface.OPAL));
        if ((popup == color) != original || MenuSurface.cover(color) != (original ? color : 0L))
            throw new AssertionError("Popup and inner background disagree");
        if (original) return;
        Bitmap image = Bitmap.createBitmap(480,220,Bitmap.Config.ARGB_8888);
        Paint paint = new Paint();
        paint.setColor((int)(popup >>> 32));
        RowGlass.drawRect(new Canvas(image),0,0,480,220,paint);
        if (Color.alpha(image.getPixel(240,110)) != 255)
            throw new AssertionError("Chat visible through popup");
    }

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);
        Host.ensureTracking();
        if (getIntent().hasExtra("moments")) {
            setContentView(new MomentsStage(this, "dark".equals(getIntent().getStringExtra("moments"))));
            return;
        }
        if (getIntent().hasExtra("details")) {
            setContentView(new DetailsStage(this, "dark".equals(getIntent().getStringExtra("details"))));
            return;
        }
        // The returning host may reuse its theme and have no app-bar draw call.
        if (generation == 0) {
            SchemeColors.role0(SchemeColors.fromArgb(0xffffb1d5));
            SchemeColors.role13(SchemeColors.fromArgb(0xff21131e));
        }
        new android.graphics.RuntimeShader(ChatMotion.wrap(Landscape.SOURCE));
        new android.graphics.RuntimeShader(ChatMotion.wrap(Opal.SOURCE));
        Object source = AvatarBackdrop.shaderSource(null);
        if (source instanceof String) {
            // Validate the combined avatar + light shader, which the sample stage simulates.
            new android.graphics.RuntimeShader((String) source);
        }
        verifyMenus();
        FrameLayout root = new FrameLayout(this);
        root.addView(new Samples());
        Button open = new Button(this);
        open.setTextColor(Color.WHITE);
        open.setBackgroundColor(0xe021131e);
        open.setText("Studio · PID " + android.os.Process.myPid() + " · Ansicht " + (++generation)
                + "\nEcken " + Math.round(Corners.scale(100)) + " · "
                + (Surfaces.isGlass() ? "Glas" : "Deckend"));
        open.setOnClickListener(v -> PatchSettings.openSettings());
        root.addView(open, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        setContentView(root);
    }
}
