.class public final Lcvf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field public final b:Lacwc;

.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Lcwl;

.field public final e:Lcwg;

.field public final f:Lbmr;

.field public final g:Lbmr;

.field public final h:Lbmr;

.field public final i:Ljava/lang/String;

.field public final j:I

.field public final k:I

.field public final l:I

.field public final m:I

.field public final n:Lcwh;

.field public final o:Z

.field public final p:Lcii;

.field public final q:Lbou;


# direct methods
.method public constructor <init>(Lcve;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lcve;->b:Lacwc;

    .line 5
    .line 6
    iget-object v1, p1, Lcve;->a:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-nez v1, :cond_2

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    sget v1, Lcvg;->a:I

    .line 14
    .line 15
    sget-object v1, Lacvy;->b:Lcin;

    .line 16
    .line 17
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lacvy;

    .line 22
    .line 23
    instance-of v3, v1, Ladcf;

    .line 24
    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    check-cast v1, Ladcf;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move-object v1, v2

    .line 31
    :goto_0
    if-eqz v1, :cond_1

    .line 32
    .line 33
    invoke-static {v1}, Lacyo;->aM(Ladcf;)Ljava/util/concurrent/Executor;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    move-object v1, v2

    .line 39
    :goto_1
    if-nez v1, :cond_2

    .line 40
    .line 41
    sget-object v1, Ladcx;->a:Ladcf;

    .line 42
    .line 43
    invoke-static {}, Ljava/lang/Runtime;->getRuntime()Ljava/lang/Runtime;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-virtual {v3}, Ljava/lang/Runtime;->availableProcessors()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    add-int/lit8 v3, v3, -0x1

    .line 52
    .line 53
    const/4 v4, 0x4

    .line 54
    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    const/4 v4, 0x1

    .line 59
    invoke-static {v4, v3}, Ljava/lang/Math;->max(II)I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    sget-object v4, Ladcf;->c:Lacvt;

    .line 64
    .line 65
    invoke-virtual {v1, v3}, Ladcf;->e(I)Ladcf;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-static {v1}, Lacyo;->aM(Ladcf;)Ljava/util/concurrent/Executor;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    :cond_2
    iput-object v1, p0, Lcvf;->a:Ljava/util/concurrent/Executor;

    .line 74
    .line 75
    if-nez v0, :cond_4

    .line 76
    .line 77
    iget-object v0, p1, Lcve;->a:Ljava/util/concurrent/Executor;

    .line 78
    .line 79
    if-eqz v0, :cond_3

    .line 80
    .line 81
    invoke-static {v1}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    goto :goto_2

    .line 86
    :cond_3
    sget-object v0, Ladcx;->a:Ladcf;

    .line 87
    .line 88
    :cond_4
    :goto_2
    iput-object v0, p0, Lcvf;->b:Lacwc;

    .line 89
    .line 90
    iget-object v0, p1, Lcve;->d:Ljava/util/concurrent/Executor;

    .line 91
    .line 92
    if-nez v0, :cond_5

    .line 93
    .line 94
    sget-object v0, Ladcx;->a:Ladcf;

    .line 95
    .line 96
    invoke-static {v0}, Lacyo;->aM(Ladcf;)Ljava/util/concurrent/Executor;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    :cond_5
    iput-object v0, p0, Lcvf;->c:Ljava/util/concurrent/Executor;

    .line 101
    .line 102
    new-instance v0, Lbou;

    .line 103
    .line 104
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 105
    .line 106
    .line 107
    iput-object v0, p0, Lcvf;->q:Lbou;

    .line 108
    .line 109
    iget-object v0, p1, Lcve;->c:Lcwl;

    .line 110
    .line 111
    if-nez v0, :cond_6

    .line 112
    .line 113
    sget-object v0, Lcvn;->a:Lcvn;

    .line 114
    .line 115
    :cond_6
    iput-object v0, p0, Lcvf;->d:Lcwl;

    .line 116
    .line 117
    new-instance v0, Lcwp;

    .line 118
    .line 119
    invoke-direct {v0}, Lcwp;-><init>()V

    .line 120
    .line 121
    .line 122
    iput-object v0, p0, Lcvf;->e:Lcwg;

    .line 123
    .line 124
    iget v0, p1, Lcve;->h:I

    .line 125
    .line 126
    iput v0, p0, Lcvf;->j:I

    .line 127
    .line 128
    iget v0, p1, Lcve;->i:I

    .line 129
    .line 130
    iput v0, p0, Lcvf;->k:I

    .line 131
    .line 132
    const/16 v0, 0x14

    .line 133
    .line 134
    iput v0, p0, Lcvf;->m:I

    .line 135
    .line 136
    iget-object v0, p1, Lcve;->e:Lbmr;

    .line 137
    .line 138
    iput-object v0, p0, Lcvf;->f:Lbmr;

    .line 139
    .line 140
    iget-object v0, p1, Lcve;->f:Lbmr;

    .line 141
    .line 142
    iput-object v0, p0, Lcvf;->g:Lbmr;

    .line 143
    .line 144
    iput-object v2, p0, Lcvf;->h:Lbmr;

    .line 145
    .line 146
    iget-object p1, p1, Lcve;->g:Ljava/lang/String;

    .line 147
    .line 148
    iput-object p1, p0, Lcvf;->i:Ljava/lang/String;

    .line 149
    .line 150
    const/16 p1, 0x8

    .line 151
    .line 152
    iput p1, p0, Lcvf;->l:I

    .line 153
    .line 154
    iput-object v2, p0, Lcvf;->n:Lcwh;

    .line 155
    .line 156
    sget p1, Lcvg;->a:I

    .line 157
    .line 158
    new-instance p1, Lcii;

    .line 159
    .line 160
    invoke-direct {p1, v2}, Lcii;-><init>([B)V

    .line 161
    .line 162
    .line 163
    iput-object p1, p0, Lcvf;->p:Lcii;

    .line 164
    .line 165
    const/4 p1, 0x0

    .line 166
    iput-boolean p1, p0, Lcvf;->o:Z

    .line 167
    .line 168
    return-void
.end method

.method public static final a(Landroid/content/Context;)V
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string p0, "context"

    .line 4
    .line 5
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
