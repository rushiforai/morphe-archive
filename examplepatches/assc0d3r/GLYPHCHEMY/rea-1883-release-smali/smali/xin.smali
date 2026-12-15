.class public final Lxin;
.super Lxil;
.source "PG"


# direct methods
.method public constructor <init>(Lxiv;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lxil;-><init>(Lxiv;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static i(Ljava/lang/String;)Lxin;
    .locals 1

    .line 1
    new-instance v0, Lxin;

    .line 2
    .line 3
    invoke-static {p0}, Lxjt;->d(Ljava/lang/String;)Lxiv;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0}, Lxgw;-><init>(Lxiv;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public static j()Lxin;
    .locals 2

    .line 1
    invoke-static {}, Lxjt;->g()Lxjs;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lxin;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lxjs;->b(Ljava/lang/Class;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Lxin;

    .line 12
    .line 13
    invoke-static {v0}, Lxjt;->d(Ljava/lang/String;)Lxiv;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-direct {v1, v0}, Lxgw;-><init>(Lxiv;)V

    .line 18
    .line 19
    .line 20
    return-object v1
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/util/logging/Level;)Lxhu;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lxin;->h(Ljava/util/logging/Level;)Lxij;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Ljava/util/logging/Level;)Lxij;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lxgw;->g(Ljava/util/logging/Level;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lxgw;->e()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1, p1, v0}, Lxjt;->n(Ljava/lang/String;Ljava/util/logging/Level;Z)Z

    .line 10
    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lxin;->b:Lxik;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v0, Lxim;

    .line 18
    .line 19
    invoke-direct {v0, p0, p1}, Lxim;-><init>(Lxin;Ljava/util/logging/Level;)V

    .line 20
    .line 21
    .line 22
    move-object p0, v0

    .line 23
    :goto_0
    return-object p0
.end method
