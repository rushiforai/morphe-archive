.class final Ljck;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:I

.field final synthetic b:Ljcp;

.field final synthetic c:Lkwo;

.field final synthetic d:Lkxb;


# direct methods
.method public constructor <init>(Ljcp;Lkxb;Lkwo;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ljck;->b:Ljcp;

    .line 2
    .line 3
    iput-object p2, p0, Ljck;->d:Lkxb;

    .line 4
    .line 5
    iput-object p3, p0, Ljck;->c:Lkwo;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Ljck;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Ljck;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ljck;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Ljck;->b:Ljcp;

    .line 11
    .line 12
    iget-object v1, p0, Ljck;->d:Lkxb;

    .line 13
    .line 14
    iget-object v2, p0, Ljck;->c:Lkwo;

    .line 15
    .line 16
    new-instance v3, Lwi;

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    const/16 v5, 0xc

    .line 20
    .line 21
    invoke-direct {v3, v1, v2, v4, v5}, Lwi;-><init>(Lkxb;Lkwo;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    iput v1, p0, Ljck;->a:I

    .line 26
    .line 27
    iget-object p1, p1, Ljcp;->c:Lacwc;

    .line 28
    .line 29
    invoke-static {p1, v3, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    if-ne p1, v0, :cond_0

    .line 34
    .line 35
    move-object p1, v0

    .line 36
    :cond_0
    return-object p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Ljck;

    .line 2
    .line 3
    iget-object v1, p0, Ljck;->b:Ljcp;

    .line 4
    .line 5
    iget-object v2, p0, Ljck;->d:Lkxb;

    .line 6
    .line 7
    iget-object p0, p0, Ljck;->c:Lkwo;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Ljck;-><init>(Ljcp;Lkxb;Lkwo;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
