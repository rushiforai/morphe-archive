.class public final Ldpy;
.super Ldon;
.source "PG"


# static fields
.field public static final c:Ldpx;


# instance fields
.field private final d:Ldpz;

.field private final e:Z

.field private final f:Ljava/util/Collection;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ldpx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldpy;->c:Ldpx;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ldpz;ZLjava/util/Collection;)V
    .locals 1

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Ldov;->j:Ldov;

    .line 7
    .line 8
    invoke-direct {p0, v0}, Ldon;-><init>(Ldov;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Ldpy;->d:Ldpz;

    .line 12
    .line 13
    iput-boolean p2, p0, Ldpy;->e:Z

    .line 14
    .line 15
    iput-object p3, p0, Ldpy;->f:Ljava/util/Collection;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Collection;
    .locals 0

    .line 1
    iget-object p0, p0, Ldpy;->f:Ljava/util/Collection;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Landroid/os/Bundle;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Ldpy;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldpy;

    .line 10
    .line 11
    iget-object v1, p0, Ldpy;->d:Ldpz;

    .line 12
    .line 13
    iget-object v3, p1, Ldpy;->d:Ldpz;

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-boolean v1, p0, Ldpy;->e:Z

    .line 18
    .line 19
    iget-boolean v3, p1, Ldpy;->e:Z

    .line 20
    .line 21
    if-ne v1, v3, :cond_0

    .line 22
    .line 23
    iget-object p0, p0, Ldpy;->f:Ljava/util/Collection;

    .line 24
    .line 25
    iget-object p1, p1, Ldpy;->f:Ljava/util/Collection;

    .line 26
    .line 27
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-nez p0, :cond_1

    .line 32
    .line 33
    :cond_0
    move v0, v2

    .line 34
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Ldpy;->d:Ldpz;

    .line 2
    .line 3
    invoke-virtual {v0}, Ldpz;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Ldpy;->f:Ljava/util/Collection;

    .line 10
    .line 11
    iget-boolean p0, p0, Ldpy;->e:Z

    .line 12
    .line 13
    invoke-static {p0}, La;->i(Z)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    add-int/2addr v0, p0

    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method
