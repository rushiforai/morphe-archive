/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.entity;

import android.content.Context;
import android.view.ViewGroup;
import android.view.ViewGroup.MarginLayoutParams;
import android.widget.FrameLayout;

import app.morphe.extension.shared.Logger;
import com.instagram.igds.components.button.IgdsButton;

public class InstagramButton extends FrameLayout {
    private final IgdsButton igdsButton;

    public InstagramButton(Context context) {
        super(context);
        this.igdsButton = new IgdsButton(context);
    }

    public IgdsButton getIgdsButton() {
        return this.igdsButton;
    }

    public void setText(String text) {
        this.igdsButton.setText(text);
    }

    public void setOnClickListener(Runnable action) {
        this.igdsButton.setOnClickListener(v -> {
            try {
                action.run();
            } catch (Exception ex) {
                Logger.printException(() -> "Button click failed: ", ex);
            }
        });
    }

    public void setStyleObject(Object style) {
        // Replaced at patch time with concrete IgdsButton.setStyle(...) call.
    }

    public void setStyle(InstagramButtonStyleEnum style) {
        try {
            String styleName = style.name;
            Entity entity = new Entity();
            Class<?> styleClass = Class.forName("styleClass");
            Object buttonStyle = entity.getMethod(styleClass, "valueOf", styleName);
            setStyleObject(buttonStyle);
        } catch (Exception ex) {
            Logger.printException(() -> "Button setStyle failed: ", ex);
        }
    }

    public void setMargins(int left, int top, int right, int bottom) {
        MarginLayoutParams params = new MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(left, top, right, bottom);
        this.igdsButton.setLayoutParams(params);
    }
}
