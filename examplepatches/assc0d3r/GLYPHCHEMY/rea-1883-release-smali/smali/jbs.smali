.class public final Ljbs;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljbs;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Ljbs;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljbs;->a:Ljbs;

    .line 7
    .line 8
    const-string v0, "enable_custom_sticker_tab"

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Ljbs;->b:Lomh;

    .line 16
    .line 17
    const-string v0, "custom_sticker_tab_locales"

    .line 18
    .line 19
    const-string v2, ""

    .line 20
    .line 21
    invoke-static {v0, v2}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Ljbs;->c:Lomh;

    .line 26
    .line 27
    const-string v0, "enable_custom_sticker_tab_loading_indicator"

    .line 28
    .line 29
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Ljbs;->d:Lomh;

    .line 34
    .line 35
    return-void
.end method
