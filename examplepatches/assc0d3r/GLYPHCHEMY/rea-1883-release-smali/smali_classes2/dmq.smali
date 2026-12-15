.class public final Ldmq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final synthetic a:[Laczx;


# instance fields
.field public final b:Ldmy;

.field public c:Z

.field public d:I

.field public e:I

.field private final f:Lacze;

.field private g:Lpqu;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Laczx;

    .line 3
    .line 4
    new-instance v1, Lacyp;

    .line 5
    .line 6
    const-string v2, "isVisibleAndAttached"

    .line 7
    .line 8
    const-string v3, "isVisibleAndAttached()Z"

    .line 9
    .line 10
    const-class v4, Ldmq;

    .line 11
    .line 12
    invoke-direct {v1, v4, v2, v3}, Lacyp;-><init>(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    aput-object v1, v0, v2

    .line 17
    .line 18
    sput-object v0, Ldmq;->a:[Laczx;

    .line 19
    .line 20
    return-void
.end method

.method public constructor <init>(Ldmy;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldmq;->b:Ldmy;

    .line 5
    .line 6
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 7
    .line 8
    new-instance v0, Ladp;

    .line 9
    .line 10
    const/16 v1, 0x13

    .line 11
    .line 12
    invoke-direct {v0, p0, v1}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Ldna;

    .line 16
    .line 17
    invoke-direct {v1, p1, v0}, Ldna;-><init>(Ljava/lang/Object;Lacxs;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Ldmq;->f:Lacze;

    .line 21
    .line 22
    const/4 p1, 0x0

    .line 23
    iput p1, p0, Ldmq;->d:I

    .line 24
    .line 25
    iput p1, p0, Ldmq;->e:I

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 8

    .line 1
    invoke-virtual {p0}, Ldmq;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Ldmq;->g:Lpqu;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v0, :cond_2

    .line 9
    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    iget-object v0, v1, Lpqu;->b:Ljava/lang/Object;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-interface {v0, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iput-object v2, v1, Lpqu;->b:Ljava/lang/Object;

    .line 20
    .line 21
    iput-object v2, v1, Lpqu;->c:Ljava/lang/Object;

    .line 22
    .line 23
    :cond_1
    iget-object p0, p0, Ldmq;->b:Ldmy;

    .line 24
    .line 25
    iget-object p0, p0, Ldmy;->q:Ldnk;

    .line 26
    .line 27
    if-eqz p0, :cond_5

    .line 28
    .line 29
    new-instance v0, Ldmi;

    .line 30
    .line 31
    invoke-direct {v0}, Ldmi;-><init>()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, v0}, Ldnk;->a(Ljava/util/concurrent/CancellationException;)V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :cond_2
    if-nez v1, :cond_3

    .line 39
    .line 40
    iget-object v0, p0, Ldmq;->b:Ldmy;

    .line 41
    .line 42
    new-instance v1, Lpqu;

    .line 43
    .line 44
    invoke-virtual {v0}, Ldmy;->k()Ladci;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-direct {v1, v0}, Lpqu;-><init>(Ladci;)V

    .line 49
    .line 50
    .line 51
    iput-object v1, p0, Ldmq;->g:Lpqu;

    .line 52
    .line 53
    :cond_3
    if-eqz v1, :cond_5

    .line 54
    .line 55
    iget-object v0, p0, Ldmq;->b:Ldmy;

    .line 56
    .line 57
    invoke-virtual {v0}, Ldmy;->j()Ljava/util/Set;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    const/16 v4, 0xa

    .line 62
    .line 63
    new-array v4, v4, [Ljava/lang/Object;

    .line 64
    .line 65
    const/4 v5, 0x0

    .line 66
    aput-object v3, v4, v5

    .line 67
    .line 68
    iget v3, p0, Ldmq;->d:I

    .line 69
    .line 70
    new-instance v6, Ldls;

    .line 71
    .line 72
    invoke-direct {v6, v3}, Ldls;-><init>(I)V

    .line 73
    .line 74
    .line 75
    const/4 v3, 0x1

    .line 76
    aput-object v6, v4, v3

    .line 77
    .line 78
    iget v3, p0, Ldmq;->e:I

    .line 79
    .line 80
    new-instance v6, Ldls;

    .line 81
    .line 82
    invoke-direct {v6, v3}, Ldls;-><init>(I)V

    .line 83
    .line 84
    .line 85
    const/4 v3, 0x2

    .line 86
    aput-object v6, v4, v3

    .line 87
    .line 88
    invoke-virtual {v0}, Ldmy;->b()I

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 93
    .line 94
    .line 95
    move-result-object v3

    .line 96
    const/4 v6, 0x3

    .line 97
    aput-object v3, v4, v6

    .line 98
    .line 99
    invoke-virtual {v0}, Ldmy;->c()I

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    const/4 v7, 0x4

    .line 108
    aput-object v3, v4, v7

    .line 109
    .line 110
    invoke-virtual {v0}, Ldmy;->o()Z

    .line 111
    .line 112
    .line 113
    move-result v3

    .line 114
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    const/4 v7, 0x5

    .line 119
    aput-object v3, v4, v7

    .line 120
    .line 121
    invoke-virtual {v0}, Ldmy;->q()Z

    .line 122
    .line 123
    .line 124
    move-result v3

    .line 125
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    const/4 v7, 0x6

    .line 130
    aput-object v3, v4, v7

    .line 131
    .line 132
    invoke-virtual {v0}, Ldmy;->d()I

    .line 133
    .line 134
    .line 135
    move-result v3

    .line 136
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    const/4 v7, 0x7

    .line 141
    aput-object v3, v4, v7

    .line 142
    .line 143
    invoke-virtual {v0}, Ldmy;->getResources()Landroid/content/res/Resources;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    invoke-virtual {v3}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    const/16 v7, 0x8

    .line 152
    .line 153
    aput-object v3, v4, v7

    .line 154
    .line 155
    invoke-virtual {v0}, Ldmy;->e()Landroid/os/Bundle;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    const/16 v3, 0x9

    .line 160
    .line 161
    aput-object v0, v4, v3

    .line 162
    .line 163
    new-instance v0, Laha;

    .line 164
    .line 165
    const/16 v3, 0xf

    .line 166
    .line 167
    invoke-direct {v0, p0, v2, v3}, Laha;-><init>(Ldmq;Lacvx;I)V

    .line 168
    .line 169
    .line 170
    iget-object p0, v1, Lpqu;->c:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p0, [Ljava/lang/Object;

    .line 173
    .line 174
    invoke-static {p0, v4}, Lacsp;->d([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result p0

    .line 178
    if-nez p0, :cond_5

    .line 179
    .line 180
    iput-object v4, v1, Lpqu;->c:Ljava/lang/Object;

    .line 181
    .line 182
    iget-object p0, v1, Lpqu;->b:Ljava/lang/Object;

    .line 183
    .line 184
    if-eqz p0, :cond_4

    .line 185
    .line 186
    invoke-interface {p0, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 187
    .line 188
    .line 189
    :cond_4
    iget-object p0, v1, Lpqu;->a:Ljava/lang/Object;

    .line 190
    .line 191
    invoke-static {p0, v2, v5, v0, v6}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    iput-object p0, v1, Lpqu;->b:Ljava/lang/Object;

    .line 196
    .line 197
    :cond_5
    return-void
.end method

.method public final b(Z)V
    .locals 2

    .line 1
    sget-object v0, Ldmq;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p0, p0, Ldmq;->f:Lacze;

    .line 11
    .line 12
    invoke-interface {p0, v0, p1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final c()Z
    .locals 2

    .line 1
    sget-object v0, Ldmq;->a:[Laczx;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget-object p0, p0, Ldmq;->f:Lacze;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method
