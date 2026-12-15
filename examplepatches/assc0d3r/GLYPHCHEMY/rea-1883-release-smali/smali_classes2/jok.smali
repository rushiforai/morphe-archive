.class public final Ljok;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgzv;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final A:Landroid/view/View;

.field private final B:Landroid/widget/TextView;

.field private final C:Landroid/view/View;

.field private final D:Ljnq;

.field private E:Lojw;

.field private F:I

.field private G:Z

.field private final H:Lpjq;

.field private final I:Lpgl;

.field private final J:Lpmi;

.field public final b:Landroid/content/Context;

.field public final c:Landroidx/camera/view/PreviewView;

.field public final d:Landroid/view/View;

.field public final e:Lpnq;

.field public final f:Landroid/widget/TextView;

.field public final g:Landroid/widget/TextView;

.field public final h:Landroid/widget/ImageButton;

.field public final i:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

.field public final j:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

.field public final k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

.field public final l:Landroid/widget/FrameLayout;

.field public final m:Lqhw;

.field public final n:Lwsi;

.field public final o:Lactd;

.field public p:Lj$/util/Optional;

.field public q:Layk;

.field public r:Ljov;

.field public s:Ljava/lang/String;

.field public t:Z

.field public u:Landroid/view/inputmethod/EditorInfo;

.field public final v:Landroid/view/View$OnTouchListener;

.field public w:I

.field public final x:Lnyp;

.field private final y:Lgzw;

.field private final z:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljok;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lgzw;Lpnq;Lgxq;Ljnq;Lqhw;Lwsi;Lactd;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Ljok;->p:Lj$/util/Optional;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput v0, p0, Ljok;->w:I

    .line 12
    .line 13
    new-instance v1, Lpjr;

    .line 14
    .line 15
    invoke-direct {v1}, Lpjq;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Ljok;->H:Lpjq;

    .line 19
    .line 20
    new-instance v1, Lquh;

    .line 21
    .line 22
    invoke-direct {v1, p0, v0}, Lquh;-><init>(Ljok;I)V

    .line 23
    .line 24
    .line 25
    iput-object v1, p0, Ljok;->v:Landroid/view/View$OnTouchListener;

    .line 26
    .line 27
    new-instance v0, Ljoh;

    .line 28
    .line 29
    invoke-direct {v0, p0}, Ljoh;-><init>(Ljok;)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Ljok;->I:Lpgl;

    .line 33
    .line 34
    new-instance v1, Ljoi;

    .line 35
    .line 36
    invoke-direct {v1, p0}, Ljoi;-><init>(Ljok;)V

    .line 37
    .line 38
    .line 39
    iput-object v1, p0, Ljok;->J:Lpmi;

    .line 40
    .line 41
    iput-object p1, p0, Ljok;->b:Landroid/content/Context;

    .line 42
    .line 43
    iput-object p2, p0, Ljok;->y:Lgzw;

    .line 44
    .line 45
    invoke-virtual {p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    const p2, 0x7f0b06a3

    .line 50
    .line 51
    .line 52
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    check-cast p2, Landroidx/camera/view/PreviewView;

    .line 57
    .line 58
    iput-object p2, p0, Ljok;->c:Landroidx/camera/view/PreviewView;

    .line 59
    .line 60
    const p2, 0x7f0b012d

    .line 61
    .line 62
    .line 63
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    iput-object p2, p0, Ljok;->d:Landroid/view/View;

    .line 68
    .line 69
    const p2, 0x7f0b01bd

    .line 70
    .line 71
    .line 72
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    iput-object p2, p0, Ljok;->z:Landroid/view/View;

    .line 77
    .line 78
    const p2, 0x7f0b06a8

    .line 79
    .line 80
    .line 81
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    iput-object p2, p0, Ljok;->A:Landroid/view/View;

    .line 86
    .line 87
    const p2, 0x7f0b06ad

    .line 88
    .line 89
    .line 90
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 91
    .line 92
    .line 93
    move-result-object p2

    .line 94
    check-cast p2, Landroid/widget/TextView;

    .line 95
    .line 96
    iput-object p2, p0, Ljok;->B:Landroid/widget/TextView;

    .line 97
    .line 98
    const p2, 0x7f0b06a4

    .line 99
    .line 100
    .line 101
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    check-cast p2, Landroid/widget/ImageButton;

    .line 106
    .line 107
    iput-object p2, p0, Ljok;->h:Landroid/widget/ImageButton;

    .line 108
    .line 109
    const p2, 0x7f0b06a2

    .line 110
    .line 111
    .line 112
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 113
    .line 114
    .line 115
    move-result-object p2

    .line 116
    check-cast p2, Landroid/widget/TextView;

    .line 117
    .line 118
    iput-object p2, p0, Ljok;->f:Landroid/widget/TextView;

    .line 119
    .line 120
    const p2, 0x7f0b06ac

    .line 121
    .line 122
    .line 123
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 124
    .line 125
    .line 126
    move-result-object p2

    .line 127
    check-cast p2, Landroid/widget/TextView;

    .line 128
    .line 129
    iput-object p2, p0, Ljok;->g:Landroid/widget/TextView;

    .line 130
    .line 131
    const p2, 0x7f0b03e4

    .line 132
    .line 133
    .line 134
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object p2

    .line 138
    check-cast p2, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 139
    .line 140
    iput-object p2, p0, Ljok;->i:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 141
    .line 142
    const p2, 0x7f0b0784

    .line 143
    .line 144
    .line 145
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 146
    .line 147
    .line 148
    move-result-object p2

    .line 149
    check-cast p2, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 150
    .line 151
    iput-object p2, p0, Ljok;->j:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 152
    .line 153
    const p2, 0x7f0b298f

    .line 154
    .line 155
    .line 156
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 157
    .line 158
    .line 159
    move-result-object p2

    .line 160
    check-cast p2, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 161
    .line 162
    iput-object p2, p0, Ljok;->k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 163
    .line 164
    const p4, 0x7f0b00ba

    .line 165
    .line 166
    .line 167
    invoke-static {p1, p4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 168
    .line 169
    .line 170
    move-result-object p4

    .line 171
    check-cast p4, Landroid/widget/FrameLayout;

    .line 172
    .line 173
    iput-object p4, p0, Ljok;->l:Landroid/widget/FrameLayout;

    .line 174
    .line 175
    const p4, 0x7f0b06aa

    .line 176
    .line 177
    .line 178
    invoke-static {p1, p4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    iput-object p1, p0, Ljok;->C:Landroid/view/View;

    .line 183
    .line 184
    iput-object p5, p0, Ljok;->D:Ljnq;

    .line 185
    .line 186
    iput-object p3, p0, Ljok;->e:Lpnq;

    .line 187
    .line 188
    iput-object p6, p0, Ljok;->m:Lqhw;

    .line 189
    .line 190
    iput-object p7, p0, Ljok;->n:Lwsi;

    .line 191
    .line 192
    iput-object p8, p0, Ljok;->o:Lactd;

    .line 193
    .line 194
    new-instance p1, Lnyp;

    .line 195
    .line 196
    invoke-direct {p1, p2}, Lnyp;-><init>(Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;)V

    .line 197
    .line 198
    .line 199
    iput-object p1, p0, Ljok;->x:Lnyp;

    .line 200
    .line 201
    sget-object p0, Lyav;->a:Lyav;

    .line 202
    .line 203
    invoke-virtual {v1, p0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v0, p0}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 207
    .line 208
    .line 209
    return-void
.end method

.method static bridge synthetic k(Ljok;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ljok;->s:Ljava/lang/String;

    .line 3
    .line 4
    return-void
.end method

.method private final l()V
    .locals 5

    .line 1
    iget-object v0, p0, Ljok;->i:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->b()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljok;->j:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 7
    .line 8
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->b()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljok;->h:Landroid/widget/ImageButton;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1}, Landroid/widget/ImageButton;->setVisibility(I)V

    .line 15
    .line 16
    .line 17
    iget-object v2, p0, Ljok;->f:Landroid/widget/TextView;

    .line 18
    .line 19
    invoke-virtual {v2, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 20
    .line 21
    .line 22
    iget-object v2, p0, Ljok;->d:Landroid/view/View;

    .line 23
    .line 24
    const/16 v3, 0x8

    .line 25
    .line 26
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    .line 27
    .line 28
    .line 29
    const/4 v4, 0x0

    .line 30
    invoke-virtual {v0, v4}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v2, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Ljok;->z:Landroid/view/View;

    .line 37
    .line 38
    invoke-virtual {v0, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 39
    .line 40
    .line 41
    iget-object v0, p0, Ljok;->g:Landroid/widget/TextView;

    .line 42
    .line 43
    invoke-virtual {v0, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 44
    .line 45
    .line 46
    iget-object v2, p0, Ljok;->A:Landroid/view/View;

    .line 47
    .line 48
    invoke-virtual {v2, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 49
    .line 50
    .line 51
    iget-object v2, p0, Ljok;->k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 52
    .line 53
    invoke-virtual {v2, v4}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Ljok;->c()V

    .line 57
    .line 58
    .line 59
    iget-object v2, p0, Ljok;->x:Lnyp;

    .line 60
    .line 61
    invoke-virtual {v2}, Lnyp;->z()V

    .line 62
    .line 63
    .line 64
    iput-object v4, p0, Ljok;->E:Lojw;

    .line 65
    .line 66
    iput-object v4, p0, Ljok;->r:Ljov;

    .line 67
    .line 68
    iget-object v2, p0, Ljok;->n:Lwsi;

    .line 69
    .line 70
    invoke-virtual {v2}, Lwsi;->d()V

    .line 71
    .line 72
    .line 73
    const/4 v2, 0x1

    .line 74
    iput v2, p0, Ljok;->w:I

    .line 75
    .line 76
    iput v1, p0, Ljok;->F:I

    .line 77
    .line 78
    iput-object v4, p0, Ljok;->u:Landroid/view/inputmethod/EditorInfo;

    .line 79
    .line 80
    iput-boolean v1, p0, Ljok;->G:Z

    .line 81
    .line 82
    iget-object v1, p0, Ljok;->C:Landroid/view/View;

    .line 83
    .line 84
    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Ljok;->l:Landroid/widget/FrameLayout;

    .line 91
    .line 92
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p0, v3}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 96
    .line 97
    .line 98
    return-void
.end method


# virtual methods
.method public final a(J)Lxtj;
    .locals 5

    .line 1
    iget-object v0, p0, Ljok;->s:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ljok;->s:Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iget-object v1, p0, Ljok;->s:Ljava/lang/String;

    .line 16
    .line 17
    const-string v2, "\\s+"

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    array-length v1, v1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 v0, 0x0

    .line 26
    move v1, v0

    .line 27
    :goto_0
    iget-object v2, p0, Ljok;->E:Lojw;

    .line 28
    .line 29
    sget-object v3, Lojw;->g:Lojw;

    .line 30
    .line 31
    if-ne v2, v3, :cond_1

    .line 32
    .line 33
    const/16 v2, 0x9

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    const/4 v2, 0x2

    .line 37
    :goto_1
    sget-object v3, Lxtj;->a:Lxtj;

    .line 38
    .line 39
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    invoke-virtual {v3}, Laawz;->O()V

    .line 44
    .line 45
    .line 46
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 47
    .line 48
    check-cast v4, Lxtj;

    .line 49
    .line 50
    add-int/lit8 v2, v2, -0x1

    .line 51
    .line 52
    iput v2, v4, Lxtj;->c:I

    .line 53
    .line 54
    iget v2, v4, Lxtj;->b:I

    .line 55
    .line 56
    or-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    iput v2, v4, Lxtj;->b:I

    .line 59
    .line 60
    iget p0, p0, Ljok;->F:I

    .line 61
    .line 62
    invoke-virtual {v3}, Laawz;->O()V

    .line 63
    .line 64
    .line 65
    iget-object v2, v3, Laawz;->b:Laaxe;

    .line 66
    .line 67
    check-cast v2, Lxtj;

    .line 68
    .line 69
    iget v4, v2, Lxtj;->b:I

    .line 70
    .line 71
    or-int/lit8 v4, v4, 0x20

    .line 72
    .line 73
    iput v4, v2, Lxtj;->b:I

    .line 74
    .line 75
    iput p0, v2, Lxtj;->g:I

    .line 76
    .line 77
    invoke-virtual {v3}, Laawz;->O()V

    .line 78
    .line 79
    .line 80
    iget-object p0, v3, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast p0, Lxtj;

    .line 83
    .line 84
    iget v2, p0, Lxtj;->b:I

    .line 85
    .line 86
    or-int/lit8 v2, v2, 0x4

    .line 87
    .line 88
    iput v2, p0, Lxtj;->b:I

    .line 89
    .line 90
    iput v0, p0, Lxtj;->d:I

    .line 91
    .line 92
    invoke-virtual {v3}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object p0, v3, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast p0, Lxtj;

    .line 98
    .line 99
    iget v0, p0, Lxtj;->b:I

    .line 100
    .line 101
    or-int/lit8 v0, v0, 0x8

    .line 102
    .line 103
    iput v0, p0, Lxtj;->b:I

    .line 104
    .line 105
    iput v1, p0, Lxtj;->e:I

    .line 106
    .line 107
    invoke-virtual {v3}, Laawz;->O()V

    .line 108
    .line 109
    .line 110
    iget-object p0, v3, Laawz;->b:Laaxe;

    .line 111
    .line 112
    check-cast p0, Lxtj;

    .line 113
    .line 114
    iget v0, p0, Lxtj;->b:I

    .line 115
    .line 116
    or-int/lit8 v0, v0, 0x10

    .line 117
    .line 118
    iput v0, p0, Lxtj;->b:I

    .line 119
    .line 120
    iput-wide p1, p0, Lxtj;->f:J

    .line 121
    .line 122
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    check-cast p0, Lxtj;

    .line 127
    .line 128
    return-object p0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    iput v1, p0, Ljok;->w:I

    .line 15
    .line 16
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iput-object v1, p0, Ljok;->s:Ljava/lang/String;

    .line 21
    .line 22
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 23
    .line 24
    iget-object v2, p0, Ljok;->n:Lwsi;

    .line 25
    .line 26
    sget-object v3, Ljow;->j:Ljow;

    .line 27
    .line 28
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 29
    .line 30
    invoke-virtual {v2, v4}, Lwsi;->a(Ljava/util/concurrent/TimeUnit;)J

    .line 31
    .line 32
    .line 33
    move-result-wide v4

    .line 34
    invoke-virtual {p0, v4, v5}, Ljok;->a(J)Lxtj;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    const/4 v4, 0x1

    .line 39
    new-array v5, v4, [Ljava/lang/Object;

    .line 40
    .line 41
    const/4 v6, 0x0

    .line 42
    aput-object v2, v5, v6

    .line 43
    .line 44
    invoke-interface {v1, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget-object v1, p0, Ljok;->u:Landroid/view/inputmethod/EditorInfo;

    .line 48
    .line 49
    invoke-static {v1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    const v2, 0x7fffffff

    .line 54
    .line 55
    .line 56
    const/4 v3, 0x0

    .line 57
    const/16 v5, -0x279d

    .line 58
    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    iget-object p0, p0, Ljok;->e:Lpnq;

    .line 62
    .line 63
    new-instance v1, Lqey;

    .line 64
    .line 65
    new-instance v7, Lqgp;

    .line 66
    .line 67
    invoke-direct {v7}, Lqgp;-><init>()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0}, Lpfx;->e()I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    invoke-virtual {v7, v0}, Lqgp;->c(I)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v7, v6}, Lqgp;->b(I)V

    .line 78
    .line 79
    .line 80
    iput-boolean v4, v7, Lqgp;->a:Z

    .line 81
    .line 82
    invoke-virtual {v7, p1}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v7}, Lqgp;->a()Lqgq;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    invoke-direct {v1, v5, v3, p1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 90
    .line 91
    .line 92
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 97
    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_0
    iget-boolean v0, p0, Ljok;->G:Z

    .line 101
    .line 102
    if-eqz v0, :cond_1

    .line 103
    .line 104
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    const-string v0, " "

    .line 109
    .line 110
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    :cond_1
    iget-object v0, p0, Ljok;->e:Lpnq;

    .line 115
    .line 116
    new-instance v1, Lqey;

    .line 117
    .line 118
    new-instance v7, Lqgp;

    .line 119
    .line 120
    invoke-direct {v7}, Lqgp;-><init>()V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v7, v6}, Lqgp;->c(I)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v7, v6}, Lqgp;->b(I)V

    .line 127
    .line 128
    .line 129
    iput-boolean v4, v7, Lqgp;->a:Z

    .line 130
    .line 131
    invoke-virtual {v7, p1}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v7}, Lqgp;->a()Lqgq;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    invoke-direct {v1, v5, v3, p1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    invoke-interface {v0, p1}, Lpnq;->O(Lojj;)V

    .line 146
    .line 147
    .line 148
    iput-boolean v4, p0, Ljok;->G:Z

    .line 149
    .line 150
    :cond_2
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljok;->p:Lj$/util/Optional;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ljok;->p:Lj$/util/Optional;

    .line 10
    .line 11
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-interface {v0}, Lcom/google/mlkit/vision/text/TextRecognizer;->close()V

    .line 16
    .line 17
    .line 18
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Ljok;->p:Lj$/util/Optional;

    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljok;->J:Lpmi;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpmi;->g()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ljok;->I:Lpgl;

    .line 7
    .line 8
    invoke-virtual {p0}, Lpgl;->j()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    iget v0, p0, Ljok;->w:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, -0x1

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    if-lt v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Ljok;->x:Lnyp;

    .line 9
    .line 10
    invoke-virtual {v0}, Lnyp;->z()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Ljok;->j:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 14
    .line 15
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->b()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Ljok;->n:Lwsi;

    .line 19
    .line 20
    invoke-virtual {v0}, Lwsi;->d()V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Ljok;->l:Landroid/widget/FrameLayout;

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 26
    .line 27
    .line 28
    const/16 v1, 0x8

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Ljok;->C:Landroid/view/View;

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Ljok;->d:Landroid/view/View;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Ljok;->g:Landroid/widget/TextView;

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 46
    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    iput-object v0, p0, Ljok;->r:Ljov;

    .line 50
    .line 51
    invoke-virtual {p0}, Ljok;->e()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    sget-object p0, Ljok;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const/16 v0, 0x275

    .line 64
    .line 65
    const-string v1, "OcrCaptureKeyboardPeer.java"

    .line 66
    .line 67
    const-string v2, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 68
    .line 69
    const-string v3, "restartCamera"

    .line 70
    .line 71
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const-string v0, "Wrong Ocr state."

    .line 78
    .line 79
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    :goto_0
    return-void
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

.method public final e()V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "cameraSelector"

    .line 4
    .line 5
    iget-object v2, v1, Ljok;->y:Lgzw;

    .line 6
    .line 7
    invoke-interface {v2}, Lgzw;->eJ()Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    if-eqz v3, :cond_9

    .line 12
    .line 13
    const/4 v3, 0x2

    .line 14
    iput v3, v1, Ljok;->w:I

    .line 15
    .line 16
    iget v4, v1, Ljok;->F:I

    .line 17
    .line 18
    const/4 v5, 0x1

    .line 19
    add-int/2addr v4, v5

    .line 20
    iput v4, v1, Ljok;->F:I

    .line 21
    .line 22
    iget-object v4, v1, Ljok;->i:Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;

    .line 23
    .line 24
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/search/ocr/GraphicOverlay;->b()V

    .line 25
    .line 26
    .line 27
    iget-object v4, v1, Ljok;->q:Layk;

    .line 28
    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    invoke-virtual {v4}, Layk;->c()V

    .line 32
    .line 33
    .line 34
    :cond_0
    iget-object v4, v1, Ljok;->H:Lpjq;

    .line 35
    .line 36
    invoke-virtual {v4}, Lpjq;->f()Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    const-string v7, "startCamera"

    .line 41
    .line 42
    const-string v8, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 43
    .line 44
    const-string v14, "OcrCaptureKeyboardPeer.java"

    .line 45
    .line 46
    if-nez v6, :cond_1

    .line 47
    .line 48
    sget-object v0, Ljok;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lxhd;

    .line 55
    .line 56
    const/16 v1, 0x196

    .line 57
    .line 58
    invoke-interface {v0, v8, v7, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lxhd;

    .line 63
    .line 64
    const-string v1, "Could not start camera because InputMethodService is null."

    .line 65
    .line 66
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    return-void

    .line 70
    :cond_1
    invoke-virtual {v4}, Lpjq;->g()V

    .line 71
    .line 72
    .line 73
    iget-object v4, v1, Ljok;->k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 74
    .line 75
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->getParent()Landroid/view/ViewParent;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    if-eqz v6, :cond_2

    .line 80
    .line 81
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->getParent()Landroid/view/ViewParent;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    invoke-interface {v4, v5}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 86
    .line 87
    .line 88
    :cond_2
    iget-object v4, v1, Ljok;->h:Landroid/widget/ImageButton;

    .line 89
    .line 90
    const/16 v6, 0x8

    .line 91
    .line 92
    invoke-virtual {v4, v6}, Landroid/widget/ImageButton;->sendAccessibilityEvent(I)V

    .line 93
    .line 94
    .line 95
    iget-object v4, v1, Ljok;->c:Landroidx/camera/view/PreviewView;

    .line 96
    .line 97
    invoke-virtual {v4, v3}, Landroidx/camera/view/PreviewView;->e(I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v4, v3}, Landroidx/camera/view/PreviewView;->i(I)V

    .line 101
    .line 102
    .line 103
    new-instance v3, Lamu;

    .line 104
    .line 105
    invoke-direct {v3}, Lamu;-><init>()V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v4}, Landroidx/camera/view/PreviewView;->getWidth()I

    .line 109
    .line 110
    .line 111
    move-result v6

    .line 112
    invoke-virtual {v4}, Landroidx/camera/view/PreviewView;->getHeight()I

    .line 113
    .line 114
    .line 115
    move-result v9

    .line 116
    invoke-static {v6, v9}, Ljava/lang/Math;->max(II)I

    .line 117
    .line 118
    .line 119
    move-result v10

    .line 120
    int-to-double v10, v10

    .line 121
    invoke-static {v6, v9}, Ljava/lang/Math;->min(II)I

    .line 122
    .line 123
    .line 124
    move-result v6

    .line 125
    int-to-double v12, v6

    .line 126
    div-double/2addr v10, v12

    .line 127
    const-wide v12, -0x40038e38e0000000L    # -1.7777777910232544

    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    add-double/2addr v12, v10

    .line 133
    const-wide v15, -0x400aaaaaa0000000L    # -1.3333333730697632

    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    add-double/2addr v10, v15

    .line 139
    invoke-static {v10, v11}, Ljava/lang/Math;->abs(D)D

    .line 140
    .line 141
    .line 142
    move-result-wide v9

    .line 143
    invoke-static {v12, v13}, Ljava/lang/Math;->abs(D)D

    .line 144
    .line 145
    .line 146
    move-result-wide v11

    .line 147
    cmpg-double v6, v9, v11

    .line 148
    .line 149
    if-gtz v6, :cond_3

    .line 150
    .line 151
    sget-object v6, Laxm;->a:Laxm;

    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_3
    sget-object v6, Laxm;->b:Laxm;

    .line 155
    .line 156
    :goto_0
    new-instance v9, Laxn;

    .line 157
    .line 158
    const/4 v10, 0x0

    .line 159
    invoke-direct {v9, v6, v10}, Laxn;-><init>(Laxm;Laxo;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v3, v9}, Lamu;->f(Laxn;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v3}, Lamu;->c()Lamx;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    invoke-static {}, Laus;->h()V

    .line 170
    .line 171
    .line 172
    iget-object v4, v4, Landroidx/camera/view/PreviewView;->j:Lamw;

    .line 173
    .line 174
    invoke-virtual {v3, v4}, Lamx;->a(Lamw;)V

    .line 175
    .line 176
    .line 177
    invoke-interface {v2}, Lgzw;->eJ()Z

    .line 178
    .line 179
    .line 180
    move-result v2

    .line 181
    if-eqz v2, :cond_8

    .line 182
    .line 183
    iget-object v2, v1, Ljok;->q:Layk;

    .line 184
    .line 185
    if-eqz v2, :cond_8

    .line 186
    .line 187
    const v2, 0x7f1402ad

    .line 188
    .line 189
    .line 190
    :try_start_0
    invoke-static {}, Lskm;->j()Z

    .line 191
    .line 192
    .line 193
    move-result v4

    .line 194
    if-nez v4, :cond_7

    .line 195
    .line 196
    iget-object v4, v1, Ljok;->q:Layk;

    .line 197
    .line 198
    sget-object v6, Laku;->b:Laku;

    .line 199
    .line 200
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    iget-object v4, v4, Layk;->b:Layg;

    .line 204
    .line 205
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    const-string v0, "CX:hasCamera"

    .line 209
    .line 210
    invoke-static {v0}, Lcii;->v(Ljava/lang/String;)V
    :try_end_0
    .catch Lakt; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1

    .line 211
    .line 212
    .line 213
    :try_start_1
    iget-object v0, v4, Layg;->d:Lala;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 214
    .line 215
    const/4 v9, 0x0

    .line 216
    if-eqz v0, :cond_4

    .line 217
    .line 218
    :try_start_2
    invoke-virtual {v4, v6}, Layg;->b(Laku;)Laku;

    .line 219
    .line 220
    .line 221
    move-result-object v4

    .line 222
    iget-object v0, v0, Lala;->c:Laqo;

    .line 223
    .line 224
    invoke-virtual {v0}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    invoke-virtual {v4, v0}, Laku;->a(Ljava/util/LinkedHashSet;)Laqf;
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 229
    .line 230
    .line 231
    move v0, v5

    .line 232
    goto :goto_1

    .line 233
    :catch_0
    :cond_4
    move v0, v9

    .line 234
    :goto_1
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 235
    .line 236
    .line 237
    if-eqz v0, :cond_7

    .line 238
    .line 239
    iget-object v0, v1, Ljok;->q:Layk;

    .line 240
    .line 241
    iget-object v4, v1, Ljok;->y:Lgzw;

    .line 242
    .line 243
    sget-object v6, Laku;->b:Laku;

    .line 244
    .line 245
    new-array v5, v5, [Lans;

    .line 246
    .line 247
    aput-object v3, v5, v9

    .line 248
    .line 249
    invoke-virtual {v0, v4, v6, v5}, Layk;->a(Lcdh;Laku;[Lans;)Lakj;
    :try_end_3
    .catch Lakt; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_1

    .line 250
    .line 251
    .line 252
    iget-object v0, v1, Ljok;->b:Landroid/content/Context;

    .line 253
    .line 254
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 255
    .line 256
    .line 257
    move-result-object v2

    .line 258
    const v3, 0x7f0c0009

    .line 259
    .line 260
    .line 261
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getInteger(I)I

    .line 262
    .line 263
    .line 264
    move-result v2

    .line 265
    iget-object v3, v1, Ljok;->e:Lpnq;

    .line 266
    .line 267
    iget-object v4, v1, Ljok;->c:Landroidx/camera/view/PreviewView;

    .line 268
    .line 269
    invoke-interface {v3}, Lpnq;->f()I

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    invoke-virtual {v4}, Landroidx/camera/view/PreviewView;->getWidth()I

    .line 274
    .line 275
    .line 276
    move-result v4

    .line 277
    if-le v4, v2, :cond_5

    .line 278
    .line 279
    invoke-static {v3}, Lpvr;->u(I)Z

    .line 280
    .line 281
    .line 282
    move-result v2

    .line 283
    if-eqz v2, :cond_6

    .line 284
    .line 285
    :cond_5
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    const v2, 0x7f070364

    .line 290
    .line 291
    .line 292
    invoke-virtual {v0, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 293
    .line 294
    .line 295
    move-result v0

    .line 296
    sget-object v2, Ljok;->a:Lxhg;

    .line 297
    .line 298
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 299
    .line 300
    .line 301
    move-result-object v2

    .line 302
    check-cast v2, Lxhd;

    .line 303
    .line 304
    const/16 v4, 0x247

    .line 305
    .line 306
    const-string v5, "OcrCaptureKeyboardPeer.java"

    .line 307
    .line 308
    const-string v6, "adjustInsertPanelPaddingIfNecessary"

    .line 309
    .line 310
    invoke-interface {v2, v8, v6, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    check-cast v2, Lxhd;

    .line 315
    .line 316
    const-string v4, "Insert panel padding changed to %d pixels, current keyboard mode: %d"

    .line 317
    .line 318
    invoke-interface {v2, v4, v0, v3}, Lxhd;->z(Ljava/lang/String;II)V

    .line 319
    .line 320
    .line 321
    iget-object v2, v1, Ljok;->C:Landroid/view/View;

    .line 322
    .line 323
    invoke-virtual {v2, v0, v9, v0, v9}, Landroid/view/View;->setPadding(IIII)V

    .line 324
    .line 325
    .line 326
    :cond_6
    iget-object v0, v1, Ljok;->f:Landroid/widget/TextView;

    .line 327
    .line 328
    invoke-virtual {v0, v9}, Landroid/widget/TextView;->setVisibility(I)V

    .line 329
    .line 330
    .line 331
    iget-object v0, v1, Ljok;->h:Landroid/widget/ImageButton;

    .line 332
    .line 333
    invoke-virtual {v0, v9}, Landroid/widget/ImageButton;->setVisibility(I)V

    .line 334
    .line 335
    .line 336
    new-instance v2, Ljoe;

    .line 337
    .line 338
    invoke-direct {v2, v1, v9}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 339
    .line 340
    .line 341
    invoke-virtual {v0, v2}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 342
    .line 343
    .line 344
    goto :goto_3

    .line 345
    :catchall_0
    move-exception v0

    .line 346
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 347
    .line 348
    .line 349
    throw v0

    .line 350
    :cond_7
    sget-object v0, Ljok;->a:Lxhg;

    .line 351
    .line 352
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 353
    .line 354
    .line 355
    move-result-object v0

    .line 356
    check-cast v0, Lxhd;

    .line 357
    .line 358
    const/16 v3, 0x1b7

    .line 359
    .line 360
    invoke-interface {v0, v8, v7, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    check-cast v0, Lxhd;

    .line 365
    .line 366
    const-string v3, "Camera is not available on this device."

    .line 367
    .line 368
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    iget-object v0, v1, Ljok;->b:Landroid/content/Context;

    .line 372
    .line 373
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object v3

    .line 377
    invoke-static {v0, v3}, Lkvl;->af(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {v1}, Ljok;->i()V
    :try_end_4
    .catch Lakt; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1

    .line 381
    .line 382
    .line 383
    goto :goto_3

    .line 384
    :catch_1
    move-exception v0

    .line 385
    goto :goto_2

    .line 386
    :catch_2
    move-exception v0

    .line 387
    :goto_2
    move-object v15, v0

    .line 388
    sget-object v0, Ljok;->a:Lxhg;

    .line 389
    .line 390
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object v9

    .line 394
    const-string v12, "startCamera"

    .line 395
    .line 396
    const/16 v13, 0x1c0

    .line 397
    .line 398
    const-string v10, "Failed to initialize or bind camera."

    .line 399
    .line 400
    const-string v11, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 401
    .line 402
    invoke-static/range {v9 .. v15}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 403
    .line 404
    .line 405
    iget-object v0, v1, Ljok;->b:Landroid/content/Context;

    .line 406
    .line 407
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object v2

    .line 411
    invoke-static {v0, v2}, Lkvl;->af(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {v1}, Ljok;->i()V

    .line 415
    .line 416
    .line 417
    goto :goto_3

    .line 418
    :cond_8
    sget-object v0, Ljok;->a:Lxhg;

    .line 419
    .line 420
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    check-cast v0, Lxhd;

    .line 425
    .line 426
    const/16 v1, 0x1c7

    .line 427
    .line 428
    invoke-interface {v0, v8, v7, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    check-cast v0, Lxhd;

    .line 433
    .line 434
    const-string v1, "keyboard is not activated."

    .line 435
    .line 436
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    :cond_9
    :goto_3
    return-void
.end method

.method public final f()V
    .locals 5

    .line 1
    sget-object v0, Ljok;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x108

    .line 10
    .line 11
    const-string v2, "OcrCaptureKeyboardPeer.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 14
    .line 15
    const-string v4, "startCameraWithPermission"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Camera permission granted."

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Ljow;->b:Ljow;

    .line 29
    .line 30
    const-wide/16 v1, 0x0

    .line 31
    .line 32
    invoke-virtual {p0, v1, v2}, Ljok;->a(J)Lxtj;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    const/4 v2, 0x1

    .line 37
    new-array v2, v2, [Ljava/lang/Object;

    .line 38
    .line 39
    const/4 v3, 0x0

    .line 40
    aput-object v1, v2, v3

    .line 41
    .line 42
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 43
    .line 44
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget-object v0, p0, Ljok;->b:Landroid/content/Context;

    .line 48
    .line 49
    new-instance v1, Ljno;

    .line 50
    .line 51
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Landroid/app/Application;

    .line 56
    .line 57
    invoke-direct {v1, v0}, Ljno;-><init>(Landroid/app/Application;)V

    .line 58
    .line 59
    .line 60
    iget-object v0, v1, Ljno;->b:Lcdr;

    .line 61
    .line 62
    if-nez v0, :cond_0

    .line 63
    .line 64
    new-instance v0, Lcdr;

    .line 65
    .line 66
    invoke-direct {v0}, Lcdo;-><init>()V

    .line 67
    .line 68
    .line 69
    iput-object v0, v1, Ljno;->b:Lcdr;

    .line 70
    .line 71
    invoke-virtual {v1}, Lccq;->a()Landroid/app/Application;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-static {v0}, Layk;->b(Landroid/content/Context;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    new-instance v2, Ljap;

    .line 80
    .line 81
    const/4 v3, 0x3

    .line 82
    invoke-direct {v2, v1, v3}, Ljap;-><init>(Ljno;I)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v1}, Lccq;->a()Landroid/app/Application;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    invoke-static {v3}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    invoke-static {v0, v2, v3}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 94
    .line 95
    .line 96
    :cond_0
    iget-object v0, v1, Ljno;->b:Lcdr;

    .line 97
    .line 98
    iget-object v1, p0, Ljok;->y:Lgzw;

    .line 99
    .line 100
    new-instance v2, Laui;

    .line 101
    .line 102
    const/4 v3, 0x2

    .line 103
    invoke-direct {v2, p0, v3}, Laui;-><init>(Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0, v1, v2}, Lcdo;->f(Lcdh;Lcds;)V

    .line 107
    .line 108
    .line 109
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget-object v0, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 2
    .line 3
    invoke-direct {p0}, Ljok;->l()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljok;->u:Landroid/view/inputmethod/EditorInfo;

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    iput-boolean p1, p0, Ljok;->t:Z

    .line 10
    .line 11
    instance-of p1, p2, Ljava/util/Map;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    check-cast p2, Ljava/util/Map;

    .line 16
    .line 17
    const-string p1, "activation_source"

    .line 18
    .line 19
    invoke-interface {p2, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lojw;

    .line 24
    .line 25
    iput-object p1, p0, Ljok;->E:Lojw;

    .line 26
    .line 27
    :cond_0
    iget-object p1, p0, Ljok;->D:Ljnq;

    .line 28
    .line 29
    invoke-interface {p1, p0}, Ljnq;->a(Ljok;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Ljok;->z:Landroid/view/View;

    .line 33
    .line 34
    new-instance p2, Ljoe;

    .line 35
    .line 36
    const/4 v0, 0x4

    .line 37
    invoke-direct {p2, p0, v0}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 41
    .line 42
    .line 43
    return-void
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

.method public final h()V
    .locals 6

    .line 1
    iget v0, p0, Ljok;->w:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    const-wide/16 v2, 0x0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    const/4 v4, 0x1

    .line 11
    if-eq v1, v4, :cond_1

    .line 12
    .line 13
    const/4 v5, 0x3

    .line 14
    if-eq v1, v5, :cond_0

    .line 15
    .line 16
    const/4 v5, 0x4

    .line 17
    if-ne v1, v5, :cond_2

    .line 18
    .line 19
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 20
    .line 21
    sget-object v5, Ljow;->i:Ljow;

    .line 22
    .line 23
    invoke-virtual {p0, v2, v3}, Ljok;->a(J)Lxtj;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    new-array v3, v4, [Ljava/lang/Object;

    .line 28
    .line 29
    aput-object v2, v3, v0

    .line 30
    .line 31
    invoke-interface {v1, v5, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 36
    .line 37
    sget-object v5, Ljow;->g:Ljow;

    .line 38
    .line 39
    invoke-virtual {p0, v2, v3}, Ljok;->a(J)Lxtj;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    new-array v3, v4, [Ljava/lang/Object;

    .line 44
    .line 45
    aput-object v2, v3, v0

    .line 46
    .line 47
    invoke-interface {v1, v5, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 52
    .line 53
    sget-object v5, Ljow;->c:Ljow;

    .line 54
    .line 55
    invoke-virtual {p0, v2, v3}, Ljok;->a(J)Lxtj;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    new-array v3, v4, [Ljava/lang/Object;

    .line 60
    .line 61
    aput-object v2, v3, v0

    .line 62
    .line 63
    invoke-interface {v1, v5, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    :cond_2
    :goto_0
    iget-object v1, p0, Ljok;->q:Layk;

    .line 67
    .line 68
    if-eqz v1, :cond_3

    .line 69
    .line 70
    invoke-virtual {v1}, Layk;->c()V

    .line 71
    .line 72
    .line 73
    :cond_3
    iget-object v1, p0, Ljok;->H:Lpjq;

    .line 74
    .line 75
    invoke-virtual {v1}, Lpjq;->h()V

    .line 76
    .line 77
    .line 78
    invoke-direct {p0}, Ljok;->l()V

    .line 79
    .line 80
    .line 81
    iput-boolean v0, p0, Ljok;->t:Z

    .line 82
    .line 83
    iget-object p0, p0, Ljok;->D:Ljnq;

    .line 84
    .line 85
    invoke-interface {p0}, Ljnq;->d()V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :cond_4
    const/4 p0, 0x0

    .line 90
    throw p0
.end method

.method public final i()V
    .locals 5

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    sget-object v1, Lqge;->b:Lqge;

    .line 4
    .line 5
    const/16 v2, -0x2785

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const v4, 0x7fffffff

    .line 9
    .line 10
    .line 11
    invoke-direct {v0, v2, v3, v1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget-object p0, p0, Ljok;->e:Lpnq;

    .line 19
    .line 20
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 21
    .line 22
    .line 23
    const-class v0, Lcom/google/android/apps/inputmethod/libs/search/ocr/IOcrEntryPointOpenableExtension;

    .line 24
    .line 25
    new-instance v1, Lqey;

    .line 26
    .line 27
    const/16 v2, -0x274a

    .line 28
    .line 29
    invoke-direct {v1, v2, v3, v0, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final j(Ljava/lang/String;)V
    .locals 5

    .line 1
    sget-object v0, Ljok;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x24f

    .line 10
    .line 11
    const-string v2, "OcrCaptureKeyboardPeer.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/search/ocr/OcrCaptureKeyboardPeer"

    .line 14
    .line 15
    const-string v4, "updateInsertPanel"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    sget-object v0, Ljow;->h:Ljow;

    .line 27
    .line 28
    iget-object v1, p0, Ljok;->n:Lwsi;

    .line 29
    .line 30
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 31
    .line 32
    invoke-virtual {v1, v2}, Lwsi;->a(Ljava/util/concurrent/TimeUnit;)J

    .line 33
    .line 34
    .line 35
    move-result-wide v1

    .line 36
    invoke-virtual {p0, v1, v2}, Ljok;->a(J)Lxtj;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const/4 v2, 0x1

    .line 41
    new-array v2, v2, [Ljava/lang/Object;

    .line 42
    .line 43
    const/4 v3, 0x0

    .line 44
    aput-object v1, v2, v3

    .line 45
    .line 46
    iget-object v1, p0, Ljok;->m:Lqhw;

    .line 47
    .line 48
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    const/4 v0, 0x5

    .line 52
    iput v0, p0, Ljok;->w:I

    .line 53
    .line 54
    iget-object v0, p0, Ljok;->g:Landroid/widget/TextView;

    .line 55
    .line 56
    const/16 v1, 0x8

    .line 57
    .line 58
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Ljok;->C:Landroid/view/View;

    .line 62
    .line 63
    invoke-virtual {v0, v3}, Landroid/view/View;->setVisibility(I)V

    .line 64
    .line 65
    .line 66
    iget-object v0, p0, Ljok;->B:Landroid/widget/TextView;

    .line 67
    .line 68
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 69
    .line 70
    .line 71
    new-instance v0, Ljdi;

    .line 72
    .line 73
    const/4 v2, 0x0

    .line 74
    invoke-direct {v0, p0, p1, v1, v2}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 75
    .line 76
    .line 77
    iget-object p0, p0, Ljok;->A:Landroid/view/View;

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 80
    .line 81
    .line 82
    return-void
.end method

.method public final synthetic m(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final n()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljok;->d()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic o()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
