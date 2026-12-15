.class public final synthetic Liaw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(JLrco;I)V
    .locals 0

    .line 1
    iput p4, p0, Liaw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-wide p1, p0, Liaw;->a:J

    .line 7
    .line 8
    iput-object p3, p0, Liaw;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lya;JI)V
    .locals 0

    .line 11
    iput p4, p0, Liaw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liaw;->b:Ljava/lang/Object;

    iput-wide p2, p0, Liaw;->a:J

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Liaw;->$cid:I

    .line 2
    .line 3
    const-string v1, "Screenshot did not arrive within %d ms"

    .line 4
    .line 5
    const-string v2, "JarvisPromptRequestContext.kt"

    .line 6
    .line 7
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptRequestContext"

    .line 8
    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    if-eq v0, v4, :cond_0

    .line 13
    .line 14
    iget-object p1, p0, Liaw;->b:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p1, Lya;

    .line 17
    .line 18
    iget-object p1, p1, Lya;->a:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-interface {p1}, Lmph;->a()J

    .line 21
    .line 22
    .line 23
    move-result-wide v0

    .line 24
    iget-wide p0, p0, Liaw;->a:J

    .line 25
    .line 26
    sub-long/2addr v0, p0

    .line 27
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    check-cast p1, Landroid/graphics/Bitmap;

    .line 33
    .line 34
    sget-object v0, Liax;->a:Lxhg;

    .line 35
    .line 36
    if-nez p1, :cond_1

    .line 37
    .line 38
    iget-wide v4, p0, Liaw;->a:J

    .line 39
    .line 40
    const-wide/16 v6, 0x0

    .line 41
    .line 42
    cmp-long v0, v4, v6

    .line 43
    .line 44
    if-lez v0, :cond_1

    .line 45
    .line 46
    sget-object v0, Liax;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const-string v6, "awaitScreenshotForPrompt$<anonymous>"

    .line 53
    .line 54
    const/16 v7, 0x15f

    .line 55
    .line 56
    invoke-interface {v0, v3, v6, v7, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Lxhd;

    .line 61
    .line 62
    invoke-interface {v0, v1, v4, v5}, Lxhd;->v(Ljava/lang/String;J)V

    .line 63
    .line 64
    .line 65
    :cond_1
    iget-object p0, p0, Liaw;->b:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Lrco;

    .line 68
    .line 69
    invoke-static {p0, p1}, Libz;->a(Lrco;Landroid/graphics/Bitmap;)Lrco;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    goto :goto_0

    .line 74
    :cond_2
    check-cast p1, Landroid/graphics/Bitmap;

    .line 75
    .line 76
    sget-object v0, Liax;->a:Lxhg;

    .line 77
    .line 78
    if-nez p1, :cond_3

    .line 79
    .line 80
    iget-wide v4, p0, Liaw;->a:J

    .line 81
    .line 82
    sget-object v0, Liax;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    const-string v6, "fillInAndAwaitScreenshotForZeroState$<anonymous>"

    .line 89
    .line 90
    const/16 v7, 0xc8

    .line 91
    .line 92
    invoke-interface {v0, v3, v6, v7, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Lxhd;

    .line 97
    .line 98
    invoke-interface {v0, v1, v4, v5}, Lxhd;->v(Ljava/lang/String;J)V

    .line 99
    .line 100
    .line 101
    :cond_3
    iget-object p0, p0, Liaw;->b:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Lrco;

    .line 104
    .line 105
    invoke-static {p0, p1}, Libz;->a(Lrco;Landroid/graphics/Bitmap;)Lrco;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    :goto_0
    return-object p0
.end method
