.class final Lxd;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lxg;

.field final synthetic c:Lwt;

.field final synthetic d:Ljava/util/Map;

.field final synthetic e:Laqy;

.field final synthetic f:Lahe;


# direct methods
.method public constructor <init>(Lxg;Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxd;->b:Lxg;

    .line 2
    .line 3
    iput-object p2, p0, Lxd;->c:Lwt;

    .line 4
    .line 5
    iput-object p3, p0, Lxd;->d:Ljava/util/Map;

    .line 6
    .line 7
    iput-object p4, p0, Lxd;->e:Laqy;

    .line 8
    .line 9
    iput-object p5, p0, Lxd;->f:Lahe;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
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
    check-cast p0, Lxd;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lxd;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lxd;->a:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    if-ne v1, v2, :cond_1

    .line 12
    .line 13
    move-object v8, p0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v3, p0, Lxd;->b:Lxg;

    .line 16
    .line 17
    iget-object v4, p0, Lxd;->c:Lwt;

    .line 18
    .line 19
    iget-object v5, p0, Lxd;->d:Ljava/util/Map;

    .line 20
    .line 21
    iget-object v6, p0, Lxd;->e:Laqy;

    .line 22
    .line 23
    iget-object v7, p0, Lxd;->f:Lahe;

    .line 24
    .line 25
    iput v2, p0, Lxd;->a:I

    .line 26
    .line 27
    move-object v8, p0

    .line 28
    invoke-virtual/range {v3 .. v8}, Lxg;->p(Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    if-eq p1, v0, :cond_2

    .line 33
    .line 34
    :goto_0
    check-cast p1, Ladco;

    .line 35
    .line 36
    const/4 p0, 0x2

    .line 37
    iput p0, v8, Lxd;->a:I

    .line 38
    .line 39
    invoke-interface {p1, v8}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    if-eq p0, v0, :cond_2

    .line 44
    .line 45
    :cond_1
    sget-object v0, Lactx;->a:Lactx;

    .line 46
    .line 47
    :cond_2
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lxd;

    .line 2
    .line 3
    iget-object v1, p0, Lxd;->b:Lxg;

    .line 4
    .line 5
    iget-object v2, p0, Lxd;->c:Lwt;

    .line 6
    .line 7
    iget-object v3, p0, Lxd;->d:Ljava/util/Map;

    .line 8
    .line 9
    iget-object v4, p0, Lxd;->e:Laqy;

    .line 10
    .line 11
    iget-object v5, p0, Lxd;->f:Lahe;

    .line 12
    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v6}, Lxd;-><init>(Lxg;Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
