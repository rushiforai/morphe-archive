.class public final Lcvh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:Z

.field public c:Z

.field private d:Ldcb;

.field private final e:Ljava/util/Set;

.field private f:I


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ldcb;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ldcb;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcvh;->d:Ldcb;

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    iput v0, p0, Lcvh;->f:I

    .line 14
    .line 15
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lcvh;->e:Ljava/util/Set;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a()Lcvj;
    .locals 12

    .line 1
    iget-object v1, p0, Lcvh;->d:Ldcb;

    .line 2
    .line 3
    iget v2, p0, Lcvh;->f:I

    .line 4
    .line 5
    iget-boolean v3, p0, Lcvh;->a:Z

    .line 6
    .line 7
    iget-boolean v4, p0, Lcvh;->b:Z

    .line 8
    .line 9
    iget-boolean v5, p0, Lcvh;->c:Z

    .line 10
    .line 11
    iget-object p0, p0, Lcvh;->e:Ljava/util/Set;

    .line 12
    .line 13
    invoke-static {p0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 14
    .line 15
    .line 16
    move-result-object v11

    .line 17
    new-instance v0, Lcvj;

    .line 18
    .line 19
    const/4 v6, 0x0

    .line 20
    const-wide/16 v7, -0x1

    .line 21
    .line 22
    move-wide v9, v7

    .line 23
    invoke-direct/range {v0 .. v11}, Lcvj;-><init>(Ldcb;IZZZZJJLjava/util/Set;)V

    .line 24
    .line 25
    .line 26
    return-object v0
.end method

.method public final b(I)V
    .locals 1

    .line 1
    iput p1, p0, Lcvh;->f:I

    .line 2
    .line 3
    new-instance p1, Ldcb;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-direct {p1, v0}, Ldcb;-><init>(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lcvh;->d:Ldcb;

    .line 10
    .line 11
    return-void
.end method
