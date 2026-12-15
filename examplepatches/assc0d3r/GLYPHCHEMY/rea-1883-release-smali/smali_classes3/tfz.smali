.class public final Ltfz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final A:Lj$/time/Duration;

.field public static final a:Lxhg;


# instance fields
.field private final B:Lsra;

.field private final C:Lj$/util/concurrent/ConcurrentHashMap;

.field public final b:Ljava/lang/String;

.field public final c:Lacsc;

.field public final d:Letd;

.field public final e:Ltad;

.field public final f:Ltev;

.field public final g:Ljava/util/Locale;

.field public final h:Ltgk;

.field public final i:Lycf;

.field public final j:Lsta;

.field public final k:Ltek;

.field public final l:Ljava/util/concurrent/atomic/AtomicReference;

.field public final m:Ljava/util/concurrent/atomic/AtomicReference;

.field public final n:Lj$/time/Duration;

.field public final o:Ltka;

.field public final p:Lwze;

.field public q:Lssm;

.field public r:Z

.field public s:Ltki;

.field public final t:Lkyd;

.field public final u:Ltjz;

.field public final v:Lvon;

.field public final w:Lya;

.field public final x:Lacjv;

.field public final y:Lacjv;

.field public final z:Llhc;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltfz;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "\\s"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 16
    .line 17
    .line 18
    const-wide/16 v0, 0x32

    .line 19
    .line 20
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Ltfz;->A:Lj$/time/Duration;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lacjv;Lacsc;Lya;Letd;Ltev;Lacjv;Ljava/util/Locale;Lwze;Lkyd;Ltad;Llhc;Ltgk;Llhc;Lssz;Lstp;Lsra;Lvon;Ltej;Ltet;Ltka;Lycf;)V
    .locals 9

    move-object v0, p6

    move-object/from16 v1, p8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v2, Ljava/util/concurrent/atomic/AtomicReference;

    sget-object v3, Ltfy;->a:Ltfy;

    invoke-direct {v2, v3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    iput-object v2, p0, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    const/4 v2, 0x0

    iput-boolean v2, p0, Ltfz;->r:Z

    iput-object p1, p0, Ltfz;->b:Ljava/lang/String;

    iput-object p2, p0, Ltfz;->x:Lacjv;

    iput-object p3, p0, Ltfz;->c:Lacsc;

    iput-object p4, p0, Ltfz;->w:Lya;

    iput-object p5, p0, Ltfz;->d:Letd;

    move-object/from16 p1, p7

    iput-object p1, p0, Ltfz;->y:Lacjv;

    iput-object v0, p0, Ltfz;->f:Ltev;

    iput-object v1, p0, Ltfz;->g:Ljava/util/Locale;

    move-object/from16 p1, p9

    iput-object p1, p0, Ltfz;->p:Lwze;

    .line 2
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    iput-object p1, p0, Ltfz;->C:Lj$/util/concurrent/ConcurrentHashMap;

    move-object/from16 p1, p11

    iput-object p1, p0, Ltfz;->e:Ltad;

    move-object/from16 p1, p13

    iput-object p1, p0, Ltfz;->h:Ltgk;

    move-object/from16 p1, p14

    iput-object p1, p0, Ltfz;->z:Llhc;

    move-object/from16 p1, p17

    iput-object p1, p0, Ltfz;->B:Lsra;

    move-object/from16 p1, p18

    iput-object p1, p0, Ltfz;->v:Lvon;

    move-object/from16 p1, p22

    iput-object p1, p0, Ltfz;->i:Lycf;

    iget p1, p5, Letd;->e:I

    const/4 p2, 0x1

    if-lez p1, :cond_0

    move v8, p2

    goto :goto_0

    :cond_0
    move v8, v2

    :goto_0
    new-instance v2, Ltki;

    .line 3
    sget-object v3, Lkxw;->a:Lkxw;

    .line 4
    sget-object v5, Lssh;->a:Lssh;

    .line 5
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v6

    .line 6
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v7

    move-object v4, v3

    invoke-direct/range {v2 .. v8}, Ltki;-><init>(Lkxw;Lkxw;Lssh;Lj$/util/Optional;Lj$/util/Optional;Z)V

    iput-object v2, p0, Ltfz;->s:Ltki;

    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    new-instance v2, Ltkl;

    .line 7
    sget-object v3, Lxed;->a:Lwyx;

    .line 8
    invoke-direct {v2, v3}, Ltkl;-><init>(Lwyx;)V

    invoke-direct {p1, v2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    iput-object p1, p0, Ltfz;->l:Ljava/util/concurrent/atomic/AtomicReference;

    move-object/from16 p1, p10

    iput-object p1, p0, Ltfz;->t:Lkyd;

    .line 9
    invoke-static {p1}, Lvki;->bf(Lkyd;)Z

    move-result v2

    if-ne p2, v2, :cond_1

    move-object/from16 v2, p15

    goto :goto_1

    :cond_1
    move-object/from16 v2, p16

    .line 10
    :goto_1
    invoke-interface {v2, v1, p5, p6}, Lssz;->a(Ljava/util/Locale;Letd;Ltev;)Lsta;

    move-result-object v2

    iput-object v2, p0, Ltfz;->j:Lsta;

    .line 11
    invoke-static {p1}, Lvki;->bf(Lkyd;)Z

    move-result p1

    if-ne p2, p1, :cond_2

    move-object/from16 p1, p19

    goto :goto_2

    :cond_2
    move-object/from16 p1, p20

    .line 12
    :goto_2
    invoke-interface {p1, p6}, Ltej;->a(Ltev;)Ltek;

    move-result-object p1

    iput-object p1, p0, Ltfz;->k:Ltek;

    iget-object p1, p5, Letd;->c:Lesx;

    if-nez p1, :cond_3

    .line 13
    sget-object p1, Lesx;->a:Lesx;

    .line 14
    :cond_3
    sget-object p2, Lszc;->a:Lszc;

    .line 15
    invoke-static {p1}, Lvki;->aW(Lesx;)Lszc;

    move-result-object p1

    move-object/from16 p2, p12

    .line 16
    invoke-virtual {p2, p1}, Llhc;->Q(Lszc;)Ltjz;

    move-result-object p1

    iput-object p1, p0, Ltfz;->u:Ltjz;

    .line 17
    invoke-virtual {p0}, Ltfz;->j()V

    sget-object p1, Ltfz;->A:Lj$/time/Duration;

    iput-object p1, p0, Ltfz;->n:Lj$/time/Duration;

    new-instance p1, Lxad;

    .line 18
    invoke-direct {p1}, Lxad;-><init>()V

    .line 19
    invoke-virtual {p1}, Lxad;->g()Lxaf;

    move-object/from16 p1, p21

    iput-object p1, p0, Ltfz;->o:Ltka;

    .line 20
    invoke-virtual {p0, v1}, Ltfz;->d(Ljava/util/Locale;)Lycb;

    return-void
.end method

.method public static a(Letw;)Lkzn;
    .locals 2

    .line 1
    iget-object p0, p0, Letw;->b:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0x26c788

    .line 8
    .line 9
    .line 10
    if-eq v0, v1, :cond_1

    .line 11
    .line 12
    const v1, 0x270002

    .line 13
    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    const v1, 0x760d227a

    .line 18
    .line 19
    .line 20
    if-ne v0, v1, :cond_2

    .line 21
    .line 22
    const-string v0, "CANCEL"

    .line 23
    .line 24
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-eqz p0, :cond_2

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const-string v0, "STOP"

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-eqz p0, :cond_2

    .line 38
    .line 39
    :goto_0
    sget-object p0, Lkzn;->u:Lkzn;

    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    const-string v0, "SEND"

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-eqz p0, :cond_2

    .line 49
    .line 50
    sget-object p0, Lkzn;->t:Lkzn;

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_2
    sget-object p0, Lkzn;->a:Lkzn;

    .line 54
    .line 55
    :goto_1
    return-object p0
.end method


# virtual methods
.method public final b()Lsse;
    .locals 5

    .line 1
    iget-object v0, p0, Ltfz;->s:Ltki;

    .line 2
    .line 3
    iget-object v0, v0, Ltki;->b:Lkxw;

    .line 4
    .line 5
    invoke-static {v0}, Lswf;->e(Lkxw;)Lkxw;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lkxw;->a:Lkxw;

    .line 10
    .line 11
    iget-object p0, p0, Ltfz;->s:Ltki;

    .line 12
    .line 13
    iget-object v2, p0, Ltki;->c:Lssh;

    .line 14
    .line 15
    iget-object p0, p0, Ltki;->b:Lkxw;

    .line 16
    .line 17
    invoke-static {p0}, Lswf;->f(Lkxw;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const-string v3, ""

    .line 22
    .line 23
    sget-object v4, Lssn;->a:Lssn;

    .line 24
    .line 25
    invoke-virtual {v2, p0, v3, v4}, Lssh;->a(Ljava/lang/String;Ljava/lang/String;Lssn;)Lssh;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object v2, Ladog;->a:Ladog;

    .line 30
    .line 31
    invoke-static {v0, v1, p0, v2}, Lsse;->a(Lkxw;Lkxw;Lssh;Ladog;)Lsse;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final c()Lssy;
    .locals 8

    .line 1
    new-instance v0, Lssy;

    .line 2
    .line 3
    iget-object v3, p0, Ltfz;->s:Ltki;

    .line 4
    .line 5
    sget-object v4, Lszb;->b:Lszb;

    .line 6
    .line 7
    iget-object v1, p0, Ltfz;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Ltkl;

    .line 14
    .line 15
    iget-object v5, v1, Ltkl;->a:Lwyx;

    .line 16
    .line 17
    iget-object v1, p0, Ltfz;->u:Ltjz;

    .line 18
    .line 19
    invoke-virtual {v1}, Ltjz;->f()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/4 v6, 0x0

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    invoke-virtual {v1}, Ltjz;->d()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    const-string v2, "com.google.android.gm"

    .line 31
    .line 32
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    const/4 v6, 0x1

    .line 39
    :cond_0
    iget-object v2, p0, Ltfz;->d:Letd;

    .line 40
    .line 41
    iget-object v1, p0, Ltfz;->g:Ljava/util/Locale;

    .line 42
    .line 43
    iget-object p0, p0, Ltfz;->e:Ltad;

    .line 44
    .line 45
    invoke-interface {p0}, Ltad;->a()Lkyi;

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    invoke-direct/range {v0 .. v7}, Lssy;-><init>(Ljava/util/Locale;Letd;Ltki;Lszb;Ljava/util/List;ZLkyi;)V

    .line 50
    .line 51
    .line 52
    return-object v0
.end method

.method public final d(Ljava/util/Locale;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Ljam;

    .line 6
    .line 7
    const/16 v2, 0x8

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, v2}, Ljam;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ltfz;->C:Lj$/util/concurrent/ConcurrentHashMap;

    .line 13
    .line 14
    invoke-static {p0, v0, v1}, Lj$/util/concurrent/ConcurrentMap$-EL;->computeIfAbsent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lycb;

    .line 19
    .line 20
    return-object p0
.end method

.method public final e(Ljava/lang/String;Lstd;Lspx;)Lycb;
    .locals 9

    .line 1
    iget-object v0, p2, Lstd;->c:Ljava/lang/String;

    .line 2
    .line 3
    iput-object v0, p3, Lspx;->d:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v0, p2, Lstd;->b:Lssx;

    .line 6
    .line 7
    iget-object v0, p2, Lstd;->a:Ljava/util/List;

    .line 8
    .line 9
    iget-object v0, p0, Ltfz;->s:Ltki;

    .line 10
    .line 11
    iget-boolean v0, v0, Ltki;->f:Z

    .line 12
    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Ltfz;->b()Lsse;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v1, p0, Ltfz;->w:Lya;

    .line 20
    .line 21
    iget-object v2, p0, Ltfz;->b:Ljava/lang/String;

    .line 22
    .line 23
    iget-object p3, p3, Lspx;->a:Lkxw;

    .line 24
    .line 25
    iget v3, p3, Lkxw;->f:I

    .line 26
    .line 27
    invoke-static {v3}, Labkn;->b(I)Labkn;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    if-nez v3, :cond_0

    .line 32
    .line 33
    sget-object v3, Labkn;->a:Labkn;

    .line 34
    .line 35
    :cond_0
    iget-object v4, v0, Lsse;->a:Lkxw;

    .line 36
    .line 37
    iget-object v5, v0, Lsse;->b:Lkxw;

    .line 38
    .line 39
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    iget-object v7, p0, Ltfz;->s:Ltki;

    .line 44
    .line 45
    iget-object v8, p3, Lkxw;->d:Laaxu;

    .line 46
    .line 47
    invoke-virtual/range {v1 .. v8}, Lya;->s(Ljava/lang/String;Labkn;Lkxw;Lkxw;Ljava/lang/String;Ltki;Ljava/util/List;)V

    .line 48
    .line 49
    .line 50
    invoke-static {v0}, Ltki;->r(Lsse;)Ltki;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-virtual {p0, p1}, Ltfz;->l(Ltki;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    iget-object p1, p0, Ltfz;->k:Ltek;

    .line 58
    .line 59
    invoke-virtual {p0}, Ltfz;->c()Lssy;

    .line 60
    .line 61
    .line 62
    move-result-object p3

    .line 63
    invoke-interface {p1, p2, p3}, Ltek;->b(Lstd;Lssy;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0, p2}, Ltfz;->h(Lstd;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0
.end method

.method public final f(Ljava/lang/String;Lwyx;Lspx;)Lycb;
    .locals 6

    .line 1
    iget-object v0, p0, Ltfz;->q:Lssm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Ltfz;->s:Ltki;

    .line 6
    .line 7
    iget-object v4, v1, Ltki;->c:Lssh;

    .line 8
    .line 9
    iget-object v1, v4, Lssh;->c:Lssn;

    .line 10
    .line 11
    iget-object v2, v1, Lssn;->c:Lssd;

    .line 12
    .line 13
    iget-object v3, v0, Lssm;->c:Ljava/util/Locale;

    .line 14
    .line 15
    iget-boolean v5, v0, Lssm;->g:Z

    .line 16
    .line 17
    invoke-static {p1, v3, p2, v5}, Lssd;->b(Ljava/lang/String;Ljava/util/Locale;Lwyx;Z)Lssd;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    invoke-virtual {v2, p2}, Lssd;->a(Lssd;)Lssd;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    invoke-static {p1}, Lssm;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-static {v1, p1}, Lssm;->d(Lssn;Ljava/lang/String;)Lwyx;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    iget v5, v0, Lssm;->k:I

    .line 34
    .line 35
    const-string v3, ""

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    invoke-virtual/range {v0 .. v5}, Lssm;->f(ILwyx;Ljava/lang/String;Lssh;I)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    new-array v1, v1, [Lycb;

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    aput-object p1, v1, v2

    .line 46
    .line 47
    invoke-static {v1}, Lxku;->aL([Lycb;)Laccp;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    new-instance v2, Lssi;

    .line 52
    .line 53
    invoke-direct {v2, v0, p1, v4, p2}, Lssi;-><init>(Lssm;Lycb;Lssh;Lssd;)V

    .line 54
    .line 55
    .line 56
    iget-object p1, v0, Lssm;->f:Ljava/util/concurrent/Executor;

    .line 57
    .line 58
    invoke-virtual {v1, v2, p1}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    new-instance p2, Ltcc;

    .line 63
    .line 64
    const/4 v0, 0x4

    .line 65
    const/4 v1, 0x0

    .line 66
    invoke-direct {p2, p0, p3, v0, v1}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 67
    .line 68
    .line 69
    iget-object p0, p0, Ltfz;->i:Lycf;

    .line 70
    .line 71
    invoke-static {p1, p2, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    return-object p0

    .line 76
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 77
    .line 78
    const-string p1, "Missing formatter"

    .line 79
    .line 80
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw p0
.end method

.method public final g(Ljava/lang/String;Lwyx;Lspx;)Lycb;
    .locals 7

    .line 1
    iget-object v0, p0, Ltfz;->q:Lssm;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Ltfz;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x2c8

    .line 14
    .line 15
    const-string p2, "OrationEventProcessor.java"

    .line 16
    .line 17
    const-string p3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    .line 18
    .line 19
    const-string v0, "handleDictatePartial"

    .line 20
    .line 21
    invoke-interface {p0, p3, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "Missing formatter for partial [SD]"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object p0, Lybx;->a:Lycb;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object v1, p0, Ltfz;->s:Ltki;

    .line 36
    .line 37
    iget-object v3, v1, Ltki;->c:Lssh;

    .line 38
    .line 39
    invoke-static {p1}, Lssm;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    iget-object v1, v3, Lssh;->c:Lssn;

    .line 44
    .line 45
    iget-object v4, v1, Lssn;->c:Lssd;

    .line 46
    .line 47
    iget-object v5, v0, Lssm;->c:Ljava/util/Locale;

    .line 48
    .line 49
    iget-boolean v6, v0, Lssm;->g:Z

    .line 50
    .line 51
    invoke-static {p1, v5, p2, v6}, Lssd;->b(Ljava/lang/String;Ljava/util/Locale;Lwyx;Z)Lssd;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {v4, p1}, Lssd;->a(Lssd;)Lssd;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    const-string p2, ""

    .line 60
    .line 61
    invoke-static {v1, p2}, Lssm;->d(Lssn;Ljava/lang/String;)Lwyx;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    iget v5, v0, Lssm;->k:I

    .line 66
    .line 67
    const/4 v1, 0x2

    .line 68
    move-object v4, v3

    .line 69
    move-object v3, v2

    .line 70
    move-object v2, p2

    .line 71
    invoke-virtual/range {v0 .. v5}, Lssm;->f(ILwyx;Ljava/lang/String;Lssh;I)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    move-object v2, v3

    .line 76
    move-object v3, v4

    .line 77
    new-instance v1, Ljan;

    .line 78
    .line 79
    const/4 v5, 0x6

    .line 80
    move-object v4, v1

    .line 81
    move-object v1, v0

    .line 82
    move-object v0, v4

    .line 83
    move-object v4, p1

    .line 84
    invoke-direct/range {v0 .. v5}, Ljan;-><init>(Lssm;Ljava/lang/String;Lssh;Lssd;I)V

    .line 85
    .line 86
    .line 87
    move-object p1, v0

    .line 88
    move-object v0, v1

    .line 89
    iget-object v0, v0, Lssm;->f:Ljava/util/concurrent/Executor;

    .line 90
    .line 91
    invoke-static {p2, p1, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    new-instance p2, Ltci;

    .line 96
    .line 97
    const/4 v0, 0x2

    .line 98
    const/4 v1, 0x0

    .line 99
    invoke-direct {p2, p0, p3, v0, v1}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 100
    .line 101
    .line 102
    iget-object p0, p0, Ltfz;->i:Lycf;

    .line 103
    .line 104
    invoke-static {p1, p2, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    :goto_0
    return-object p0
.end method

.method public final h(Lstd;)Lycb;
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    sget-object v0, Ltfz;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v3, 0x1fe

    .line 14
    .line 15
    const-string v4, "OrationEventProcessor.java"

    .line 16
    .line 17
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/OrationEventProcessor"

    .line 18
    .line 19
    const-string v6, "runExecutionStage"

    .line 20
    .line 21
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    iget-object v3, v2, Lstd;->a:Ljava/util/List;

    .line 28
    .line 29
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    new-instance v5, Ltcj;

    .line 34
    .line 35
    const/4 v6, 0x4

    .line 36
    invoke-direct {v5, v6}, Ltcj;-><init>(I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    const-string v5, ", "

    .line 44
    .line 45
    invoke-static {v5}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    const-string v5, "Running execution for ClientOps: %s [SD]"

    .line 54
    .line 55
    invoke-interface {v0, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_0

    .line 63
    .line 64
    sget-object v0, Lybx;->a:Lycb;

    .line 65
    .line 66
    return-object v0

    .line 67
    :cond_0
    iget-object v5, v1, Ltfz;->B:Lsra;

    .line 68
    .line 69
    iget v15, v2, Lstd;->e:I

    .line 70
    .line 71
    iget-object v7, v1, Ltfz;->g:Ljava/util/Locale;

    .line 72
    .line 73
    iget-object v8, v1, Ltfz;->c:Lacsc;

    .line 74
    .line 75
    iget-object v9, v1, Ltfz;->y:Lacjv;

    .line 76
    .line 77
    iget-object v10, v1, Ltfz;->u:Ltjz;

    .line 78
    .line 79
    iget-object v11, v1, Ltfz;->e:Ltad;

    .line 80
    .line 81
    new-instance v6, Lsrc;

    .line 82
    .line 83
    new-instance v12, Lacjv;

    .line 84
    .line 85
    invoke-direct {v12, v1}, Lacjv;-><init>(Ltfz;)V

    .line 86
    .line 87
    .line 88
    iget-object v13, v1, Ltfz;->s:Ltki;

    .line 89
    .line 90
    iget-object v14, v1, Ltfz;->f:Ltev;

    .line 91
    .line 92
    invoke-direct/range {v6 .. v15}, Lsrc;-><init>(Ljava/util/Locale;Lacsc;Lacjv;Ltjz;Ltad;Lacjv;Ltki;Ltev;I)V

    .line 93
    .line 94
    .line 95
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-eqz v0, :cond_1

    .line 100
    .line 101
    sget-object v0, Lsra;->a:Lxhg;

    .line 102
    .line 103
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    check-cast v0, Lxhd;

    .line 108
    .line 109
    const/16 v4, 0x35

    .line 110
    .line 111
    const-string v5, "ClientOpExecutor.java"

    .line 112
    .line 113
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/ClientOpExecutor"

    .line 114
    .line 115
    const-string v7, "executeSequentially"

    .line 116
    .line 117
    invoke-interface {v0, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v0, Lxhd;

    .line 122
    .line 123
    const-string v4, "clientOps cannot be an empty list [SD]"

    .line 124
    .line 125
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 129
    .line 130
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    goto :goto_1

    .line 135
    :cond_1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 136
    .line 137
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 146
    .line 147
    .line 148
    move-result-object v10

    .line 149
    :goto_0
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 150
    .line 151
    .line 152
    move-result v4

    .line 153
    if-eqz v4, :cond_2

    .line 154
    .line 155
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    check-cast v4, Lwoh;

    .line 160
    .line 161
    move-object v7, v6

    .line 162
    move-object v6, v4

    .line 163
    new-instance v4, Llay;

    .line 164
    .line 165
    const/4 v8, 0x2

    .line 166
    const/4 v9, 0x0

    .line 167
    invoke-direct/range {v4 .. v9}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 168
    .line 169
    .line 170
    move-object/from16 v16, v7

    .line 171
    .line 172
    move-object v7, v4

    .line 173
    move-object v4, v6

    .line 174
    move-object/from16 v6, v16

    .line 175
    .line 176
    iget-object v8, v5, Lsra;->b:Ljava/util/concurrent/Executor;

    .line 177
    .line 178
    invoke-virtual {v0, v7, v8}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    new-instance v7, Lreg;

    .line 183
    .line 184
    const/16 v9, 0x10

    .line 185
    .line 186
    invoke-direct {v7, v4, v9}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v0, v7, v8}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    goto :goto_0

    .line 194
    :cond_2
    :goto_1
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 195
    .line 196
    .line 197
    move-result-object v6

    .line 198
    new-instance v0, Llay;

    .line 199
    .line 200
    const/4 v4, 0x7

    .line 201
    const/4 v5, 0x0

    .line 202
    invoke-direct/range {v0 .. v5}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 203
    .line 204
    .line 205
    iget-object v1, v1, Ltfz;->i:Lycf;

    .line 206
    .line 207
    invoke-virtual {v6, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    return-object v0
.end method

.method public final i(Ljava/lang/String;)V
    .locals 8

    .line 1
    iget-object v5, p0, Ltfz;->s:Ltki;

    .line 2
    .line 3
    iget-object v4, v5, Ltki;->b:Lkxw;

    .line 4
    .line 5
    iget v0, v4, Lkxw;->f:I

    .line 6
    .line 7
    invoke-static {v0}, Labkn;->b(I)Labkn;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Labkn;->a:Labkn;

    .line 14
    .line 15
    :cond_0
    move-object v2, v0

    .line 16
    iget-object v1, p0, Ltfz;->b:Ljava/lang/String;

    .line 17
    .line 18
    iget-object v0, p0, Ltfz;->w:Lya;

    .line 19
    .line 20
    sget-object v3, Lkxw;->a:Lkxw;

    .line 21
    .line 22
    invoke-virtual/range {v0 .. v5}, Lya;->t(Ljava/lang/String;Labkn;Lkxw;Lkxw;Ltki;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Ltfz;->s:Ltki;

    .line 26
    .line 27
    iget-object v2, v0, Ltki;->a:Lkxw;

    .line 28
    .line 29
    iget-object v3, v0, Ltki;->b:Lkxw;

    .line 30
    .line 31
    iget-object v4, v0, Ltki;->c:Lssh;

    .line 32
    .line 33
    iget-object v5, v0, Ltki;->d:Lj$/util/Optional;

    .line 34
    .line 35
    new-instance v1, Ltki;

    .line 36
    .line 37
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    iget-boolean v7, v0, Ltki;->f:Z

    .line 42
    .line 43
    invoke-direct/range {v1 .. v7}, Ltki;-><init>(Lkxw;Lkxw;Lssh;Lj$/util/Optional;Lj$/util/Optional;Z)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0, v1}, Ltfz;->l(Ltki;)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ltfz;->q:Lssm;

    .line 3
    .line 4
    return-void
.end method

.method public final k(Ljava/util/Locale;)V
    .locals 2

    .line 1
    sget-object v0, Lkyr;->a:Lkyr;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {p1}, Lvki;->aS(Ljava/util/Locale;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v1, Lkyr;

    .line 17
    .line 18
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    iput-object p1, v1, Lkyr;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lkyr;

    .line 28
    .line 29
    sget-object v0, Lkza;->a:Lkza;

    .line 30
    .line 31
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {v0}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v1, Lkza;

    .line 41
    .line 42
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    iput-object p1, v1, Lkza;->d:Ljava/lang/Object;

    .line 46
    .line 47
    const/4 p1, 0x5

    .line 48
    iput p1, v1, Lkza;->c:I

    .line 49
    .line 50
    invoke-virtual {v0}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast p1, Lkza;

    .line 56
    .line 57
    const/4 v1, 0x1

    .line 58
    iput-boolean v1, p1, Lkza;->e:Z

    .line 59
    .line 60
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Lkza;

    .line 65
    .line 66
    iget-object p0, p0, Ltfz;->c:Lacsc;

    .line 67
    .line 68
    invoke-interface {p0, p1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    return-void
.end method

.method public final l(Ltki;)V
    .locals 1

    .line 1
    iget-object v0, p0, Ltfz;->s:Ltki;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ltki;->a(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ltfz;->s:Ltki;

    .line 10
    .line 11
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Ltfz;->s:Ltki;

    .line 18
    .line 19
    :cond_0
    return-void
.end method
