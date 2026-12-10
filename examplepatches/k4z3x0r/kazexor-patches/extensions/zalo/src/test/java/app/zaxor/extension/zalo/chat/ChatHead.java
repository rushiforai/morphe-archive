package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** A drawing child with the same class-name suffix the Zalo host check expects. */
public final class ChatHead extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ChatHead(Context context) {
        super(context);
        paint.setColor(0xff3355aa);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float radius = Math.min(getWidth(), getHeight()) / 2.0f;
        canvas.drawCircle(getWidth() / 2.0f, getHeight() / 2.0f, radius, paint);
    }
}
