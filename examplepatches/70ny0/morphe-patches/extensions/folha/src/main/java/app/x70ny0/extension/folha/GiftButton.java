package app.x70ny0.extension.folha;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.lang.reflect.Field;

/** Removes the print-edition gift action, which needs a server gift entitlement. */
@SuppressWarnings("unused")
public final class GiftButton {
    private GiftButton() {}

    public static void hide(Object toolbar) {
        if (toolbar == null) return;
        try {
            Field bindingField = toolbar.getClass().getDeclaredField("binding");
            bindingField.setAccessible(true);
            Object binding = bindingField.get(toolbar);
            if (binding == null) return;

            View gift = (View) binding.getClass().getField("annotationGift").get(binding);
            if (gift != null) gift.setVisibility(View.GONE);

            Context context = ((View) toolbar).getContext();
            int width = Math.round(90f * context.getResources().getDisplayMetrics().density);

            Field widthField = toolbar.getClass().getDeclaredField("toolbarFullWidth");
            widthField.setAccessible(true);
            widthField.setInt(toolbar, width);

            Object shadow = binding.getClass().getField("toolbarShadow").get(binding);
            if (shadow instanceof View) {
                View shadowView = (View) shadow;
                ViewGroup.LayoutParams params = shadowView.getLayoutParams();
                if (params != null) {
                    params.width = width;
                    shadowView.setLayoutParams(params);
                }
            }
        } catch (Throwable ignored) {}
    }
}
