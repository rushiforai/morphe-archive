.class public final Lfxi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxaf;

.field public static final b:Lxaf;

.field public static final c:Lxhg;

.field public static final d:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private static final k:[Lomh;

.field private static final l:Lxaf;


# instance fields
.field public final e:Landroid/content/Context;

.field public final f:Lfxg;

.field final g:Lomj;

.field final h:Lqzl;

.field final i:Lqpd;

.field public final j:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    new-array v0, v0, [Lomh;

    .line 4
    .line 5
    sget-object v1, Lfxj;->a:Lomh;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    aput-object v1, v0, v2

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v3, Lfxj;->b:Lomh;

    .line 12
    .line 13
    aput-object v3, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v3, Lfxj;->d:Lomh;

    .line 17
    .line 18
    aput-object v3, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v3, Lfxj;->c:Lomh;

    .line 22
    .line 23
    aput-object v3, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v3, Lfxj;->P:Lomh;

    .line 27
    .line 28
    aput-object v3, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v3, Lfxj;->e:Lomh;

    .line 32
    .line 33
    aput-object v3, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v3, Lfxj;->l:Lomh;

    .line 37
    .line 38
    aput-object v3, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v3, Lojp;->c:Lomh;

    .line 42
    .line 43
    aput-object v3, v0, v1

    .line 44
    .line 45
    sput-object v0, Lfxi;->k:[Lomh;

    .line 46
    .line 47
    sget-object v0, Lfxj;->c:Lomh;

    .line 48
    .line 49
    sget-object v1, Lfxj;->P:Lomh;

    .line 50
    .line 51
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Lfxi;->a:Lxaf;

    .line 56
    .line 57
    sget-object v0, Lfxj;->e:Lomh;

    .line 58
    .line 59
    sget-object v1, Lfxj;->P:Lomh;

    .line 60
    .line 61
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Lfxi;->b:Lxaf;

    .line 66
    .line 67
    sget-object v0, Lzav;->h:Lzav;

    .line 68
    .line 69
    sget-object v1, Lzav;->i:Lzav;

    .line 70
    .line 71
    sget-object v3, Lzav;->j:Lzav;

    .line 72
    .line 73
    sget-object v4, Lzav;->k:Lzav;

    .line 74
    .line 75
    invoke-static {v0, v1, v3, v4}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    sput-object v0, Lfxi;->l:Lxaf;

    .line 80
    .line 81
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/CrankFacilitator"

    .line 82
    .line 83
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    sput-object v0, Lfxi;->c:Lxhg;

    .line 88
    .line 89
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 90
    .line 91
    invoke-direct {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 92
    .line 93
    .line 94
    sput-object v0, Lfxi;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 95
    .line 96
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 10

    .line 1
    new-instance v0, Lfxg;

    .line 2
    .line 3
    invoke-direct {v0}, Lfxg;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    iget-object v1, v1, Lnqa;->d:Lycf;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    new-instance v2, Levm;

    .line 16
    .line 17
    const/4 v3, 0x2

    .line 18
    invoke-direct {v2, p0, v3}, Levm;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iput-object v2, p0, Lfxi;->g:Lomj;

    .line 22
    .line 23
    new-instance v4, Lfhm;

    .line 24
    .line 25
    const/4 v5, 0x3

    .line 26
    invoke-direct {v4, p0, v5}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    iput-object v4, p0, Lfxi;->h:Lqzl;

    .line 30
    .line 31
    new-instance v5, Lmi;

    .line 32
    .line 33
    const/16 v6, 0x10

    .line 34
    .line 35
    invoke-direct {v5, p0, v6}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    new-instance v6, Lmi;

    .line 39
    .line 40
    const/16 v7, 0x11

    .line 41
    .line 42
    invoke-direct {v6, p0, v7}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    new-array v3, v3, [Lqpc;

    .line 46
    .line 47
    sget-object v7, Lrjb;->b:Lqpc;

    .line 48
    .line 49
    const/4 v8, 0x0

    .line 50
    aput-object v7, v3, v8

    .line 51
    .line 52
    const/4 v7, 0x1

    .line 53
    sget-object v9, Lpmm;->a:Lqpc;

    .line 54
    .line 55
    aput-object v9, v3, v7

    .line 56
    .line 57
    sget-object v7, Lqpg;->a:Ljava/util/Map;

    .line 58
    .line 59
    new-instance v7, Lqpe;

    .line 60
    .line 61
    invoke-static {v3}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-direct {v7, v8, v5, v6, v3}, Lqpe;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/util/Collection;)V

    .line 66
    .line 67
    .line 68
    iput-object v7, p0, Lfxi;->i:Lqpd;

    .line 69
    .line 70
    iput-object p1, p0, Lfxi;->e:Landroid/content/Context;

    .line 71
    .line 72
    iput-object p2, p0, Lfxi;->j:Lqhw;

    .line 73
    .line 74
    iput-object v0, p0, Lfxi;->f:Lfxg;

    .line 75
    .line 76
    sget-object p0, Lfxi;->k:[Lomh;

    .line 77
    .line 78
    sget-object p2, Lomk;->a:Lomh;

    .line 79
    .line 80
    sget-object p2, Lomq;->a:Lomq;

    .line 81
    .line 82
    invoke-virtual {p2, v2, p0}, Lomq;->o(Lomj;[Lomh;)V

    .line 83
    .line 84
    .line 85
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    const p1, 0x7f140939

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0, v4, p1}, Lqzm;->Z(Lqzl;I)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v7, v1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 96
    .line 97
    .line 98
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Lfxi;->f:Lfxg;

    .line 2
    .line 3
    sget-object v0, Lzav;->i:Lzav;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lfxg;->f(Lzav;)V

    .line 6
    .line 7
    .line 8
    sget-object v0, Lzav;->k:Lzav;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lfxg;->f(Lzav;)V

    .line 11
    .line 12
    .line 13
    sget-object v0, Lzav;->j:Lzav;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lfxg;->f(Lzav;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final b(Z)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Lfxi;->l:Lxaf;

    .line 4
    .line 5
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lzav;

    .line 20
    .line 21
    iget-object v1, p0, Lfxi;->f:Lfxg;

    .line 22
    .line 23
    invoke-virtual {v1, v0}, Lfxg;->f(Lzav;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p0, p0, Lfxi;->f:Lfxg;

    .line 28
    .line 29
    invoke-virtual {p0}, Lfxg;->d()V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method
