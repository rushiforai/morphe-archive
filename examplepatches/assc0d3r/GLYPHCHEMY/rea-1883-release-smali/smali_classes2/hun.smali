.class public final Lhun;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field private A:Lpvw;

.field private B:Lqpd;

.field private C:Lgjx;

.field private D:Lpgl;

.field private E:Lqxc;

.field private final F:Landroid/os/Handler;

.field private G:Loxa;

.field private H:Lycb;

.field public b:Z

.field public c:Lrmo;

.field public final d:Lqzm;

.field public e:Lomf;

.field public f:Z

.field public g:Ljava/lang/Runnable;

.field public h:Lhub;

.field public i:Z

.field public j:Z

.field public k:Z

.field public l:Z

.field public m:Z

.field public n:Lj$/time/Instant;

.field public o:Lpfx;

.field public p:Z

.field public q:Lfpf;

.field public final r:Lqhw;

.field public s:Landroid/view/inputmethod/EditorInfo;

.field public t:Z

.field public u:Z

.field public final v:Lhva;

.field private final w:Ljava/lang/String;

.field private final x:Ljava/lang/Runnable;

.field private final y:Lotc;

.field private z:Lqzl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointCooperativeModeHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhun;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqzm;Lqhw;Ljava/lang/String;Ljava/lang/Runnable;Lhva;)V
    .locals 3

    .line 1
    invoke-static {}, Losq;->c()Losq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    iput-boolean v1, p0, Lhun;->b:Z

    .line 10
    .line 11
    new-instance v1, Landroid/os/Handler;

    .line 12
    .line 13
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-direct {v1, v2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lhun;->F:Landroid/os/Handler;

    .line 21
    .line 22
    iput-object p1, p0, Lhun;->d:Lqzm;

    .line 23
    .line 24
    iput-object p2, p0, Lhun;->r:Lqhw;

    .line 25
    .line 26
    iput-object p3, p0, Lhun;->w:Ljava/lang/String;

    .line 27
    .line 28
    iput-object p4, p0, Lhun;->x:Ljava/lang/Runnable;

    .line 29
    .line 30
    iput-object p5, p0, Lhun;->v:Lhva;

    .line 31
    .line 32
    iput-object v0, p0, Lhun;->y:Lotc;

    .line 33
    .line 34
    return-void
.end method

.method public static l(Landroid/view/View;)Z
    .locals 2

    .line 1
    instance-of v0, p0, Ltpn;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p0, Ltpn;

    .line 7
    .line 8
    invoke-virtual {p0}, Ltpn;->getChildCount()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-lez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, v1}, Ltpn;->getChildAt(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    instance-of v1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;

    .line 19
    .line 20
    :cond_0
    return v1
.end method

.method private final m()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lhun;->c()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhun;->H:Lycb;

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    sget-object v0, Lnqi;->b:Lnqi;

    .line 9
    .line 10
    new-instance v1, Lhug;

    .line 11
    .line 12
    const/4 v2, 0x2

    .line 13
    invoke-direct {v1, p0, v2}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    sget-object v2, Lhwk;->Q:Lomh;

    .line 17
    .line 18
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Ljava/lang/Long;

    .line 23
    .line 24
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 25
    .line 26
    .line 27
    move-result-wide v2

    .line 28
    sget-object v4, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 29
    .line 30
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iput-object v0, p0, Lhun;->H:Lycb;

    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method private final n(Lomh;Ljava/lang/String;)Z
    .locals 6

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Ljava/lang/Long;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    const-wide/16 v2, 0x0

    .line 12
    .line 13
    cmp-long p1, v0, v2

    .line 14
    .line 15
    if-lez p1, :cond_1

    .line 16
    .line 17
    iget-object p0, p0, Lhun;->d:Lqzm;

    .line 18
    .line 19
    invoke-virtual {p0, p2, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    .line 20
    .line 21
    .line 22
    move-result-wide p1

    .line 23
    const-string v4, "jarvis_access_point_cooperative_mode_first_shown_timestamp"

    .line 24
    .line 25
    invoke-virtual {p0, v4, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    .line 26
    .line 27
    .line 28
    move-result-wide v4

    .line 29
    cmp-long p0, p1, v2

    .line 30
    .line 31
    if-gtz p0, :cond_0

    .line 32
    .line 33
    move-wide p1, v4

    .line 34
    :cond_0
    cmp-long p0, p1, v2

    .line 35
    .line 36
    if-eqz p0, :cond_1

    .line 37
    .line 38
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-virtual {p0, v0}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-static {p1, p2}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-virtual {p0, p1}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const/4 p0, 0x0

    .line 60
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()Lmvd;
    .locals 5

    .line 1
    new-instance v0, Lhuq;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lhuq;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lhur;

    .line 8
    .line 9
    invoke-direct {v2, p0, v1}, Lhur;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object v3, p0, Lhun;->w:Ljava/lang/String;

    .line 13
    .line 14
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-static {v3, v0, v2, v4}, Lhvd;->a(Ljava/lang/String;Lmvc;Lmuz;Ljava/lang/Boolean;)Lmuy;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v2, Lgnx;

    .line 21
    .line 22
    const/4 v3, 0x2

    .line 23
    invoke-direct {v2, p0, v3}, Lgnx;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    iput-object v2, v0, Lmuy;->g:Lmvb;

    .line 27
    .line 28
    new-instance v2, Lgny;

    .line 29
    .line 30
    invoke-direct {v2, p0, v3}, Lgny;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iput-object v2, v0, Lmuy;->h:Lmva;

    .line 34
    .line 35
    iget-object p0, p0, Lhun;->x:Ljava/lang/Runnable;

    .line 36
    .line 37
    invoke-virtual {v0, p0}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 38
    .line 39
    .line 40
    sget-object p0, Lhwk;->an:Lomh;

    .line 41
    .line 42
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Ljava/lang/Boolean;

    .line 47
    .line 48
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eq v1, p0, :cond_0

    .line 53
    .line 54
    const p0, 0x7f0e070b

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_0
    const p0, 0x7f0e070c

    .line 59
    .line 60
    .line 61
    :goto_0
    const-string v1, "layout"

    .line 62
    .line 63
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-virtual {v0, v1, p0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    const-string p0, "enable_enter_exit_animation"

    .line 71
    .line 72
    invoke-virtual {v0, p0, v4}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    return-object p0
.end method

.method public final b(Landroid/view/View;)V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lhun;->u:Z

    .line 2
    .line 3
    if-nez v0, :cond_10

    .line 4
    .line 5
    iget-boolean v0, p0, Lhun;->t:Z

    .line 6
    .line 7
    if-eqz v0, :cond_10

    .line 8
    .line 9
    const v0, 0x7f0b2a95

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    if-eqz v2, :cond_10

    .line 17
    .line 18
    iget-object p1, p0, Lhun;->o:Lpfx;

    .line 19
    .line 20
    if-eqz p1, :cond_10

    .line 21
    .line 22
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    sget-object v1, Lhwk;->an:Lomh;

    .line 27
    .line 28
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Ljava/lang/Boolean;

    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    const/4 v3, 0x0

    .line 39
    const v4, 0x7f04009e

    .line 40
    .line 41
    .line 42
    const/4 v5, 0x1

    .line 43
    const/4 v6, 0x0

    .line 44
    if-nez v1, :cond_7

    .line 45
    .line 46
    if-eqz v0, :cond_3

    .line 47
    .line 48
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-static {p1}, Lnrp;->as(Ljava/lang/CharSequence;)Lrqj;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {p1}, Lrqj;->b()Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-eqz p1, :cond_3

    .line 61
    .line 62
    iget-object p1, p0, Lhun;->h:Lhub;

    .line 63
    .line 64
    if-eqz p1, :cond_0

    .line 65
    .line 66
    invoke-virtual {p0, v5}, Lhun;->h(Z)V

    .line 67
    .line 68
    .line 69
    :cond_0
    iget-object p1, p0, Lhun;->G:Loxa;

    .line 70
    .line 71
    if-eqz p1, :cond_1

    .line 72
    .line 73
    iget-object v0, p1, Loxa;->a:Landroid/view/View;

    .line 74
    .line 75
    if-eq v0, v2, :cond_1

    .line 76
    .line 77
    invoke-virtual {p1}, Loxa;->b()V

    .line 78
    .line 79
    .line 80
    iput-object v6, p0, Lhun;->G:Loxa;

    .line 81
    .line 82
    :cond_1
    iget-object p1, p0, Lhun;->G:Loxa;

    .line 83
    .line 84
    if-nez p1, :cond_2

    .line 85
    .line 86
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    invoke-static {p1, v4, v3}, Lslw;->b(Landroid/content/Context;IF)F

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    invoke-static {p1}, Lfhf;->bz(Landroid/content/Context;)[I

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    new-instance v0, Loxa;

    .line 99
    .line 100
    const/4 v3, 0x0

    .line 101
    const/4 v5, 0x0

    .line 102
    invoke-direct/range {v0 .. v5}, Loxa;-><init>(FLandroid/view/View;Lj$/time/Duration;[ILjava/lang/Runnable;)V

    .line 103
    .line 104
    .line 105
    iput-object v0, p0, Lhun;->G:Loxa;

    .line 106
    .line 107
    move-object p1, v0

    .line 108
    :cond_2
    invoke-virtual {p1}, Loxa;->a()V

    .line 109
    .line 110
    .line 111
    goto/16 :goto_0

    .line 112
    .line 113
    :cond_3
    invoke-virtual {p0, v5}, Lhun;->h(Z)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v2}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    instance-of p1, p0, Landroid/graphics/drawable/RippleDrawable;

    .line 121
    .line 122
    const-string v0, "attachGradientDrawable"

    .line 123
    .line 124
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointCooperativeModeHelper"

    .line 125
    .line 126
    const-string v3, "JarvisAccessPointCooperativeModeHelper.java"

    .line 127
    .line 128
    if-eqz p1, :cond_6

    .line 129
    .line 130
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;

    .line 131
    .line 132
    const/high16 p1, 0x1020000

    .line 133
    .line 134
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/RippleDrawable;->findIndexByLayerId(I)I

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    const/4 v4, -0x1

    .line 139
    if-ne p1, v4, :cond_4

    .line 140
    .line 141
    sget-object p0, Lhun;->a:Lxhg;

    .line 142
    .line 143
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lxhd;

    .line 148
    .line 149
    const/16 p1, 0x2c8

    .line 150
    .line 151
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    check-cast p0, Lxhd;

    .line 156
    .line 157
    const-string p1, "No background drawable"

    .line 158
    .line 159
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :cond_4
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 164
    .line 165
    .line 166
    move-result-object v4

    .line 167
    instance-of v5, v4, Landroid/graphics/drawable/GradientDrawable;

    .line 168
    .line 169
    if-eqz v5, :cond_5

    .line 170
    .line 171
    check-cast v4, Landroid/graphics/drawable/GradientDrawable;

    .line 172
    .line 173
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    invoke-static {v0}, Lfhf;->bz(Landroid/content/Context;)[I

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-virtual {v4, v0}, Landroid/graphics/drawable/GradientDrawable;->setColors([I)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {p0}, Landroid/graphics/drawable/RippleDrawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 185
    .line 186
    .line 187
    invoke-virtual {p0, p1, v4}, Landroid/graphics/drawable/RippleDrawable;->setDrawable(ILandroid/graphics/drawable/Drawable;)V

    .line 188
    .line 189
    .line 190
    return-void

    .line 191
    :cond_5
    sget-object p0, Lhun;->a:Lxhg;

    .line 192
    .line 193
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Lxhd;

    .line 198
    .line 199
    const/16 p1, 0x2d2

    .line 200
    .line 201
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    check-cast p0, Lxhd;

    .line 206
    .line 207
    const-string p1, "Background layer is not a GradientDrawable: %s"

    .line 208
    .line 209
    invoke-interface {p0, p1, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    return-void

    .line 213
    :cond_6
    instance-of p0, p0, Landroid/graphics/drawable/AnimationDrawable;

    .line 214
    .line 215
    if-nez p0, :cond_10

    .line 216
    .line 217
    sget-object p0, Lhun;->a:Lxhg;

    .line 218
    .line 219
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    check-cast p0, Lxhd;

    .line 224
    .line 225
    const/16 p1, 0x2de

    .line 226
    .line 227
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    check-cast p0, Lxhd;

    .line 232
    .line 233
    const-string p1, "No ripple drawable"

    .line 234
    .line 235
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    return-void

    .line 239
    :cond_7
    iget-object p1, p0, Lhun;->G:Loxa;

    .line 240
    .line 241
    if-eqz p1, :cond_8

    .line 242
    .line 243
    invoke-virtual {p1}, Loxa;->b()V

    .line 244
    .line 245
    .line 246
    iput-object v6, p0, Lhun;->G:Loxa;

    .line 247
    .line 248
    :cond_8
    iget-object p1, p0, Lhun;->h:Lhub;

    .line 249
    .line 250
    if-eqz p1, :cond_e

    .line 251
    .line 252
    iget-object v0, p0, Lhun;->g:Ljava/lang/Runnable;

    .line 253
    .line 254
    if-eqz v0, :cond_9

    .line 255
    .line 256
    iget-object v1, p0, Lhun;->F:Landroid/os/Handler;

    .line 257
    .line 258
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 259
    .line 260
    .line 261
    iput-object v6, p0, Lhun;->g:Ljava/lang/Runnable;

    .line 262
    .line 263
    :cond_9
    iget-object v0, p1, Lhub;->a:Landroid/view/View;

    .line 264
    .line 265
    if-eq v0, v2, :cond_f

    .line 266
    .line 267
    invoke-virtual {p1}, Lhub;->c()Z

    .line 268
    .line 269
    .line 270
    move-result v0

    .line 271
    if-eqz v0, :cond_b

    .line 272
    .line 273
    iget-object v1, p1, Lhub;->a:Landroid/view/View;

    .line 274
    .line 275
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    instance-of v3, v1, Landroid/view/ViewGroup;

    .line 280
    .line 281
    if-eqz v3, :cond_a

    .line 282
    .line 283
    check-cast v1, Landroid/view/ViewGroup;

    .line 284
    .line 285
    iget-boolean v3, p1, Lhub;->c:Z

    .line 286
    .line 287
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->setClipChildren(Z)V

    .line 288
    .line 289
    .line 290
    iget-boolean v3, p1, Lhub;->d:Z

    .line 291
    .line 292
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getParent()Landroid/view/ViewParent;

    .line 296
    .line 297
    .line 298
    move-result-object v1

    .line 299
    instance-of v3, v1, Landroid/view/ViewGroup;

    .line 300
    .line 301
    if-eqz v3, :cond_a

    .line 302
    .line 303
    check-cast v1, Landroid/view/ViewGroup;

    .line 304
    .line 305
    iget-boolean v3, p1, Lhub;->e:Z

    .line 306
    .line 307
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->setClipChildren(Z)V

    .line 308
    .line 309
    .line 310
    iget-boolean v3, p1, Lhub;->f:Z

    .line 311
    .line 312
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 313
    .line 314
    .line 315
    :cond_a
    iget-object v1, p1, Lhub;->a:Landroid/view/View;

    .line 316
    .line 317
    iget-object v3, p1, Lhub;->b:Landroid/graphics/drawable/Drawable;

    .line 318
    .line 319
    invoke-virtual {v1, v3}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 320
    .line 321
    .line 322
    :cond_b
    iput-object v2, p1, Lhub;->a:Landroid/view/View;

    .line 323
    .line 324
    iget-object v1, p1, Lhub;->a:Landroid/view/View;

    .line 325
    .line 326
    instance-of v2, v1, Landroid/view/ViewGroup;

    .line 327
    .line 328
    const/4 v3, 0x0

    .line 329
    if-eqz v2, :cond_c

    .line 330
    .line 331
    check-cast v1, Landroid/view/ViewGroup;

    .line 332
    .line 333
    invoke-virtual {v1, v3}, Landroid/view/ViewGroup;->setClipChildren(Z)V

    .line 334
    .line 335
    .line 336
    :cond_c
    if-eqz v0, :cond_f

    .line 337
    .line 338
    iget-object v0, p1, Lhub;->a:Landroid/view/View;

    .line 339
    .line 340
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    iput-object v0, p1, Lhub;->b:Landroid/graphics/drawable/Drawable;

    .line 345
    .line 346
    iget-object v0, p1, Lhub;->a:Landroid/view/View;

    .line 347
    .line 348
    invoke-virtual {v0, p1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 349
    .line 350
    .line 351
    iget-object v0, p1, Lhub;->a:Landroid/view/View;

    .line 352
    .line 353
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 354
    .line 355
    .line 356
    move-result-object v0

    .line 357
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 358
    .line 359
    if-eqz v1, :cond_d

    .line 360
    .line 361
    check-cast v0, Landroid/view/ViewGroup;

    .line 362
    .line 363
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getClipChildren()Z

    .line 364
    .line 365
    .line 366
    move-result v1

    .line 367
    iput-boolean v1, p1, Lhub;->c:Z

    .line 368
    .line 369
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getClipToPadding()Z

    .line 370
    .line 371
    .line 372
    move-result v1

    .line 373
    iput-boolean v1, p1, Lhub;->d:Z

    .line 374
    .line 375
    invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->setClipChildren(Z)V

    .line 376
    .line 377
    .line 378
    invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 379
    .line 380
    .line 381
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getParent()Landroid/view/ViewParent;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 386
    .line 387
    if-eqz v1, :cond_d

    .line 388
    .line 389
    check-cast v0, Landroid/view/ViewGroup;

    .line 390
    .line 391
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getClipChildren()Z

    .line 392
    .line 393
    .line 394
    move-result v1

    .line 395
    iput-boolean v1, p1, Lhub;->e:Z

    .line 396
    .line 397
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getClipToPadding()Z

    .line 398
    .line 399
    .line 400
    move-result v1

    .line 401
    iput-boolean v1, p1, Lhub;->f:Z

    .line 402
    .line 403
    invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->setClipChildren(Z)V

    .line 404
    .line 405
    .line 406
    invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->setClipToPadding(Z)V

    .line 407
    .line 408
    .line 409
    :cond_d
    invoke-virtual {p1}, Lhub;->invalidateSelf()V

    .line 410
    .line 411
    .line 412
    goto :goto_0

    .line 413
    :cond_e
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 414
    .line 415
    .line 416
    move-result-object p1

    .line 417
    invoke-static {p1, v4, v3}, Lslw;->b(Landroid/content/Context;IF)F

    .line 418
    .line 419
    .line 420
    move-result p1

    .line 421
    const/high16 v0, 0x40000000    # 2.0f

    .line 422
    .line 423
    div-float/2addr p1, v0

    .line 424
    new-instance v0, Lhub;

    .line 425
    .line 426
    new-instance v1, Lhug;

    .line 427
    .line 428
    const/4 v3, 0x4

    .line 429
    invoke-direct {v1, p0, v3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 430
    .line 431
    .line 432
    invoke-direct {v0, p1, v2, v1, v5}, Lhub;-><init>(FLandroid/view/View;Ljava/lang/Runnable;Z)V

    .line 433
    .line 434
    .line 435
    iput-object v0, p0, Lhun;->h:Lhub;

    .line 436
    .line 437
    invoke-virtual {v0}, Lhub;->d()V

    .line 438
    .line 439
    .line 440
    :cond_f
    :goto_0
    iget-object p0, p0, Lhun;->v:Lhva;

    .line 441
    .line 442
    new-instance p1, Lqey;

    .line 443
    .line 444
    sget-object v0, Lqhh;->b:Lqhh;

    .line 445
    .line 446
    const v1, 0x7fffffff

    .line 447
    .line 448
    .line 449
    const/16 v2, -0x27f9

    .line 450
    .line 451
    invoke-direct {p1, v2, v6, v0, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 452
    .line 453
    .line 454
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 455
    .line 456
    .line 457
    move-result-object p1

    .line 458
    invoke-virtual {p0, p1}, Lhva;->v(Lojj;)V

    .line 459
    .line 460
    .line 461
    :cond_10
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhun;->H:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lhun;->H:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 5

    .line 1
    iget-object v0, p0, Lhun;->B:Lqpd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lqpd;->g()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lhun;->B:Lqpd;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lhun;->C:Lgjx;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Lgjx;->e()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lhun;->C:Lgjx;

    .line 19
    .line 20
    :cond_1
    iget-object v0, p0, Lhun;->A:Lpvw;

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    iget-object v2, p0, Lhun;->v:Lhva;

    .line 25
    .line 26
    invoke-virtual {v2}, Lhva;->t()Lpvz;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    sget-object v3, Lqgi;->a:Lqgi;

    .line 31
    .line 32
    check-cast v2, Lpwo;

    .line 33
    .line 34
    const v4, 0x7f0b14cf

    .line 35
    .line 36
    .line 37
    invoke-virtual {v2, v1, v3, v4, v0}, Lpwo;->D(Lqge;Lqgi;ILpvw;)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lhun;->A:Lpvw;

    .line 41
    .line 42
    :cond_2
    iget-object v0, p0, Lhun;->E:Lqxc;

    .line 43
    .line 44
    if-eqz v0, :cond_3

    .line 45
    .line 46
    iget-object v2, p0, Lhun;->v:Lhva;

    .line 47
    .line 48
    invoke-virtual {v2}, Lhva;->u()Lqxf;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-interface {v2, v0}, Lqxf;->q(Lqxc;)V

    .line 53
    .line 54
    .line 55
    iput-object v1, p0, Lhun;->E:Lqxc;

    .line 56
    .line 57
    :cond_3
    const/4 v0, 0x0

    .line 58
    iput-boolean v0, p0, Lhun;->f:Z

    .line 59
    .line 60
    iput-boolean v0, p0, Lhun;->i:Z

    .line 61
    .line 62
    iput-boolean v0, p0, Lhun;->k:Z

    .line 63
    .line 64
    const/4 v0, 0x1

    .line 65
    iput-boolean v0, p0, Lhun;->b:Z

    .line 66
    .line 67
    invoke-virtual {p0}, Lhun;->g()V

    .line 68
    .line 69
    .line 70
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhun;->z:Lqzl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lhun;->d:Lqzm;

    .line 6
    .line 7
    const v2, 0x7f140ab4

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1, v0, v2}, Lqzm;->ah(Lqzl;I)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p0, Lhun;->z:Lqzl;

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    sget-object v0, Lhwk;->an:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lhun;->G:Loxa;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Loxa;->e()Z

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lhun;->c()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b04fd

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lhun;->w:Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {v0, v1}, Lmvr;->a(ILjava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lhun;->c:Lrmo;

    .line 13
    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lrmo;->f()V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    invoke-virtual {p0, v0}, Lrmo;->b(Z)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final h(Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lhun;->g:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lhun;->F:Landroid/os/Handler;

    .line 7
    .line 8
    invoke-virtual {v2, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lhun;->g:Ljava/lang/Runnable;

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lhun;->h:Lhub;

    .line 14
    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    invoke-virtual {v0}, Lhub;->b()V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lhun;->h:Lhub;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    new-instance p1, Lhug;

    .line 26
    .line 27
    const/4 v0, 0x3

    .line 28
    invoke-direct {p1, p0, v0}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Lhun;->g:Ljava/lang/Runnable;

    .line 32
    .line 33
    iget-object v0, p0, Lhun;->F:Landroid/os/Handler;

    .line 34
    .line 35
    const-wide/16 v2, 0xc8

    .line 36
    .line 37
    invoke-virtual {v0, p1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 38
    .line 39
    .line 40
    :cond_2
    :goto_0
    iget-object p1, p0, Lhun;->G:Loxa;

    .line 41
    .line 42
    if-eqz p1, :cond_3

    .line 43
    .line 44
    invoke-virtual {p1}, Loxa;->b()V

    .line 45
    .line 46
    .line 47
    iput-object v1, p0, Lhun;->G:Loxa;

    .line 48
    .line 49
    :cond_3
    return-void
.end method

.method public final i()V
    .locals 9

    .line 1
    iget-object v0, p0, Lhun;->d:Lqzm;

    .line 2
    .line 3
    const v1, 0x7f140ab4

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    const-string v4, "shouldDisableCooperativeMode"

    .line 12
    .line 13
    const-string v5, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointCooperativeModeHelper"

    .line 14
    .line 15
    const-string v6, "JarvisAccessPointCooperativeModeHelper.java"

    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    sget-object v3, Lhun;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    check-cast v3, Lxhd;

    .line 26
    .line 27
    const/16 v7, 0x191

    .line 28
    .line 29
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    check-cast v3, Lxhd;

    .line 34
    .line 35
    const-string v4, "Cooperative mode preference is disabled"

    .line 36
    .line 37
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_0
    const-string v3, "has_user_updated_jarvis_access_point_cooperative_mode_preference"

    .line 42
    .line 43
    invoke-virtual {v0, v3, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    if-eqz v3, :cond_1

    .line 48
    .line 49
    sget-object v3, Lhun;->a:Lxhg;

    .line 50
    .line 51
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    check-cast v3, Lxhd;

    .line 56
    .line 57
    const/16 v7, 0x199

    .line 58
    .line 59
    invoke-interface {v3, v5, v4, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    check-cast v3, Lxhd;

    .line 64
    .line 65
    const-string v4, "Cooperative mode preference is updated"

    .line 66
    .line 67
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_1
    sget-object v3, Lhwk;->Z:Lomh;

    .line 72
    .line 73
    const-string v7, "jarvis_jarvis_writing_tools_last_used_timestamp"

    .line 74
    .line 75
    invoke-direct {p0, v3, v7}, Lhun;->n(Lomh;Ljava/lang/String;)Z

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    const-string v7, "jarvis_access_point_cooperative_mode_last_used_timestamp"

    .line 80
    .line 81
    if-eqz v3, :cond_2

    .line 82
    .line 83
    sget-object v3, Lhun;->a:Lxhg;

    .line 84
    .line 85
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    check-cast v3, Lxhd;

    .line 90
    .line 91
    const/16 v8, 0x1a0

    .line 92
    .line 93
    invoke-interface {v3, v5, v4, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    check-cast v3, Lxhd;

    .line 98
    .line 99
    const-string v4, "Cooperative mode disabled based on writing tools usage"

    .line 100
    .line 101
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_2
    sget-object v3, Lhwk;->aa:Lomh;

    .line 106
    .line 107
    invoke-direct {p0, v3, v7}, Lhun;->n(Lomh;Ljava/lang/String;)Z

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    if-eqz v3, :cond_3

    .line 112
    .line 113
    sget-object v3, Lhun;->a:Lxhg;

    .line 114
    .line 115
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    check-cast v3, Lxhd;

    .line 120
    .line 121
    const/16 v8, 0x1a7

    .line 122
    .line 123
    invoke-interface {v3, v5, v4, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    check-cast v3, Lxhd;

    .line 128
    .line 129
    const-string v4, "Cooperative mode disabled based on additional icon usage"

    .line 130
    .line 131
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    :goto_0
    invoke-virtual {v0, v1, v2}, Lcgm;->q(IZ)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v0, v7}, Lqzm;->w(Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    const-string v3, "jarvis_access_point_cooperative_mode_first_shown_timestamp"

    .line 141
    .line 142
    invoke-virtual {v0, v3}, Lqzm;->w(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    :cond_3
    :goto_1
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 146
    .line 147
    .line 148
    move-result v0

    .line 149
    if-eqz v0, :cond_6

    .line 150
    .line 151
    new-instance v0, Lhuh;

    .line 152
    .line 153
    invoke-direct {v0, p0, v2}, Lhuh;-><init>(Ljava/lang/Object;I)V

    .line 154
    .line 155
    .line 156
    iput-object v0, p0, Lhun;->A:Lpvw;

    .line 157
    .line 158
    iget-object v1, p0, Lhun;->v:Lhva;

    .line 159
    .line 160
    invoke-virtual {v1}, Lhva;->t()Lpvz;

    .line 161
    .line 162
    .line 163
    move-result-object v3

    .line 164
    sget-object v4, Lqgi;->a:Lqgi;

    .line 165
    .line 166
    const/4 v5, 0x1

    .line 167
    iget-boolean v6, p0, Lhun;->p:Z

    .line 168
    .line 169
    if-eq v5, v6, :cond_4

    .line 170
    .line 171
    const v5, 0x7f0b14cf

    .line 172
    .line 173
    .line 174
    goto :goto_2

    .line 175
    :cond_4
    const v5, 0x7f0b041f

    .line 176
    .line 177
    .line 178
    :goto_2
    check-cast v3, Lpwo;

    .line 179
    .line 180
    const/4 v6, 0x0

    .line 181
    invoke-virtual {v3, v6, v4, v5, v0}, Lpwo;->B(Lqge;Lqgi;ILpvw;)V

    .line 182
    .line 183
    .line 184
    new-instance v0, Lhug;

    .line 185
    .line 186
    const/4 v3, 0x5

    .line 187
    invoke-direct {v0, p0, v3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 188
    .line 189
    .line 190
    new-instance v3, Lhug;

    .line 191
    .line 192
    invoke-direct {v3, p0, v2}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    sget-object v2, Lsmx;->b:Lqpc;

    .line 196
    .line 197
    invoke-static {v0, v3, v2}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    iput-object v0, p0, Lhun;->B:Lqpd;

    .line 202
    .line 203
    sget-object v2, Lnqi;->b:Lnqi;

    .line 204
    .line 205
    invoke-virtual {v0, v2}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 206
    .line 207
    .line 208
    new-instance v0, Lhuj;

    .line 209
    .line 210
    invoke-direct {v0, p0}, Lhuj;-><init>(Lhun;)V

    .line 211
    .line 212
    .line 213
    iput-object v0, p0, Lhun;->C:Lgjx;

    .line 214
    .line 215
    invoke-virtual {v0, v2}, Lgjx;->d(Ljava/util/concurrent/Executor;)V

    .line 216
    .line 217
    .line 218
    new-instance v0, Lhuk;

    .line 219
    .line 220
    invoke-direct {v0, p0}, Lhuk;-><init>(Lhun;)V

    .line 221
    .line 222
    .line 223
    iput-object v0, p0, Lhun;->D:Lpgl;

    .line 224
    .line 225
    invoke-virtual {v0, v2}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 226
    .line 227
    .line 228
    iget-object v0, p0, Lhun;->E:Lqxc;

    .line 229
    .line 230
    if-eqz v0, :cond_5

    .line 231
    .line 232
    invoke-virtual {v1}, Lhva;->u()Lqxf;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    invoke-interface {v2, v0}, Lqxf;->q(Lqxc;)V

    .line 237
    .line 238
    .line 239
    :cond_5
    new-instance v0, Lhul;

    .line 240
    .line 241
    invoke-direct {v0, p0}, Lhul;-><init>(Lhun;)V

    .line 242
    .line 243
    .line 244
    iput-object v0, p0, Lhun;->E:Lqxc;

    .line 245
    .line 246
    invoke-virtual {v1}, Lhva;->u()Lqxf;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-interface {p0, v0}, Lqxf;->f(Lqxc;)V

    .line 251
    .line 252
    .line 253
    goto :goto_3

    .line 254
    :cond_6
    invoke-virtual {p0}, Lhun;->d()V

    .line 255
    .line 256
    .line 257
    :goto_3
    return-void
.end method

.method public final j(Lomh;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    new-instance p1, Lfio;

    .line 14
    .line 15
    const/16 v0, 0xa

    .line 16
    .line 17
    invoke-direct {p1, p0, v0}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lhun;->z:Lqzl;

    .line 21
    .line 22
    iget-object v0, p0, Lhun;->d:Lqzm;

    .line 23
    .line 24
    const v1, 0x7f140ab4

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, p1, v1}, Lqzm;->Z(Lqzl;I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0}, Lhun;->i()V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-virtual {p0}, Lhun;->d()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lhun;->e()V

    .line 38
    .line 39
    .line 40
    :goto_0
    return-void
.end method

.method public final k()V
    .locals 13

    .line 1
    iget-object v0, p0, Lhun;->y:Lotc;

    .line 2
    .line 3
    invoke-static {}, Lhwn;->a()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-interface {v0}, Lotc;->a()Losd;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Losd;->b()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    sget-object v2, Lhun;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lxhd;

    .line 22
    .line 23
    const/16 v3, 0x1ee

    .line 24
    .line 25
    const-string v4, "JarvisAccessPointCooperativeModeHelper.java"

    .line 26
    .line 27
    const-string v5, "com/google/android/apps/inputmethod/libs/jarvis/accesspoint/JarvisAccessPointCooperativeModeHelper"

    .line 28
    .line 29
    const-string v6, "updateEndExtraAccessPoint"

    .line 30
    .line 31
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lxhd;

    .line 36
    .line 37
    iget-boolean v3, p0, Lhun;->k:Z

    .line 38
    .line 39
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    iget-boolean v3, p0, Lhun;->j:Z

    .line 44
    .line 45
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    iget-boolean v3, p0, Lhun;->b:Z

    .line 50
    .line 51
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    iget-boolean v3, p0, Lhun;->i:Z

    .line 56
    .line 57
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    iget-boolean v3, p0, Lhun;->l:Z

    .line 66
    .line 67
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 68
    .line 69
    .line 70
    move-result-object v9

    .line 71
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 72
    .line 73
    .line 74
    move-result-object v10

    .line 75
    iget-object v3, p0, Lhun;->o:Lpfx;

    .line 76
    .line 77
    if-eqz v3, :cond_0

    .line 78
    .line 79
    const/4 v3, 0x1

    .line 80
    goto :goto_0

    .line 81
    :cond_0
    const/4 v3, 0x0

    .line 82
    :goto_0
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 83
    .line 84
    .line 85
    move-result-object v11

    .line 86
    iget-boolean v3, p0, Lhun;->f:Z

    .line 87
    .line 88
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 89
    .line 90
    .line 91
    move-result-object v12

    .line 92
    const-string v3, "isVoiceActive=%s, isEmojifyAvailable=%s, isAccessPointSupported=%s, isCandidatesViewShown=%s, isShownInBar=%s, isAccessPointEnabled=%s, isAccessPointDependencyReady=%s, hasInputContext=%s, isSuppressedByPopup=%s"

    .line 93
    .line 94
    invoke-interface/range {v2 .. v12}, Lxhd;->U(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    iget-boolean v2, p0, Lhun;->k:Z

    .line 98
    .line 99
    if-nez v2, :cond_2

    .line 100
    .line 101
    iget-boolean v2, p0, Lhun;->j:Z

    .line 102
    .line 103
    if-nez v2, :cond_2

    .line 104
    .line 105
    iget-boolean v2, p0, Lhun;->b:Z

    .line 106
    .line 107
    if-eqz v2, :cond_2

    .line 108
    .line 109
    iget-boolean v2, p0, Lhun;->i:Z

    .line 110
    .line 111
    if-eqz v2, :cond_2

    .line 112
    .line 113
    if-eqz v1, :cond_2

    .line 114
    .line 115
    iget-boolean v1, p0, Lhun;->l:Z

    .line 116
    .line 117
    if-eqz v1, :cond_2

    .line 118
    .line 119
    if-eqz v0, :cond_2

    .line 120
    .line 121
    iget-object v0, p0, Lhun;->o:Lpfx;

    .line 122
    .line 123
    if-eqz v0, :cond_2

    .line 124
    .line 125
    iget-boolean v1, p0, Lhun;->f:Z

    .line 126
    .line 127
    if-nez v1, :cond_2

    .line 128
    .line 129
    invoke-virtual {v0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    iget-boolean v1, p0, Lhun;->p:Z

    .line 138
    .line 139
    if-eqz v1, :cond_1

    .line 140
    .line 141
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    int-to-long v0, v0

    .line 146
    sget-object v2, Lhwk;->Y:Lomh;

    .line 147
    .line 148
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    check-cast v2, Ljava/lang/Long;

    .line 153
    .line 154
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 155
    .line 156
    .line 157
    move-result-wide v2

    .line 158
    cmp-long v0, v0, v2

    .line 159
    .line 160
    if-ltz v0, :cond_2

    .line 161
    .line 162
    invoke-direct {p0}, Lhun;->m()V

    .line 163
    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_1
    invoke-static {v0}, Lnrp;->ar(Ljava/lang/String;)I

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    int-to-long v0, v0

    .line 171
    sget-object v2, Lhwk;->R:Lomh;

    .line 172
    .line 173
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v2

    .line 177
    check-cast v2, Ljava/lang/Long;

    .line 178
    .line 179
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 180
    .line 181
    .line 182
    move-result-wide v2

    .line 183
    cmp-long v0, v0, v2

    .line 184
    .line 185
    if-ltz v0, :cond_2

    .line 186
    .line 187
    invoke-direct {p0}, Lhun;->m()V

    .line 188
    .line 189
    .line 190
    goto :goto_1

    .line 191
    :cond_2
    invoke-virtual {p0}, Lhun;->g()V

    .line 192
    .line 193
    .line 194
    :goto_1
    return-void
.end method
