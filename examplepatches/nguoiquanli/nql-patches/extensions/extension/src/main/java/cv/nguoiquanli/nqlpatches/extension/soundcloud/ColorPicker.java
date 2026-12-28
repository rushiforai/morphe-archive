package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.Locale;

final class ColorPicker extends ScrollView {
    private final float[] hsv = new float[3];
    private final TextView preview;
    private final EditText hex;
    private final Plane plane, hue;
    private final boolean accent, vi;
    private final int[] colors;
    private final String[] names;
    private boolean updating;
    int choice;

    ColorPicker(Context c, int saved, int[] colors, String[] names, boolean accent, int ink, boolean vi) {
        super(c);
        this.colors = colors;
        this.names = names;
        this.accent = accent;
        this.vi = vi;
        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20),dp(10),dp(20),0);
        addView(body);
        preview = new TextView(c);
        preview.setGravity(Gravity.CENTER);
        preview.setTextSize(16);
        body.addView(preview,-1,dp(52));
        HorizontalScrollView presets = new HorizontalScrollView(c);
        LinearLayout chips = new LinearLayout(c);
        presets.setFillViewport(true);
        chips.setGravity(Gravity.CENTER);
        presets.addView(chips);
        body.addView(presets,-1,dp(56));
        for (int i=0;i<colors.length;i++) {
            int value = colors[i];
            TextView chip = new TextView(c);
            chip.setContentDescription(names[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextColor(ink);
            if (value==0) { chip.setForegroundGravity(Gravity.CENTER); chip.setForeground(resetIcon(c,contrast(resolve(value)))); }
            else if (value==1) chip.setText("M");
            chip.setTextSize(19);
            GradientDrawable dot = new GradientDrawable();
            dot.setShape(GradientDrawable.OVAL);
            dot.setColor(resolve(value));
            dot.setStroke(dp(1),0xff888888);
            chip.setBackground(dot);
            chip.setTextColor(contrast(resolve(value)));
            chip.setOnClickListener(v -> select(value,true));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36),dp(36));
            lp.setMargins(dp(5),dp(10),dp(5),dp(10));
            chips.addView(chip,lp);
        }
        plane = new Plane(c,false);
        hue = new Plane(c,true);
        body.addView(plane,-1,dp(164));
        body.addView(hue,-1,dp(46));
        hex = new EditText(c);
        hex.setHint("#RRGGBB");
        hex.setSingleLine();
        hex.setTextColor(ink);
        hex.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        body.addView(hex,-1,-2);
        hex.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int d) {}
            public void onTextChanged(CharSequence s,int a,int b,int d) {}
            public void afterTextChanged(android.text.Editable s) {
                if (updating) return;
                String value = s.toString().trim();
                if (value.matches("#?[0-9a-fA-F]{6}"))
                    select(Color.parseColor(value.startsWith("#") ? value : "#"+value),false);
            }
        });
        select(saved,true);
    }

    static android.graphics.drawable.Drawable resetIcon(Context c, int color) {
        int size = Math.round(24*c.getResources().getDisplayMetrics().density);
        Bitmap b = Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        canvas.scale(size/24f,size/24f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        p.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawArc(5,5,19,19,213,237,false,p);
        p.setStyle(Paint.Style.FILL);
        Path arrow = new Path();
        arrow.moveTo(3.3f,4.2f); arrow.lineTo(3.3f,11.4f); arrow.lineTo(10.5f,11.4f); arrow.close();
        canvas.drawPath(arrow,p);
        return new android.graphics.drawable.BitmapDrawable(c.getResources(),b);
    }
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private int resolve(int value) {
        if (value==1 && android.os.Build.VERSION.SDK_INT>=31)
            return getContext().getColor(android.R.color.system_accent1_500);
        return value==0 ? (accent ? 0xffff5500 : 0xff171717) : value;
    }
    private int contrast(int color) { return Color.luminance(color)>.18f ? Color.BLACK : Color.WHITE; }
    private void select(int value, boolean write) {
        choice = value;
        Color.colorToHSV(resolve(value),hsv);
        render(write);
    }
    private void render(boolean write) {
        int color = resolve(choice);
        String code = String.format(Locale.ROOT,"#%06X",color&0xffffff);
        String label = names[names.length-1];
        for (int i=0;i<colors.length;i++) if (choice==colors[i]) label=names[i];
        preview.setText(label+"  "+code);
        preview.setTextColor(contrast(color));
        GradientDrawable sample = new GradientDrawable();
        sample.setCornerRadius(dp(12));
        sample.setColor(color);
        preview.setBackground(sample);
        if (write) {
            updating=true;
            hex.setText(code);
            hex.setSelection(code.length());
            updating=false;
        }
        plane.invalidate();
        hue.invalidate();
    }
    boolean validateColor() {
        if (!hex.getText().toString().trim().matches("#?[0-9a-fA-F]{6}")) {
            hex.setError("#RRGGBB");
            return false;
        }
        if (!accent && Color.luminance(resolve(choice))>.18f) {
            hex.setError(vi ? "Chọn màu tối hơn" : "Choose a darker color");
            return false;
        }
        return true;
    }

    private final class Plane extends View {
        final boolean rainbow;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Plane(Context c, boolean rainbow) {
            super(c);
            this.rainbow=rainbow;
            setContentDescription(rainbow ? (vi?"Sắc màu":"Hue") :
                    (vi?"Độ bão hòa và độ sáng":"Saturation and brightness"));
        }
        protected void onDraw(Canvas canvas) {
            float w=getWidth(), h=getHeight(), pad=dp(9);
            if (w<=2*pad || h<=2*pad) return;
            float x=pad+(w-2*pad)*(rainbow?hsv[0]/360f:hsv[1]);
            float y=rainbow?h/2:pad+(h-2*pad)*(1-hsv[2]);
            paint.setStyle(Paint.Style.FILL);
            Shader.TileMode clamp=Shader.TileMode.CLAMP;
            if (rainbow) {
                paint.setShader(new LinearGradient(pad,0,w-pad,0,new int[]{
                    Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED},null,clamp));
            } else {
                paint.setShader(new LinearGradient(pad,0,w-pad,0,Color.WHITE,
                        Color.HSVToColor(new float[]{hsv[0],1,1}),clamp));
                canvas.drawRect(pad,pad,w-pad,h-pad,paint);
                paint.setShader(new LinearGradient(0,pad,0,h-pad,Color.TRANSPARENT,Color.BLACK,clamp));
            }
            canvas.drawRect(pad,pad,w-pad,h-pad,paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(4));
            paint.setColor(Color.BLACK);
            canvas.drawCircle(x,y,dp(7),paint);
            paint.setStrokeWidth(dp(2));
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x,y,dp(7),paint);
        }
        public boolean onTouchEvent(MotionEvent e) {
            int action=e.getActionMasked();
            getParent().requestDisallowInterceptTouchEvent(action!=MotionEvent.ACTION_UP && action!=MotionEvent.ACTION_CANCEL);
            if (action==MotionEvent.ACTION_CANCEL) return true;
            float pad=dp(9);
            float x=Math.max(0,Math.min(1,(e.getX()-pad)/(getWidth()-pad*2)));
            if (rainbow) hsv[0]=x*359.99f;
            else {
                hsv[1]=x;
                hsv[2]=1-Math.max(0,Math.min(1,(e.getY()-pad)/(getHeight()-pad*2)));
            }
            choice=Color.HSVToColor(hsv);
            render(true);
            return true;
        }
    }
}
