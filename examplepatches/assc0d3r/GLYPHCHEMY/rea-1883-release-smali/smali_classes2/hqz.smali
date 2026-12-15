.class public final Lhqz;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Lhsm;

.field public final b:Lovw;

.field public final c:Lovu;


# direct methods
.method public constructor <init>(Lhsm;Lovw;Lovu;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhqz;->a:Lhsm;

    .line 5
    .line 6
    iput-object p2, p0, Lhqz;->b:Lovw;

    .line 7
    .line 8
    iput-object p3, p0, Lhqz;->c:Lovu;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lhqz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lhqz;

    .line 7
    .line 8
    iget-object v0, p0, Lhqz;->a:Lhsm;

    .line 9
    .line 10
    iget-object v2, p1, Lhqz;->a:Lhsm;

    .line 11
    .line 12
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lhqz;->b:Lovw;

    .line 19
    .line 20
    iget-object v2, p1, Lhqz;->b:Lovw;

    .line 21
    .line 22
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iget-object p0, p0, Lhqz;->c:Lovu;

    .line 29
    .line 30
    iget-object p1, p1, Lhqz;->c:Lovu;

    .line 31
    .line 32
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-eqz p0, :cond_0

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lhqz;->a:Lhsm;

    .line 2
    .line 3
    iget-object v1, p0, Lhqz;->b:Lovw;

    .line 4
    .line 5
    iget-object p0, p0, Lhqz;->c:Lovu;

    .line 6
    .line 7
    invoke-static {v0, v1, p0}, La;->W(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Lhqz;->a:Lhsm;

    .line 2
    .line 3
    iget-object v1, p0, Lhqz;->b:Lovw;

    .line 4
    .line 5
    iget-object p0, p0, Lhqz;->c:Lovu;

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    new-array v2, v2, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    aput-object v0, v2, v3

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    aput-object v1, v2, v0

    .line 15
    .line 16
    const/4 v0, 0x2

    .line 17
    aput-object p0, v2, v0

    .line 18
    .line 19
    const-class p0, Lhqz;

    .line 20
    .line 21
    invoke-static {v2, p0}, Lhoz;->d([Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method
