.class public final Larn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Latk;
.implements Larq;
.implements Lavl;


# static fields
.field public static final a:Laqw;

.field public static final b:Laqw;

.field public static final c:Laqw;

.field public static final d:Laqw;

.field public static final e:Laqw;

.field public static final f:Laqw;

.field public static final g:Laqw;

.field public static final h:Laqw;

.field public static final i:Laqw;

.field public static final j:Laqw;

.field public static final k:Laqw;


# instance fields
.field private final H:Lasc;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 2
    .line 3
    new-instance v1, Laqw;

    .line 4
    .line 5
    const-string v2, "camerax.core.imageCapture.captureMode"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    sput-object v1, Larn;->a:Laqw;

    .line 12
    .line 13
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 14
    .line 15
    new-instance v1, Laqw;

    .line 16
    .line 17
    const-string v2, "camerax.core.imageCapture.flashMode"

    .line 18
    .line 19
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    sput-object v1, Larn;->b:Laqw;

    .line 23
    .line 24
    new-instance v0, Laqw;

    .line 25
    .line 26
    const-string v1, "camerax.core.imageCapture.captureBundle"

    .line 27
    .line 28
    const-class v2, Laqt;

    .line 29
    .line 30
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sput-object v0, Larn;->c:Laqw;

    .line 34
    .line 35
    new-instance v0, Laqw;

    .line 36
    .line 37
    const-string v1, "camerax.core.imageCapture.bufferFormat"

    .line 38
    .line 39
    const-class v2, Ljava/lang/Integer;

    .line 40
    .line 41
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Larn;->d:Laqw;

    .line 45
    .line 46
    new-instance v0, Laqw;

    .line 47
    .line 48
    const-string v1, "camerax.core.imageCapture.outputFormat"

    .line 49
    .line 50
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    sput-object v0, Larn;->e:Laqw;

    .line 54
    .line 55
    new-instance v0, Laqw;

    .line 56
    .line 57
    const-string v1, "camerax.core.imageCapture.maxCaptureStages"

    .line 58
    .line 59
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    new-instance v0, Laqw;

    .line 63
    .line 64
    const-string v1, "camerax.core.imageCapture.imageReaderProxyProvider"

    .line 65
    .line 66
    const-class v2, Lamn;

    .line 67
    .line 68
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Larn;->f:Laqw;

    .line 72
    .line 73
    sget-object v0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 74
    .line 75
    new-instance v1, Laqw;

    .line 76
    .line 77
    const-string v2, "camerax.core.imageCapture.useSoftwareJpegEncoder"

    .line 78
    .line 79
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    sput-object v1, Larn;->g:Laqw;

    .line 83
    .line 84
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 85
    .line 86
    new-instance v1, Laqw;

    .line 87
    .line 88
    const-string v2, "camerax.core.imageCapture.flashType"

    .line 89
    .line 90
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    sput-object v1, Larn;->h:Laqw;

    .line 94
    .line 95
    sget-object v0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 96
    .line 97
    new-instance v1, Laqw;

    .line 98
    .line 99
    const-string v2, "camerax.core.imageCapture.jpegCompressionQuality"

    .line 100
    .line 101
    invoke-direct {v1, v2, v0, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    new-instance v0, Laqw;

    .line 105
    .line 106
    const-string v1, "camerax.core.imageCapture.screenFlash"

    .line 107
    .line 108
    const-class v2, Lamc;

    .line 109
    .line 110
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Larn;->i:Laqw;

    .line 114
    .line 115
    new-instance v0, Laqw;

    .line 116
    .line 117
    const-string v1, "camerax.core.useCase.postviewResolutionSelector"

    .line 118
    .line 119
    const-class v2, Laxn;

    .line 120
    .line 121
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    sput-object v0, Larn;->j:Laqw;

    .line 125
    .line 126
    new-instance v0, Laqw;

    .line 127
    .line 128
    const-string v1, "camerax.core.useCase.isPostviewEnabled"

    .line 129
    .line 130
    const-class v2, Ljava/lang/Boolean;

    .line 131
    .line 132
    invoke-direct {v0, v1, v2, v3}, Laqw;-><init>(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    sput-object v0, Larn;->k:Laqw;

    .line 136
    .line 137
    return-void
.end method

.method public constructor <init>(Lasc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Larn;->H:Lasc;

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

.method public final G()I
    .locals 1

    .line 1
    sget-object v0, Larn;->a:Laqw;

    .line 2
    .line 3
    invoke-static {p0, v0}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Integer;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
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

.method public final I()Z
    .locals 1

    .line 1
    sget-object v0, Larn;->a:Laqw;

    .line 2
    .line 3
    invoke-static {p0, v0}, Lauh;->I(Lask;Laqw;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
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
    iget-object p0, p0, Larn;->H:Lasc;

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
    sget-object v0, Larn;->l:Laqw;

    .line 2
    .line 3
    invoke-static {p0, v0}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Integer;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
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
