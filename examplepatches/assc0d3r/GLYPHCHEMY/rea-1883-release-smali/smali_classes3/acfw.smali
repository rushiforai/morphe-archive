.class public final Lacfw;
.super Lacgd;
.source "PG"


# static fields
.field public static final a:Ljava/nio/ByteBuffer;

.field static final b:Labyy;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final c:Labyy;

.field static final d:Labyy;


# instance fields
.field public final e:Ljava/lang/String;

.field public final f:Ljava/lang/String;

.field public final g:Lacoc;

.field public final h:Ljava/util/concurrent/Executor;

.field public final i:Lacca;

.field public final j:Lacfy;

.field public final k:Ljava/lang/Runnable;

.field public l:Lorg/chromium/net/BidirectionalStream;

.field public final m:Z

.field public final n:Ljava/lang/Object;

.field public final o:Ljava/util/Collection;

.field public final p:Lacfv;

.field final q:I

.field public r:Lacfq;

.field private final w:Lacfu;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    sput-object v0, Lacfw;->a:Ljava/nio/ByteBuffer;

    .line 7
    .line 8
    new-instance v0, Labyy;

    .line 9
    .line 10
    const-string v1, "cronet-annotation"

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-direct {v0, v1, v2}, Labyy;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lacfw;->b:Labyy;

    .line 17
    .line 18
    new-instance v0, Labyy;

    .line 19
    .line 20
    const-string v1, "cronet-annotations"

    .line 21
    .line 22
    invoke-direct {v0, v1, v2}, Labyy;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lacfw;->c:Labyy;

    .line 26
    .line 27
    const/16 v0, 0x1000

    .line 28
    .line 29
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    new-instance v1, Labyy;

    .line 34
    .line 35
    const-string v2, "cronet-read-buffer-size"

    .line 36
    .line 37
    invoke-direct {v1, v2, v0}, Labyy;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    sput-object v1, Lacfw;->d:Labyy;

    .line 41
    .line 42
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/concurrent/Executor;Lacca;Lacfy;Ljava/lang/Runnable;Ljava/lang/Object;ILacce;Lacoc;Labyz;Lacoj;)V
    .locals 7

    .line 1
    new-instance v1, Lacqe;

    const/4 v6, 0x1

    invoke-direct {v1, v6}, Lacqe;-><init>(I)V

    move-object v0, p0

    move-object v4, p4

    move-object/from16 v2, p10

    move-object/from16 v5, p11

    move-object/from16 v3, p12

    invoke-direct/range {v0 .. v5}, Lacgd;-><init>(Lacoo;Lacoc;Lacoj;Lacca;Labyz;)V

    new-instance v1, Lacfu;

    .line 2
    invoke-direct {v1, p0}, Lacfu;-><init>(Lacfw;)V

    iput-object v1, p0, Lacfw;->w:Lacfu;

    iput-object p1, p0, Lacfw;->e:Ljava/lang/String;

    iput-object p2, p0, Lacfw;->f:Ljava/lang/String;

    iput-object v2, p0, Lacfw;->g:Lacoc;

    iput-object p3, p0, Lacfw;->h:Ljava/util/concurrent/Executor;

    const-string p1, "headers"

    .line 3
    invoke-static {p4, p1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    iput-object p4, p0, Lacfw;->i:Lacca;

    iput-object p5, p0, Lacfw;->j:Lacfy;

    iput-object p6, p0, Lacfw;->k:Ljava/lang/Runnable;

    move-object/from16 p1, p9

    iget-object p1, p1, Lacce;->a:Laccd;

    sget-object p2, Laccd;->a:Laccd;

    if-eq p1, p2, :cond_0

    const/4 v6, 0x0

    :cond_0
    iput-boolean v6, p0, Lacfw;->m:Z

    sget-object p1, Lacfw;->b:Labyy;

    .line 4
    invoke-virtual {v5, p1}, Labyz;->f(Labyy;)Ljava/lang/Object;

    move-result-object p1

    iput-object p1, p0, Lacfw;->n:Ljava/lang/Object;

    sget-object p1, Lacfw;->c:Labyy;

    .line 5
    invoke-virtual {v5, p1}, Labyz;->f(Labyy;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/util/Collection;

    iput-object p1, p0, Lacfw;->o:Ljava/util/Collection;

    .line 6
    new-instance p1, Lacfv;

    move-object p2, p0

    move-object p5, p7

    move p3, p8

    move-object/from16 p6, p12

    move-object p4, v2

    invoke-direct/range {p1 .. p6}, Lacfv;-><init>(Lacfw;ILacoc;Ljava/lang/Object;Lacoj;)V

    iput-object p1, p0, Lacfw;->p:Lacfv;

    sget-object p1, Lacfw;->d:Labyy;

    .line 7
    invoke-virtual {v5, p1}, Labyz;->f(Labyy;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Integer;

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    iput p1, p0, Lacfw;->q:I

    .line 8
    invoke-virtual {p0}, Lacgg;->f()V

    return-void
.end method


# virtual methods
.method public final a()Labyv;
    .locals 0

    .line 1
    sget-object p0, Labyv;->a:Labyv;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final synthetic p()Lacgb;
    .locals 0

    .line 1
    iget-object p0, p0, Lacfw;->w:Lacfu;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final synthetic q()Lacgf;
    .locals 0

    .line 1
    iget-object p0, p0, Lacfw;->p:Lacfv;

    .line 2
    .line 3
    return-object p0
.end method

.method public final r(Lacdg;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacfw;->j:Lacfy;

    .line 2
    .line 3
    invoke-virtual {v0, p0, p1}, Lacfy;->a(Lacfw;Lacdg;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final s(Ljava/nio/ByteBuffer;ZZ)V
    .locals 1

    .line 1
    iget-object v0, p0, Lacfw;->l:Lorg/chromium/net/BidirectionalStream;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2}, Lorg/chromium/net/BidirectionalStream;->write(Ljava/nio/ByteBuffer;Z)V

    .line 6
    .line 7
    .line 8
    if-eqz p3, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lacfw;->l:Lorg/chromium/net/BidirectionalStream;

    .line 11
    .line 12
    invoke-virtual {p0}, Lorg/chromium/net/BidirectionalStream;->flush()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method protected final synthetic t()Lacgf;
    .locals 0

    .line 1
    iget-object p0, p0, Lacfw;->p:Lacfv;

    .line 2
    .line 3
    return-object p0
.end method
