.class public final synthetic Lhur;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmuz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhur;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhur;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final c(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Lhur;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq v0, v1, :cond_3

    .line 8
    .line 9
    const/4 v1, 0x2

    .line 10
    if-eq v0, v1, :cond_2

    .line 11
    .line 12
    iget-object p0, p0, Lhur;->a:Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v1, 0x3

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    check-cast p0, Lrmo;

    .line 18
    .line 19
    iget-object v0, p0, Lrmo;->g:Landroid/view/View;

    .line 20
    .line 21
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_8

    .line 26
    .line 27
    iget-object v0, p0, Lrmo;->b:Lrmn;

    .line 28
    .line 29
    invoke-interface {v0, p1}, Lrmn;->d(Landroid/view/View;)V

    .line 30
    .line 31
    .line 32
    iput-boolean v2, p0, Lrmo;->q:Z

    .line 33
    .line 34
    iget-object p1, p0, Lrmo;->c:Lmvg;

    .line 35
    .line 36
    sget-object v0, Lmvg;->b:Lmvg;

    .line 37
    .line 38
    if-eq p1, v0, :cond_8

    .line 39
    .line 40
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 41
    .line 42
    const/16 v0, 0x23

    .line 43
    .line 44
    if-lt p1, v0, :cond_8

    .line 45
    .line 46
    iget-object p0, p0, Lrmo;->e:Lrnr;

    .line 47
    .line 48
    if-eqz p0, :cond_8

    .line 49
    .line 50
    iget-object p1, p0, Lrnr;->d:Ltqv;

    .line 51
    .line 52
    const/16 v0, 0x8

    .line 53
    .line 54
    if-eqz p1, :cond_0

    .line 55
    .line 56
    iget-object p1, p1, Ltqv;->e:Landroid/view/SurfaceView;

    .line 57
    .line 58
    if-eqz p1, :cond_0

    .line 59
    .line 60
    invoke-virtual {p1, v0}, Landroid/view/SurfaceView;->setVisibility(I)V

    .line 61
    .line 62
    .line 63
    :cond_0
    iget-object p0, p0, Lrnr;->d:Ltqv;

    .line 64
    .line 65
    if-eqz p0, :cond_8

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Ltqv;->setVisibility(I)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    check-cast p0, Lnli;

    .line 72
    .line 73
    invoke-virtual {p0}, Lnli;->e()V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_2
    iget-object p0, p0, Lhur;->a:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast p0, Lnli;

    .line 80
    .line 81
    invoke-virtual {p0}, Lnli;->e()V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_3
    iget-object p0, p0, Lhur;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Lhun;

    .line 88
    .line 89
    invoke-virtual {p0, v2}, Lhun;->h(Z)V

    .line 90
    .line 91
    .line 92
    iget-object p1, p0, Lhun;->d:Lqzm;

    .line 93
    .line 94
    const-string v0, "times_jarvis_access_point_cooperative_mode_shown"

    .line 95
    .line 96
    invoke-virtual {p1, v0, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    add-int/2addr v2, v1

    .line 101
    invoke-virtual {p1, v0, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 102
    .line 103
    .line 104
    iget-object v0, p0, Lhun;->n:Lj$/time/Instant;

    .line 105
    .line 106
    if-eqz v0, :cond_5

    .line 107
    .line 108
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 109
    .line 110
    invoke-virtual {v0, v1}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    if-eqz v0, :cond_5

    .line 115
    .line 116
    iget-object v0, p0, Lhun;->n:Lj$/time/Instant;

    .line 117
    .line 118
    const-wide/16 v1, 0x0

    .line 119
    .line 120
    const-string v3, "cumulative_time_jarvis_access_point_cooperative_mode_shown"

    .line 121
    .line 122
    invoke-virtual {p1, v3, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 123
    .line 124
    .line 125
    move-result-wide v1

    .line 126
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 127
    .line 128
    .line 129
    move-result-object v4

    .line 130
    invoke-static {v0, v4}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    invoke-virtual {v4}, Lj$/time/Duration;->toSeconds()J

    .line 135
    .line 136
    .line 137
    move-result-wide v4

    .line 138
    add-long/2addr v1, v4

    .line 139
    invoke-virtual {p1, v3, v1, v2}, Lcgm;->h(Ljava/lang/String;J)V

    .line 140
    .line 141
    .line 142
    const-string v1, "jarvis_access_point_cooperative_mode_first_shown_timestamp"

    .line 143
    .line 144
    invoke-virtual {p1, v1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 145
    .line 146
    .line 147
    move-result v2

    .line 148
    if-nez v2, :cond_4

    .line 149
    .line 150
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 151
    .line 152
    .line 153
    move-result-wide v2

    .line 154
    invoke-virtual {p1, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 155
    .line 156
    .line 157
    :cond_4
    const/4 p1, 0x0

    .line 158
    iput-object p1, p0, Lhun;->n:Lj$/time/Instant;

    .line 159
    .line 160
    :cond_5
    iget-object p0, p0, Lhun;->c:Lrmo;

    .line 161
    .line 162
    if-eqz p0, :cond_8

    .line 163
    .line 164
    invoke-virtual {p0}, Lrmo;->f()V

    .line 165
    .line 166
    .line 167
    goto :goto_0

    .line 168
    :cond_6
    iget-object p0, p0, Lhur;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Lhut;

    .line 171
    .line 172
    iget-object v0, p0, Lhut;->k:Lrmo;

    .line 173
    .line 174
    if-eqz v0, :cond_7

    .line 175
    .line 176
    invoke-virtual {v0}, Lrmo;->f()V

    .line 177
    .line 178
    .line 179
    :cond_7
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 180
    .line 181
    invoke-virtual {p0, p1}, Lhuz;->c(Landroid/view/View;)V

    .line 182
    .line 183
    .line 184
    :cond_8
    :goto_0
    return-void
.end method
