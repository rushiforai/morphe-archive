.class public final Larm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Latk;
.implements Larq;
.implements Lavt;


# static fields
.field public static final a:Laqw;

.field public static final b:Laqw;

.field public static final c:Laqw;

.field public static final d:Laqw;

.field public static final e:Laqw;

.field public static final f:Laqw;


# instance fields
.field private final h:Lasc;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Laqw;

    .line 2
    .line 3
    const-class v1, Lalm;

    .line 4
    .line 5
    const-string v2, "camerax.core.imageAnalysis.backpressureStrategy"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v1, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Larm;->a:Laqw;

    .line 12
    .line 13
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 14
    .line 15
    new-instance v1, Laqw;

    .line 16
    .line 17
    const-string v2, "camerax.core.imageAnalysis.imageQueueDepth"

    .line 18
    .line 19
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    sput-object v1, Larm;->b:Laqw;

    .line 23
    .line 24
    new-instance v0, Laqw;

    .line 25
    .line 26
    const-string v1, "camerax.core.imageAnalysis.imageReaderProxyProvider"

    .line 27
    .line 28
    const-class v2, Lamn;

    .line 29
    .line 30
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sput-object v0, Larm;->c:Laqw;

    .line 34
    .line 35
    new-instance v0, Laqw;

    .line 36
    .line 37
    const-string v1, "camerax.core.imageAnalysis.outputImageFormat"

    .line 38
    .line 39
    const-class v2, Lalp;

    .line 40
    .line 41
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Larm;->d:Laqw;

    .line 45
    .line 46
    new-instance v0, Laqw;

    .line 47
    .line 48
    const-string v1, "camerax.core.imageAnalysis.onePixelShiftEnabled"

    .line 49
    .line 50
    const-class v2, Ljava/lang/Boolean;

    .line 51
    .line 52
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    sput-object v0, Larm;->e:Laqw;

    .line 56
    .line 57
    new-instance v0, Laqw;

    .line 58
    .line 59
    const-string v1, "camerax.core.imageAnalysis.outputImageRotationEnabled"

    .line 60
    .line 61
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    sput-object v0, Larm;->f:Laqw;

    .line 65
    .line 66
    return-void
.end method

.method public constructor <init>(Lasc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Larm;->h:Lasc;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic A()Lasq;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->t(Latk;)Lasq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic B()I
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->u(Latk;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic C()I
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->v(Latk;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic D()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->w(Latk;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic E()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->x(Latk;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic F()I
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->a(Larq;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final G()Lamn;
    .locals 2

    .line 1
    sget-object v0, Larm;->c:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p0, v0, v1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lamn;

    .line 9
    .line 10
    return-object p0
.end method

.method public final synthetic H()Laxn;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->b(Larq;)Laxn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final I(Ljava/lang/Boolean;)Ljava/lang/Boolean;
    .locals 1

    .line 1
    sget-object v0, Larm;->f:Laqw;

    .line 2
    .line 3
    invoke-static {p0, v0, p1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    return-object p0
.end method

.method public final synthetic J()Z
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->d(Larq;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic K()I
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->e(Larq;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final L()I
    .locals 2

    .line 1
    sget-object v0, Larm;->a:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-static {p0, v0, v1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final synthetic M()Ljava/util/List;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->f(Larq;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic N()Landroid/util/Size;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->g(Larq;)Landroid/util/Size;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic O()Landroid/util/Size;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->h(Larq;)Landroid/util/Size;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic P()I
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->i(Larq;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final Q()I
    .locals 2

    .line 1
    sget-object v0, Larm;->d:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-static {p0, v0, v1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final synthetic R()Laxn;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->j(Larq;)Laxn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic S()Ljava/util/List;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->k(Larq;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic T()Landroid/util/Size;
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->l(Larq;)Landroid/util/Size;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic U()I
    .locals 0

    .line 1
    invoke-static {p0}, Larp;->m(Larq;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic V(Laqw;)Laqy;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->C(Lask;Laqw;)Laqy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final W()Laqz;
    .locals 0

    .line 1
    iget-object p0, p0, Larm;->h:Lasc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic a(Landroid/util/Size;)I
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->i(Latk;Landroid/util/Size;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Larm;->Q()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x4

    .line 6
    if-ne p0, v0, :cond_0

    .line 7
    .line 8
    const/16 p0, 0x22

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/16 p0, 0x23

    .line 12
    .line 13
    :goto_0
    return p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->j(Latk;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic d()I
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->K(Laro;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic e()I
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->k(Latk;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic f(Landroid/util/Range;)Landroid/util/Range;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->l(Latk;Landroid/util/Range;)Landroid/util/Range;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic g()Lalf;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->L(Laro;)Lalf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic h()Laoz;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->m(Latk;)Laoz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic k()Lata;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->n(Latk;)Lata;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic l()Latm;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->o(Latk;)Latm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic m(Laqw;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic o(Laqw;Laqy;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lauh;->F(Lask;Laqw;Laqy;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic p()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Laus;->l(Lavs;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic q(Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Laus;->m(Lavs;Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic r()Ljava/util/List;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->M(Laro;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic s(Laqw;)Ljava/util/Set;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->G(Lask;Laqw;)Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic t()Ljava/util/Set;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->H(Lask;)Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic u(Ljava/lang/String;Laqx;)V
    .locals 0

    .line 1
    invoke-static {p0, p2}, Lauh;->J(Lask;Laqx;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic v(Laqw;)Z
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lauh;->I(Lask;Laqw;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic w()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->p(Latk;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic x()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->q(Latk;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic y()Lasu;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->r(Latk;)Lasu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic z()Lbmy;
    .locals 0

    .line 1
    invoke-static {p0}, Lauh;->s(Latk;)Lbmy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
