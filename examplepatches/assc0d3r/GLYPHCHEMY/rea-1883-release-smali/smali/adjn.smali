.class public final Ladjn;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladjo;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Ladjn;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ladjn;->c:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/util/List;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Ladjn;->$cid:I

    iput-object p1, p0, Ladjn;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Ladjn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lbsq;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Ladjn;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Ladjn;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladgp;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Ladjn;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Ladjn;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Ladjn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Ladjn;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lbsq;

    .line 9
    .line 10
    sget-object v2, Lacwf;->a:Lacwf;

    .line 11
    .line 12
    iget v3, p0, Ladjn;->a:I

    .line 13
    .line 14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    iget-object p1, p0, Ladjn;->c:Ljava/lang/Object;

    .line 20
    .line 21
    sget-object v3, Lbsm;->a:Lbou;

    .line 22
    .line 23
    const/4 v4, 0x0

    .line 24
    iput-object v4, p0, Ladjn;->b:Ljava/lang/Object;

    .line 25
    .line 26
    iput v1, p0, Ladjn;->a:I

    .line 27
    .line 28
    invoke-virtual {v3, p1, v0, p0}, Lbou;->o(Ljava/util/List;Lbsq;Lacvx;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-eq p0, v2, :cond_3

    .line 33
    .line 34
    :cond_0
    sget-object v2, Lactx;->a:Lactx;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    sget-object v2, Lacwf;->a:Lacwf;

    .line 38
    .line 39
    iget v0, p0, Ladjn;->a:I

    .line 40
    .line 41
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    if-nez v0, :cond_2

    .line 45
    .line 46
    iget-object p1, p0, Ladjn;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p1, Ladgp;

    .line 49
    .line 50
    iget-object v0, p0, Ladjn;->c:Ljava/lang/Object;

    .line 51
    .line 52
    iput v1, p0, Ladjn;->a:I

    .line 53
    .line 54
    check-cast v0, Ladjo;

    .line 55
    .line 56
    invoke-virtual {v0, p1, p0}, Ladjo;->b(Ladgp;Lacvx;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    if-eq p0, v2, :cond_3

    .line 61
    .line 62
    :cond_2
    sget-object v2, Lactx;->a:Lactx;

    .line 63
    .line 64
    :cond_3
    :goto_0
    return-object v2
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Ladjn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ladjn;

    .line 6
    .line 7
    iget-object p0, p0, Ladjn;->c:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-direct {v0, p0, p2, v1}, Ladjn;-><init>(Ljava/util/List;Lacvx;I)V

    .line 11
    .line 12
    .line 13
    iput-object p1, v0, Ladjn;->b:Ljava/lang/Object;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Ladjn;->c:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v0, Ladjn;

    .line 19
    .line 20
    check-cast p0, Ladjo;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, p0, p2, v1}, Ladjn;-><init>(Ladjo;Lacvx;I)V

    .line 24
    .line 25
    .line 26
    iput-object p1, v0, Ladjn;->b:Ljava/lang/Object;

    .line 27
    .line 28
    :goto_0
    return-object v0
.end method
