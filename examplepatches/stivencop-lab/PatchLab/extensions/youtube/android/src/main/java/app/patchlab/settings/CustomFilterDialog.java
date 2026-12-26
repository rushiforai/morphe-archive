package app.patchlab.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.EditText;

/**
 * Custom Litho component filter editor dialog (preserves legacy PatchLab API).
 */
public final class CustomFilterDialog {
    private CustomFilterDialog() {}

    public static void show(Context ctx) {
        if (ctx == null) return;
        final EditText input = new EditText(ctx);
        input.setHint(PatchLabPrefs.tr(
                "Ruta o texto del componente (uno por línea)",
                "Component path or text (one per line)"));
        input.setMinLines(4);
        input.setText(PatchLabPrefs.getString("custom_filters", ""));
        new AlertDialog.Builder(ctx)
                .setTitle(PatchLabPrefs.tr("Filtros personalizados", "Custom filters"))
                .setMessage(PatchLabPrefs.tr(
                        "Escribe un filtro por línea. Los componentes Litho cuya ruta contenga ese texto se ocultarán.",
                        "Enter one filter per line. Litho components whose path contains that text will be hidden."))
                .setView(input)
                .setPositiveButton(PatchLabPrefs.tr("Guardar", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        PatchLabPrefs.setCustomFilters(input.getText().toString());
                    }
                })
                .setNegativeButton(PatchLabPrefs.tr("Cancelar", "Cancel"), null)
                .show();
    }
}
