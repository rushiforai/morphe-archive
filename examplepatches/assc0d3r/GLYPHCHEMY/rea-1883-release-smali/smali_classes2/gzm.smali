.class public final Lgzm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field public static final b:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enabled_expression_keyboard_types"

    .line 2
    .line 3
    const-string v1, "smiley,gif_search_result,sticker_search_result,emoticon,rich_symbol"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lgzm;->a:Lomh;

    .line 10
    .line 11
    const-string v0, "disable_last_active_tab_on_switch_to_emoji_button"

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sput-object v0, Lgzm;->b:Lomh;

    .line 19
    .line 20
    return-void
.end method
