.class public final Lucq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lucu;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lubx;

.field public final c:Ltxn;

.field public final d:Ltzc;

.field public final e:Ltxr;

.field public final f:Ltxx;

.field public final g:I

.field public final h:J

.field public final i:Ljava/lang/String;

.field public final j:Lwrk;

.field public final k:Ljava/util/concurrent/Executor;

.field public final l:I

.field public final m:Lysr;

.field public final n:Lvki;

.field private final o:Ltxg;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lubx;Lysr;Ltxn;ILtzc;Ltxr;Lvki;Ltxx;IJLjava/lang/String;Lwrk;Ltxg;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lucq;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lucq;->b:Lubx;

    .line 7
    .line 8
    iput-object p3, p0, Lucq;->m:Lysr;

    .line 9
    .line 10
    iput-object p4, p0, Lucq;->c:Ltxn;

    .line 11
    .line 12
    iput p5, p0, Lucq;->l:I

    .line 13
    .line 14
    iput-object p6, p0, Lucq;->d:Ltzc;

    .line 15
    .line 16
    iput-object p7, p0, Lucq;->e:Ltxr;

    .line 17
    .line 18
    iput-object p8, p0, Lucq;->n:Lvki;

    .line 19
    .line 20
    iput-object p9, p0, Lucq;->f:Ltxx;

    .line 21
    .line 22
    iput p10, p0, Lucq;->g:I

    .line 23
    .line 24
    iput-wide p11, p0, Lucq;->h:J

    .line 25
    .line 26
    iput-object p13, p0, Lucq;->i:Ljava/lang/String;

    .line 27
    .line 28
    iput-object p14, p0, Lucq;->j:Lwrk;

    .line 29
    .line 30
    iput-object p15, p0, Lucq;->o:Ltxg;

    .line 31
    .line 32
    move-object/from16 p1, p16

    .line 33
    .line 34
    iput-object p1, p0, Lucq;->k:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final a(Landroid/net/Uri;)Lycb;
    .locals 11

    .line 1
    sget v0, Lucy;->a:I

    .line 2
    .line 3
    iget-object v3, p0, Lucq;->m:Lysr;

    .line 4
    .line 5
    iget-object v0, p0, Lucq;->e:Ltxr;

    .line 6
    .line 7
    iget-object v1, v0, Ltxr;->e:Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v3, p1, v1}, Lucs;->e(Lysr;Landroid/net/Uri;Ljava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/16 v9, 0x8

    .line 14
    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    iget-object v1, v0, Ltxr;->e:Ljava/lang/String;

    .line 18
    .line 19
    const/4 v2, 0x3

    .line 20
    new-array v2, v2, [Ljava/lang/Object;

    .line 21
    .line 22
    const-string v4, "DeltaFileDownloaderCallbackImpl"

    .line 23
    .line 24
    const/4 v5, 0x0

    .line 25
    aput-object v4, v2, v5

    .line 26
    .line 27
    const/4 v4, 0x1

    .line 28
    aput-object p1, v2, v4

    .line 29
    .line 30
    const/4 v4, 0x2

    .line 31
    aput-object v1, v2, v4

    .line 32
    .line 33
    const-string v1, "%s: Downloaded delta file at uri = %s, checksum = %s verification failed"

    .line 34
    .line 35
    invoke-static {v1, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    sget-object v2, Ltxd;->B:Ltxd;

    .line 43
    .line 44
    iput-object v2, v1, Ltxc;->a:Ltxd;

    .line 45
    .line 46
    invoke-virtual {v1}, Ltxc;->a()Ltxe;

    .line 47
    .line 48
    .line 49
    move-result-object v10

    .line 50
    iget-object v1, p0, Lucq;->b:Lubx;

    .line 51
    .line 52
    move-object v2, v1

    .line 53
    iget-object v1, p0, Lucq;->c:Ltxn;

    .line 54
    .line 55
    move-object v4, v2

    .line 56
    iget v2, p0, Lucq;->l:I

    .line 57
    .line 58
    iget-object v5, v0, Ltxr;->e:Ljava/lang/String;

    .line 59
    .line 60
    iget-object v6, p0, Lucq;->n:Lvki;

    .line 61
    .line 62
    iget-object v7, p0, Lucq;->o:Ltxg;

    .line 63
    .line 64
    iget-object v8, p0, Lucq;->k:Ljava/util/concurrent/Executor;

    .line 65
    .line 66
    move-object v0, v4

    .line 67
    move-object v4, p1

    .line 68
    invoke-static/range {v0 .. v8}, Lucr;->d(Lubx;Ltxn;ILysr;Landroid/net/Uri;Ljava/lang/String;Lvki;Ltxg;Ljava/util/concurrent/Executor;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    new-instance p1, Lubi;

    .line 77
    .line 78
    const/4 v0, 0x7

    .line 79
    invoke-direct {p1, v10, v0}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    const-class v0, Ljava/io/IOException;

    .line 83
    .line 84
    invoke-virtual {p0, v0, p1, v8}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    new-instance p1, Lubi;

    .line 89
    .line 90
    invoke-direct {p1, v10, v9}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p0, p1, v8}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    goto :goto_0

    .line 98
    :cond_0
    invoke-static {p1}, Lvki;->al(Landroid/net/Uri;)Landroid/net/Uri;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    sget-object v1, Ltya;->a:Ltya;

    .line 103
    .line 104
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    iget-object v0, v0, Ltxr;->g:Ltxm;

    .line 109
    .line 110
    if-nez v0, :cond_1

    .line 111
    .line 112
    sget-object v0, Ltxm;->a:Ltxm;

    .line 113
    .line 114
    :cond_1
    iget-object v0, v0, Ltxm;->b:Ljava/lang/String;

    .line 115
    .line 116
    invoke-virtual {v1}, Laawz;->O()V

    .line 117
    .line 118
    .line 119
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 120
    .line 121
    check-cast v2, Ltya;

    .line 122
    .line 123
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    iget v3, v2, Ltya;->b:I

    .line 127
    .line 128
    or-int/lit8 v3, v3, 0x4

    .line 129
    .line 130
    iput v3, v2, Ltya;->b:I

    .line 131
    .line 132
    iput-object v0, v2, Ltya;->e:Ljava/lang/String;

    .line 133
    .line 134
    iget v0, p0, Lucq;->l:I

    .line 135
    .line 136
    invoke-virtual {v1}, Laawz;->O()V

    .line 137
    .line 138
    .line 139
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 140
    .line 141
    check-cast v2, Ltya;

    .line 142
    .line 143
    add-int/lit8 v0, v0, -0x1

    .line 144
    .line 145
    iput v0, v2, Ltya;->f:I

    .line 146
    .line 147
    iget v0, v2, Ltya;->b:I

    .line 148
    .line 149
    or-int/2addr v0, v9

    .line 150
    iput v0, v2, Ltya;->b:I

    .line 151
    .line 152
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    move-object v3, v0

    .line 157
    check-cast v3, Ltya;

    .line 158
    .line 159
    iget-object v0, p0, Lucq;->b:Lubx;

    .line 160
    .line 161
    invoke-interface {v0, v3}, Lubx;->e(Ltya;)Lycb;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    new-instance v1, Lgaa;

    .line 166
    .line 167
    const/16 v6, 0x14

    .line 168
    .line 169
    move-object v2, p0

    .line 170
    move-object v5, p1

    .line 171
    invoke-direct/range {v1 .. v6}, Lgaa;-><init>(Ljava/lang/Object;Laaxe;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 172
    .line 173
    .line 174
    iget-object p1, p0, Lucq;->k:Ljava/util/concurrent/Executor;

    .line 175
    .line 176
    invoke-static {v0, v1, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    new-instance v1, Luba;

    .line 181
    .line 182
    const/16 v3, 0x10

    .line 183
    .line 184
    const/4 v5, 0x0

    .line 185
    invoke-direct {v1, p0, v4, v3, v5}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 186
    .line 187
    .line 188
    invoke-static {v0, v1, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    :goto_0
    return-object p0
.end method

.method public final b(Ltxe;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lucq;->c:Ltxn;

    .line 2
    .line 3
    iget-object v1, v0, Ltxn;->g:Ljava/lang/String;

    .line 4
    .line 5
    sget v1, Lucy;->a:I

    .line 6
    .line 7
    iget-object p1, p1, Ltxe;->a:Ltxd;

    .line 8
    .line 9
    sget-object v1, Ltxd;->B:Ltxd;

    .line 10
    .line 11
    invoke-virtual {p1, v1}, Ltxd;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    iget v1, p0, Lucq;->l:I

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    iget-object p1, p0, Lucq;->b:Lubx;

    .line 20
    .line 21
    iget-object p0, p0, Lucq;->k:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    sget-object v2, Ltxw;->f:Ltxw;

    .line 24
    .line 25
    invoke-static {v2, v0, v1, p1, p0}, Lucr;->c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object p1, p0, Lucq;->b:Lubx;

    .line 31
    .line 32
    iget-object p0, p0, Lucq;->k:Ljava/util/concurrent/Executor;

    .line 33
    .line 34
    sget-object v2, Ltxw;->d:Ltxw;

    .line 35
    .line 36
    invoke-static {v2, v0, v1, p1, p0}, Lucr;->c(Ltxw;Ltxn;ILubx;Ljava/util/concurrent/Executor;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    return-object p0
.end method
