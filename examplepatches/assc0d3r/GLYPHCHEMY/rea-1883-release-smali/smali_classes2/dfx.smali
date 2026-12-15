.class final Ldfx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldfv;


# instance fields
.field private final a:Ldko;

.field private b:F


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/high16 v0, -0x40800000    # -1.0f

    .line 5
    .line 6
    iput v0, p0, Ldfx;->b:F

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Ldko;

    .line 14
    .line 15
    iput-object p1, p0, Ldfx;->a:Ldko;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()F
    .locals 0

    .line 1
    iget-object p0, p0, Ldfx;->a:Ldko;

    .line 2
    .line 3
    invoke-virtual {p0}, Ldko;->b()F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b()F
    .locals 0

    .line 1
    iget-object p0, p0, Ldfx;->a:Ldko;

    .line 2
    .line 3
    invoke-virtual {p0}, Ldko;->c()F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final c()Ldko;
    .locals 0

    .line 1
    iget-object p0, p0, Ldfx;->a:Ldko;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d(F)Z
    .locals 1

    .line 1
    iget v0, p0, Ldfx;->b:F

    .line 2
    .line 3
    cmpl-float v0, v0, p1

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iput p1, p0, Ldfx;->b:F

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final f(F)Z
    .locals 0

    .line 1
    iget-object p0, p0, Ldfx;->a:Ldko;

    .line 2
    .line 3
    invoke-virtual {p0}, Ldko;->f()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method
