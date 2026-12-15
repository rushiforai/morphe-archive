.class final Lbtv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:I

.field final synthetic b:Lbua;

.field final synthetic c:Lacwc;

.field final synthetic d:Lacxw;

.field final synthetic e:Lair;


# direct methods
.method public constructor <init>(Lbua;Lair;Lacwc;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbtv;->b:Lbua;

    .line 2
    .line 3
    iput-object p2, p0, Lbtv;->e:Lair;

    .line 4
    .line 5
    iput-object p3, p0, Lbtv;->c:Lacwc;

    .line 6
    .line 7
    iput-object p4, p0, Lbtv;->d:Lacxw;

    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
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
    check-cast p0, Lbtv;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbtv;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lbtv;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lbtv;->b:Lbua;

    .line 11
    .line 12
    iget-object v1, p0, Lbtv;->c:Lacwc;

    .line 13
    .line 14
    iget-object v2, p0, Lbtv;->d:Lacxw;

    .line 15
    .line 16
    new-instance v3, Lbtu;

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    invoke-direct {v3, p1, v1, v2, v4}, Lbtu;-><init>(Lbua;Lacwc;Lacxw;Lacvx;)V

    .line 20
    .line 21
    .line 22
    const/4 p1, 0x1

    .line 23
    iput p1, p0, Lbtv;->a:I

    .line 24
    .line 25
    invoke-static {v3, p0}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    if-ne p1, v0, :cond_0

    .line 30
    .line 31
    move-object p1, v0

    .line 32
    :cond_0
    return-object p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 6

    .line 1
    new-instance v0, Lbtv;

    .line 2
    .line 3
    iget-object v1, p0, Lbtv;->b:Lbua;

    .line 4
    .line 5
    iget-object v2, p0, Lbtv;->e:Lair;

    .line 6
    .line 7
    iget-object v3, p0, Lbtv;->c:Lacwc;

    .line 8
    .line 9
    iget-object v4, p0, Lbtv;->d:Lacxw;

    .line 10
    .line 11
    move-object v5, p1

    .line 12
    invoke-direct/range {v0 .. v5}, Lbtv;-><init>(Lbua;Lair;Lacwc;Lacxw;Lacvx;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
