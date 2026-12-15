.class public final synthetic Lwmf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/TimeAnimator$TimeListener;


# instance fields
.field public final synthetic a:Lwmh;


# direct methods
.method public synthetic constructor <init>(Lwmh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwmf;->a:Lwmh;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final onTimeUpdate(Landroid/animation/TimeAnimator;JJ)V
    .locals 3

    .line 1
    iget-object p0, p0, Lwmf;->a:Lwmh;

    .line 2
    .line 3
    iget-object p1, p0, Lwmh;->c:Lacxh;

    .line 4
    .line 5
    invoke-interface {p1}, Lacxh;->a()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Ljava/lang/Number;

    .line 10
    .line 11
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 12
    .line 13
    .line 14
    move-result-wide p1

    .line 15
    iget-wide p3, p0, Lwmh;->f:J

    .line 16
    .line 17
    sub-long p3, p1, p3

    .line 18
    .line 19
    iget-object p5, p0, Lwmh;->i:Lwmd;

    .line 20
    .line 21
    invoke-static {p5}, Lwov;->e(Ljava/util/Map;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0, p3, p4}, Lwmh;->g(J)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object v0, Lwly;->a:Lwlp;

    .line 32
    .line 33
    long-to-float v0, p3

    .line 34
    sget-object v1, Lwly;->a:Lwlp;

    .line 35
    .line 36
    const/high16 v2, 0x447a0000    # 1000.0f

    .line 37
    .line 38
    div-float/2addr v0, v2

    .line 39
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-interface {p5, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    iget-wide v0, p0, Lwmh;->g:J

    .line 47
    .line 48
    sub-long/2addr p1, v0

    .line 49
    const-wide/16 v0, 0x3e8

    .line 50
    .line 51
    cmp-long p1, p1, v0

    .line 52
    .line 53
    if-lez p1, :cond_1

    .line 54
    .line 55
    invoke-virtual {p0, p3, p4}, Lwmh;->g(J)V

    .line 56
    .line 57
    .line 58
    :cond_1
    :goto_0
    return-void
.end method
