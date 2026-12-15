.class public final Lfil;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "agentic_dictation_emoji_match_supported_languages"

    .line 2
    .line 3
    const-string v1, "-"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lfil;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "agentic_dictation_emoji_match_max_result_count"

    .line 12
    .line 13
    const-wide/16 v1, 0x1e

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lfil;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "agentic_dictation_emoji_match_score_threshold"

    .line 22
    .line 23
    const-wide v1, -0x4038f5c28f5c28f6L    # -0.18

    .line 24
    .line 25
    .line 26
    .line 27
    .line 28
    invoke-static {v0, v1, v2}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    sput-object v0, Lfil;->c:Lomh;

    .line 33
    .line 34
    const-string v0, "agentic_dictation_emoji_tag_search_timeout_millis"

    .line 35
    .line 36
    const-wide/16 v1, 0x5dc

    .line 37
    .line 38
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lfil;->d:Lomh;

    .line 43
    .line 44
    return-void
.end method
