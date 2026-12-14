package dev.utaa.linimal.extension.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

/** 更新案内専用のフローティングウィンドウ。背後の LINE の画面は変更しません。 */
public final class LinimalUpdateActivity extends LinimalTutorialActivity {
    private boolean startedOutside;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isFinishing()) {
            return;
        }
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.CENTER);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.45f);
        // 親の再計測でも幅が変わらないように、表示可能なウィンドウに対して幅を指定します。
        int available = getWindowManager().getCurrentWindowMetrics().getBounds().width();
        int width = Math.min(Math.round(420 * getResources().getDisplayMetrics().density),
                Math.round(available * 0.9f));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        // 標準の外側タップによる finish では確認済みバージョンが保存されません。
        setFinishOnTouchOutside(false);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        View decor = getWindow().getDecorView();
        boolean outside = event.getX() < 0 || event.getX() >= decor.getWidth()
                || event.getY() < 0 || event.getY() >= decor.getHeight();
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            startedOutside = outside;
        }
        if (action == MotionEvent.ACTION_OUTSIDE || (action == MotionEvent.ACTION_UP && startedOutside && outside)) {
            startedOutside = false;
            handleBack();
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            startedOutside = false;
        }
        if (startedOutside) {
            return true;
        }
        return super.onTouchEvent(event);
    }

    /** 内容が少ないときは自然な高さで、長文や横画面では重み付きの本文だけを縮めます。 */
    static final class Panel extends LinearLayout {
        Panel(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            if (MeasureSpec.getMode(heightSpec) == MeasureSpec.AT_MOST) {
                int height = Math.round(MeasureSpec.getSize(heightSpec) * 0.85f);
                heightSpec = MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST);
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }
}
