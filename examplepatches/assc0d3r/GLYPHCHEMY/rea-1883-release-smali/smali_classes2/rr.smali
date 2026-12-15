.class public final Lrr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lti;


# static fields
.field public static final a:Z


# instance fields
.field public final b:Lactd;

.field private final c:Lwn;

.field private final d:Lacth;

.field private final e:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lro;->a:Lya;

    .line 2
    .line 3
    const-class v0, Landroidx/camera/camera2/compat/quirk/TorchIsClosedAfterImageCapturingQuirk;

    .line 4
    .line 5
    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v0, 0x0

    .line 14
    :goto_0
    sput-boolean v0, Lrr;->a:Z

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lth;Lactd;Lwn;)V
    .locals 1

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "torchControl"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Lrr;->b:Lactd;

    .line 15
    .line 16
    iput-object p3, p0, Lrr;->c:Lwn;

    .line 17
    .line 18
    new-instance p2, Lmk;

    .line 19
    .line 20
    const/16 p3, 0x12

    .line 21
    .line 22
    invoke-direct {p2, p1, p3}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    new-instance p1, Lacto;

    .line 26
    .line 27
    invoke-direct {p1, p2}, Lacto;-><init>(Lacxh;)V

    .line 28
    .line 29
    .line 30
    iput-object p1, p0, Lrr;->d:Lacth;

    .line 31
    .line 32
    new-instance p1, Lmk;

    .line 33
    .line 34
    const/16 p2, 0x13

    .line 35
    .line 36
    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    new-instance p2, Lacto;

    .line 40
    .line 41
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 42
    .line 43
    .line 44
    iput-object p2, p0, Lrr;->e:Lacth;

    .line 45
    .line 46
    return-void
.end method

.method private final d()Luj;
    .locals 0

    .line 1
    iget-object p0, p0, Lrr;->e:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Luj;

    .line 8
    .line 9
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/util/List;ILaqz;IIILacvx;)Ljava/lang/Object;
    .locals 13

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Laqv;

    .line 23
    .line 24
    iget-object v3, p0, Lrr;->d:Lacth;

    .line 25
    .line 26
    invoke-interface {v3}, Lacth;->a()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v3, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    invoke-static {v2, p2, v3}, Lkz;->o(Laqv;IZ)I

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    const/4 v3, 0x2

    .line 41
    if-ne v2, v3, :cond_0

    .line 42
    .line 43
    iget-object v0, p0, Lrr;->c:Lwn;

    .line 44
    .line 45
    iget-object v0, v0, Lwn;->a:Lcdr;

    .line 46
    .line 47
    invoke-virtual {v0}, Lcdo;->c()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Ljava/lang/Integer;

    .line 52
    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    const/4 v2, 0x1

    .line 60
    if-ne v0, v2, :cond_1

    .line 61
    .line 62
    move v11, v2

    .line 63
    goto :goto_1

    .line 64
    :cond_0
    goto :goto_0

    .line 65
    :cond_1
    move v11, v1

    .line 66
    :goto_1
    invoke-direct {p0}, Lrr;->d()Luj;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    move-object v5, p1

    .line 71
    move v6, p2

    .line 72
    move-object/from16 v7, p3

    .line 73
    .line 74
    move/from16 v8, p4

    .line 75
    .line 76
    move/from16 v9, p5

    .line 77
    .line 78
    move/from16 v10, p6

    .line 79
    .line 80
    move-object/from16 v12, p7

    .line 81
    .line 82
    invoke-virtual/range {v4 .. v12}, Luj;->k(Ljava/util/List;ILaqz;IIIZLacvx;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrr;->d()Luj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iput p1, p0, Luj;->g:I

    .line 6
    .line 7
    return-void
.end method

.method public final c(II)Ljava/lang/Object;
    .locals 1

    .line 1
    invoke-direct {p0}, Lrr;->d()Luj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Ltr;

    .line 6
    .line 7
    invoke-direct {v0, p0, p1, p2}, Ltr;-><init>(Luj;II)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
