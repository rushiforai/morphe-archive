.class final Lbuv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxx;


# instance fields
.field a:I

.field private synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacvx;)V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-direct {p0, v0, p1}, Lacws;-><init>(ILacvx;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lbue;

    .line 2
    .line 3
    check-cast p2, Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 6
    .line 7
    .line 8
    check-cast p3, Lacvx;

    .line 9
    .line 10
    new-instance p0, Lbuv;

    .line 11
    .line 12
    invoke-direct {p0, p3}, Lbuv;-><init>(Lacvx;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lbuv;->b:Ljava/lang/Object;

    .line 16
    .line 17
    sget-object p1, Lactx;->a:Lactx;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lbuv;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p0, Lbuv;->b:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, p0, Lbuv;->a:I

    .line 6
    .line 7
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    if-nez v2, :cond_0

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput-object p1, p0, Lbuv;->b:Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    iput v2, p0, Lbuv;->a:I

    .line 17
    .line 18
    check-cast v0, Lbue;

    .line 19
    .line 20
    invoke-virtual {v0}, Lbue;->b()V

    .line 21
    .line 22
    .line 23
    new-instance v2, Lbud;

    .line 24
    .line 25
    invoke-direct {v2, v0, p1}, Lbud;-><init>(Lbue;Lacvx;)V

    .line 26
    .line 27
    .line 28
    iget-object p1, v0, Lbue;->a:Ljava/io/File;

    .line 29
    .line 30
    invoke-static {p1, v2, p0}, Lccz;->l(Ljava/io/File;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    if-ne p1, v1, :cond_0

    .line 35
    .line 36
    move-object p1, v1

    .line 37
    :cond_0
    return-object p1
.end method
