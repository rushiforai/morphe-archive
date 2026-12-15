.class public final Lhsu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lhsu;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lhsu;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lhsu;->a:Lhsu;

    .line 7
    .line 8
    return-void
.end method

.method public static final a(Lqhw;Lxtw;Lovw;Lovu;)V
    .locals 2

    .line 1
    const-string v0, "metrics"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "errorCode"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "style"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sget-object v0, Lxed;->a:Lwyx;

    .line 17
    .line 18
    const-string v1, "of(...)"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-static {p0, p1, p2, p3, v0}, Lhsu;->b(Lqhw;Lxtw;Lovw;Lovu;Ljava/util/List;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public static final b(Lqhw;Lxtw;Lovw;Lovu;Ljava/util/List;)V
    .locals 6

    .line 1
    const-string v0, "metrics"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "errorCode"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "style"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "responses"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p4}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lovv;

    .line 26
    .line 27
    sget-object v1, Lhxj;->j:Lhxj;

    .line 28
    .line 29
    invoke-interface {p4}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    iget-object v3, v0, Lovv;->i:Ljava/lang/String;

    .line 40
    .line 41
    if-nez v3, :cond_1

    .line 42
    .line 43
    :cond_0
    const-string v3, "unknown"

    .line 44
    .line 45
    :cond_1
    new-instance v4, Ljava/util/ArrayList;

    .line 46
    .line 47
    const/16 v5, 0xa

    .line 48
    .line 49
    invoke-static {p4, v5}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 54
    .line 55
    .line 56
    invoke-interface {p4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object p4

    .line 60
    :goto_0
    invoke-interface {p4}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    if-eqz v5, :cond_2

    .line 65
    .line 66
    invoke-interface {p4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    check-cast v5, Lovv;

    .line 71
    .line 72
    iget-object v5, v5, Lovv;->b:Ljava/lang/String;

    .line 73
    .line 74
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_2
    invoke-static {v4}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 79
    .line 80
    .line 81
    move-result-object p4

    .line 82
    if-eqz v0, :cond_3

    .line 83
    .line 84
    iget-object v0, v0, Lovv;->k:Lovr;

    .line 85
    .line 86
    if-nez v0, :cond_4

    .line 87
    .line 88
    :cond_3
    sget-object v0, Lovr;->a:Lovr;

    .line 89
    .line 90
    :cond_4
    const/4 v4, 0x7

    .line 91
    new-array v4, v4, [Ljava/lang/Object;

    .line 92
    .line 93
    const/4 v5, 0x0

    .line 94
    aput-object p1, v4, v5

    .line 95
    .line 96
    const/4 p1, 0x1

    .line 97
    aput-object p2, v4, p1

    .line 98
    .line 99
    const/4 p1, 0x2

    .line 100
    aput-object v2, v4, p1

    .line 101
    .line 102
    const/4 p1, 0x3

    .line 103
    aput-object p3, v4, p1

    .line 104
    .line 105
    const/4 p1, 0x4

    .line 106
    aput-object v3, v4, p1

    .line 107
    .line 108
    const/4 p1, 0x5

    .line 109
    aput-object p4, v4, p1

    .line 110
    .line 111
    const/4 p1, 0x6

    .line 112
    aput-object v0, v4, p1

    .line 113
    .line 114
    invoke-interface {p0, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    return-void
.end method
