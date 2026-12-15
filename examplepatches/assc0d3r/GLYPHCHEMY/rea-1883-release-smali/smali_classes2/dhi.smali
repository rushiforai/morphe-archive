.class public final Ldhi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldhl;


# instance fields
.field private final a:Ldhb;

.field private final b:Ldhb;


# direct methods
.method public constructor <init>(Ldhb;Ldhb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldhi;->a:Ldhb;

    .line 5
    .line 6
    iput-object p2, p0, Ldhi;->b:Ldhb;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ldfy;
    .locals 2

    .line 1
    iget-object v0, p0, Ldhi;->b:Ldhb;

    .line 2
    .line 3
    iget-object p0, p0, Ldhi;->a:Ldhb;

    .line 4
    .line 5
    new-instance v1, Ldgl;

    .line 6
    .line 7
    invoke-virtual {p0}, Ldhb;->a()Ldfy;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {v0}, Ldhb;->a()Ldfy;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-direct {v1, p0, v0}, Ldgl;-><init>(Ldfy;Ldfy;)V

    .line 16
    .line 17
    .line 18
    return-object v1
.end method

.method public final b()Ljava/util/List;
    .locals 1

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    const-string v0, "Cannot call getKeyframes on AnimatableSplitDimensionPathValue."

    .line 4
    .line 5
    invoke-direct {p0, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final c()Z
    .locals 1

    .line 1
    iget-object v0, p0, Ldhi;->a:Ldhb;

    .line 2
    .line 3
    invoke-virtual {v0}, Ldhm;->c()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ldhi;->b:Ldhb;

    .line 10
    .line 11
    invoke-virtual {p0}, Ldhm;->c()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method
