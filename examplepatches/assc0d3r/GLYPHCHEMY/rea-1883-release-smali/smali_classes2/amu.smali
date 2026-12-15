.class public final Lamu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Latj;


# instance fields
.field public final a:Larz;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 120
    invoke-static {}, Larz;->a()Larz;

    move-result-object v0

    invoke-direct {p0, v0}, Lamu;-><init>(Larz;)V

    return-void
.end method

.method private constructor <init>(Larz;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lamu;->a:Larz;

    .line 5
    .line 6
    sget-object v0, Lavs;->G:Laqw;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {p1, v0, v1}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Class;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    const-class v2, Lamx;

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-nez v2, :cond_0

    .line 24
    .line 25
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 26
    .line 27
    const-string v1, "Invalid target class configuration for "

    .line 28
    .line 29
    const-string v2, ": "

    .line 30
    .line 31
    invoke-static {v0, p0, v1, v2}, La;->cj(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    throw p1

    .line 39
    :cond_0
    sget-object v0, Latm;->b:Latm;

    .line 40
    .line 41
    sget-object v2, Latk;->A:Laqw;

    .line 42
    .line 43
    invoke-virtual {p1, v2, v0}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    sget-object v0, Lasd;->G:Laqw;

    .line 47
    .line 48
    const-class v2, Lamx;

    .line 49
    .line 50
    invoke-virtual {p1, v0, v2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    sget-object v0, Lasd;->F:Laqw;

    .line 54
    .line 55
    invoke-virtual {p1, v0, v1}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    if-nez v0, :cond_1

    .line 60
    .line 61
    new-instance v0, Ljava/lang/StringBuilder;

    .line 62
    .line 63
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const/16 v1, 0x2d

    .line 74
    .line 75
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    invoke-virtual {p0, v0}, Lamu;->g(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    :cond_1
    sget-object p0, Larq;->L:Laqw;

    .line 93
    .line 94
    const/4 v0, -0x1

    .line 95
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-virtual {p1, p0, v1}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    check-cast v1, Ljava/lang/Integer;

    .line 104
    .line 105
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 106
    .line 107
    .line 108
    move-result v1

    .line 109
    if-ne v1, v0, :cond_2

    .line 110
    .line 111
    const/4 v0, 0x2

    .line 112
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    invoke-virtual {p1, p0, v0}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    :cond_2
    return-void
.end method

.method static a(Laqz;)Lamu;
    .locals 1

    .line 1
    new-instance v0, Lamu;

    .line 2
    .line 3
    invoke-static {p0}, Larz;->b(Laqz;)Larz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0}, Lamu;-><init>(Larz;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method


# virtual methods
.method public final bridge synthetic b()Latk;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lamu;->e()Lasd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c()Lamx;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lamu;->e()Lasd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Larp;->c(Larq;)V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lamx;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lamx;-><init>(Lasd;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public final d()Larz;
    .locals 0

    .line 1
    iget-object p0, p0, Lamu;->a:Larz;

    .line 2
    .line 3
    return-object p0
.end method

.method public final e()Lasd;
    .locals 1

    .line 1
    iget-object p0, p0, Lamu;->a:Larz;

    .line 2
    .line 3
    new-instance v0, Lasd;

    .line 4
    .line 5
    invoke-static {p0}, Lasc;->f(Laqz;)Lasc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, p0}, Lasd;-><init>(Lasc;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final f(Laxn;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lamu;->a:Larz;

    .line 2
    .line 3
    sget-object v0, Larq;->Q:Laqw;

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final g(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lamu;->a:Larz;

    .line 2
    .line 3
    sget-object v0, Lasd;->F:Laqw;

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
