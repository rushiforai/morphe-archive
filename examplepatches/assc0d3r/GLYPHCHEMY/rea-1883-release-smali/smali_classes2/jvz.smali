.class public final synthetic Ljvz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Ljwc;

.field public final synthetic b:Lkbf;

.field public final synthetic c:Lorm;

.field public final synthetic d:Lorm;

.field public final synthetic e:I

.field public final synthetic f:Ljvu;


# direct methods
.method public synthetic constructor <init>(Ljwc;Lkbf;Lorm;Lorm;ILjvu;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljvz;->a:Ljwc;

    .line 5
    .line 6
    iput-object p2, p0, Ljvz;->b:Lkbf;

    .line 7
    .line 8
    iput-object p3, p0, Ljvz;->c:Lorm;

    .line 9
    .line 10
    iput-object p4, p0, Ljvz;->d:Lorm;

    .line 11
    .line 12
    iput p5, p0, Ljvz;->e:I

    .line 13
    .line 14
    iput-object p6, p0, Ljvz;->f:Ljvu;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 10

    .line 1
    iget-object v0, p0, Ljvz;->c:Lorm;

    .line 2
    .line 3
    sget-object v1, Lxed;->a:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lwyx;

    .line 10
    .line 11
    iget-object v2, p0, Ljvz;->d:Lorm;

    .line 12
    .line 13
    invoke-virtual {v2, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lwyx;

    .line 18
    .line 19
    iget-object v3, p0, Ljvz;->a:Ljwc;

    .line 20
    .line 21
    const v4, 0x7fffffff

    .line 22
    .line 23
    .line 24
    invoke-virtual {v3, v2, v4}, Ljwc;->a(Lwyx;I)Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {v0}, Lwyx;->size()I

    .line 29
    .line 30
    .line 31
    invoke-virtual {v2}, Lwyx;->size()I

    .line 32
    .line 33
    .line 34
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    new-instance v5, Livj;

    .line 39
    .line 40
    const/16 v6, 0xf

    .line 41
    .line 42
    invoke-direct {v5, v3, v6}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 50
    .line 51
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    check-cast v4, Lwyx;

    .line 56
    .line 57
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    new-instance v7, Livj;

    .line 62
    .line 63
    const/16 v8, 0x10

    .line 64
    .line 65
    invoke-direct {v7, v3, v8}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    invoke-interface {v6, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    check-cast v6, Lwyx;

    .line 77
    .line 78
    const/4 v7, 0x3

    .line 79
    new-array v7, v7, [Lj$/util/stream/Stream;

    .line 80
    .line 81
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    new-instance v8, Ljqh;

    .line 86
    .line 87
    const/16 v9, 0xb

    .line 88
    .line 89
    invoke-direct {v8, v9}, Ljqh;-><init>(I)V

    .line 90
    .line 91
    .line 92
    invoke-interface {v0, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    const/4 v8, 0x0

    .line 97
    aput-object v0, v7, v8

    .line 98
    .line 99
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    new-instance v2, Lhsr;

    .line 104
    .line 105
    const/16 v8, 0x9

    .line 106
    .line 107
    invoke-direct {v2, v3, v4, v8}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 108
    .line 109
    .line 110
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    new-instance v2, Ljqh;

    .line 115
    .line 116
    const/16 v8, 0xc

    .line 117
    .line 118
    invoke-direct {v2, v8}, Ljqh;-><init>(I)V

    .line 119
    .line 120
    .line 121
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    const/4 v2, 0x1

    .line 126
    aput-object v0, v7, v2

    .line 127
    .line 128
    iget-object v0, v3, Ljwc;->d:Ljvn;

    .line 129
    .line 130
    iget v8, p0, Ljvz;->e:I

    .line 131
    .line 132
    invoke-virtual {v0, v8}, Ljvn;->a(I)Lwyx;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    new-instance v9, Ljvy;

    .line 141
    .line 142
    invoke-direct {v9, v3, v4, v6}, Ljvy;-><init>(Ljwc;Lwyx;Lwyx;)V

    .line 143
    .line 144
    .line 145
    invoke-interface {v0, v9}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    new-instance v4, Ljqh;

    .line 150
    .line 151
    const/16 v6, 0xd

    .line 152
    .line 153
    invoke-direct {v4, v6}, Ljqh;-><init>(I)V

    .line 154
    .line 155
    .line 156
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    const/4 v4, 0x2

    .line 161
    aput-object v0, v7, v4

    .line 162
    .line 163
    invoke-static {v7}, Lxlq;->b([Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    int-to-long v6, v8

    .line 168
    invoke-interface {v0, v6, v7}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    move-object v6, v0

    .line 177
    check-cast v6, Lwyx;

    .line 178
    .line 179
    iget-object v4, v3, Ljwc;->a:Landroid/content/Context;

    .line 180
    .line 181
    iget-object v9, p0, Ljvz;->f:Ljvu;

    .line 182
    .line 183
    iget-object v5, p0, Ljvz;->b:Lkbf;

    .line 184
    .line 185
    const/4 v8, 0x1

    .line 186
    const-string v7, ""

    .line 187
    .line 188
    invoke-virtual/range {v3 .. v9}, Ljwc;->q(Landroid/content/Context;Lkbf;Lwyx;Ljava/lang/String;ILjvu;)Lj$/util/Optional;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    if-ne v2, v0, :cond_0

    .line 197
    .line 198
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    invoke-static {p0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    :cond_0
    invoke-virtual {p0, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    check-cast p0, Lwyx;

    .line 215
    .line 216
    return-object p0
.end method
