.class public final Lfvo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbl;
.implements Lqkk;


# static fields
.field public static final f:Lfhf;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lmph;

.field public final c:Landroid/util/LruCache;

.field public d:Lfwi;

.field public e:Z

.field public final g:Lzzx;

.field private final h:Lacwc;

.field private final i:Lacwc;

.field private final j:Lnyp;

.field private final k:Ladci;

.field private final l:Lfvw;

.field private final m:Lfvl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lfvo;->f:Lfhf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;Lacwc;Lmph;)V
    .locals 7

    .line 1
    const-string v0, "mainContext"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "blockingContext"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "clock"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lfvo;->a:Landroid/content/Context;

    .line 20
    .line 21
    iput-object p2, p0, Lfvo;->h:Lacwc;

    .line 22
    .line 23
    iput-object p3, p0, Lfvo;->i:Lacwc;

    .line 24
    .line 25
    iput-object p4, p0, Lfvo;->b:Lmph;

    .line 26
    .line 27
    new-instance v1, Lnyp;

    .line 28
    .line 29
    invoke-direct {v1, p1, p3}, Lnyp;-><init>(Landroid/content/Context;Lacwc;)V

    .line 30
    .line 31
    .line 32
    iput-object v1, p0, Lfvo;->j:Lnyp;

    .line 33
    .line 34
    new-instance v2, Landroid/util/LruCache;

    .line 35
    .line 36
    const/16 p1, 0x14

    .line 37
    .line 38
    invoke-direct {v2, p1}, Landroid/util/LruCache;-><init>(I)V

    .line 39
    .line 40
    .line 41
    iput-object v2, p0, Lfvo;->c:Landroid/util/LruCache;

    .line 42
    .line 43
    invoke-static {p2}, Ladcl;->g(Lacwc;)Ladci;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    iput-object v3, p0, Lfvo;->k:Ladci;

    .line 48
    .line 49
    new-instance v4, Lzzx;

    .line 50
    .line 51
    new-instance p1, Lewh;

    .line 52
    .line 53
    const/16 p2, 0xb

    .line 54
    .line 55
    invoke-direct {p1, p0, p2}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-direct {v4, v1, v3, p1}, Lzzx;-><init>(Lnyp;Ladci;Lacxs;)V

    .line 59
    .line 60
    .line 61
    iput-object v4, p0, Lfvo;->g:Lzzx;

    .line 62
    .line 63
    new-instance v0, Lfvw;

    .line 64
    .line 65
    new-instance v6, Ldlu;

    .line 66
    .line 67
    const/4 p1, 0x7

    .line 68
    invoke-direct {v6, p0, p1}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    move-object v5, p4

    .line 72
    invoke-direct/range {v0 .. v6}, Lfvw;-><init>(Lnyp;Landroid/util/LruCache;Ladci;Lzzx;Lmph;Lacxh;)V

    .line 73
    .line 74
    .line 75
    iput-object v0, p0, Lfvo;->l:Lfvw;

    .line 76
    .line 77
    new-instance p1, Lfvl;

    .line 78
    .line 79
    invoke-direct {p1, p0}, Lfvl;-><init>(Lfvo;)V

    .line 80
    .line 81
    .line 82
    iput-object p1, p0, Lfvo;->m:Lfvl;

    .line 83
    .line 84
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p1, Lfvm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lfvm;

    .line 7
    .line 8
    iget v1, v0, Lfvm;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lfvm;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lfvm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lfvm;-><init>(Lfvo;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    move-object v6, v0

    .line 26
    iget-object p1, v6, Lfvm;->a:Ljava/lang/Object;

    .line 27
    .line 28
    sget-object v7, Lacwf;->a:Lacwf;

    .line 29
    .line 30
    iget v0, v6, Lfvm;->c:I

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    if-ne v0, v1, :cond_1

    .line 36
    .line 37
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    iget-object v0, p0, Lfvo;->j:Lnyp;

    .line 53
    .line 54
    move p0, v1

    .line 55
    sget-object v1, Landroid/provider/ContactsContract$Data;->CONTENT_URI:Landroid/net/Uri;

    .line 56
    .line 57
    const-string p1, "CONTENT_URI"

    .line 58
    .line 59
    invoke-static {v1, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    sget-object p1, Lfvb;->a:Lfvb;

    .line 63
    .line 64
    sget-object v2, Lfvb;->b:[Ljava/lang/String;

    .line 65
    .line 66
    iput p0, v6, Lfvm;->c:I

    .line 67
    .line 68
    const/4 v4, 0x0

    .line 69
    const-string v5, "sort_key ASC, contact_id ASC"

    .line 70
    .line 71
    const/4 v3, 0x0

    .line 72
    invoke-virtual/range {v0 .. v6}, Lnyp;->a(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    if-eq p1, v7, :cond_3

    .line 77
    .line 78
    :goto_1
    check-cast p1, Ljava/io/Closeable;

    .line 79
    .line 80
    :try_start_0
    move-object p0, p1

    .line 81
    check-cast p0, Lrin;

    .line 82
    .line 83
    sget-object v0, Lfvb;->a:Lfvb;

    .line 84
    .line 85
    invoke-static {p0}, Lfvb;->a(Lrin;)Ljava/util/List;

    .line 86
    .line 87
    .line 88
    move-result-object v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    const/4 p0, 0x0

    .line 90
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 91
    .line 92
    .line 93
    goto :goto_2

    .line 94
    :catchall_0
    move-exception v0

    .line 95
    move-object p0, v0

    .line 96
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 97
    :catchall_1
    move-exception v0

    .line 98
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    throw v0

    .line 102
    :cond_3
    :goto_2
    return-object v7
.end method

.method public final b(Lkbj;Lacvx;)Ljava/lang/Object;
    .locals 12

    .line 1
    instance-of v0, p2, Lfvn;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lfvn;

    .line 7
    .line 8
    iget v1, v0, Lfvn;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lfvn;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lfvn;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lfvn;-><init>(Lfvo;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    move-object v6, v0

    .line 26
    iget-object p2, v6, Lfvn;->a:Ljava/lang/Object;

    .line 27
    .line 28
    sget-object v7, Lacwf;->a:Lacwf;

    .line 29
    .line 30
    iget v0, v6, Lfvn;->c:I

    .line 31
    .line 32
    const/4 v1, 0x1

    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    if-ne v0, v1, :cond_1

    .line 36
    .line 37
    iget-object p1, v6, Lfvn;->d:Lkbj;

    .line 38
    .line 39
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_3

    .line 43
    .line 44
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iget-object p2, p1, Lkbj;->a:Ljava/lang/String;

    .line 56
    .line 57
    const-string v0, "query(...)"

    .line 58
    .line 59
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-static {p2}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 63
    .line 64
    .line 65
    move-result-object p2

    .line 66
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    invoke-static {p2}, Lacyo;->am(Ljava/lang/CharSequence;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-eqz v0, :cond_3

    .line 75
    .line 76
    sget-object v7, Lacuo;->a:Lacuo;

    .line 77
    .line 78
    goto :goto_4

    .line 79
    :cond_3
    iget-object v0, p0, Lfvo;->j:Lnyp;

    .line 80
    .line 81
    move v2, v1

    .line 82
    sget-object v1, Landroid/provider/ContactsContract$Data;->CONTENT_URI:Landroid/net/Uri;

    .line 83
    .line 84
    const-string v3, "CONTENT_URI"

    .line 85
    .line 86
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    sget-object v3, Lfvb;->a:Lfvb;

    .line 90
    .line 91
    move v3, v2

    .line 92
    sget-object v2, Lfvb;->b:[Ljava/lang/String;

    .line 93
    .line 94
    new-instance v4, Ljava/lang/StringBuilder;

    .line 95
    .line 96
    const-string v5, "display_name LIKE ?"

    .line 97
    .line 98
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    move v5, v3

    .line 102
    :goto_1
    const/16 v8, 0xb

    .line 103
    .line 104
    if-ge v5, v8, :cond_4

    .line 105
    .line 106
    const-string v8, " OR data"

    .line 107
    .line 108
    const-string v9, " LIKE ?"

    .line 109
    .line 110
    invoke-static {v5, v8, v9}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    add-int/lit8 v5, v5, 0x1

    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_4
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    move v5, v3

    .line 125
    move-object v3, v4

    .line 126
    new-array v4, v8, [Ljava/lang/String;

    .line 127
    .line 128
    const/4 v9, 0x0

    .line 129
    :goto_2
    if-ge v9, v8, :cond_5

    .line 130
    .line 131
    new-instance v10, Ljava/lang/StringBuilder;

    .line 132
    .line 133
    const-string v11, "%"

    .line 134
    .line 135
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v10, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    const/16 v11, 0x25

    .line 142
    .line 143
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    aput-object v10, v4, v9

    .line 151
    .line 152
    add-int/lit8 v9, v9, 0x1

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_5
    iput-object p1, v6, Lfvn;->d:Lkbj;

    .line 156
    .line 157
    iput v5, v6, Lfvn;->c:I

    .line 158
    .line 159
    const/4 v5, 0x0

    .line 160
    invoke-virtual/range {v0 .. v6}, Lnyp;->a(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object p2

    .line 164
    if-eq p2, v7, :cond_6

    .line 165
    .line 166
    :goto_3
    check-cast p2, Ljava/io/Closeable;

    .line 167
    .line 168
    :try_start_0
    move-object v0, p2

    .line 169
    check-cast v0, Lrin;

    .line 170
    .line 171
    sget-object v1, Lfvb;->a:Lfvb;

    .line 172
    .line 173
    invoke-static {v0}, Lfvb;->a(Lrin;)Ljava/util/List;

    .line 174
    .line 175
    .line 176
    move-result-object v7

    .line 177
    iget-object p0, p0, Lfvo;->c:Landroid/util/LruCache;

    .line 178
    .line 179
    invoke-virtual {p0, p1, v7}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 180
    .line 181
    .line 182
    const/4 p0, 0x0

    .line 183
    invoke-static {p2, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 184
    .line 185
    .line 186
    goto :goto_4

    .line 187
    :catchall_0
    move-exception v0

    .line 188
    move-object p0, v0

    .line 189
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 190
    :catchall_1
    move-exception v0

    .line 191
    move-object p1, v0

    .line 192
    invoke-static {p2, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 193
    .line 194
    .line 195
    throw p1

    .line 196
    :cond_6
    :goto_4
    return-object v7
.end method

.method public final d(Landroid/content/Context;)Lkbh;
    .locals 2

    .line 1
    const-string p0, "context"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p0, Lkbh;

    .line 7
    .line 8
    const v0, 0x7f14024e

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const v0, 0x7f080433

    .line 16
    .line 17
    .line 18
    const-string v1, "contacts"

    .line 19
    .line 20
    invoke-direct {p0, v0, v1, p1}, Lkbh;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final g(Lkbj;Lkbf;Landroid/view/ViewGroup;Z)Lycb;
    .locals 7

    .line 1
    const-string p3, "delegate"

    .line 2
    .line 3
    invoke-static {p2, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean p3, p0, Lfvo;->e:Z

    .line 7
    .line 8
    if-nez p3, :cond_1

    .line 9
    .line 10
    if-eqz p4, :cond_0

    .line 11
    .line 12
    iget-object p1, p0, Lfvo;->a:Landroid/content/Context;

    .line 13
    .line 14
    new-instance p3, Lkbi;

    .line 15
    .line 16
    const p4, 0x7f140252

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    const p4, 0x7f140251

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    const p4, 0x7f140250

    .line 31
    .line 32
    .line 33
    invoke-virtual {p1, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    new-instance v5, Lfbp;

    .line 38
    .line 39
    const/16 p1, 0xb

    .line 40
    .line 41
    const/4 p4, 0x0

    .line 42
    invoke-direct {v5, p0, p2, p1, p4}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 43
    .line 44
    .line 45
    new-instance v0, Lkdc;

    .line 46
    .line 47
    const v1, 0x7f080433

    .line 48
    .line 49
    .line 50
    invoke-direct/range {v0 .. v5}, Lkdc;-><init>(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/view/View$OnClickListener;)V

    .line 51
    .line 52
    .line 53
    const-string p0, "contacts_permission_empty_state"

    .line 54
    .line 55
    invoke-direct {p3, v0, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {p3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :cond_0
    sget-object p0, Lxed;->a:Lwyx;

    .line 68
    .line 69
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    goto :goto_0

    .line 74
    :cond_1
    iget-object p3, p1, Lkbj;->a:Ljava/lang/String;

    .line 75
    .line 76
    const-string v0, "query(...)"

    .line 77
    .line 78
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-static {p3}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 82
    .line 83
    .line 84
    move-result-object p3

    .line 85
    invoke-virtual {p3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 90
    .line 91
    .line 92
    move-result p3

    .line 93
    if-nez p3, :cond_2

    .line 94
    .line 95
    if-nez p4, :cond_2

    .line 96
    .line 97
    sget-object p0, Lxed;->a:Lwyx;

    .line 98
    .line 99
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    goto :goto_0

    .line 104
    :cond_2
    iget-object p3, p0, Lfvo;->k:Ladci;

    .line 105
    .line 106
    new-instance v0, Ldcs;

    .line 107
    .line 108
    const/4 v5, 0x0

    .line 109
    const/4 v6, 0x3

    .line 110
    move-object v2, p0

    .line 111
    move-object v3, p1

    .line 112
    move-object v4, p2

    .line 113
    invoke-direct/range {v0 .. v6}, Ldcs;-><init>(Ljava/lang/String;Lfvo;Lkbj;Lkbf;Lacvx;I)V

    .line 114
    .line 115
    .line 116
    invoke-static {p3, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    :goto_0
    return-object p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "ContactsSuperInsertItemProviderModule.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "applicationContext"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p1, "def"

    .line 12
    .line 13
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lfvo;->m:Lfvl;

    .line 17
    .line 18
    sget-object p1, Lnqi;->b:Lnqi;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "ContactsSuperInsertItemProviderModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lfvo;->c:Landroid/util/LruCache;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/util/LruCache;->evictAll()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lfvo;->k:Ladci;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-static {v0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 15
    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    iput-boolean v0, p0, Lfvo;->e:Z

    .line 19
    .line 20
    iget-object p0, p0, Lfvo;->m:Lfvl;

    .line 21
    .line 22
    invoke-virtual {p0}, Lpmi;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Lkbj;Lkbf;Landroid/view/ViewParent;)Lycb;
    .locals 7

    .line 1
    const-string p3, "delegate"

    .line 2
    .line 3
    invoke-static {p2, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lfvo;->e:Z

    .line 7
    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    iget-boolean v0, p1, Lkbj;->d:Z

    .line 11
    .line 12
    if-eqz v0, :cond_2

    .line 13
    .line 14
    sget-object v0, Lkbm;->a:Lomh;

    .line 15
    .line 16
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_2

    .line 27
    .line 28
    iget-object v0, p0, Lfvo;->a:Landroid/content/Context;

    .line 29
    .line 30
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const-class v1, Lfwu;

    .line 35
    .line 36
    const/4 v2, 0x0

    .line 37
    invoke-virtual {v0, v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    const-string v3, "findModulesWithInterface(...)"

    .line 42
    .line 43
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    invoke-static {v1}, Lzws;->aN(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Ljava/lang/Class;

    .line 51
    .line 52
    if-eqz v1, :cond_0

    .line 53
    .line 54
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    instance-of v1, v0, Lfwu;

    .line 59
    .line 60
    if-eqz v1, :cond_0

    .line 61
    .line 62
    move-object v2, v0

    .line 63
    check-cast v2, Lfwu;

    .line 64
    .line 65
    :cond_0
    move-object v1, v2

    .line 66
    if-eqz v1, :cond_2

    .line 67
    .line 68
    iget-object v3, p0, Lfvo;->l:Lfvw;

    .line 69
    .line 70
    invoke-static {p2, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    iget-object p0, v3, Lfvw;->e:Lacxh;

    .line 74
    .line 75
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    if-eqz p0, :cond_1

    .line 80
    .line 81
    iget-object p3, v3, Lfvw;->d:Lmph;

    .line 82
    .line 83
    invoke-interface {p3}, Lmph;->e()Lj$/time/Instant;

    .line 84
    .line 85
    .line 86
    move-result-object p3

    .line 87
    const-string v0, "instant(...)"

    .line 88
    .line 89
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    check-cast p0, Lfwi;

    .line 93
    .line 94
    iget-object p0, p0, Lfwi;->b:Lj$/time/Instant;

    .line 95
    .line 96
    invoke-static {p3, p0}, Lswy;->k(Lj$/time/Instant;Lj$/time/Instant;)Lj$/time/Duration;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    sget-object p3, Lfvw;->a:Lj$/time/Duration;

    .line 101
    .line 102
    invoke-virtual {p0, p3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    if-gez p0, :cond_1

    .line 107
    .line 108
    iget-object p0, v3, Lfvw;->c:Ladci;

    .line 109
    .line 110
    new-instance v0, Ldcs;

    .line 111
    .line 112
    const/4 v5, 0x0

    .line 113
    const/4 v6, 0x4

    .line 114
    move-object v2, p1

    .line 115
    move-object v4, p2

    .line 116
    invoke-direct/range {v0 .. v6}, Ldcs;-><init>(Lfwu;Lkbj;Lfvw;Lkbf;Lacvx;I)V

    .line 117
    .line 118
    .line 119
    invoke-static {p0, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    goto :goto_0

    .line 124
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 125
    .line 126
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    goto :goto_0

    .line 131
    :cond_2
    move-object v2, p1

    .line 132
    move-object v3, p2

    .line 133
    iget-object v1, p0, Lfvo;->l:Lfvw;

    .line 134
    .line 135
    invoke-static {v3, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    iget-object p0, v1, Lfvw;->c:Ladci;

    .line 139
    .line 140
    new-instance v0, Laeq;

    .line 141
    .line 142
    const/4 v4, 0x0

    .line 143
    const/4 v5, 0x4

    .line 144
    invoke-direct/range {v0 .. v5}, Laeq;-><init>(Lfvw;Lkbj;Lkbf;Lacvx;I)V

    .line 145
    .line 146
    .line 147
    invoke-static {p0, v0}, Lqua;->j(Ladci;Lacxw;)Lorm;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    goto :goto_0

    .line 152
    :cond_3
    sget-object p0, Lxed;->a:Lwyx;

    .line 153
    .line 154
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    :goto_0
    return-object p0
.end method

.method public final j()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "android.permission.READ_CONTACTS"

    .line 2
    .line 3
    return-object p0
.end method

.method public final k(Landroid/content/Context;)Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "context"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const p0, 0x7f1410bb

    .line 7
    .line 8
    .line 9
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const-string p1, "getString(...)"

    .line 14
    .line 15
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    return-object p0
.end method

.method public final synthetic l()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic m()V
    .locals 0

    .line 1
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
