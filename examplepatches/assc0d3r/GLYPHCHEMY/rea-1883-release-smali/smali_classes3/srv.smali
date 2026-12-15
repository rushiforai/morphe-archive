.class final Lsrv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvgg;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Lacjv;

.field private final c:Lacsc;

.field private final d:Ltad;

.field private final e:Ltgq;

.field private final f:Ltev;

.field private final g:Ltjz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/performer/SearchPerformer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsrv;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lacsc;Lacjv;Ltjz;Ltad;Ltgq;Ltev;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsrv;->c:Lacsc;

    .line 5
    .line 6
    iput-object p2, p0, Lsrv;->a:Lacjv;

    .line 7
    .line 8
    iput-object p3, p0, Lsrv;->g:Ltjz;

    .line 9
    .line 10
    iput-object p4, p0, Lsrv;->d:Ltad;

    .line 11
    .line 12
    iput-object p5, p0, Lsrv;->e:Ltgq;

    .line 13
    .line 14
    iput-object p6, p0, Lsrv;->f:Ltev;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Lwoh;)Lycb;
    .locals 5

    .line 1
    iget-object v0, p0, Lsrv;->g:Ltjz;

    .line 2
    .line 3
    invoke-virtual {v0}, Ltjz;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lsrv;->e:Ltgq;

    .line 10
    .line 11
    const/4 v0, 0x7

    .line 12
    iget-object v1, p0, Lsrv;->c:Lacsc;

    .line 13
    .line 14
    invoke-virtual {p1, v0, v1}, Ltgq;->c(ILacsc;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    new-instance v0, Lsrt;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    invoke-direct {v0, p0, v1}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    sget-object p0, Lyav;->a:Lyav;

    .line 25
    .line 26
    invoke-static {p1, v0, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object v0, Lsrv;->b:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const/16 v1, 0x48

    .line 40
    .line 41
    const-string v2, "SearchPerformer.java"

    .line 42
    .line 43
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/performer/SearchPerformer"

    .line 44
    .line 45
    const-string v4, "perform"

    .line 46
    .line 47
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    const-string v1, "search action is not supported [SD]"

    .line 54
    .line 55
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Lsrv;->f:Ltev;

    .line 59
    .line 60
    invoke-interface {v0, p1}, Ltev;->m(Lwoh;)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Lsrv;->d:Ltad;

    .line 64
    .line 65
    invoke-interface {p0}, Ltad;->A()V

    .line 66
    .line 67
    .line 68
    sget-object p0, Lvgh;->a:Lwoi;

    .line 69
    .line 70
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    :goto_0
    return-object p0
.end method
