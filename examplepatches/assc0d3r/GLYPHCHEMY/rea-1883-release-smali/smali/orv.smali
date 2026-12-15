.class public final Lorv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/util/concurrent/Executor;

.field public b:Lcdh;

.field public c:Lcdb;

.field private final d:Z

.field private final e:Lwys;

.field private final f:Lwys;

.field private final g:Lwys;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lcdb;->d:Lcdb;

    .line 5
    .line 6
    iput-object v0, p0, Lorv;->c:Lcdb;

    .line 7
    .line 8
    sget-boolean v0, Lskm;->b:Z

    .line 9
    .line 10
    iput-boolean v0, p0, Lorv;->d:Z

    .line 11
    .line 12
    new-instance v0, Lwys;

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lorv;->e:Lwys;

    .line 19
    .line 20
    new-instance v0, Lwys;

    .line 21
    .line 22
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lorv;->f:Lwys;

    .line 26
    .line 27
    new-instance v0, Lwys;

    .line 28
    .line 29
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lorv;->g:Lwys;

    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final a()Lorh;
    .locals 8

    .line 1
    iget-object v0, p0, Lorv;->b:Lcdh;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-interface {v0}, Lcdh;->M()Lcdc;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v0, v0, Lcdc;->c:Lcdb;

    .line 10
    .line 11
    iget-object v1, p0, Lorv;->c:Lcdb;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lcdb;->a(Lcdb;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    iget-boolean v1, p0, Lorv;->d:Z

    .line 20
    .line 21
    const-string v2, "lifecycle owner is %s, but must at least be %s"

    .line 22
    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    sget-object v1, Lory;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lxhd;

    .line 32
    .line 33
    const/16 v3, 0x1bc

    .line 34
    .line 35
    const-string v4, "MoreFutures.java"

    .line 36
    .line 37
    const-string v5, "com/google/android/libraries/inputmethod/future/MoreFutures$FutureCallbackBuilder"

    .line 38
    .line 39
    const-string v6, "build"

    .line 40
    .line 41
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    check-cast v1, Lxhd;

    .line 46
    .line 47
    iget-object p0, p0, Lorv;->c:Lcdb;

    .line 48
    .line 49
    invoke-interface {v1, v2, v0, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    sget-object p0, Lory;->c:Lorh;

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 56
    .line 57
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 58
    .line 59
    iget-object p0, p0, Lorv;->c:Lcdb;

    .line 60
    .line 61
    const/4 v4, 0x2

    .line 62
    new-array v4, v4, [Ljava/lang/Object;

    .line 63
    .line 64
    const/4 v5, 0x0

    .line 65
    aput-object v0, v4, v5

    .line 66
    .line 67
    const/4 v0, 0x1

    .line 68
    aput-object p0, v4, v0

    .line 69
    .line 70
    invoke-static {v3, v2, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-direct {v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw v1

    .line 78
    :cond_1
    iget-object v0, p0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 79
    .line 80
    if-eqz v0, :cond_3

    .line 81
    .line 82
    iget-object v1, p0, Lorv;->b:Lcdh;

    .line 83
    .line 84
    iget-object v2, p0, Lorv;->c:Lcdb;

    .line 85
    .line 86
    iget-boolean v3, p0, Lorv;->d:Z

    .line 87
    .line 88
    iget-object v4, p0, Lorv;->e:Lwys;

    .line 89
    .line 90
    iget-object v5, p0, Lorv;->f:Lwys;

    .line 91
    .line 92
    iget-object p0, p0, Lorv;->g:Lwys;

    .line 93
    .line 94
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 99
    .line 100
    .line 101
    move-result-object v5

    .line 102
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    new-instance v6, Lort;

    .line 107
    .line 108
    new-instance v7, Loru;

    .line 109
    .line 110
    invoke-direct {v7, v1, v4, v5, p0}, Loru;-><init>(Lcdh;Lwyx;Lwyx;Lwyx;)V

    .line 111
    .line 112
    .line 113
    invoke-direct {v6, v0, v2, v3, v7}, Lort;-><init>(Ljava/util/concurrent/Executor;Lcdb;ZLoru;)V

    .line 114
    .line 115
    .line 116
    if-eqz v1, :cond_2

    .line 117
    .line 118
    invoke-interface {v1}, Lcdh;->M()Lcdc;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    invoke-virtual {p0, v6}, Lcdc;->a(Lcdg;)V

    .line 123
    .line 124
    .line 125
    :cond_2
    move-object p0, v6

    .line 126
    :goto_0
    return-object p0

    .line 127
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 128
    .line 129
    const-string v0, "callback executor was not provided"

    .line 130
    .line 131
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    throw p0
.end method

.method public final b(Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lorv;->g:Lwys;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lorv;->f:Lwys;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lorv;->e:Lwys;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
