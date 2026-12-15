.class final Lrng;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:I

.field final synthetic c:Lrnh;

.field final synthetic d:Lrmq;


# direct methods
.method public constructor <init>(ILrnh;Lrmq;Lacvx;)V
    .locals 0

    .line 1
    iput p1, p0, Lrng;->b:I

    .line 2
    .line 3
    iput-object p2, p0, Lrng;->c:Lrnh;

    .line 4
    .line 5
    iput-object p3, p0, Lrng;->d:Lrmq;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lrng;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrng;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lrng;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    iput p1, p0, Lrng;->a:I

    .line 12
    .line 13
    const-wide/16 v1, 0x3e8

    .line 14
    .line 15
    invoke-static {v1, v2, p0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    if-eq p1, v0, :cond_1

    .line 20
    .line 21
    :cond_0
    sget-object p1, Lrnh;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    const/16 v0, 0x2ba

    .line 28
    .line 29
    const-string v1, "RemoteSuperIconRenderService.kt"

    .line 30
    .line 31
    const-string v2, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRenderService"

    .line 32
    .line 33
    const-string v3, "scheduleRenderTimeout$<anonymous>"

    .line 34
    .line 35
    invoke-interface {p1, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxhd;

    .line 40
    .line 41
    iget v0, p0, Lrng;->b:I

    .line 42
    .line 43
    const-string v1, "Timed out waiting for render of uiType=%d to complete"

    .line 44
    .line 45
    invoke-interface {p1, v1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    iget-object p1, p0, Lrng;->c:Lrnh;

    .line 49
    .line 50
    iget-object p0, p0, Lrng;->d:Lrmq;

    .line 51
    .line 52
    invoke-virtual {p1, v0, p0}, Lrnh;->h(ILrmq;)V

    .line 53
    .line 54
    .line 55
    sget-object v0, Lactx;->a:Lactx;

    .line 56
    .line 57
    :cond_1
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance p1, Lrng;

    .line 2
    .line 3
    iget v0, p0, Lrng;->b:I

    .line 4
    .line 5
    iget-object v1, p0, Lrng;->c:Lrnh;

    .line 6
    .line 7
    iget-object p0, p0, Lrng;->d:Lrmq;

    .line 8
    .line 9
    invoke-direct {p1, v0, v1, p0, p2}, Lrng;-><init>(ILrnh;Lrmq;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object p1
.end method
