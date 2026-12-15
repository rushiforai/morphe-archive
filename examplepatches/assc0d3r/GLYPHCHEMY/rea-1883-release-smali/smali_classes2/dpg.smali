.class public final Ldpg;
.super Ldon;
.source "PG"


# static fields
.field public static final c:Ldpf;


# instance fields
.field private final d:Ldpk;

.field private final e:Landroid/service/personalcontext/insight/InsightDisplayDetails;

.field private final f:Ldrz;

.field private final g:Ljava/util/Collection;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ldpf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldpg;->c:Ldpf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ldpk;Landroid/service/personalcontext/insight/InsightDisplayDetails;Ldrz;Ljava/util/Collection;)V
    .locals 1

    .line 1
    sget-object v0, Ldov;->c:Ldov;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Ldon;-><init>(Ldov;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldpg;->d:Ldpk;

    .line 7
    .line 8
    iput-object p2, p0, Ldpg;->e:Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 9
    .line 10
    iput-object p3, p0, Ldpg;->f:Ldrz;

    .line 11
    .line 12
    iput-object p4, p0, Ldpg;->g:Ljava/util/Collection;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Collection;
    .locals 0

    .line 1
    iget-object p0, p0, Ldpg;->g:Ljava/util/Collection;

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
    instance-of v1, p1, Ldpg;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldpg;

    .line 10
    .line 11
    iget-object v1, p0, Ldpg;->d:Ldpk;

    .line 12
    .line 13
    iget-object v3, p1, Ldpg;->d:Ldpk;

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
    iget-object v1, p0, Ldpg;->e:Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 22
    .line 23
    iget-object v3, p1, Ldpg;->e:Landroid/service/personalcontext/insight/InsightDisplayDetails;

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
    iget-object v1, p0, Ldpg;->f:Ldrz;

    .line 32
    .line 33
    iget-object v3, p1, Ldpg;->f:Ldrz;

    .line 34
    .line 35
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-object p0, p0, Ldpg;->g:Ljava/util/Collection;

    .line 42
    .line 43
    iget-object p1, p1, Ldpg;->g:Ljava/util/Collection;

    .line 44
    .line 45
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    if-nez p0, :cond_1

    .line 50
    .line 51
    :cond_0
    move v0, v2

    .line 52
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Ldpg;->d:Ldpk;

    .line 2
    .line 3
    invoke-virtual {v0}, Ldpk;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Ldpg;->e:Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/service/personalcontext/insight/InsightDisplayDetails;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object v1, p0, Ldpg;->f:Ldrz;

    .line 17
    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {v1}, Ldrz;->hashCode()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    :goto_0
    mul-int/lit8 v0, v0, 0x1f

    .line 27
    .line 28
    add-int/2addr v0, v1

    .line 29
    mul-int/lit8 v0, v0, 0x1f

    .line 30
    .line 31
    iget-object p0, p0, Ldpg;->g:Ljava/util/Collection;

    .line 32
    .line 33
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    add-int/2addr v0, p0

    .line 38
    return v0
.end method
