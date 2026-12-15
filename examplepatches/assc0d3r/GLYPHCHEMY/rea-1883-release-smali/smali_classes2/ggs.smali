.class public final Lggs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrnt;


# static fields
.field public static final a:Lomh;

.field public static final b:Lomh;

.field public static final e:Lgqi;

.field private static final f:Lxhg;


# instance fields
.field public c:Lwmh;

.field public d:Z

.field private final g:Landroid/content/Context;

.field private final h:Landroid/content/res/ColorStateList;

.field private final i:Landroid/graphics/Rect;

.field private final j:Lj$/time/Duration;

.field private final k:Landroid/os/Handler;

.field private l:Ljava/lang/Runnable;

.field private final m:Landroid/graphics/Rect;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lgqi;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lggs;->e:Lgqi;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/PersonalContextChipOutlineEnergyShaderAnimationHelper"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lggs;->f:Lxhg;

    .line 15
    .line 16
    const-string v0, "enable_personal_context_energy_shader_animation"

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lggs;->a:Lomh;

    .line 24
    .line 25
    const-string v0, "enable_personal_context_energy_shader_google_colors"

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    sput-object v0, Lggs;->b:Lomh;

    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/content/res/ColorStateList;Landroid/graphics/Rect;Lj$/time/Duration;)V
    .locals 10

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "chipBackgroundColor"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v1, "startDelay"

    .line 12
    .line 13
    invoke-static {p4, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lggs;->g:Landroid/content/Context;

    .line 20
    .line 21
    iput-object p2, p0, Lggs;->h:Landroid/content/res/ColorStateList;

    .line 22
    .line 23
    iput-object p3, p0, Lggs;->i:Landroid/graphics/Rect;

    .line 24
    .line 25
    iput-object p4, p0, Lggs;->j:Lj$/time/Duration;

    .line 26
    .line 27
    new-instance p3, Landroid/os/Handler;

    .line 28
    .line 29
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 30
    .line 31
    .line 32
    move-result-object p4

    .line 33
    invoke-direct {p3, p4}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 34
    .line 35
    .line 36
    iput-object p3, p0, Lggs;->k:Landroid/os/Handler;

    .line 37
    .line 38
    new-instance p3, Landroid/graphics/Rect;

    .line 39
    .line 40
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object p3, p0, Lggs;->m:Landroid/graphics/Rect;

    .line 44
    .line 45
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    const p3, 0x101009e

    .line 49
    .line 50
    .line 51
    filled-new-array {p3}, [I

    .line 52
    .line 53
    .line 54
    move-result-object p3

    .line 55
    invoke-virtual {p2}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 56
    .line 57
    .line 58
    move-result p4

    .line 59
    invoke-virtual {p2, p3, p4}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    new-instance p3, Lgfr;

    .line 64
    .line 65
    invoke-static {p2}, Landroid/graphics/Color;->alpha(I)I

    .line 66
    .line 67
    .line 68
    move-result p4

    .line 69
    int-to-float p4, p4

    .line 70
    const/high16 v0, 0x437f0000    # 255.0f

    .line 71
    .line 72
    div-float/2addr p4, v0

    .line 73
    invoke-direct {p3, p2, p4}, Lgfr;-><init>(IF)V

    .line 74
    .line 75
    .line 76
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 77
    .line 78
    const/16 p4, 0x21

    .line 79
    .line 80
    const/4 v0, 0x1

    .line 81
    if-lt p2, p4, :cond_0

    .line 82
    .line 83
    iget p2, p3, Lgfr;->a:I

    .line 84
    .line 85
    const/4 p4, 0x4

    .line 86
    invoke-static {p2, p1, p4}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    new-instance p4, Lwmj;

    .line 91
    .line 92
    const/4 v1, 0x0

    .line 93
    aget v1, p2, v1

    .line 94
    .line 95
    aget p2, p2, v0

    .line 96
    .line 97
    invoke-direct {p4, v1, p2, p2}, Lwmj;-><init>(III)V

    .line 98
    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_0
    const/4 p4, 0x0

    .line 102
    :goto_0
    sget-object p2, Lggs;->b:Lomh;

    .line 103
    .line 104
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object p2

    .line 108
    check-cast p2, Ljava/lang/Boolean;

    .line 109
    .line 110
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    if-eqz p2, :cond_1

    .line 115
    .line 116
    new-instance p2, Lggr;

    .line 117
    .line 118
    invoke-direct {p2, p3, p4}, Lggr;-><init>(Lgfr;Lwmj;)V

    .line 119
    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_1
    new-instance p2, Lggq;

    .line 123
    .line 124
    invoke-direct {p2, p3, p4}, Lggq;-><init>(Lgfr;Lwmj;)V

    .line 125
    .line 126
    .line 127
    :goto_1
    :try_start_0
    new-instance v1, Lwmh;

    .line 128
    .line 129
    invoke-virtual {p2}, Lwkt;->e()Lwjn;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    invoke-virtual {p2}, Lwku;->j()Ljava/util/Map;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    sget-object v5, Lwjm;->a:Lwjm;

    .line 138
    .line 139
    new-instance v6, Lewh;

    .line 140
    .line 141
    const/16 p2, 0xc

    .line 142
    .line 143
    invoke-direct {v6, p0, p2}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 144
    .line 145
    .line 146
    const/4 v8, 0x0

    .line 147
    const/16 v9, 0x1e0

    .line 148
    .line 149
    const/4 v7, 0x0

    .line 150
    move-object v2, p1

    .line 151
    invoke-direct/range {v1 .. v9}, Lwmh;-><init>(Landroid/content/Context;Lwjn;Ljava/util/Map;Lwjm;Lacxs;Ljava/util/concurrent/Executor;Lacxh;I)V

    .line 152
    .line 153
    .line 154
    iput-boolean v0, v1, Lwmh;->l:Z

    .line 155
    .line 156
    iput-object v1, p0, Lggs;->c:Lwmh;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 157
    .line 158
    goto :goto_2

    .line 159
    :catchall_0
    move-exception v0

    .line 160
    move-object p0, v0

    .line 161
    sget-object p1, Landroid/os/Build;->FINGERPRINT:Ljava/lang/String;

    .line 162
    .line 163
    const-string p2, "robolectric"

    .line 164
    .line 165
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    move-result p1

    .line 169
    if-eqz p1, :cond_2

    .line 170
    .line 171
    sget-object p1, Lggs;->f:Lxhg;

    .line 172
    .line 173
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast p1, Lxhd;

    .line 178
    .line 179
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    const/16 p1, 0x4a

    .line 184
    .line 185
    const-string p2, "PersonalContextChipOutlineEnergyShaderAnimationHelper.kt"

    .line 186
    .line 187
    const-string p3, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/PersonalContextChipOutlineEnergyShaderAnimationHelper"

    .line 188
    .line 189
    const-string p4, "<init>"

    .line 190
    .line 191
    invoke-interface {p0, p3, p4, p1, p2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    check-cast p0, Lxhd;

    .line 196
    .line 197
    const-string p1, "Failed to initialize EnergyShaderDrawable under Robolectric."

    .line 198
    .line 199
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    :goto_2
    return-void

    .line 203
    :cond_2
    throw p0
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lggs;->l:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lggs;->k:Landroid/os/Handler;

    .line 7
    .line 8
    invoke-virtual {v2, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lggs;->l:Ljava/lang/Runnable;

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lggs;->k:Landroid/os/Handler;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-boolean v0, p0, Lggs;->d:Z

    .line 20
    .line 21
    iget-object v0, p0, Lggs;->c:Lwmh;

    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lwmh;->f(Z)V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget-object v0, p0, Lggs;->c:Lwmh;

    .line 30
    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    invoke-virtual {v0}, Lwmh;->e()V

    .line 34
    .line 35
    .line 36
    :cond_2
    iget-object p0, p0, Lggs;->c:Lwmh;

    .line 37
    .line 38
    if-eqz p0, :cond_3

    .line 39
    .line 40
    sget-object v0, Lwjm;->a:Lwjm;

    .line 41
    .line 42
    invoke-virtual {p0, v0, v1}, Lwmh;->h(Lwjm;Z)V

    .line 43
    .line 44
    .line 45
    :cond_3
    return-void
.end method

.method public final b(Landroid/graphics/Canvas;Landroid/graphics/Rect;[I)V
    .locals 4

    .line 1
    const-string v0, "bounds"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "drawableStates"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lggs;->m:Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 14
    .line 15
    .line 16
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 17
    .line 18
    const/16 v1, 0x1f

    .line 19
    .line 20
    if-lt p2, v1, :cond_0

    .line 21
    .line 22
    iget-object p2, p0, Lggs;->i:Landroid/graphics/Rect;

    .line 23
    .line 24
    iget v1, p2, Landroid/graphics/Rect;->left:I

    .line 25
    .line 26
    iget v2, p2, Landroid/graphics/Rect;->top:I

    .line 27
    .line 28
    iget v3, p2, Landroid/graphics/Rect;->right:I

    .line 29
    .line 30
    iget p2, p2, Landroid/graphics/Rect;->bottom:I

    .line 31
    .line 32
    invoke-static {v0, v1, v2, v3, p2}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Rect;IIII)V

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object p0, p0, Lggs;->c:Lwmh;

    .line 36
    .line 37
    if-eqz p0, :cond_2

    .line 38
    .line 39
    invoke-virtual {p0}, Lwmh;->getBounds()Landroid/graphics/Rect;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result p2

    .line 47
    if-nez p2, :cond_1

    .line 48
    .line 49
    sget-object p2, Lwly;->a:Lwlp;

    .line 50
    .line 51
    iget-object p2, p0, Lwmh;->i:Lwmd;

    .line 52
    .line 53
    sget-object v1, Lwly;->g:Lwll;

    .line 54
    .line 55
    sget-object v2, Lwjw;->a:[F

    .line 56
    .line 57
    invoke-interface {p2, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, v0}, Lwmh;->setBounds(Landroid/graphics/Rect;)V

    .line 61
    .line 62
    .line 63
    :cond_1
    invoke-virtual {p0, p3}, Lwmh;->setState([I)Z

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0, p1}, Lwmh;->draw(Landroid/graphics/Canvas;)V

    .line 67
    .line 68
    .line 69
    :cond_2
    return-void
.end method

.method public final c()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lggs;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lggs;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lggs;->c:Lwmh;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    sget-object v2, Lwjm;->a:Lwjm;

    .line 14
    .line 15
    invoke-virtual {v0, v2, v1}, Lwmh;->h(Lwjm;Z)V

    .line 16
    .line 17
    .line 18
    :cond_1
    iput-boolean v1, p0, Lggs;->d:Z

    .line 19
    .line 20
    new-instance v0, Lfss;

    .line 21
    .line 22
    const/16 v1, 0x12

    .line 23
    .line 24
    invoke-direct {v0, p0, v1}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lggs;->l:Ljava/lang/Runnable;

    .line 28
    .line 29
    iget-object v1, p0, Lggs;->k:Landroid/os/Handler;

    .line 30
    .line 31
    iget-object p0, p0, Lggs;->j:Lj$/time/Duration;

    .line 32
    .line 33
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 34
    .line 35
    .line 36
    move-result-wide v2

    .line 37
    invoke-virtual {v1, v0, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lggs;->d:Z

    .line 2
    .line 3
    return p0
.end method
