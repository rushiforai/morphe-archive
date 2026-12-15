.class public final Lows;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwk;


# static fields
.field private static final c:Lnik;


# instance fields
.field public final a:Lwqz;

.field public volatile b:Lorm;

.field private final d:Lean;

.field private final e:Lqnz;

.field private final f:Ljava/lang/Class;

.field private volatile g:Z

.field private final h:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lnik;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lows;->c:Lnik;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lean;Ljava/lang/Class;Lwqz;)V
    .locals 1

    .line 22
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-boolean v0, p0, Lows;->g:Z

    iput-object p1, p0, Lows;->h:Landroid/content/Context;

    iput-object p2, p0, Lows;->d:Lean;

    iput-object p3, p0, Lows;->f:Ljava/lang/Class;

    iput-object p4, p0, Lows;->a:Lwqz;

    sget-object p1, Lqnz;->a:Lqnz;

    iput-object p1, p0, Lows;->e:Lqnz;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lowh;Ljava/lang/Class;Lwqz;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lows;->g:Z

    .line 6
    .line 7
    iput-object p1, p0, Lows;->h:Landroid/content/Context;

    .line 8
    .line 9
    iget-object p1, p2, Lowh;->b:Lean;

    .line 10
    .line 11
    iput-object p1, p0, Lows;->d:Lean;

    .line 12
    .line 13
    iget-object p1, p2, Lowh;->c:Lqnz;

    .line 14
    .line 15
    iput-object p1, p0, Lows;->e:Lqnz;

    .line 16
    .line 17
    iput-object p3, p0, Lows;->f:Ljava/lang/Class;

    .line 18
    .line 19
    iput-object p4, p0, Lows;->a:Lwqz;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Lows;->f:Ljava/lang/Class;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eo()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lows;->g:Z

    .line 3
    .line 4
    iget-object v0, p0, Lows;->b:Lorm;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    iput-object v1, p0, Lows;->b:Lorm;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    invoke-virtual {v0, p0}, Lybk;->cancel(Z)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final f(Lduk;Ldwj;)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lows;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Ljava/util/concurrent/CancellationException;

    .line 6
    .line 7
    const-string p1, "Glide request already canceled"

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    iget-object v0, p0, Lows;->h:Landroid/content/Context;

    .line 17
    .line 18
    iget-object v1, p0, Lows;->d:Lean;

    .line 19
    .line 20
    invoke-static {v0}, Lqnu;->a(Landroid/content/Context;)Lqnr;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v1}, Lean;->c()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    invoke-virtual {v2, v3}, Lqnr;->i(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1}, Lean;->d()Ljava/util/Map;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v2, v1}, Lqnr;->h(Ljava/util/Map;)V

    .line 36
    .line 37
    .line 38
    sget-object v1, Lqns;->a:Lqns;

    .line 39
    .line 40
    iput-object v1, v2, Lqnr;->a:Lqns;

    .line 41
    .line 42
    iget-object v1, p0, Lows;->e:Lqnz;

    .line 43
    .line 44
    invoke-virtual {v2, v1}, Lqnr;->e(Lqnz;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p1}, Lduk;->ordinal()I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    if-eqz p1, :cond_2

    .line 52
    .line 53
    const/4 v1, 0x1

    .line 54
    if-eq p1, v1, :cond_2

    .line 55
    .line 56
    const/4 v1, 0x3

    .line 57
    if-eq p1, v1, :cond_1

    .line 58
    .line 59
    sget-object p1, Lqnt;->d:Lqnt;

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_1
    sget-object p1, Lqnt;->c:Lqnt;

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    sget-object p1, Lqnt;->e:Lqnt;

    .line 66
    .line 67
    :goto_0
    invoke-virtual {v2, p1}, Lqnr;->f(Lqnt;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v2}, Lqnr;->a()Lqnu;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    new-instance v1, Lnwe;

    .line 75
    .line 76
    const/16 v2, 0xb

    .line 77
    .line 78
    invoke-direct {v1, p0, p2, v2}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    sget-object v2, Lows;->c:Lnik;

    .line 82
    .line 83
    new-instance v3, Ljsg;

    .line 84
    .line 85
    const/16 v4, 0x12

    .line 86
    .line 87
    invoke-direct {v3, v0, v4}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Lqnd;

    .line 95
    .line 96
    invoke-virtual {v0, p1}, Lqnd;->c(Lqnu;)Lycb;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    iput-object p1, p0, Lows;->b:Lorm;

    .line 105
    .line 106
    new-instance v0, Lorv;

    .line 107
    .line 108
    invoke-direct {v0}, Lorv;-><init>()V

    .line 109
    .line 110
    .line 111
    new-instance v2, Lnwe;

    .line 112
    .line 113
    const/16 v3, 0xc

    .line 114
    .line 115
    invoke-direct {v2, p0, p2, v3}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v0, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0, v1}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 125
    .line 126
    .line 127
    sget-object p0, Lyav;->a:Lyav;

    .line 128
    .line 129
    iput-object p0, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 130
    .line 131
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-virtual {p1, p0}, Lorm;->E(Lorh;)V

    .line 136
    .line 137
    .line 138
    :goto_1
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method
