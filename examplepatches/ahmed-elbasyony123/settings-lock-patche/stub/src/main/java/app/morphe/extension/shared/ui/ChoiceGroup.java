package app.morphe.extension.shared.ui;

import android.content.Context;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ChoiceGroup<T> {
    public static <T> ChoiceGroup<T> list(Context context) {
        return new ChoiceGroup<>();
    }

    public void setOnPicked(Consumer<T> onPicked) {
    }

    public View getView() {
        return null;
    }

    public void setOptions(List<? extends T> newOptions, Function<? super T, ? extends CharSequence> label) {
    }

    public void setChecked(@Nullable T option) {
    }

    public T getChecked() {
        return null;
    }
}
