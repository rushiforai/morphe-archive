.class public final Ldrh;
.super Ldon;
.source "PG"


# static fields
.field public static final c:Ldrg;


# instance fields
.field private final d:Landroid/service/personalcontext/RenderToken;

.field private final e:Ljava/util/Collection;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ldrg;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldrh;->c:Ldrg;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/service/personalcontext/RenderToken;Ljava/util/Collection;)V
    .locals 1

    .line 1
    sget-object v0, Ldov;->i:Ldov;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Ldon;-><init>(Ldov;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldrh;->d:Landroid/service/personalcontext/RenderToken;

    .line 7
    .line 8
    iput-object p2, p0, Ldrh;->e:Ljava/util/Collection;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Collection;
    .locals 0

    .line 1
    iget-object p0, p0, Ldrh;->e:Ljava/util/Collection;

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
    instance-of v1, p1, Ldrh;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldrh;

    .line 10
    .line 11
    iget-object v1, p0, Ldrh;->d:Landroid/service/personalcontext/RenderToken;

    .line 12
    .line 13
    iget-object v3, p1, Ldrh;->d:Landroid/service/personalcontext/RenderToken;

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
    iget-object p0, p0, Ldrh;->e:Ljava/util/Collection;

    .line 22
    .line 23
    iget-object p1, p1, Ldrh;->e:Ljava/util/Collection;

    .line 24
    .line 25
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v0, v2

    .line 32
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 1

    .line 1
    iget-object v0, p0, Ldrh;->d:Landroid/service/personalcontext/RenderToken;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/service/personalcontext/RenderToken;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object p0, p0, Ldrh;->e:Ljava/util/Collection;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    add-int/2addr v0, p0

    .line 16
    return v0
.end method
