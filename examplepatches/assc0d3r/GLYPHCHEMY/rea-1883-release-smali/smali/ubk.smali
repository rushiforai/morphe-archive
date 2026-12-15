.class public final Lubk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Z = false


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Luau;

.field public final d:Lubv;

.field public final e:Lubx;

.field public final f:Lwrk;

.field public final g:Ljava/util/concurrent/Executor;

.field public final h:Lwrk;

.field public final i:Ltxg;

.field public final j:Lucz;

.field public final k:Lucv;

.field public final l:Lucj;

.field public final m:Lubv;

.field public final n:Lvki;


# direct methods
.method static constructor <clinit>()V
    .locals 0

    .line 1
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lvki;Lubv;Lubx;Lubv;Luau;Lucv;Lucj;Lwrk;Ljava/util/concurrent/Executor;Lwrk;Ltxg;Lucz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubk;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lubk;->n:Lvki;

    .line 7
    .line 8
    iput-object p3, p0, Lubk;->d:Lubv;

    .line 9
    .line 10
    iput-object p4, p0, Lubk;->e:Lubx;

    .line 11
    .line 12
    iput-object p5, p0, Lubk;->m:Lubv;

    .line 13
    .line 14
    iput-object p6, p0, Lubk;->c:Luau;

    .line 15
    .line 16
    iput-object p7, p0, Lubk;->k:Lucv;

    .line 17
    .line 18
    iput-object p8, p0, Lubk;->l:Lucj;

    .line 19
    .line 20
    iput-object p9, p0, Lubk;->f:Lwrk;

    .line 21
    .line 22
    iput-object p10, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    iput-object p11, p0, Lubk;->h:Lwrk;

    .line 25
    .line 26
    iput-object p12, p0, Lubk;->i:Ltxg;

    .line 27
    .line 28
    iput-object p13, p0, Lubk;->j:Lucz;

    .line 29
    .line 30
    return-void
.end method

.method public static final f(Ltxq;)Lycb;
    .locals 2

    .line 1
    iget-wide v0, p0, Ltxq;->s:J

    .line 2
    .line 3
    sget-object p0, Lybx;->a:Lycb;

    .line 4
    .line 5
    return-object p0
.end method


# virtual methods
.method public final a()Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubk;->d:Lubv;

    .line 2
    .line 3
    iget-object v1, v0, Lubv;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {v1}, Lubx;->c()Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Lubi;

    .line 10
    .line 11
    const/4 v3, 0x4

    .line 12
    invoke-direct {v2, v0, v3}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iget-object v0, v0, Lubv;->i:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-static {v1, v2, v0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    new-instance v1, Lubi;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    invoke-direct {v1, p0, v2}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method

.method public final b()Lycb;
    .locals 5

    .line 1
    iget-object v0, p0, Lubk;->d:Lubv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lubv;->b()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Luaq;

    .line 8
    .line 9
    const/16 v2, 0xa

    .line 10
    .line 11
    invoke-direct {v1, p0, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    sget v2, Lwnx;->a:I

    .line 15
    .line 16
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    new-instance v3, Lyaj;

    .line 21
    .line 22
    const/4 v4, 0x1

    .line 23
    invoke-direct {v3, v2, v1, v4}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 24
    .line 25
    .line 26
    sget v1, Lyab;->c:I

    .line 27
    .line 28
    iget-object p0, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    new-instance v1, Lxzz;

    .line 31
    .line 32
    invoke-direct {v1, v0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 33
    .line 34
    .line 35
    invoke-static {p0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 40
    .line 41
    .line 42
    return-object v1
.end method

.method public final c(ZLyah;)Lycb;
    .locals 2

    .line 1
    sget v0, Lucy;->a:I

    .line 2
    .line 3
    invoke-virtual {p0}, Lubk;->e()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lubh;

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, p2}, Lubh;-><init>(Lubk;ZLyah;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final d(Ltxx;Z)Lycb;
    .locals 3

    .line 1
    iget-object v0, p1, Ltxx;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v0, p1, Ltxx;->d:Ljava/lang/String;

    .line 4
    .line 5
    sget v0, Lucy;->a:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lubk;->e()Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Lsqd;

    .line 12
    .line 13
    const/4 v2, 0x7

    .line 14
    invoke-direct {v1, p0, p1, p2, v2}, Lsqd;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 15
    .line 16
    .line 17
    sget p1, Lwnx;->a:I

    .line 18
    .line 19
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    new-instance p2, Lyaj;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    invoke-direct {p2, p1, v1, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 27
    .line 28
    .line 29
    sget p1, Lyab;->c:I

    .line 30
    .line 31
    iget-object p0, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 32
    .line 33
    new-instance p1, Lxzz;

    .line 34
    .line 35
    invoke-direct {p1, v0, p2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 36
    .line 37
    .line 38
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    return-object p1
.end method

.method public final e()Lycb;
    .locals 4

    .line 1
    sget-boolean v0, Lubk;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lybx;->a:Lycb;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object v0, Lybx;->a:Lycb;

    .line 9
    .line 10
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    new-instance v1, Luaq;

    .line 15
    .line 16
    const/16 v2, 0xd

    .line 17
    .line 18
    invoke-direct {v1, p0, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iget-object v2, p0, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-instance v1, Luaq;

    .line 28
    .line 29
    const/16 v3, 0xe

    .line 30
    .line 31
    invoke-direct {v1, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    new-instance v1, Luaq;

    .line 39
    .line 40
    const/16 v3, 0xf

    .line 41
    .line 42
    invoke-direct {v1, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    new-instance v1, Luaq;

    .line 50
    .line 51
    const/16 v3, 0x10

    .line 52
    .line 53
    invoke-direct {v1, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    new-instance v0, Ltyp;

    .line 61
    .line 62
    invoke-direct {v0, v3}, Ltyp;-><init>(I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0, v0, v2}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    :goto_0
    return-object p0
.end method
