.class public final Lftu;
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


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "config_clipboard"

    .line 2
    .line 3
    const-string v1, "ro.com.google.ime.clipboard"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->p(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lftu;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "text_clip_item_char_limit"

    .line 12
    .line 13
    const-wide/16 v1, 0x4e20

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lftu;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "enable_clip_item_consumers"

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Lftu;->c:Lomh;

    .line 29
    .line 30
    const-string v0, "enable_clipboard_query_refactoring"

    .line 31
    .line 32
    const/4 v2, 0x1

    .line 33
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Lftu;->d:Lomh;

    .line 38
    .line 39
    const-string v0, "enable_system_clipboard_direct_paste_for_quick_paste"

    .line 40
    .line 41
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lftu;->e:Lomh;

    .line 46
    .line 47
    const-string v0, "enable_plain_text_chip_for_quick_paste"

    .line 48
    .line 49
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Lftu;->f:Lomh;

    .line 54
    .line 55
    const-string v0, "enable_extended_clipboard_history"

    .line 56
    .line 57
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sput-object v0, Lftu;->g:Lomh;

    .line 62
    .line 63
    return-void
.end method
