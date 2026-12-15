.class public final Ldqq;
.super Ldon;
.source "PG"


# static fields
.field public static final c:Ldqp;


# instance fields
.field private final d:Ldqr;

.field private final e:Ljava/lang/String;

.field private final f:Ljava/util/Collection;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ldqp;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldqq;->c:Ldqp;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ldqr;Ljava/lang/String;Ljava/util/Collection;)V
    .locals 1

    .line 1
    const-string v0, "action"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "feedbackData"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sget-object v0, Ldov;->l:Ldov;

    .line 12
    .line 13
    invoke-direct {p0, v0}, Ldon;-><init>(Ldov;)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Ldqq;->d:Ldqr;

    .line 17
    .line 18
    iput-object p2, p0, Ldqq;->e:Ljava/lang/String;

    .line 19
    .line 20
    iput-object p3, p0, Ldqq;->f:Ljava/util/Collection;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Collection;
    .locals 0

    .line 1
    iget-object p0, p0, Ldqq;->f:Ljava/util/Collection;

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
    instance-of v1, p1, Ldqq;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldqq;

    .line 10
    .line 11
    iget-object v1, p0, Ldqq;->d:Ldqr;

    .line 12
    .line 13
    iget-object v3, p1, Ldqq;->d:Ldqr;

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Ldqq;->e:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v3, p1, Ldqq;->e:Ljava/lang/String;

    .line 20
    .line 21
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object p0, p0, Ldqq;->f:Ljava/util/Collection;

    .line 28
    .line 29
    iget-object p1, p1, Ldqq;->f:Ljava/util/Collection;

    .line 30
    .line 31
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-nez p0, :cond_1

    .line 36
    .line 37
    :cond_0
    move v0, v2

    .line 38
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Ldqq;->d:Ldqr;

    .line 2
    .line 3
    invoke-virtual {v0}, Ldqr;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Ldqq;->e:Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object p0, p0, Ldqq;->f:Ljava/util/Collection;

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method
