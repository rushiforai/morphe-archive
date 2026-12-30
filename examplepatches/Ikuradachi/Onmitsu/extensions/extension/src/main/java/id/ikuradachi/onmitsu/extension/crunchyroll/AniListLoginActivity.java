package id.ikuradachi.onmitsu.extension.crunchyroll;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/** Receives AniList's login redirect, and adds the AniList row to the Connected Apps screen. */
@SuppressWarnings("unused")
public final class AniListLoginActivity extends Activity {
    private static final String TAG = "OnmitsuAniList";
    private static final int ANILIST_BLUE = 0xFF02A9FF;

    private static WeakReference<View> row = new WeakReference<>(null);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AniListSyncHelper.finishLogin(getIntent().getData());
        finish();
    }

    /** Called when the Connected Apps screen is created; must never throw. */
    public static void addConnectedAppsRow(View screen) {
        try {
            Context context = screen.getContext();
            View list = find(screen, "connected_apps_recycler_view");
            ViewGroup parent = (ViewGroup) list.getParent();

            // The list fills the screen, so share its place instead of adding a view after it.
            LinearLayout column = new LinearLayout(context);
            column.setOrientation(LinearLayout.VERTICAL);
            View item = LayoutInflater.from(context)
                    .inflate(id(context, "layout_third_party_app_item", "layout"), column, false);
            ((TextView) find(item, "third_party_app_name")).setText("AniList");
            ((ImageView) find(item, "third_party_icon")).setImageBitmap(icon(context));

            int index = parent.indexOfChild(list);
            ViewGroup.LayoutParams place = list.getLayoutParams();
            parent.removeView(list);
            column.addView(item);
            column.addView(list, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            parent.addView(column, index, place);

            row = new WeakReference<>(item);
            refreshRow();
        } catch (Throwable t) {
            Log.w(TAG, "could not add the Connected Apps row", t);
        }
    }

    static void refreshRow() {
        View item = row.get();
        if (item == null) return;
        String user = AniListSyncHelper.user();
        boolean connected = user != null;
        Context context = item.getContext();
        ((TextView) find(item, "third_party_app_description")).setText(connected
                ? "Connected as " + user + ". Episodes sync at 80% watched or when marked as watched."
                : "Update your AniList progress as you watch. Sends series titles to AniList.");
        find(item, "third_party_connected_state").setVisibility(connected ? View.VISIBLE : View.GONE);
        TextView button = (TextView) find(item, "third_party_app_cta_button");
        button.setText(id(context, connected ? "connected_apps_disconnect" : "connected_apps_connect", "string"));
        button.setOnClickListener(view -> {
            if (connected) {
                AlertDialog dialog = new AlertDialog.Builder(context,
                        android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle("Disconnect AniList?")
                        .setMessage("Removes your AniList login and saved season matches from this device.")
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(id(context, "connected_apps_disconnect", "string"), (d, w) -> {
                            AniListSyncHelper.deleteAll();
                            refreshRow();
                        })
                        .show();
                for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE}) {
                    TextView action = dialog.getButton(which);
                    if (action != null) action.setTextColor(0xFFFF640A);
                }
            } else {
                AniListSyncHelper.startLogin(context);
            }
        });
    }

    private static Bitmap icon(Context context) {
        int size = Math.round(48 * context.getResources().getDisplayMetrics().density);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(ANILIST_BLUE);
        canvas.drawRoundRect(0, 0, size, size, size / 5f, size / 5f, paint);
        paint.setColor(Color.WHITE);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size / 2f);
        canvas.drawText("AL", size / 2f, size * 0.68f, paint);
        return bitmap;
    }

    private static View find(View root, String name) {
        return root.findViewById(id(root.getContext(), name, "id"));
    }

    private static int id(Context context, String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }
}
