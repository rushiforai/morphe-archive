.class public final Lmmk;
.super Lkwf;
.source "PG"


# instance fields
.field private final c:Lmme;

.field private final d:Ljava/util/Map;

.field private final e:J


# direct methods
.method public constructor <init>(Lmme;Ljava/util/Map;J)V
    .locals 1

    .line 1
    const-string v0, "clientId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "labelMixin"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p0, v0}, Lkwf;-><init>([B)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lmmk;->c:Lmme;

    .line 16
    .line 17
    iput-object p2, p0, Lmmk;->d:Ljava/util/Map;

    .line 18
    .line 19
    iput-wide p3, p0, Lmmk;->e:J

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lmmk;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lmmk;

    .line 10
    .line 11
    iget-object v1, p0, Lmmk;->c:Lmme;

    .line 12
    .line 13
    iget-object v3, p1, Lmmk;->c:Lmme;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lmmk;->d:Ljava/util/Map;

    .line 22
    .line 23
    iget-object v3, p1, Lmmk;->d:Ljava/util/Map;

    .line 24
    .line 25
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-wide v3, p0, Lmmk;->e:J

    .line 32
    .line 33
    iget-wide p0, p1, Lmmk;->e:J

    .line 34
    .line 35
    cmp-long p0, v3, p0

    .line 36
    .line 37
    if-eqz p0, :cond_1

    .line 38
    .line 39
    :cond_0
    move v0, v2

    .line 40
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Lmmk;->c:Lmme;

    .line 2
    .line 3
    invoke-virtual {v0}, Lmme;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Lmmk;->d:Ljava/util/Map;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-wide v1, p0, Lmmk;->e:J

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-static {v1, v2}, La;->j(J)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method
