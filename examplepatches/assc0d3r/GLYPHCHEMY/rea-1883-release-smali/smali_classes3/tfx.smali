.class public final Ltfx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lycf;

.field public final c:Ltad;

.field public final d:Ltev;

.field public final e:Ltgj;

.field public final f:Ltfu;

.field public final g:J

.field public final h:Ltjy;

.field public final i:Lycb;

.field public final j:Lbdi;

.field public final k:Lybg;

.field public final l:Ltgq;

.field public final m:Ltfm;

.field public final n:Lspw;

.field public o:Lesx;

.field public volatile p:Z

.field public final q:Ljava/lang/String;

.field public final r:Ltac;

.field public final s:Laawq;

.field public t:Lmou;

.field public final u:Limy;

.field public final v:Lyld;

.field public final w:Luci;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltfx;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lyld;Ltjy;Ltea;Lucg;Lya;Luci;Ltad;Ltgq;Lycf;Ltfm;Limy;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v1, Lybg;

    invoke-direct {v1}, Lybg;-><init>()V

    iput-object v1, p0, Ltfx;->k:Lybg;

    const/4 v1, 0x0

    iput-boolean v1, p0, Ltfx;->p:Z

    new-instance v1, Ltfr;

    invoke-direct {v1, p0}, Ltfr;-><init>(Ltfx;)V

    iput-object v1, p0, Ltfx;->r:Ltac;

    .line 2
    sget-object v1, Laawq;->a:Laawq;

    .line 3
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 4
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 5
    check-cast v2, Laawq;

    const-wide/16 v3, 0x1

    iput-wide v3, v2, Laawq;->b:J

    .line 6
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Laawq;

    iput-object v1, p0, Ltfx;->s:Laawq;

    iput-object p10, p0, Ltfx;->b:Lycf;

    iput-object p2, p0, Ltfx;->v:Lyld;

    iget-object p2, p6, Lya;->a:Ljava/lang/Object;

    check-cast p2, Ljava/util/concurrent/atomic/AtomicLong;

    .line 7
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicLong;->getAndIncrement()J

    move-result-wide v1

    iput-wide v1, p0, Ltfx;->g:J

    iput-object p8, p0, Ltfx;->c:Ltad;

    iput-object p9, p0, Ltfx;->l:Ltgq;

    move-object/from16 p2, p11

    iput-object p2, p0, Ltfx;->m:Ltfm;

    iget-object p2, p3, Ltjy;->g:Lkyd;

    .line 8
    invoke-interface {p4, p1, v1, v2, p2}, Ltea;->a(Ljava/lang/String;JLkyd;)Ltev;

    move-result-object p1

    iput-object p1, p0, Ltfx;->d:Ltev;

    iput-object p7, p0, Ltfx;->w:Luci;

    .line 9
    invoke-virtual {p7}, Luci;->n()Lszc;

    move-result-object p2

    iget-object p2, p2, Lszc;->c:Lesx;

    iput-object p2, p0, Ltfx;->o:Lesx;

    new-instance p2, Ltfu;

    .line 10
    invoke-direct {p2, p0}, Ltfu;-><init>(Ltfx;)V

    iput-object p2, p0, Ltfx;->f:Ltfu;

    iput-object p3, p0, Ltfx;->h:Ltjy;

    new-instance p2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    invoke-direct {p2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    new-instance p4, Lpx;

    const/16 v3, 0x10

    const/4 v4, 0x0

    invoke-direct {p4, p0, p2, v3, v4}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 12
    invoke-static {p4}, Lbou;->C(Lbdk;)Lycb;

    move-result-object p4

    new-instance v3, Llax;

    const/16 v4, 0x14

    invoke-direct {v3, v4}, Llax;-><init>(I)V

    const-class v4, Ljava/lang/Throwable;

    .line 13
    invoke-static {p4, v4, v3, p10}, Lxzi;->g(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object p4

    iput-object p4, p0, Ltfx;->i:Lycb;

    .line 14
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    move-result-object p4

    if-eqz p4, :cond_0

    .line 15
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Lbdi;

    iput-object p2, p0, Ltfx;->j:Lbdi;

    new-instance p2, Ljava/lang/StringBuilder;

    const-string p4, "Oration#"

    .line 16
    invoke-direct {p2, p4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    iput-object p2, p0, Ltfx;->q:Ljava/lang/String;

    new-instance p2, Lacjv;

    .line 17
    invoke-direct {p2, p0}, Lacjv;-><init>(Ltfx;)V

    iget-object p4, p5, Lucg;->a:Ljava/lang/Object;

    .line 18
    invoke-static {}, Lnqj;->c()Lycf;

    move-result-object p5

    check-cast p4, Lucg;

    iget-object p4, p4, Lucg;->a:Ljava/lang/Object;

    check-cast p4, Labuc;

    iget-object p4, p4, Labuc;->a:Ljava/lang/Object;

    .line 19
    check-cast p4, Lucg;

    .line 20
    new-instance v0, Ltgj;

    move-object p8, p1

    move-object p9, p2

    move-object p7, p3

    move-object/from16 p11, p4

    move-object p10, p5

    move-object p4, v0

    move-wide p5, v1

    invoke-direct/range {p4 .. p11}, Ltgj;-><init>(JLtjy;Ltev;Lacjv;Lycf;Lucg;)V

    iput-object p4, p0, Ltfx;->e:Ltgj;

    new-instance p1, Ltfv;

    .line 21
    invoke-direct {p1, p0}, Ltfv;-><init>(Ltfx;)V

    iput-object p1, p0, Ltfx;->n:Lspw;

    move-object/from16 p1, p12

    iput-object p1, p0, Ltfx;->u:Limy;

    return-void

    .line 22
    :cond_0
    sget-object p0, Ltfx;->a:Lxhg;

    .line 23
    sget-object p1, Lood;->a:Lood;

    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    move-result-object p0

    const/16 p1, 0x99

    const-string p2, "Oration.java"

    const-string p3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration"

    const-string p4, "<init>"

    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p0

    check-cast p0, Lxhd;

    const-string p1, "streamClosedCompleterSetter is null. Unable to set orationResponseStreamCompleter"

    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "streamClosedCompleterSetter is null"

    .line 24
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/lang/Runnable;)V
    .locals 3

    .line 1
    new-instance v0, Lkfv;

    .line 2
    .line 3
    const/16 v1, 0x11

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p2, v1, v2}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    iget-object p2, p0, Ltfx;->k:Lybg;

    .line 10
    .line 11
    iget-object v1, p0, Ltfx;->b:Lycf;

    .line 12
    .line 13
    invoke-virtual {p2, v0, v1}, Lybg;->a(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    const/4 v0, 0x2

    .line 18
    new-array v0, v0, [Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    aput-object p1, v0, v1

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    aput-object p0, v0, p1

    .line 25
    .line 26
    const-string p0, "%s in %s FAILED [SD]"

    .line 27
    .line 28
    invoke-static {p2, p0, v0}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final b(Ltfw;Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    new-instance v0, Luuk;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ltfs;

    .line 7
    .line 8
    invoke-direct {v0, p0, p1, p2}, Ltfs;-><init>(Ltfx;Ltfw;Ljava/lang/Throwable;)V

    .line 9
    .line 10
    .line 11
    const-string p1, "Stopping"

    .line 12
    .line 13
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Oration#"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-wide v1, p0, Ltfx;->g:J

    .line 9
    .line 10
    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
