.class public final Lpka;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Llli;Luey;Ljava/util/concurrent/Executor;Landroid/content/Context;I)V
    .locals 0

    .line 18
    iput p5, p0, Lpka;->$cid:I

    iput-object p1, p0, Lpka;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpka;->d:Ljava/lang/Object;

    iput-object p3, p0, Lpka;->a:Ljava/lang/Object;

    iput-object p4, p0, Lpka;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpki;Lycb;Landroid/content/Context;Lpho;I)V
    .locals 0

    .line 1
    iput p5, p0, Lpka;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lpka;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lpka;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p4, p0, Lpka;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lpka;->d:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Ltyt;Ltxf;Ljava/lang/String;Ltzv;I)V
    .locals 0

    .line 19
    iput p5, p0, Lpka;->$cid:I

    iput-object p2, p0, Lpka;->b:Ljava/lang/Object;

    iput-object p3, p0, Lpka;->a:Ljava/lang/Object;

    iput-object p4, p0, Lpka;->d:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpka;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget v0, p0, Lpka;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Lpka;->b:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_1

    .line 9
    .line 10
    check-cast v1, Ltxf;

    .line 11
    .line 12
    iget-object v0, v1, Ltxf;->e:Lwrk;

    .line 13
    .line 14
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    invoke-static {p1}, Lsqe;->b(Ljava/lang/Throwable;)V

    .line 21
    .line 22
    .line 23
    iget-object p1, p0, Lpka;->c:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p1, Ltyt;

    .line 26
    .line 27
    iget-object p1, p1, Ltyt;->f:Lwrk;

    .line 28
    .line 29
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    iget-object v0, p0, Lpka;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v0, Ljava/lang/String;

    .line 42
    .line 43
    check-cast p1, Ludo;

    .line 44
    .line 45
    invoke-virtual {p1, v0}, Ludo;->h(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object p1, p0, Lpka;->c:Ljava/lang/Object;

    .line 49
    .line 50
    iget-object p0, p0, Lpka;->d:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p1, Ltyt;

    .line 53
    .line 54
    iget-object p1, p1, Ltyt;->l:Lysr;

    .line 55
    .line 56
    check-cast p0, Ltzv;

    .line 57
    .line 58
    iget-object p0, p0, Ltzv;->a:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {p1, p0}, Lysr;->v(Ljava/lang/String;)Lycb;

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    new-instance v0, Lkru;

    .line 65
    .line 66
    const/16 v2, 0x14

    .line 67
    .line 68
    const/4 v3, 0x0

    .line 69
    invoke-direct {v0, p1, v1, v2, v3}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p0, Lpka;->a:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_2
    iget-object v0, p0, Lpka;->d:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v0, Lpki;

    .line 81
    .line 82
    iget-object v1, v0, Lpki;->r:Lycb;

    .line 83
    .line 84
    iget-object p0, p0, Lpka;->a:Ljava/lang/Object;

    .line 85
    .line 86
    if-ne p0, v1, :cond_3

    .line 87
    .line 88
    invoke-static {v0}, Lpki;->aF(Lpki;)V

    .line 89
    .line 90
    .line 91
    instance-of p0, p1, Ljava/util/concurrent/CancellationException;

    .line 92
    .line 93
    if-nez p0, :cond_3

    .line 94
    .line 95
    sget-object p0, Lpki;->d:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    const/16 v4, 0x42b

    .line 102
    .line 103
    const-string v5, "GoogleInputMethodService.java"

    .line 104
    .line 105
    const-string v1, "Failed to load additional ImeDefs"

    .line 106
    .line 107
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$10"

    .line 108
    .line 109
    const-string v3, "onFailure"

    .line 110
    .line 111
    move-object v6, p1

    .line 112
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    :cond_3
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 9

    .line 1
    iget v0, p0, Lpka;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Ltwi;

    .line 9
    .line 10
    return-void

    .line 11
    :cond_0
    check-cast p1, Lcom/google/android/gms/common/api/Status;

    .line 12
    .line 13
    iget-object v0, p0, Lpka;->c:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Lpka;->d:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Luey;

    .line 18
    .line 19
    invoke-static {v0, p1, p0}, Lpjh;->bv(Llli;Lcom/google/android/gms/common/api/Status;Luey;)V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :cond_1
    iget-object v0, p0, Lpka;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p1, Lwyx;

    .line 26
    .line 27
    iget-object v2, p0, Lpka;->d:Ljava/lang/Object;

    .line 28
    .line 29
    move-object v3, v2

    .line 30
    check-cast v3, Lpki;

    .line 31
    .line 32
    iget-object v4, v3, Lpki;->r:Lycb;

    .line 33
    .line 34
    if-ne v0, v4, :cond_6

    .line 35
    .line 36
    invoke-static {v3}, Lpki;->aF(Lpki;)V

    .line 37
    .line 38
    .line 39
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    const/4 v4, 0x0

    .line 44
    :goto_0
    if-ge v4, v0, :cond_2

    .line 45
    .line 46
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    check-cast v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 51
    .line 52
    iget-object v6, v3, Lpki;->i:Lpdu;

    .line 53
    .line 54
    iget-object v7, p0, Lpka;->b:Ljava/lang/Object;

    .line 55
    .line 56
    new-instance v8, Lpea;

    .line 57
    .line 58
    check-cast v7, Landroid/content/Context;

    .line 59
    .line 60
    invoke-direct {v8, v7, v2, v5}, Lpea;-><init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v6, v8}, Lpdu;->b(Lpea;)V

    .line 64
    .line 65
    .line 66
    add-int/lit8 v4, v4, 0x1

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_2
    sget-object v0, Lpki;->d:Lxhg;

    .line 70
    .line 71
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    check-cast v2, Lxhd;

    .line 76
    .line 77
    const/16 v4, 0x40c

    .line 78
    .line 79
    const-string v5, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$10"

    .line 80
    .line 81
    const-string v6, "onSuccess"

    .line 82
    .line 83
    const-string v7, "GoogleInputMethodService.java"

    .line 84
    .line 85
    invoke-interface {v2, v5, v6, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    check-cast v2, Lxhd;

    .line 90
    .line 91
    invoke-virtual {p1}, Lwyx;->size()I

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    const-string v8, "Reloading input bundles after loading %d additional ImeDefs"

    .line 96
    .line 97
    invoke-interface {v2, v8, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v3}, Lpki;->dM()Lrrc;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    const/4 v4, 0x0

    .line 105
    if-eqz v2, :cond_3

    .line 106
    .line 107
    check-cast v2, Lrvr;

    .line 108
    .line 109
    iget-object v2, v2, Lrvr;->c:Ljava/lang/String;

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_3
    move-object v2, v4

    .line 113
    :goto_1
    iget-object v8, v3, Lpki;->i:Lpdu;

    .line 114
    .line 115
    invoke-interface {v8}, Lpdu;->k()V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 119
    .line 120
    .line 121
    move-result p1

    .line 122
    if-eqz p1, :cond_4

    .line 123
    .line 124
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    check-cast p1, Lxhd;

    .line 129
    .line 130
    const/16 v8, 0x413

    .line 131
    .line 132
    invoke-interface {p1, v5, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    check-cast p1, Lxhd;

    .line 137
    .line 138
    iget-object p0, p0, Lpka;->c:Ljava/lang/Object;

    .line 139
    .line 140
    const-string v8, "No additional ImeDefs found for entry: %s"

    .line 141
    .line 142
    invoke-interface {p1, v8, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    :cond_4
    invoke-virtual {v3}, Lpki;->dM()Lrrc;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    if-eqz p0, :cond_5

    .line 150
    .line 151
    check-cast p0, Lrvr;

    .line 152
    .line 153
    iget-object v4, p0, Lrvr;->c:Ljava/lang/String;

    .line 154
    .line 155
    :cond_5
    invoke-static {v2, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    if-nez p0, :cond_6

    .line 160
    .line 161
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Lxhd;

    .line 166
    .line 167
    const/16 p1, 0x419

    .line 168
    .line 169
    invoke-interface {p0, v5, v6, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    check-cast p0, Lxhd;

    .line 174
    .line 175
    const-string p1, "Theme changed after loading additional defs: %s -> %s"

    .line 176
    .line 177
    invoke-interface {p0, p1, v2, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v3}, Lpki;->m()V

    .line 181
    .line 182
    .line 183
    iput-object v4, v3, Lpki;->A:Ljava/lang/String;

    .line 184
    .line 185
    invoke-virtual {v3, v1}, Lpki;->am(Z)V

    .line 186
    .line 187
    .line 188
    :cond_6
    return-void
.end method
