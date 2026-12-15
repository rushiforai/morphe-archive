.class public final Ljyp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field static final b:Lomh;

.field static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "spellchecker_max_suggestion_count"

    .line 2
    .line 3
    const-wide/16 v1, 0x5

    .line 4
    .line 5
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Ljyp;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "spellchecker_thread_priority"

    .line 12
    .line 13
    const-wide/16 v1, 0x13

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Ljyp;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "spellchecker_clear_markups_when_suspended"

    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Ljyp;->c:Lomh;

    .line 29
    .line 30
    const-string v0, "grammar_checker_manifest_uri"

    .line 31
    .line 32
    const-string v1, "https://www.gstatic.com/android/keyboard/grammar_checker/metadata_early_2021082601.json"

    .line 33
    .line 34
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    sput-object v0, Ljyp;->d:Lomh;

    .line 39
    .line 40
    const-string v0, "enable_grammar_checker_on_webview"

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Ljyp;->e:Lomh;

    .line 48
    .line 49
    const-string v0, "suppress_spell_check_on_all_proofread_output"

    .line 50
    .line 51
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Ljyp;->f:Lomh;

    .line 56
    .line 57
    return-void
.end method
