.class public abstract Lczl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lczo;


# instance fields
.field public final a:Ldab;


# direct methods
.method public constructor <init>(Ldab;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "tracker"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lczl;->a:Ldab;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Lcvj;)Ladhd;
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "constraints"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance p1, Lcix;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    const/4 v1, 0x3

    .line 12
    invoke-direct {p1, p0, v0, v1}, Lcix;-><init>(Lczl;Lacvx;I)V

    .line 13
    .line 14
    .line 15
    new-instance p0, Ladgx;

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ladgx;-><init>(Lacxw;)V

    .line 18
    .line 19
    .line 20
    return-object p0
.end method

.method public final c(Ldbg;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lczl;->b(Ldbg;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Lczl;->a:Ldab;

    .line 8
    .line 9
    invoke-virtual {p1}, Ldab;->b()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-virtual {p0, p1}, Lczl;->e(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public abstract d()I
.end method

.method public e(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
