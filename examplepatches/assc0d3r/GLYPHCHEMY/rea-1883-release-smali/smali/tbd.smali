.class public final synthetic Ltbd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Ltbd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltbd;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ltbd;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ltbd;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lvon;Lyag;I)V
    .locals 0

    .line 13
    iput p4, p0, Ltbd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltbd;->c:Ljava/lang/Object;

    iput-object p2, p0, Ltbd;->a:Ljava/lang/Object;

    iput-object p3, p0, Ltbd;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Luom;Lukd;Lycb;I)V
    .locals 0

    .line 14
    iput p4, p0, Ltbd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltbd;->b:Ljava/lang/Object;

    iput-object p2, p0, Ltbd;->a:Ljava/lang/Object;

    iput-object p3, p0, Ltbd;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lysr;Ljava/lang/String;Lycb;I)V
    .locals 0

    .line 15
    iput p4, p0, Ltbd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltbd;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltbd;->c:Ljava/lang/Object;

    iput-object p3, p0, Ltbd;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 6

    .line 1
    iget v0, p0, Ltbd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_2

    .line 10
    .line 11
    iget-object v1, p0, Ltbd;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v2, 0x3

    .line 14
    if-eq v0, v2, :cond_1

    .line 15
    .line 16
    check-cast v1, Lupa;

    .line 17
    .line 18
    iget-object v0, v1, Lupa;->h:Ljava/util/Map;

    .line 19
    .line 20
    iget-object v2, p0, Ltbd;->b:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-interface {v0, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lupf;

    .line 27
    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-virtual {v0}, Lupf;->a()V

    .line 31
    .line 32
    .line 33
    sget-object v0, Lujt;->a:Lxin;

    .line 34
    .line 35
    :cond_0
    iget-object p0, p0, Ltbd;->c:Ljava/lang/Object;

    .line 36
    .line 37
    sget-object v0, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 38
    .line 39
    check-cast v2, Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v1, v2, v0, p0}, Lupa;->b(Ljava/lang/String;Ljava/util/Set;Ljava/util/Set;)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :cond_1
    iget-object v0, p0, Ltbd;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v0, Luom;

    .line 49
    .line 50
    iget-object v0, v0, Luom;->a:Ljava/util/Map;

    .line 51
    .line 52
    invoke-interface {v0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iget-object p0, p0, Ltbd;->c:Ljava/lang/Object;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    iget-object v0, p0, Ltbd;->b:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v3, p0, Ltbd;->c:Ljava/lang/Object;

    .line 61
    .line 62
    iget-object p0, p0, Ltbd;->a:Ljava/lang/Object;

    .line 63
    .line 64
    :try_start_0
    check-cast p0, Lysr;

    .line 65
    .line 66
    iget-object p0, p0, Lysr;->c:Ljava/lang/Object;

    .line 67
    .line 68
    invoke-interface {p0}, Ljava/util/Map;->size()I

    .line 69
    .line 70
    .line 71
    invoke-interface {p0, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 72
    .line 73
    .line 74
    sget-object p0, Lybx;->a:Lycb;

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :catch_0
    move-exception p0

    .line 78
    new-array v0, v2, [Ljava/lang/Object;

    .line 79
    .line 80
    const-string v2, "DownloadFutureMap"

    .line 81
    .line 82
    const/4 v4, 0x0

    .line 83
    aput-object v2, v0, v4

    .line 84
    .line 85
    aput-object v3, v0, v1

    .line 86
    .line 87
    const-string v1, "%s: Failed to add download future (%s) to map"

    .line 88
    .line 89
    invoke-static {p0, v1, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    new-instance v0, Lyco;

    .line 93
    .line 94
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 95
    .line 96
    .line 97
    move-object p0, v0

    .line 98
    goto :goto_0

    .line 99
    :cond_3
    iget-object v0, p0, Ltbd;->a:Ljava/lang/Object;

    .line 100
    .line 101
    move-object v1, v0

    .line 102
    check-cast v1, Lvon;

    .line 103
    .line 104
    iget-object v2, v1, Lvon;->e:Ljava/lang/Object;

    .line 105
    .line 106
    iget-object v3, p0, Ltbd;->c:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 109
    .line 110
    invoke-virtual {v2, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    iget-object p0, p0, Ltbd;->b:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-interface {p0}, Lyag;->a()Lycb;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    const-string v2, "call(...)"

    .line 120
    .line 121
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    new-instance v2, Lqiz;

    .line 125
    .line 126
    const/16 v4, 0x8

    .line 127
    .line 128
    const/4 v5, 0x0

    .line 129
    invoke-direct {v2, v3, v0, v4, v5}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 130
    .line 131
    .line 132
    iget-object v0, v1, Lvon;->f:Ljava/lang/Object;

    .line 133
    .line 134
    invoke-interface {p0, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :cond_4
    iget-object v0, p0, Ltbd;->c:Ljava/lang/Object;

    .line 139
    .line 140
    new-instance v2, Ltci;

    .line 141
    .line 142
    iget-object v3, p0, Ltbd;->a:Ljava/lang/Object;

    .line 143
    .line 144
    invoke-direct {v2, v3, v0, v1}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 145
    .line 146
    .line 147
    check-cast v3, Ltbk;

    .line 148
    .line 149
    iget-object v0, v3, Ltbk;->b:Lycf;

    .line 150
    .line 151
    iget-object p0, p0, Ltbd;->b:Ljava/lang/Object;

    .line 152
    .line 153
    invoke-static {p0, v2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    :goto_0
    return-object p0
.end method
