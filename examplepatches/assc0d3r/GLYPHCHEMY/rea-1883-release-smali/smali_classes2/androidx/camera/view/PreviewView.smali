.class public final Landroidx/camera/view/PreviewView;
.super Landroid/widget/FrameLayout;
.source "PG"


# instance fields
.field public a:Layu;

.field public final b:Layx;

.field public final c:Layp;

.field public d:Z

.field public final e:Lcdr;

.field public final f:Ljava/util/concurrent/atomic/AtomicReference;

.field public g:Layv;

.field public h:Laqd;

.field public i:Z

.field public final j:Lamw;

.field public k:I

.field private final l:Lays;

.field private m:I

.field private n:I

.field private final o:Landroid/view/View$OnLayoutChangeListener;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 249
    invoke-direct {p0, p1, v0}, Landroidx/camera/view/PreviewView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 247
    invoke-direct {p0, p1, p2, v0}, Landroidx/camera/view/PreviewView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 1

    const/4 v0, 0x0

    .line 248
    invoke-direct {p0, p1, p2, p3, v0}, Landroidx/camera/view/PreviewView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 12

    .line 1
    invoke-direct/range {p0 .. p4}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Landroidx/camera/view/PreviewView;->k:I

    .line 6
    .line 7
    new-instance v1, Layp;

    .line 8
    .line 9
    invoke-direct {v1}, Layp;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 13
    .line 14
    iput-boolean v0, p0, Landroidx/camera/view/PreviewView;->d:Z

    .line 15
    .line 16
    new-instance v2, Lcdr;

    .line 17
    .line 18
    sget-object v3, Layt;->a:Layt;

    .line 19
    .line 20
    invoke-direct {v2, v3}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Landroidx/camera/view/PreviewView;->e:Lcdr;

    .line 24
    .line 25
    new-instance v2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 26
    .line 27
    invoke-direct {v2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Landroidx/camera/view/PreviewView;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 31
    .line 32
    new-instance v2, Layv;

    .line 33
    .line 34
    invoke-direct {v2, v1}, Layv;-><init>(Layp;)V

    .line 35
    .line 36
    .line 37
    iput-object v2, p0, Landroidx/camera/view/PreviewView;->g:Layv;

    .line 38
    .line 39
    new-instance v2, Lays;

    .line 40
    .line 41
    const/4 v3, 0x0

    .line 42
    invoke-direct {v2, p0, v3}, Lays;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    iput-object v2, p0, Landroidx/camera/view/PreviewView;->l:Lays;

    .line 46
    .line 47
    const/4 v2, -0x1

    .line 48
    iput v2, p0, Landroidx/camera/view/PreviewView;->m:I

    .line 49
    .line 50
    iput v3, p0, Landroidx/camera/view/PreviewView;->n:I

    .line 51
    .line 52
    iput-boolean v3, p0, Landroidx/camera/view/PreviewView;->i:Z

    .line 53
    .line 54
    new-instance v4, Lfbq;

    .line 55
    .line 56
    invoke-direct {v4, p0, v0}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    iput-object v4, p0, Landroidx/camera/view/PreviewView;->o:Landroid/view/View$OnLayoutChangeListener;

    .line 60
    .line 61
    new-instance v4, Layr;

    .line 62
    .line 63
    invoke-direct {v4, p0}, Layr;-><init>(Landroidx/camera/view/PreviewView;)V

    .line 64
    .line 65
    .line 66
    iput-object v4, p0, Landroidx/camera/view/PreviewView;->j:Lamw;

    .line 67
    .line 68
    invoke-static {}, Laus;->h()V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    sget-object v7, Layw;->a:[I

    .line 76
    .line 77
    move/from16 v11, p4

    .line 78
    .line 79
    invoke-virtual {v4, p2, v7, p3, v11}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 80
    .line 81
    .line 82
    move-result-object v9

    .line 83
    move-object v5, p0

    .line 84
    move-object v6, p1

    .line 85
    move-object v8, p2

    .line 86
    move v10, p3

    .line 87
    invoke-static/range {v5 .. v11}, Lboz;->p(Landroid/view/View;Landroid/content/Context;[ILandroid/util/AttributeSet;Landroid/content/res/TypedArray;II)V

    .line 88
    .line 89
    .line 90
    :try_start_0
    iget p2, v1, Layp;->j:I

    .line 91
    .line 92
    add-int/lit8 v1, p2, -0x1

    .line 93
    .line 94
    const/4 v4, 0x0

    .line 95
    if-eqz p2, :cond_7

    .line 96
    .line 97
    invoke-virtual {v9, v0, v1}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 98
    .line 99
    .line 100
    move-result p2

    .line 101
    const/4 v1, 0x6

    .line 102
    new-array v7, v1, [I

    .line 103
    .line 104
    fill-array-data v7, :array_0

    .line 105
    .line 106
    .line 107
    move v8, v3

    .line 108
    :goto_0
    if-ge v8, v1, :cond_6

    .line 109
    .line 110
    aget v10, v7, v8

    .line 111
    .line 112
    add-int/lit8 v11, v10, -0x1

    .line 113
    .line 114
    if-eqz v10, :cond_5

    .line 115
    .line 116
    if-ne v11, p2, :cond_4

    .line 117
    .line 118
    invoke-virtual {p0, v10}, Landroidx/camera/view/PreviewView;->i(I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v9, v3, v3}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 122
    .line 123
    .line 124
    move-result p2

    .line 125
    const/4 v1, 0x2

    .line 126
    filled-new-array {v0, v1}, [I

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    :goto_1
    if-ge v3, v1, :cond_3

    .line 131
    .line 132
    aget v7, v0, v3

    .line 133
    .line 134
    add-int/lit8 v8, v7, -0x1

    .line 135
    .line 136
    if-eqz v7, :cond_2

    .line 137
    .line 138
    if-ne v8, p2, :cond_1

    .line 139
    .line 140
    invoke-virtual {p0, v7}, Landroidx/camera/view/PreviewView;->e(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 141
    .line 142
    .line 143
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->recycle()V

    .line 144
    .line 145
    .line 146
    const-string p2, "context"

    .line 147
    .line 148
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    invoke-static {p1}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-virtual {v0}, Landroid/view/ViewConfiguration;->getScaledTouchSlop()I

    .line 156
    .line 157
    .line 158
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    new-instance p2, Landroid/view/GestureDetector;

    .line 162
    .line 163
    new-instance v0, Laze;

    .line 164
    .line 165
    invoke-direct {v0}, Landroid/view/GestureDetector$SimpleOnGestureListener;-><init>()V

    .line 166
    .line 167
    .line 168
    invoke-direct {p2, p1, v0}, Landroid/view/GestureDetector;-><init>(Landroid/content/Context;Landroid/view/GestureDetector$OnGestureListener;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 172
    .line 173
    .line 174
    move-result-object p2

    .line 175
    if-nez p2, :cond_0

    .line 176
    .line 177
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getContext()Landroid/content/Context;

    .line 178
    .line 179
    .line 180
    move-result-object p2

    .line 181
    const v0, 0x106000c

    .line 182
    .line 183
    .line 184
    invoke-virtual {p2, v0}, Landroid/content/Context;->getColor(I)I

    .line 185
    .line 186
    .line 187
    move-result p2

    .line 188
    invoke-virtual {p0, p2}, Landroidx/camera/view/PreviewView;->setBackgroundColor(I)V

    .line 189
    .line 190
    .line 191
    :cond_0
    new-instance p2, Layx;

    .line 192
    .line 193
    invoke-direct {p2, p1}, Layx;-><init>(Landroid/content/Context;)V

    .line 194
    .line 195
    .line 196
    iput-object p2, p0, Landroidx/camera/view/PreviewView;->b:Layx;

    .line 197
    .line 198
    new-instance p0, Landroid/widget/LinearLayout$LayoutParams;

    .line 199
    .line 200
    invoke-direct {p0, v2, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {p2, p0}, Layx;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 204
    .line 205
    .line 206
    return-void

    .line 207
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 208
    .line 209
    goto :goto_1

    .line 210
    :cond_2
    :try_start_1
    throw v4

    .line 211
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 212
    .line 213
    const-string p1, "Unknown implementation mode id "

    .line 214
    .line 215
    invoke-static {p2, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object p1

    .line 219
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    throw p0

    .line 223
    :cond_4
    add-int/lit8 v8, v8, 0x1

    .line 224
    .line 225
    goto :goto_0

    .line 226
    :cond_5
    throw v4

    .line 227
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 228
    .line 229
    const-string p1, "Unknown scale type id "

    .line 230
    .line 231
    invoke-static {p2, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    throw p0

    .line 239
    :cond_7
    throw v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 240
    :catchall_0
    move-exception v0

    .line 241
    move-object p0, v0

    .line 242
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->recycle()V

    .line 243
    .line 244
    .line 245
    throw p0

    .line 246
    nop

    .line 247
    :array_0
    .array-data 4
        0x1
        0x2
        0x3
        0x4
        0x5
        0x6
    .end array-data
.end method

.method public static c(Lanq;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lanq;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lanq;->h:Lano;

    .line 5
    .line 6
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget-boolean p0, p0, Lano;->d:Z

    .line 10
    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x1

    .line 16
    :goto_0
    return p0

    .line 17
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_1
.end method

.method public static f(Lanq;I)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lanq;->d:Laqf;

    .line 2
    .line 3
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Laqd;->m()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v2, "androidx.camera.camera2.legacy"

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const-class v2, Landroidx/camera/view/internal/compat/quirk/SurfaceViewStretchedQuirk;

    .line 18
    .line 19
    invoke-static {v2}, Lazd;->a(Ljava/lang/Class;)Lase;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    const/4 v3, 0x0

    .line 24
    const/4 v4, 0x1

    .line 25
    if-nez v2, :cond_0

    .line 26
    .line 27
    const-class v2, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotCroppedByParentQuirk;

    .line 28
    .line 29
    invoke-static {v2}, Lazd;->a(Ljava/lang/Class;)Lase;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    if-nez v2, :cond_0

    .line 34
    .line 35
    move v2, v3

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move v2, v4

    .line 38
    :goto_0
    const-class v5, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotSupportedInExtensionSessionQuirk;

    .line 39
    .line 40
    invoke-static {v5}, Lazd;->a(Ljava/lang/Class;)Lase;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    check-cast v5, Landroidx/camera/view/internal/compat/quirk/SurfaceViewNotSupportedInExtensionSessionQuirk;

    .line 45
    .line 46
    if-eqz v5, :cond_1

    .line 47
    .line 48
    invoke-interface {v0}, Laqf;->b()Lapt;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const-string v5, "cameraConfig"

    .line 53
    .line 54
    invoke-static {v0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-interface {v0}, Lapt;->b()Lasv;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    if-eqz v0, :cond_1

    .line 62
    .line 63
    invoke-interface {v0}, Lasv;->a()Landroid/util/Pair;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    if-eqz v0, :cond_1

    .line 68
    .line 69
    iget-object v0, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast v0, Ljava/lang/Integer;

    .line 72
    .line 73
    if-eqz v0, :cond_1

    .line 74
    .line 75
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-ne v0, v4, :cond_1

    .line 80
    .line 81
    move v0, v4

    .line 82
    goto :goto_1

    .line 83
    :cond_1
    move v0, v3

    .line 84
    :goto_1
    if-nez v1, :cond_4

    .line 85
    .line 86
    if-nez v2, :cond_4

    .line 87
    .line 88
    if-nez v0, :cond_4

    .line 89
    .line 90
    invoke-static {}, Laza;->i()Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-nez v0, :cond_2

    .line 95
    .line 96
    invoke-static {p0}, Landroidx/camera/view/PreviewView;->c(Lanq;)Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-eqz p0, :cond_4

    .line 101
    .line 102
    :cond_2
    add-int/lit8 p0, p1, -0x1

    .line 103
    .line 104
    if-eqz p1, :cond_3

    .line 105
    .line 106
    if-eqz p0, :cond_5

    .line 107
    .line 108
    if-eq p0, v4, :cond_4

    .line 109
    .line 110
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 111
    .line 112
    invoke-static {p1}, Laus;->w(I)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    invoke-static {p1}, Laus;->w(I)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    const-string v0, "Invalid implementation mode: "

    .line 120
    .line 121
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw p0

    .line 129
    :cond_3
    const/4 p0, 0x0

    .line 130
    throw p0

    .line 131
    :cond_4
    move v3, v4

    .line 132
    :cond_5
    return v3
.end method

.method private final j()Landroid/hardware/display/DisplayManager;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const-string v0, "display"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Landroid/hardware/display/DisplayManager;

    .line 16
    .line 17
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()Landroid/view/Display;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getDisplay()Landroid/view/Display;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-direct {p0}, Landroidx/camera/view/PreviewView;->j()Landroid/hardware/display/DisplayManager;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1}, Landroid/hardware/display/DisplayManager;->getDisplay(I)Landroid/view/Display;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    move-object p0, v0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getDisplay()Landroid/view/Display;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 10

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 5
    .line 6
    const/high16 v1, 0x3f800000    # 1.0f

    .line 7
    .line 8
    if-eqz v0, :cond_6

    .line 9
    .line 10
    iget-boolean v0, p0, Landroidx/camera/view/PreviewView;->d:Z

    .line 11
    .line 12
    if-eqz v0, :cond_5

    .line 13
    .line 14
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->h:Laqd;

    .line 15
    .line 16
    if-eqz v0, :cond_5

    .line 17
    .line 18
    iget v2, p0, Landroidx/camera/view/PreviewView;->m:I

    .line 19
    .line 20
    const/4 v3, -0x1

    .line 21
    if-eq v2, v3, :cond_5

    .line 22
    .line 23
    iget-object v2, p0, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 24
    .line 25
    iget v3, p0, Landroidx/camera/view/PreviewView;->n:I

    .line 26
    .line 27
    iget-boolean v4, v2, Layp;->h:Z

    .line 28
    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    invoke-interface {v0, v3}, Laqd;->d(I)I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    iput v0, v2, Layp;->c:I

    .line 36
    .line 37
    goto :goto_2

    .line 38
    :cond_0
    iget-object v4, v2, Layp;->d:Landroid/graphics/Matrix;

    .line 39
    .line 40
    if-eqz v4, :cond_5

    .line 41
    .line 42
    invoke-static {v4}, Lauk;->k(Landroid/graphics/Matrix;)Z

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    if-eqz v5, :cond_1

    .line 47
    .line 48
    new-instance v6, Landroid/graphics/Matrix;

    .line 49
    .line 50
    invoke-direct {v6, v4}, Landroid/graphics/Matrix;-><init>(Landroid/graphics/Matrix;)V

    .line 51
    .line 52
    .line 53
    const/high16 v4, -0x40800000    # -1.0f

    .line 54
    .line 55
    invoke-virtual {v6, v4, v1}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 56
    .line 57
    .line 58
    move-object v4, v6

    .line 59
    :cond_1
    invoke-static {v4}, Lauk;->a(Landroid/graphics/Matrix;)I

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    invoke-interface {v0}, Laqd;->g()Laqd;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    invoke-interface {v0}, Laqd;->f()Laku;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    iget-object v0, v0, Laku;->d:Ljava/lang/String;

    .line 72
    .line 73
    if-eqz v0, :cond_3

    .line 74
    .line 75
    invoke-interface {v6}, Laqd;->p()Ljava/util/Set;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v8

    .line 87
    if-eqz v8, :cond_3

    .line 88
    .line 89
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v8

    .line 93
    check-cast v8, Laks;

    .line 94
    .line 95
    invoke-interface {v8}, Laks;->f()Laku;

    .line 96
    .line 97
    .line 98
    move-result-object v9

    .line 99
    iget-object v9, v9, Laku;->d:Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {v0, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v9

    .line 105
    if-eqz v9, :cond_2

    .line 106
    .line 107
    move-object v6, v8

    .line 108
    goto :goto_1

    .line 109
    :cond_2
    goto :goto_0

    .line 110
    :cond_3
    :goto_1
    invoke-interface {v6, v3}, Laks;->d(I)I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    sub-int/2addr v0, v4

    .line 115
    if-eqz v5, :cond_4

    .line 116
    .line 117
    neg-int v0, v0

    .line 118
    :cond_4
    rem-int/lit16 v0, v0, 0x168

    .line 119
    .line 120
    add-int/lit16 v0, v0, 0x168

    .line 121
    .line 122
    rem-int/lit16 v0, v0, 0x168

    .line 123
    .line 124
    iput v0, v2, Layp;->c:I

    .line 125
    .line 126
    :goto_2
    iput v3, v2, Layp;->e:I

    .line 127
    .line 128
    const/4 v0, 0x1

    .line 129
    iput-boolean v0, v2, Layp;->i:Z

    .line 130
    .line 131
    :cond_5
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 132
    .line 133
    invoke-virtual {v0}, Layu;->g()V

    .line 134
    .line 135
    .line 136
    :cond_6
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->g:Layv;

    .line 137
    .line 138
    new-instance v2, Landroid/util/Size;

    .line 139
    .line 140
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getWidth()I

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getHeight()I

    .line 145
    .line 146
    .line 147
    move-result v4

    .line 148
    invoke-direct {v2, v3, v4}, Landroid/util/Size;-><init>(II)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getLayoutDirection()I

    .line 152
    .line 153
    .line 154
    move-result p0

    .line 155
    invoke-static {}, Laus;->h()V

    .line 156
    .line 157
    .line 158
    monitor-enter v0

    .line 159
    :try_start_0
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 160
    .line 161
    .line 162
    move-result v3

    .line 163
    if-eqz v3, :cond_9

    .line 164
    .line 165
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    if-eqz v3, :cond_9

    .line 170
    .line 171
    iget-object v3, v0, Layv;->b:Landroid/graphics/Rect;

    .line 172
    .line 173
    if-eqz v3, :cond_9

    .line 174
    .line 175
    iget-object v4, v0, Layv;->a:Layp;

    .line 176
    .line 177
    invoke-virtual {v4}, Layp;->e()Z

    .line 178
    .line 179
    .line 180
    move-result v5

    .line 181
    if-eqz v5, :cond_8

    .line 182
    .line 183
    new-instance v5, Landroid/graphics/Matrix;

    .line 184
    .line 185
    invoke-direct {v5}, Landroid/graphics/Matrix;-><init>()V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v4}, Layp;->e()Z

    .line 189
    .line 190
    .line 191
    move-result v6

    .line 192
    if-nez v6, :cond_7

    .line 193
    .line 194
    const/4 p0, 0x0

    .line 195
    goto :goto_3

    .line 196
    :cond_7
    new-instance v6, Landroid/graphics/Matrix;

    .line 197
    .line 198
    iget-object v7, v4, Layp;->d:Landroid/graphics/Matrix;

    .line 199
    .line 200
    invoke-direct {v6, v7}, Landroid/graphics/Matrix;-><init>(Landroid/graphics/Matrix;)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {v4, v2, p0}, Layp;->b(Landroid/util/Size;I)Landroid/graphics/Matrix;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    invoke-virtual {v6, p0}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 208
    .line 209
    .line 210
    move-object p0, v6

    .line 211
    :goto_3
    invoke-virtual {p0, v5}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 212
    .line 213
    .line 214
    new-instance p0, Landroid/graphics/Matrix;

    .line 215
    .line 216
    invoke-direct {p0}, Landroid/graphics/Matrix;-><init>()V

    .line 217
    .line 218
    .line 219
    new-instance v2, Landroid/graphics/RectF;

    .line 220
    .line 221
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    int-to-float v4, v4

    .line 226
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    .line 227
    .line 228
    .line 229
    move-result v3

    .line 230
    int-to-float v3, v3

    .line 231
    const/4 v6, 0x0

    .line 232
    invoke-direct {v2, v6, v6, v4, v3}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 233
    .line 234
    .line 235
    new-instance v3, Landroid/graphics/RectF;

    .line 236
    .line 237
    invoke-direct {v3, v6, v6, v1, v1}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 238
    .line 239
    .line 240
    sget-object v1, Landroid/graphics/Matrix$ScaleToFit;->FILL:Landroid/graphics/Matrix$ScaleToFit;

    .line 241
    .line 242
    invoke-virtual {p0, v2, v3, v1}, Landroid/graphics/Matrix;->setRectToRect(Landroid/graphics/RectF;Landroid/graphics/RectF;Landroid/graphics/Matrix$ScaleToFit;)Z

    .line 243
    .line 244
    .line 245
    invoke-virtual {v5, p0}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 246
    .line 247
    .line 248
    :cond_8
    monitor-exit v0

    .line 249
    goto :goto_4

    .line 250
    :cond_9
    monitor-exit v0

    .line 251
    :goto_4
    return-void

    .line 252
    :goto_5
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 253
    throw p0

    .line 254
    :catchall_0
    move-exception p0

    .line 255
    goto :goto_5
.end method

.method public final d(Z)Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->a()Landroid/view/Display;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/view/Display;->getDisplayId()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    invoke-virtual {v0}, Landroid/view/Display;->getRotation()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iget v3, p0, Landroidx/camera/view/PreviewView;->m:I

    .line 17
    .line 18
    const/4 v4, 0x1

    .line 19
    if-eq v2, v3, :cond_0

    .line 20
    .line 21
    iput v2, p0, Landroidx/camera/view/PreviewView;->m:I

    .line 22
    .line 23
    iput v0, p0, Landroidx/camera/view/PreviewView;->n:I

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_0
    iget v3, p0, Landroidx/camera/view/PreviewView;->n:I

    .line 27
    .line 28
    sub-int v3, v0, v3

    .line 29
    .line 30
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getDisplay()Landroid/view/Display;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    if-eqz v5, :cond_1

    .line 35
    .line 36
    invoke-virtual {v5}, Landroid/view/Display;->getDisplayId()I

    .line 37
    .line 38
    .line 39
    move-result v5

    .line 40
    if-eq v2, v5, :cond_1

    .line 41
    .line 42
    move v2, v4

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    move v2, v1

    .line 45
    :goto_0
    rem-int/lit8 v3, v3, 0x4

    .line 46
    .line 47
    add-int/lit8 v3, v3, 0x4

    .line 48
    .line 49
    rem-int/lit8 v3, v3, 0x4

    .line 50
    .line 51
    if-eqz v3, :cond_3

    .line 52
    .line 53
    if-nez p1, :cond_2

    .line 54
    .line 55
    if-nez v2, :cond_2

    .line 56
    .line 57
    const/4 p1, 0x2

    .line 58
    if-ne v3, p1, :cond_3

    .line 59
    .line 60
    :cond_2
    iput v0, p0, Landroidx/camera/view/PreviewView;->n:I

    .line 61
    .line 62
    :goto_1
    move v1, v4

    .line 63
    :cond_3
    return v1
.end method

.method public final e(I)V
    .locals 0

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Landroidx/camera/view/PreviewView;->k:I

    .line 5
    .line 6
    return-void
.end method

.method public final g()V
    .locals 3

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Laus;->h()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->a()Landroid/view/Display;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/view/Display;->getRotation()I

    .line 14
    .line 15
    .line 16
    invoke-static {}, Laus;->h()V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getWidth()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getHeight()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    new-instance v0, Landroid/util/Rational;

    .line 32
    .line 33
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getWidth()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getHeight()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    invoke-direct {v0, v1, v2}, Landroid/util/Rational;-><init>(II)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->h()I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    add-int/lit8 v1, v0, -0x1

    .line 49
    .line 50
    if-eqz v0, :cond_1

    .line 51
    .line 52
    if-eqz v1, :cond_0

    .line 53
    .line 54
    const/4 v0, 0x1

    .line 55
    if-eq v1, v0, :cond_0

    .line 56
    .line 57
    const/4 v0, 0x2

    .line 58
    if-eq v1, v0, :cond_0

    .line 59
    .line 60
    const/4 v0, 0x3

    .line 61
    if-eq v1, v0, :cond_0

    .line 62
    .line 63
    const/4 v0, 0x4

    .line 64
    if-eq v1, v0, :cond_0

    .line 65
    .line 66
    const/4 v0, 0x5

    .line 67
    if-eq v1, v0, :cond_0

    .line 68
    .line 69
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 70
    .line 71
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->h()I

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    invoke-static {p0}, Lbbc;->e(I)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    invoke-static {p0}, Lbbc;->e(I)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    const-string v1, "Unexpected scale type: "

    .line 83
    .line 84
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw v0

    .line 92
    :cond_0
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getLayoutDirection()I

    .line 93
    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_1
    const/4 p0, 0x0

    .line 97
    throw p0

    .line 98
    :cond_2
    :goto_0
    return-void
.end method

.method public final h()I
    .locals 0

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 5
    .line 6
    iget p0, p0, Layp;->j:I

    .line 7
    .line 8
    return p0
.end method

.method public final i(I)V
    .locals 1

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 5
    .line 6
    iput p1, v0, Layp;->j:I

    .line 7
    .line 8
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->b()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->g()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method protected final onAttachedToWindow()V
    .locals 4

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->isInEditMode()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    invoke-direct {p0}, Landroidx/camera/view/PreviewView;->j()Landroid/hardware/display/DisplayManager;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Landroidx/camera/view/PreviewView;->l:Lays;

    .line 17
    .line 18
    new-instance v2, Landroid/os/Handler;

    .line 19
    .line 20
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-direct {v2, v3}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1, v2}, Landroid/hardware/display/DisplayManager;->registerDisplayListener(Landroid/hardware/display/DisplayManager$DisplayListener;Landroid/os/Handler;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->o:Landroid/view/View$OnLayoutChangeListener;

    .line 31
    .line 32
    invoke-virtual {p0, v0}, Landroidx/camera/view/PreviewView;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    invoke-virtual {v0}, Layu;->d()V

    .line 40
    .line 41
    .line 42
    :cond_1
    const/4 v0, 0x1

    .line 43
    invoke-virtual {p0, v0}, Landroidx/camera/view/PreviewView;->d(Z)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getWidth()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-lez v0, :cond_2

    .line 54
    .line 55
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->getHeight()I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-lez v0, :cond_2

    .line 60
    .line 61
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->b()V

    .line 62
    .line 63
    .line 64
    :cond_2
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->g()V

    .line 65
    .line 66
    .line 67
    return-void
.end method

.method protected final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/widget/FrameLayout;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->isAttachedToWindow()Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    iput-boolean p1, p0, Landroidx/camera/view/PreviewView;->i:Z

    .line 12
    .line 13
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->requestLayout()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->o:Landroid/view/View$OnLayoutChangeListener;

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroidx/camera/view/PreviewView;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 7
    .line 8
    .line 9
    const/4 v0, -0x1

    .line 10
    iput v0, p0, Landroidx/camera/view/PreviewView;->m:I

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Landroidx/camera/view/PreviewView;->i:Z

    .line 14
    .line 15
    iget-object v0, p0, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Layu;->e()V

    .line 20
    .line 21
    .line 22
    :cond_0
    invoke-virtual {p0}, Landroidx/camera/view/PreviewView;->isInEditMode()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_1

    .line 27
    .line 28
    invoke-direct {p0}, Landroidx/camera/view/PreviewView;->j()Landroid/hardware/display/DisplayManager;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    iget-object p0, p0, Landroidx/camera/view/PreviewView;->l:Lays;

    .line 35
    .line 36
    invoke-virtual {v0, p0}, Landroid/hardware/display/DisplayManager;->unregisterDisplayListener(Landroid/hardware/display/DisplayManager$DisplayListener;)V

    .line 37
    .line 38
    .line 39
    :cond_1
    return-void
.end method
