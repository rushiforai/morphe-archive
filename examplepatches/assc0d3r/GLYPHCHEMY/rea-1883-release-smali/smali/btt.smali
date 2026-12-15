.class final Lbtt;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lbua;

.field final synthetic c:Lacxw;

.field final synthetic d:Lbsi;

.field final synthetic e:Lair;


# direct methods
.method public constructor <init>(Lbua;Lair;Lacxw;Lbsi;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbtt;->b:Lbua;

    .line 2
    .line 3
    iput-object p2, p0, Lbtt;->e:Lair;

    .line 4
    .line 5
    iput-object p3, p0, Lbtt;->c:Lacxw;

    .line 6
    .line 7
    iput-object p4, p0, Lbtt;->d:Lbsi;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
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
    check-cast p0, Lbtt;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lbtt;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lbtt;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lbtt;->c:Lacxw;

    .line 11
    .line 12
    iget-object v1, p0, Lbtt;->d:Lbsi;

    .line 13
    .line 14
    new-instance v2, Lbts;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    const/4 v4, 0x0

    .line 18
    invoke-direct {v2, p1, v1, v3, v4}, Lbts;-><init>(Lacxw;Lbsi;Lacvx;I)V

    .line 19
    .line 20
    .line 21
    const/4 p1, 0x1

    .line 22
    iput p1, p0, Lbtt;->a:I

    .line 23
    .line 24
    invoke-static {v2, p0}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-ne p1, v0, :cond_0

    .line 29
    .line 30
    move-object p1, v0

    .line 31
    :cond_0
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    new-instance v0, Lbtt;

    .line 2
    .line 3
    iget-object v1, p0, Lbtt;->b:Lbua;

    .line 4
    .line 5
    iget-object v2, p0, Lbtt;->e:Lair;

    .line 6
    .line 7
    iget-object v3, p0, Lbtt;->c:Lacxw;

    .line 8
    .line 9
    iget-object v4, p0, Lbtt;->d:Lbsi;

    .line 10
    .line 11
    move-object v5, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Lbtt;-><init>(Lbua;Lair;Lacxw;Lbsi;Lacvx;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
