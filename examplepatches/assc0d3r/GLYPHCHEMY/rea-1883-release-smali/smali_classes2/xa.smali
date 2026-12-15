.class final Lxa;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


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
    iput-object p1, p0, Lxa;->b:Lxg;

    .line 2
    .line 3
    iput-object p2, p0, Lxa;->c:Lwt;

    .line 4
    .line 5
    iput-object p3, p0, Lxa;->d:Ljava/util/Map;

    .line 6
    .line 7
    iput-object p4, p0, Lxa;->e:Laqy;

    .line 8
    .line 9
    iput-object p5, p0, Lxa;->f:Lahe;

    .line 10
    .line 11
    const/4 p1, 0x1

    .line 12
    invoke-direct {p0, p1, p6}, Lacws;-><init>(ILacvx;)V

    .line 13
    .line 14
    .line 15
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
    check-cast p0, Lxa;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lxa;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lxa;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lxa;->b:Lxg;

    .line 11
    .line 12
    iget-object v2, p0, Lxa;->c:Lwt;

    .line 13
    .line 14
    iget-object v3, p0, Lxa;->d:Ljava/util/Map;

    .line 15
    .line 16
    iget-object v4, p0, Lxa;->e:Laqy;

    .line 17
    .line 18
    iget-object v5, p0, Lxa;->f:Lahe;

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    iput p1, p0, Lxa;->a:I

    .line 22
    .line 23
    move-object v6, p0

    .line 24
    invoke-virtual/range {v1 .. v6}, Lxg;->p(Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)Ljava/lang/Object;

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

.method public final d(Lacvx;)Lacvx;
    .locals 7

    .line 1
    new-instance v0, Lxa;

    .line 2
    .line 3
    iget-object v1, p0, Lxa;->b:Lxg;

    .line 4
    .line 5
    iget-object v2, p0, Lxa;->c:Lwt;

    .line 6
    .line 7
    iget-object v3, p0, Lxa;->d:Ljava/util/Map;

    .line 8
    .line 9
    iget-object v4, p0, Lxa;->e:Laqy;

    .line 10
    .line 11
    iget-object v5, p0, Lxa;->f:Lahe;

    .line 12
    .line 13
    move-object v6, p1

    .line 14
    invoke-direct/range {v0 .. v6}, Lxa;-><init>(Lxg;Lwt;Ljava/util/Map;Laqy;Lahe;Lacvx;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method
