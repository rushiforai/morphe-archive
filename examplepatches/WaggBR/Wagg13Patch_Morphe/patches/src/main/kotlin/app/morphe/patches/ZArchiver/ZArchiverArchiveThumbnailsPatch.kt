package app.morphe.patches.zarchiver

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 1.0.10 (versionCode 101035), NÃO TESTADO em aparelho.
//
// "Mostrar miniaturas de imagens dentro de arquivos" (iFMShowArchiveThumb) vem desligada na tela de
// ajustes com o aviso "For Donate/Pro version users only". Só a TELA bloqueia: o código (s0.b.m) lê a
// preferência com getBoolean sem nenhuma checagem de Pro, e o resto da lógica de miniaturas já está no
// app. Então basta liberar a chave em res/xml/pref_fm.xml e voltar o resumo ao texto normal.
// ============================================================================

private const val ARCHIVE_THUMBNAILS_KEY = "iFMShowArchiveThumb"
private const val ARCHIVE_THUMBNAILS_SUMMARY = "@string/OPT_ARCHIVE_IMG_THUMB_SETUP"

@Suppress("unused")
val zarchiverArchiveThumbnailsPatch = resourcePatch(
    name = "Unlock archive thumbnails",
    description = "Enables the option to show image thumbnails inside archives.",
    default = true,
) {
    compatibleWith(ZArchiverCompatibility.ZARCHIVER)

    execute {
        document("res/xml/pref_fm.xml").use { doc ->
            val all = doc.getElementsByTagName("*")
            val preference = (0 until all.length)
                .map { all.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == ARCHIVE_THUMBNAILS_KEY }
                ?: throw PatchException("ZArchiver: preferência '$ARCHIVE_THUMBNAILS_KEY' não encontrada em pref_fm.xml (versão diferente da 1.0.10?)")
            preference.removeAttribute("android:enabled")
            preference.setAttribute("android:summary", ARCHIVE_THUMBNAILS_SUMMARY)
        }
    }
}
