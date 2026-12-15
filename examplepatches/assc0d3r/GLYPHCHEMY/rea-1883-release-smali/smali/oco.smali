.class final Loco;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field static final b:Lomh;

.field static final c:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "enable_persist_language_for_conversation_id"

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
    sput-object v0, Loco;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "wait_for_conversation_id_after_input_view_duration"

    .line 11
    .line 12
    const-wide/16 v1, 0xc8

    .line 13
    .line 14
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Loco;->b:Lomh;

    .line 19
    .line 20
    const-string v0, "persist_languages_apps_whitelist"

    .line 21
    .line 22
    const-string v1, "-"

    .line 23
    .line 24
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Loco;->c:Lomh;

    .line 29
    .line 30
    return-void
.end method
