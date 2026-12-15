.class public final Lrhy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field public static final h:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "enable_spell_checker_extension"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lrhy;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "enable_spellchecker_chips_ui"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lrhy;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "enable_spellchecker_chips_ui_web_view"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Lrhy;->c:Lomh;

    .line 25
    .line 26
    const-string v0, "grammar_check_min_webview"

    .line 27
    .line 28
    const-wide/32 v2, 0x2ea716db

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lrhy;->d:Lomh;

    .line 36
    .line 37
    const-string v0, "enable_spell_checker_training_cache"

    .line 38
    .line 39
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    sput-object v0, Lrhy;->e:Lomh;

    .line 44
    .line 45
    const-string v0, "log_spell_checker_suggestion_language"

    .line 46
    .line 47
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    sput-object v0, Lrhy;->f:Lomh;

    .line 52
    .line 53
    const-string v0, "writing_helper_chip_in_spellchecker"

    .line 54
    .line 55
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Lrhy;->g:Lomh;

    .line 60
    .line 61
    const-string v0, "enable_spell_checker_highlight_on_web_input"

    .line 62
    .line 63
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    sput-object v0, Lrhy;->h:Lomh;

    .line 68
    .line 69
    return-void
.end method
