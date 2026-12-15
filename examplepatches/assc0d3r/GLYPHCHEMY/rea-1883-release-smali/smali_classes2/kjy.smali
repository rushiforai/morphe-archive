.class public final Lkjy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "enable_user_dictionary_typo_audit"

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
    sput-object v0, Lkjy;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "enable_delete_user_dictionary_typos"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lkjy;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "enable_user_dictionary_typo_oov_verification"

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lkjy;->c:Lomh;

    .line 26
    .line 27
    const-string v0, "user_dictionary_typo_audit_max_words_per_run"

    .line 28
    .line 29
    const-wide/16 v2, 0x32

    .line 30
    .line 31
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lkjy;->d:Lomh;

    .line 36
    .line 37
    const-string v0, "user_dictionary_typo_audit_user_history_max_count"

    .line 38
    .line 39
    const-wide/16 v2, 0x3

    .line 40
    .line 41
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lkjy;->e:Lomh;

    .line 46
    .line 47
    const-string v0, "enable_user_dictionary_typo_audit_remember_evaluated_words"

    .line 48
    .line 49
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Lkjy;->f:Lomh;

    .line 54
    .line 55
    return-void
.end method
