.class public final Lgag;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqck;


# instance fields
.field public final a:Lgai;

.field private final b:Ltzg;

.field private final c:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Lgai;Ltzg;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgag;->a:Lgai;

    .line 5
    .line 6
    iput-object p2, p0, Lgag;->b:Ltzg;

    .line 7
    .line 8
    iput-object p3, p0, Lgag;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ltzf;)Lycb;
    .locals 7

    .line 1
    :try_start_0
    iget-object v0, p1, Ltzf;->b:Ljava/lang/String;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-virtual {v0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-static {v0, v1}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {}, Laawt;->a()Laawt;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    sget-object v3, Lfzx;->a:Lfzx;

    .line 18
    .line 19
    invoke-static {v3, v0, v2}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lfzx;

    .line 24
    .line 25
    invoke-static {v0}, Lgqi;->ad(Lfzx;)Lulo;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    move-object v2, v0

    .line 30
    check-cast v2, Lulf;

    .line 31
    .line 32
    iget-object v2, v2, Lulf;->a:Luld;

    .line 33
    .line 34
    if-nez v2, :cond_0

    .line 35
    .line 36
    sget-object v2, Lxed;->a:Lwyx;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object v3, p0, Lgag;->a:Lgai;

    .line 40
    .line 41
    invoke-virtual {v2}, Luld;->b()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    new-instance v4, Lfoh;

    .line 46
    .line 47
    const/16 v5, 0xd

    .line 48
    .line 49
    invoke-direct {v4, v5}, Lfoh;-><init>(I)V

    .line 50
    .line 51
    .line 52
    new-instance v5, Lfcm;

    .line 53
    .line 54
    const/4 v6, 0x2

    .line 55
    invoke-direct {v5, v6}, Lfcm;-><init>(I)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3, v2, v4, v5}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    check-cast v2, Ljava/util/List;

    .line 63
    .line 64
    if-nez v2, :cond_1

    .line 65
    .line 66
    sget-object v2, Lxed;->a:Lwyx;

    .line 67
    .line 68
    :cond_1
    :goto_0
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-eqz v3, :cond_3

    .line 77
    .line 78
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    check-cast v3, Lulk;

    .line 83
    .line 84
    invoke-interface {v3, v0}, Lulk;->a(Lulo;)Lulh;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    if-eqz v4, :cond_2

    .line 89
    .line 90
    new-instance v1, Lffi;

    .line 91
    .line 92
    const/16 v2, 0x9

    .line 93
    .line 94
    const/4 v4, 0x0

    .line 95
    invoke-direct {v1, p0, p1, v2, v4}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Lgag;->c:Ljava/util/concurrent/Executor;

    .line 99
    .line 100
    invoke-static {v1, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    new-instance v1, Lepo;

    .line 105
    .line 106
    const/16 v2, 0x8

    .line 107
    .line 108
    invoke-direct {v1, v3, v0, v2}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p1, v1, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    new-instance v0, Lgaz;

    .line 116
    .line 117
    const/4 v1, 0x1

    .line 118
    invoke-direct {v0, v1}, Lgaz;-><init>(I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    goto :goto_2

    .line 126
    :cond_2
    goto :goto_1

    .line 127
    :cond_3
    invoke-static {}, Ltzf;->a()Luhy;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    check-cast v0, Lulf;

    .line 132
    .line 133
    iget-object v0, v0, Lulf;->h:Lwyx;

    .line 134
    .line 135
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Ljava/lang/String;

    .line 140
    .line 141
    invoke-virtual {v2, v0}, Luhy;->m(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    iget-object v0, p1, Ltzf;->a:Landroid/net/Uri;

    .line 145
    .line 146
    invoke-virtual {v2, v0}, Luhy;->k(Landroid/net/Uri;)V

    .line 147
    .line 148
    .line 149
    iget-object v0, p1, Ltzf;->c:Ltze;

    .line 150
    .line 151
    invoke-virtual {v2, v0}, Luhy;->i(Ltze;)V

    .line 152
    .line 153
    .line 154
    iget-object v0, p1, Ltzf;->e:Lwyx;

    .line 155
    .line 156
    invoke-virtual {v2, v0}, Luhy;->j(Lwyx;)V

    .line 157
    .line 158
    .line 159
    iget v0, p1, Ltzf;->d:I

    .line 160
    .line 161
    invoke-virtual {v2, v0}, Luhy;->l(I)V

    .line 162
    .line 163
    .line 164
    iget-object p1, p1, Ltzf;->f:Lwrk;

    .line 165
    .line 166
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    if-eqz v0, :cond_4

    .line 171
    .line 172
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    iput-object p1, v2, Luhy;->c:Ljava/lang/Object;

    .line 181
    .line 182
    :cond_4
    iget-object p0, p0, Lgag;->b:Ltzg;

    .line 183
    .line 184
    invoke-virtual {v2}, Luhy;->g()Ltzf;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    invoke-interface {p0, p1}, Ltzg;->a(Ltzf;)Lycb;

    .line 189
    .line 190
    .line 191
    move-result-object p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 192
    goto :goto_2

    .line 193
    :catch_0
    move-exception p0

    .line 194
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    :goto_2
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "sp"

    .line 2
    .line 3
    return-object p0
.end method
