package app.fxaccent.patches.firefox.accent

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.smali.LexerErrorInterface
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.StringReader

/**
 * The code this patch adds to Firefox, as a class merged into the app (a Morphe extension).
 * It is written in smali and compiled to DEX when the patch runs, so the patches need no Android SDK.
 *
 * `app.fxaccent.FxColors`:
 * - `enabled()`: whether system colors are on: Android 12+ and the setting in Settings > Customize
 *   (default on). Read once per process: a change applies after Firefox restarts.
 * - `install(Application)`: called first in `FenixApplication.onCreate()`. If system colors are on, loads
 *   [SystemColorTable] (the colors resources of Firefox as references to system colors) as a
 *   [android.content.res.loader.ResourcesLoader] and adds it to the resources of the application and of
 *   every activity, before the activity is created. The colors of the APK are the static ones, so with
 *   the setting off, or if anything fails here, Firefox shows those.
 * - `palette(Context)`: a hash of the system colors. The one of the first activity is kept; when the main
 *   activity resumes with other ones (a palette change recreates it), `app.fxaccent.FxPrompt` shows
 *   Firefox's snackbar "System colors changed / Restart", once per change.
 *
 * The palette picked in Settings > Customize > Colors, if any, is the Java part (extensions/accent):
 * `app.fxaccent.FxPalette` writes its colors into the copy of the table and gives them to `fxSystemColor`
 * (the Compose colors), and `app.fxaccent.PaletteActivity` is the picker.
 *
 * `app.fxaccent.RestartActivity`, in its own process: stops the processes of Firefox and starts it again,
 * the way ProcessPhoenix does. Started by the "Apply system colors" button: the colors of the Compose UI
 * are read once, when Firefox starts, so a new setting or system palette applies after a restart.
 */
internal object RuntimeExtension {
    const val CLASS = "Lapp/fxaccent/FxColors;"
    const val ENABLED = "$CLASS->enabled()Z"
    const val INSTALL = "$CLASS->install(Landroid/app/Application;)V"

    /** Key of the setting, in the default shared preferences that the preference screens persist to. */
    const val PREFERENCE_KEY = "pref_key_fxaccent_system_colors"

    /** Path of the table in the APK. */
    const val TABLE_ASSET = "fxaccent/system-colors.arsc"

    const val RESTART_ACTIVITY = "app.fxaccent.RestartActivity"

    /** The Java part (extensions/accent): the palette picked in Settings > Customize > Colors. */
    const val PALETTE_CLASS = "Lapp/fxaccent/FxPalette;"
    const val PALETTE_COLOR = "$PALETTE_CLASS->color(I)I"
    const val PALETTE_ACTIVITY = "app.fxaccent.PaletteActivity"

    /** Names of the strings of the popup offering a restart after the system colors change. */
    const val PROMPT_MESSAGE = "fxaccent_palette_changed"
    const val PROMPT_ACTION = "fxaccent_restart"

    /** The dialog that asks before a restart (Java, extensions/accent), and the names of its strings. */
    const val CONFIRM_ACTIVITY = "app.fxaccent.RestartConfirmActivity"
    const val CONFIRM_TITLE = "fxaccent_restart_confirm_title"
    const val CONFIRM_MESSAGE = "fxaccent_restart_confirm_message"
    const val CONFIRM_CANCEL = "fxaccent_restart_confirm_cancel"

    /** Firefox's own snackbar, the one of "Tab closed / Undo". The patch adds [SNACKBAR_SHOW] to it. */
    const val SNACKBAR_CLASS = "Lorg/mozilla/fenix/snackbar/FenixSnackbarDelegate;"
    const val SNACKBAR_SHOW =
        "$SNACKBAR_CLASS->fxShow(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function1;)V"

    private val PROMPT_SOURCE = """
        .class public final Lapp/fxaccent/FxPrompt;
        .super Ljava/lang/Object;
        .implements Ljava/lang/Runnable;
        .implements Lkotlin/jvm/functions/Function1;

        .field private final activity:Landroid/app/Activity;

        # The changed colors of the first check: shown only if a second check finds them again.
        .field private pending:I

        .method public constructor <init>(Landroid/app/Activity;)V
            .registers 2
            invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
            iput-object p1, p0, Lapp/fxaccent/FxPrompt;->activity:Landroid/app/Activity;
            return-void
        .end method

        # Shows the popup if the system colors changed since Firefox started and it was not shown for them.
        .method public run()V
            .registers 8
            :try_start
            iget-object v0, p0, Lapp/fxaccent/FxPrompt;->activity:Landroid/app/Activity;
            invoke-virtual { v0 }, Landroid/app/Activity;->isFinishing()Z
            move-result v1
            if-nez v1, :done
            invoke-virtual { v0 }, Landroid/app/Activity;->isDestroyed()Z
            move-result v1
            if-nez v1, :done
            # The setting as it is now: it may have been turned off since Firefox started.
            invoke-static { v0 }, Lapp/fxaccent/FxColors;->read(Landroid/content/Context;)I
            move-result v1
            const/4 v2, 0x1
            if-ne v1, v2, :done
            invoke-static { v0 }, Lapp/fxaccent/FxColors;->palette(Landroid/content/Context;)I
            move-result v1
            if-eqz v1, :done
            sget v2, Lapp/fxaccent/FxColors;->startup:I
            if-eqz v2, :done
            if-ne v1, v2, :changed
            # Back to the colors Firefox started with: a later change is new again, even to colors shown before.
            const/4 v2, 0x0
            sput v2, Lapp/fxaccent/FxColors;->shown:I
            goto :done
            :changed
            sget v2, Lapp/fxaccent/FxColors;->shown:I
            if-eq v1, v2, :done
            # While the system swaps its color overlays, the colors can briefly be neither the old nor
            # the new ones: check again a moment later, and show the popup only for colors that stay.
            # A palette picked in Settings with its own seed color does not change with the system.
            invoke-static { }, $PALETTE_CLASS->followsSystem()Z
            move-result v2
            if-eqz v2, :done
            iget v2, p0, Lapp/fxaccent/FxPrompt;->pending:I
            if-eq v1, v2, :settled
            iput v1, p0, Lapp/fxaccent/FxPrompt;->pending:I
            invoke-virtual { v0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v2
            invoke-virtual { v2 }, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v2
            const-wide/16 v3, 0x5dc
            invoke-virtual { v2, p0, v3, v4 }, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
            goto :done
            :settled
            sput v1, Lapp/fxaccent/FxColors;->shown:I

            # Above the toolbar of a page, like "Tab closed"; else at the bottom of the window.
            invoke-virtual { v0 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object v1
            invoke-virtual { v0 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v2
            const-string v3, "dynamicSnackbarContainer"
            const-string v4, "id"
            invoke-virtual { v1, v3, v4, v2 }, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
            move-result v3
            if-eqz v3, :content
            invoke-virtual { v0, v3 }, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v4
            if-eqz v4, :content
            invoke-virtual { v4 }, Landroid/view/View;->isShown()Z
            move-result v5
            if-nez v5, :anchored
            :content
            const v3, 0x01020002
            invoke-virtual { v0, v3 }, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v4
            if-eqz v4, :done
            :anchored
            const-string v5, "string"
            const-string v3, "$PROMPT_MESSAGE"
            invoke-virtual { v1, v3, v5, v2 }, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
            move-result v3
            invoke-virtual { v1, v3 }, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;
            move-result-object v3
            const-string v6, "$PROMPT_ACTION"
            invoke-virtual { v1, v6, v5, v2 }, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
            move-result v6
            invoke-virtual { v1, v6 }, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;
            move-result-object v6
            invoke-static { v4, v3, v6, p0 }, $SNACKBAR_SHOW
            :try_end
            .catchall { :try_start .. :try_end } :failed
            :done
            return-void
            :failed
            move-exception v0
            const-string v1, "FxAccent"
            const-string v2, "Cannot show the restart popup"
            invoke-static { v1, v2, v0 }, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
        .end method

        # The restart button: the same restart as the "Apply system colors" setting.
        .method public invoke(Ljava/lang/Object;)Ljava/lang/Object;
            .registers 5
            :try_start
            iget-object v0, p0, Lapp/fxaccent/FxPrompt;->activity:Landroid/app/Activity;
            new-instance v1, Landroid/content/Intent;
            invoke-direct { v1 }, Landroid/content/Intent;-><init>()V
            const-string v2, "$RESTART_ACTIVITY"
            invoke-virtual { v1, v0, v2 }, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;
            invoke-virtual { v0, v1 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
            :try_end
            .catchall { :try_start .. :try_end } :failed
            :done
            const/4 v0, 0x0
            return-object v0
            :failed
            move-exception v0
            const-string v1, "FxAccent"
            const-string v2, "Cannot restart Firefox"
            invoke-static { v1, v2, v0 }, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            goto :done
        .end method
    """.trimIndent()

    private val RESTART_SOURCE = """
        .class public final Lapp/fxaccent/RestartActivity;
        .super Landroid/app/Activity;

        .method public constructor <init>()V
            .registers 1
            invoke-direct { p0 }, Landroid/app/Activity;-><init>()V
            return-void
        .end method

        .method protected onCreate(Landroid/os/Bundle;)V
            .registers 7
            invoke-super { p0, p1 }, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
            :try_start
            invoke-virtual { p0 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v0
            # Stop every other process of Firefox: the main one and the Gecko ones.
            invoke-static { }, Landroid/os/Process;->myPid()I
            move-result v4
            const-string v1, "activity"
            invoke-virtual { p0, v1 }, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, Landroid/app/ActivityManager;
            invoke-virtual { v1 }, Landroid/app/ActivityManager;->getRunningAppProcesses()Ljava/util/List;
            move-result-object v1
            if-eqz v1, :start
            invoke-interface { v1 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
            move-result-object v1
            :next
            invoke-interface { v1 }, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :start
            invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Landroid/app/ActivityManager${'$'}RunningAppProcessInfo;
            iget v3, v2, Landroid/app/ActivityManager${'$'}RunningAppProcessInfo;->pid:I
            if-eq v3, v4, :next
            invoke-static { v3 }, Landroid/os/Process;->killProcess(I)V
            goto :next
            :start
            invoke-virtual { p0 }, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
            move-result-object v1
            invoke-virtual { v1, v0 }, Landroid/content/pm/PackageManager;->getLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;
            move-result-object v1
            if-eqz v1, :end
            # FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK
            const v2, 0x10008000
            invoke-virtual { v1, v2 }, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
            invoke-virtual { p0, v1 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
            :try_end
            .catchall { :try_start .. :try_end } :failed
            :end
            invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
            invoke-static { }, Ljava/lang/Runtime;->getRuntime()Ljava/lang/Runtime;
            move-result-object v0
            const/4 v1, 0x0
            invoke-virtual { v0, v1 }, Ljava/lang/Runtime;->exit(I)V
            return-void
            :failed
            move-exception v0
            const-string v1, "FxAccent"
            const-string v2, "Cannot restart Firefox"
            invoke-static { v1, v2, v0 }, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            goto :end
        .end method
    """.trimIndent()

    private val SOURCE = """
        .class public final Lapp/fxaccent/FxColors;
        .super Ljava/lang/Object;
        .implements Landroid/app/Application${'$'}ActivityLifecycleCallbacks;

        # 0: not read yet, 1: on, 2: off.
        .field private static state:I

        .field private static loader:Landroid/content/res/loader/ResourcesLoader;

        # Hash of the system colors when the first activity was created, and the last one the popup was shown for.
        .field public static startup:I
        .field public static shown:I

        .method public constructor <init>()V
            .registers 1
            invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
            return-void
        .end method

        .method public static enabled()Z
            .registers 2
            sget v0, Lapp/fxaccent/FxColors;->state:I
            if-nez v0, :known
            invoke-static { }, Lapp/fxaccent/FxColors;->application()Landroid/content/Context;
            move-result-object v1
            if-nez v1, :read
            # No application yet: nothing to read the setting from, and nothing reads colors this early.
            const/4 v0, 0x1
            return v0
            :read
            invoke-static { v1 }, Lapp/fxaccent/FxColors;->read(Landroid/content/Context;)I
            move-result v0
            sput v0, Lapp/fxaccent/FxColors;->state:I
            :known
            const/4 v1, 0x1
            if-ne v0, v1, :off
            return v1
            :off
            const/4 v0, 0x0
            return v0
        .end method

        # The default shared preferences, which the preference screens persist to.
        .method private static preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
            .registers 3
            new-instance v0, Ljava/lang/StringBuilder;
            invoke-direct { v0 }, Ljava/lang/StringBuilder;-><init>()V
            invoke-virtual { p0 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v1
            invoke-virtual { v0, v1 }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v1, "_preferences"
            invoke-virtual { v0, v1 }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual { v0 }, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v0
            const/4 v1, 0x0
            invoke-virtual { p0, v0, v1 }, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            return-object v0
        .end method

        .method public static read(Landroid/content/Context;)I
            .registers 4
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1f
            if-lt v0, v1, :off
            :try_start
            invoke-static { p0 }, Lapp/fxaccent/FxColors;->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
            move-result-object v0
            const-string v1, "$PREFERENCE_KEY"
            const/4 v2, 0x1
            invoke-interface { v0, v1, v2 }, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
            move-result v0
            :try_end
            .catchall { :try_start .. :try_end } :failed
            if-eqz v0, :off
            const/4 v0, 0x1
            return v0
            :off
            const/4 v0, 0x2
            return v0
            :failed
            move-exception v0
            const/4 v0, 0x1
            return v0
        .end method

        .method private static application()Landroid/content/Context;
            .registers 4
            :try_start
            const-string v0, "android.app.ActivityThread"
            invoke-static { v0 }, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;
            move-result-object v0
            const-string v1, "currentApplication"
            const/4 v2, 0x0
            new-array v3, v2, [Ljava/lang/Class;
            invoke-virtual { v0, v1, v3 }, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;
            move-result-object v0
            const/4 v1, 0x0
            new-array v3, v2, [Ljava/lang/Object;
            invoke-virtual { v0, v1, v3 }, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Landroid/content/Context;
            return-object v0
            :try_end
            .catchall { :try_start .. :try_end } :failed
            :failed
            move-exception v0
            const/4 v0, 0x0
            return-object v0
        .end method

        # A hash of the system colors this patch uses, 0 if unknown. The night mode does not change it: these
        # colors have no night variants, and the surface tokens are explicit light and dark colors.
        .method public static palette(Landroid/content/Context;)I
            .registers 6
            :try_start
            invoke-virtual { p0 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object v0
            const/16 v1, 0x11
            # Android 16+ makes the tonal palettes (system_accent1_*...) and the fixed colors of the light
            # and dark themes differ: there only the explicit light and dark Material colors count
            # (system_primary_container_light .. system_palette_key_color_neutral_variant_dark).
            sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v3, 0x24
            if-lt v2, v3, :palettes
            const v2, 0x0106005e
            const v3, 0x010600b4
            invoke-static { v0, v1, v2, v3 }, Lapp/fxaccent/FxColors;->hash(Landroid/content/res/Resources;III)I
            move-result v1
            goto :hashed
            :palettes
            # system_neutral1_0 .. system_neutral1_1000
            const v2, 0x0106001d
            const v3, 0x0106002a
            invoke-static { v0, v1, v2, v3 }, Lapp/fxaccent/FxColors;->hash(Landroid/content/res/Resources;III)I
            move-result v1
            # system_accent1_0 .. system_accent1_1000
            const v2, 0x01060037
            const v3, 0x01060044
            invoke-static { v0, v1, v2, v3 }, Lapp/fxaccent/FxColors;->hash(Landroid/content/res/Resources;III)I
            move-result v1
            # The Material surface colors, public since Android 14 (used on Android 16+).
            sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v3, 0x22
            if-lt v2, v3, :hashed
            const v2, 0x0106006a
            const v3, 0x01060075
            invoke-static { v0, v1, v2, v3 }, Lapp/fxaccent/FxColors;->hash(Landroid/content/res/Resources;III)I
            move-result v1
            const v2, 0x01060095
            const v3, 0x010600a0
            invoke-static { v0, v1, v2, v3 }, Lapp/fxaccent/FxColors;->hash(Landroid/content/res/Resources;III)I
            move-result v1
            :hashed
            :try_end
            .catchall { :try_start .. :try_end } :failed
            if-nez v1, :known
            const/4 v1, 0x1
            :known
            return v1
            :failed
            move-exception v0
            const/4 v0, 0x0
            return v0
        .end method

        # Adds the colors of the ids from [p2] to [p3] (excluded) to the hash [p1].
        .method private static hash(Landroid/content/res/Resources;III)I
            .registers 7
            :next
            if-ge p2, p3, :done
            mul-int/lit8 p1, p1, 0x1f
            const/4 v0, 0x0
            invoke-virtual { p0, p2, v0 }, Landroid/content/res/Resources;->getColor(ILandroid/content/res/Resources${'$'}Theme;)I
            move-result v0
            add-int/2addr p1, v0
            add-int/lit8 p2, p2, 0x1
            goto :next
            :done
            return p1
        .end method

        .method public static install(Landroid/app/Application;)V
            .registers 4
            :try_start
            invoke-static { p0 }, Lapp/fxaccent/FxColors;->read(Landroid/content/Context;)I
            move-result v0
            sput v0, Lapp/fxaccent/FxColors;->state:I
            const/4 v1, 0x1
            if-ne v0, v1, :done
            # Only the main process shows UI. The others (Gecko content, crash reporter, restart) would
            # only race to write the same file.
            invoke-static { }, Landroid/app/Application;->getProcessName()Ljava/lang/String;
            move-result-object v0
            invoke-virtual { p0 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
            move-result-object v1
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-static { p0 }, Lapp/fxaccent/FxColors;->createLoader(Landroid/content/Context;)Landroid/content/res/loader/ResourcesLoader;
            move-result-object v0
            sput-object v0, Lapp/fxaccent/FxColors;->loader:Landroid/content/res/loader/ResourcesLoader;
            invoke-virtual { p0 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object v0
            invoke-static { v0 }, Lapp/fxaccent/FxColors;->attach(Landroid/content/res/Resources;)V
            new-instance v0, Lapp/fxaccent/FxColors;
            invoke-direct { v0 }, Lapp/fxaccent/FxColors;-><init>()V
            invoke-virtual { p0, v0 }, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application${'$'}ActivityLifecycleCallbacks;)V
            :try_end
            .catchall { :try_start .. :try_end } :failed
            :done
            return-void
            :failed
            move-exception v0
            # The views keep the static colors, the Compose colors still follow the system.
            const/4 v1, 0x0
            sput-object v1, Lapp/fxaccent/FxColors;->loader:Landroid/content/res/loader/ResourcesLoader;
            const-string v1, "FxAccent"
            const-string v2, "Cannot use system colors"
            invoke-static { v1, v2, v0 }, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
        .end method

        .method private static createLoader(Landroid/content/Context;)Landroid/content/res/loader/ResourcesLoader;
            .registers 7
            # ResourcesProvider.loadFromTable needs a file, and assets are compressed: copied out, with the
            # colors of the palette picked in Settings if there is one.
            const-string v1, "$TABLE_ASSET"
            const-string v2, "fxaccent-system-colors.arsc"
            invoke-static { p0, v1, v2 }, $PALETTE_CLASS->table(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;
            move-result-object v0
            # MODE_READ_ONLY
            const/high16 v1, 0x10000000
            invoke-static { v0, v1 }, Landroid/os/ParcelFileDescriptor;->open(Ljava/io/File;I)Landroid/os/ParcelFileDescriptor;
            move-result-object v0
            const/4 v1, 0x0
            invoke-static { v0, v1 }, Landroid/content/res/loader/ResourcesProvider;->loadFromTable(Landroid/os/ParcelFileDescriptor;Landroid/content/res/loader/AssetsProvider;)Landroid/content/res/loader/ResourcesProvider;
            move-result-object v1
            new-instance v0, Landroid/content/res/loader/ResourcesLoader;
            invoke-direct { v0 }, Landroid/content/res/loader/ResourcesLoader;-><init>()V
            invoke-virtual { v0, v1 }, Landroid/content/res/loader/ResourcesLoader;->addProvider(Landroid/content/res/loader/ResourcesProvider;)V
            return-object v0
        .end method

        .method private static attach(Landroid/content/res/Resources;)V
            .registers 4
            sget-object v0, Lapp/fxaccent/FxColors;->loader:Landroid/content/res/loader/ResourcesLoader;
            if-eqz v0, :done
            if-eqz p0, :done
            # Resources.getLoaders() is a hidden API. addLoaders ignores a loader the Resources already has.
            const/4 v1, 0x1
            new-array v1, v1, [Landroid/content/res/loader/ResourcesLoader;
            const/4 v2, 0x0
            aput-object v0, v1, v2
            invoke-virtual { p0, v1 }, Landroid/content/res/Resources;->addLoaders([Landroid/content/res/loader/ResourcesLoader;)V
            :done
            return-void
        .end method

        .method public onActivityPreCreated(Landroid/app/Activity;Landroid/os/Bundle;)V
            .registers 5
            :try_start
            invoke-virtual { p1 }, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;
            move-result-object v0
            invoke-static { v0 }, Lapp/fxaccent/FxColors;->attach(Landroid/content/res/Resources;)V
            # The system colors Firefox starts with: its first activity reads them.
            sget v0, Lapp/fxaccent/FxColors;->startup:I
            if-nez v0, :try_end
            invoke-static { p1 }, Lapp/fxaccent/FxColors;->palette(Landroid/content/Context;)I
            move-result v0
            sput v0, Lapp/fxaccent/FxColors;->startup:I
            :try_end
            .catchall { :try_start .. :try_end } :failed
            return-void
            :failed
            move-exception v0
            const-string v1, "FxAccent"
            invoke-static { v1, v1, v0 }, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
            return-void
        .end method

        .method public onActivityCreated(Landroid/app/Activity;Landroid/os/Bundle;)V
            .registers 3
            return-void
        .end method

        .method public onActivityStarted(Landroid/app/Activity;)V
            .registers 2
            return-void
        .end method

        # A palette change recreates the main activity. Checked a moment after it resumes, once its views
        # are laid out; not in the custom tabs (a subclass), where a restart makes no sense.
        .method public onActivityResumed(Landroid/app/Activity;)V
            .registers 6
            :try_start
            invoke-virtual { p1 }, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            move-result-object v0
            invoke-virtual { v0 }, Ljava/lang/Class;->getName()Ljava/lang/String;
            move-result-object v0
            const-string v1, "org.mozilla.fenix.HomeActivity"
            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual { p1 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual { v0 }, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            new-instance v1, Lapp/fxaccent/FxPrompt;
            invoke-direct { v1, p1 }, Lapp/fxaccent/FxPrompt;-><init>(Landroid/app/Activity;)V
            const-wide/16 v2, 0x1f4
            invoke-virtual { v0, v1, v2, v3 }, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
            :try_end
            .catchall { :try_start .. :try_end } :failed
            :done
            return-void
            :failed
            move-exception v0
            return-void
        .end method

        .method public onActivityPaused(Landroid/app/Activity;)V
            .registers 2
            return-void
        .end method

        .method public onActivityStopped(Landroid/app/Activity;)V
            .registers 2
            return-void
        .end method

        .method public onActivitySaveInstanceState(Landroid/app/Activity;Landroid/os/Bundle;)V
            .registers 3
            return-void
        .end method

        .method public onActivityDestroyed(Landroid/app/Activity;)V
            .registers 2
            return-void
        .end method
    """.trimIndent()

    /** The classes compiled to a DEX file. */
    fun dex(): ByteArray {
        val builder = DexBuilder(Opcodes.forApi(26))
        listOf(SOURCE, RESTART_SOURCE, PROMPT_SOURCE).forEach { source -> compile(source, builder) }

        val store = MemoryDataStore(16 * 1024)
        builder.writeTo(store)
        return store.buffer.copyOf(store.size)
    }

    private fun compile(source: String, builder: DexBuilder) {
        val name = source.lineSequence().first()
        val lexer = smaliFlexLexer(StringReader(source), 26)
        val tokens = CommonTokenStream(lexer as TokenSource)
        val parser = smaliParser(tokens).apply { setApiLevel(26) }
        val result = parser.smali_file()
        if (parser.numberOfSyntaxErrors > 0 || (lexer as LexerErrorInterface).numberOfSyntaxErrors > 0) {
            throw PatchException("Could not parse the smali of $name")
        }

        val errors = mutableListOf<String>()
        val walker = object : smaliTreeWalker(CommonTreeNodeStream(result.tree).apply { tokenStream = tokens }) {
            override fun emitErrorMessage(msg: String) {
                errors += msg
            }
        }
        walker.setApiLevel(26)
        walker.setDexBuilder(builder)
        walker.smali_file()
        if (errors.isNotEmpty()) throw PatchException("Could not compile $name:\n${errors.joinToString("\n")}")
    }
}
