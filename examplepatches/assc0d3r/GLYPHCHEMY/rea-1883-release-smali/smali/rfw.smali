.class public final Lrfw;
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
    .locals 2

    .line 1
    const-string v0, "config_settings_access_point"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lrfw;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "enable_special_mode_fragment"

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lrfw;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "enable_auto_space_setting"

    .line 20
    .line 21
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lrfw;->c:Lomh;

    .line 26
    .line 27
    const-string v0, "enable_language_order_menu"

    .line 28
    .line 29
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Lrfw;->d:Lomh;

    .line 34
    .line 35
    const-string v0, "open_quick_settings_from_settings_icon"

    .line 36
    .line 37
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sput-object v0, Lrfw;->e:Lomh;

    .line 42
    .line 43
    const-string v0, "enable_catalyst_settings_api"

    .line 44
    .line 45
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Lrfw;->f:Lomh;

    .line 50
    .line 51
    return-void
.end method
