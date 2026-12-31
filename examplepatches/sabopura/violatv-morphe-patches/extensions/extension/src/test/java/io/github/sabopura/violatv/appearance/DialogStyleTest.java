package io.github.sabopura.violatv.appearance;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.AlertDialog;
import android.app.Dialog;
import android.view.View;
import android.view.Window;
import android.widget.Button;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

public class DialogStyleTest {
    @Before public void start() { Switches.reset(); }
    @After public void end() { Switches.reset(); }

    @Test public void dialogsObserveTheirOwnDecorWhenCustomFontsAreOn() {
        Dialog dialog = mock(Dialog.class);
        Window window = mock(Window.class);
        View decor = mock(View.class);
        when(dialog.getWindow()).thenReturn(window);
        when(window.getDecorView()).thenReturn(decor);
        try (MockedStatic<CustomFonts> fonts = mockStatic(CustomFonts.class)) {
            DialogStyle.apply(dialog);
            fonts.verifyNoInteractions();
            Switches.set(Features.INTERFACE_CUSTOM_FONTS, true);
            DialogStyle.apply(dialog);
            fonts.verify(() -> CustomFonts.watch(decor));
        }
    }

    @Test public void applyingFontsLeavesTheDialogActionsAlone() {
        AlertDialog dialog = mock(AlertDialog.class);
        Button button = mock(Button.class);
        when(dialog.getButton(AlertDialog.BUTTON_POSITIVE)).thenReturn(button);
        Switches.set(Features.INTERFACE_CUSTOM_FONTS, true);
        DialogStyle.apply(null);
        DialogStyle.apply(dialog);
        verify(button, never()).setBackground(any());
        verify(button, never()).setOnClickListener(any());
    }

    @Test public void aMissingDecorOnlyDisablesCustomFonts() {
        Switches.set(Features.INTERFACE_CUSTOM_FONTS, true);
        AlertDialog dialog = mock(AlertDialog.class);
        IllegalStateException window = new IllegalStateException("no decor");
        when(dialog.getWindow()).thenThrow(window);
        try (MockedStatic<Guard> guard = mockStatic(Guard.class)) {
            DialogStyle.apply(dialog);
            guard.verify(() -> Guard.failed(Features.INTERFACE_CUSTOM_FONTS, window));
            verify(dialog, never()).dismiss();
        }
    }
}
