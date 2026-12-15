.class public final synthetic Lngg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lngg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 4

    .line 1
    iget p0, p0, Lngg;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p0, :cond_4

    .line 5
    .line 6
    if-eq p0, v0, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p0, v1, :cond_5

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    const-string v2, "free_cursor_promotion_banner"

    .line 13
    .line 14
    if-eq p0, v1, :cond_2

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    if-eq p0, v1, :cond_1

    .line 18
    .line 19
    const/4 p1, 0x5

    .line 20
    if-eq p0, p1, :cond_0

    .line 21
    .line 22
    invoke-static {}, Lrob;->a()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget p0, Lopl;->a:I

    .line 27
    .line 28
    const-string p0, "free_cursor_longpress_migration_promotion_banner"

    .line 29
    .line 30
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    sget-object p0, Loot;->a:Lj$/time/Duration;

    .line 35
    .line 36
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-instance p1, Lrfu;

    .line 41
    .line 42
    const/4 v1, -0x1

    .line 43
    invoke-direct {p1, v1}, Lrfu;-><init>(I)V

    .line 44
    .line 45
    .line 46
    const v1, 0x7f140a71

    .line 47
    .line 48
    .line 49
    const v3, 0x7f140943

    .line 50
    .line 51
    .line 52
    filled-new-array {v1, v3}, [I

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-virtual {p1, p0, v1}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 57
    .line 58
    .line 59
    invoke-static {p0, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 60
    .line 61
    .line 62
    invoke-static {v2, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    sget-object p0, Loot;->a:Lj$/time/Duration;

    .line 67
    .line 68
    invoke-static {v2, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_3
    const-string p0, "small_screen_panel_toast"

    .line 73
    .line 74
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_4
    sget-object p0, Lngn;->b:Lxhg;

    .line 79
    .line 80
    const-string p0, "autofill_banner_fallback_toast"

    .line 81
    .line 82
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 83
    .line 84
    .line 85
    :cond_5
    :goto_0
    return-void
.end method
