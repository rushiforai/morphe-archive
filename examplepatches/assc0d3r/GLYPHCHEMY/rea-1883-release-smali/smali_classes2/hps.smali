.class public final Lhps;
.super Ljx;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final d:Ljava/util/List;

.field public e:Ljava/lang/String;

.field public f:Ljava/lang/String;

.field public final g:Lhpz;

.field private final h:Landroid/content/Context;

.field private i:Lhpr;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/JarvisItemAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhps;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lhpz;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhps;->d:Ljava/util/List;

    .line 10
    .line 11
    iput-object p1, p0, Lhps;->h:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lhps;->g:Lhpz;

    .line 14
    .line 15
    return-void
.end method

.method private final D(Lhpr;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhps;->B()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p1, v0}, Lhpr;->F(Z)V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lhps;->i:Lhpr;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final A(Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->toggle()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p2, v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    iget-object p0, p0, Lhps;->h:Landroid/content/Context;

    .line 17
    .line 18
    const/4 p1, -0x1

    .line 19
    const/4 p2, 0x0

    .line 20
    const-string v0, "thumb_up_toast"

    .line 21
    .line 22
    const v1, 0x7f1411df

    .line 23
    .line 24
    .line 25
    invoke-static {p0, v0, v1, p1, p2}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method public final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhps;->i:Lhpr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lhpr;->F(Z)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lhps;->i:Lhpr;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final C(Lhpr;Lhpq;)V
    .locals 10

    .line 1
    invoke-direct {p0, p1}, Lhps;->D(Lhpr;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lhps;->g:Lhpz;

    .line 5
    .line 6
    iget-object p1, p0, Lhpz;->c:Lhwf;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lhpz;->f:Lhpx;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lhpx;->c(Z)V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    invoke-interface {p1}, Lhwf;->F()Ljava/lang/CharSequence;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v2, 0x1

    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    move v1, v2

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    move v1, v0

    .line 27
    :goto_0
    iget-object v3, p2, Lhpq;->e:Ljava/lang/CharSequence;

    .line 28
    .line 29
    if-nez v3, :cond_2

    .line 30
    .line 31
    iget-object v3, p2, Lhpq;->c:Ljava/lang/String;

    .line 32
    .line 33
    :cond_2
    iget-object v4, p2, Lhpq;->a:Ljava/lang/String;

    .line 34
    .line 35
    iget v5, p2, Lhpq;->f:I

    .line 36
    .line 37
    iget-object v6, p2, Lhpq;->g:Lovu;

    .line 38
    .line 39
    invoke-interface {p1, v3, v4, v5, v6}, Lhwf;->U(Ljava/lang/CharSequence;Ljava/lang/String;ILovu;)V

    .line 40
    .line 41
    .line 42
    iget-object v3, p0, Lhpz;->n:Lj$/util/Optional;

    .line 43
    .line 44
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    if-ne v2, v6, :cond_3

    .line 49
    .line 50
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 55
    .line 56
    .line 57
    move-result-wide v6

    .line 58
    check-cast v3, Ljava/lang/Long;

    .line 59
    .line 60
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 61
    .line 62
    .line 63
    move-result-wide v8

    .line 64
    sub-long/2addr v6, v8

    .line 65
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-static {v3}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    :cond_3
    sget-object v6, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 74
    .line 75
    invoke-virtual {v3, v6}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    check-cast v3, Lj$/time/Duration;

    .line 80
    .line 81
    iget-object v6, p0, Lhpz;->l:Lqhw;

    .line 82
    .line 83
    sget-object v7, Lhxj;->l:Lhxj;

    .line 84
    .line 85
    iget-object v8, p0, Lhpz;->o:Lrco;

    .line 86
    .line 87
    invoke-static {v8}, Lrco;->w(Lrco;)Lxtw;

    .line 88
    .line 89
    .line 90
    move-result-object v8

    .line 91
    const/16 v9, 0x8

    .line 92
    .line 93
    new-array v9, v9, [Ljava/lang/Object;

    .line 94
    .line 95
    aput-object v8, v9, v0

    .line 96
    .line 97
    iget-object p2, p2, Lhpq;->c:Ljava/lang/String;

    .line 98
    .line 99
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    const/4 v5, 0x5

    .line 104
    aput-object v0, v9, v5

    .line 105
    .line 106
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    sget-object v1, Lxty;->h:Lxty;

    .line 111
    .line 112
    aput-object v1, v9, v2

    .line 113
    .line 114
    sget-object v1, Lovu;->e:Lovu;

    .line 115
    .line 116
    const/4 v5, 0x2

    .line 117
    aput-object v1, v9, v5

    .line 118
    .line 119
    const/4 v1, 0x3

    .line 120
    aput-object p2, v9, v1

    .line 121
    .line 122
    const/4 p2, 0x4

    .line 123
    aput-object v4, v9, p2

    .line 124
    .line 125
    const/4 p2, 0x6

    .line 126
    aput-object v0, v9, p2

    .line 127
    .line 128
    const/4 p2, 0x7

    .line 129
    aput-object v3, v9, p2

    .line 130
    .line 131
    invoke-interface {v6, v7, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    new-instance v0, Lhfo;

    .line 135
    .line 136
    const/16 v1, 0x11

    .line 137
    .line 138
    invoke-direct {v0, v1}, Lhfo;-><init>(I)V

    .line 139
    .line 140
    .line 141
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 142
    .line 143
    .line 144
    iget-object v0, p0, Lhpz;->j:Lhps;

    .line 145
    .line 146
    if-eqz v0, :cond_4

    .line 147
    .line 148
    invoke-virtual {v0}, Lhps;->gJ()I

    .line 149
    .line 150
    .line 151
    move-result v2

    .line 152
    :cond_4
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    iget-object v1, p0, Lhpz;->o:Lrco;

    .line 157
    .line 158
    invoke-static {v0, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    iget-object v1, p0, Lhpz;->b:Lj$/util/Optional;

    .line 163
    .line 164
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 165
    .line 166
    .line 167
    sget-object v2, Lnqi;->b:Lnqi;

    .line 168
    .line 169
    new-instance v3, Lhmm;

    .line 170
    .line 171
    const/4 v4, 0x0

    .line 172
    invoke-direct {v3, p1, v0, p2, v4}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    check-cast p1, Lj$/time/Duration;

    .line 180
    .line 181
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 182
    .line 183
    .line 184
    move-result-wide p1

    .line 185
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 186
    .line 187
    invoke-interface {v2, v3, p1, p2, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 188
    .line 189
    .line 190
    iget-object p0, p0, Lhpz;->m:Ljava/lang/Runnable;

    .line 191
    .line 192
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 193
    .line 194
    .line 195
    return-void
.end method

.method public final d(Landroid/view/ViewGroup;I)Lku;
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-static {p2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    const v0, 0x7f0e019b

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-virtual {p2, v0, p1, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    new-instance p2, Lhpr;

    .line 18
    .line 19
    invoke-direct {p2, p0, p1}, Lhpr;-><init>(Lhps;Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    return-object p2
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhps;->d:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final p(Lku;I)V
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v1, Lhps;->d:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    check-cast v4, Lhpq;

    .line 14
    .line 15
    if-eqz v4, :cond_1

    .line 16
    .line 17
    instance-of v5, v0, Lhpr;

    .line 18
    .line 19
    if-eqz v5, :cond_1

    .line 20
    .line 21
    check-cast v0, Lhpr;

    .line 22
    .line 23
    iget-object v6, v0, Lhpr;->t:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 24
    .line 25
    const/4 v7, 0x0

    .line 26
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 27
    .line 28
    .line 29
    iget-object v8, v0, Lhpr;->u:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 30
    .line 31
    invoke-virtual {v8, v7}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 32
    .line 33
    .line 34
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 35
    .line 36
    .line 37
    iget v5, v0, Lhpr;->v:I

    .line 38
    .line 39
    iget-object v9, v1, Lhps;->e:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v12, v4, Lhpq;->c:Ljava/lang/String;

    .line 42
    .line 43
    if-eqz v9, :cond_0

    .line 44
    .line 45
    iget-object v10, v1, Lhps;->g:Lhpz;

    .line 46
    .line 47
    iget-object v10, v10, Lhpz;->c:Lhwf;

    .line 48
    .line 49
    if-eqz v10, :cond_0

    .line 50
    .line 51
    invoke-interface {v10, v9, v12, v5}, Lhwf;->u(Ljava/lang/CharSequence;Ljava/lang/CharSequence;I)Landroid/text/Spannable;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    move-object v14, v5

    .line 56
    goto :goto_0

    .line 57
    :cond_0
    move-object v14, v12

    .line 58
    :goto_0
    iget-boolean v5, v4, Lhpq;->j:Z

    .line 59
    .line 60
    iget-object v9, v4, Lhpq;->i:Lhpp;

    .line 61
    .line 62
    iget-object v10, v4, Lhpq;->h:Lovr;

    .line 63
    .line 64
    iget-object v11, v4, Lhpq;->g:Lovu;

    .line 65
    .line 66
    iget v15, v4, Lhpq;->f:I

    .line 67
    .line 68
    iget-object v13, v4, Lhpq;->d:Lj$/util/Optional;

    .line 69
    .line 70
    move-object/from16 v16, v11

    .line 71
    .line 72
    iget-object v11, v4, Lhpq;->b:Lj$/time/Instant;

    .line 73
    .line 74
    iget-object v4, v4, Lhpq;->a:Ljava/lang/String;

    .line 75
    .line 76
    move/from16 v19, v5

    .line 77
    .line 78
    move-object/from16 v18, v9

    .line 79
    .line 80
    move-object/from16 v17, v10

    .line 81
    .line 82
    move-object v10, v4

    .line 83
    invoke-static/range {v10 .. v19}, Lfhf;->bQ(Ljava/lang/String;Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/CharSequence;ILovu;Lovr;Lhpp;Z)Lhpq;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    invoke-interface {v3, v2, v4}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    iget-object v2, v0, Lhpr;->s:Landroid/widget/TextView;

    .line 91
    .line 92
    iget-object v3, v4, Lhpq;->e:Ljava/lang/CharSequence;

    .line 93
    .line 94
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 95
    .line 96
    .line 97
    iget-object v9, v0, Lhpr;->a:Landroid/view/View;

    .line 98
    .line 99
    move-object v2, v0

    .line 100
    new-instance v0, Lfqt;

    .line 101
    .line 102
    move-object v3, v4

    .line 103
    const/16 v4, 0xa

    .line 104
    .line 105
    const/4 v5, 0x0

    .line 106
    invoke-direct/range {v0 .. v5}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 107
    .line 108
    .line 109
    move-object v10, v2

    .line 110
    invoke-virtual {v9, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 114
    .line 115
    .line 116
    iget-object v0, v1, Lhps;->h:Landroid/content/Context;

    .line 117
    .line 118
    const v2, 0x7f080602

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v2}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 122
    .line 123
    .line 124
    move-result-object v2

    .line 125
    invoke-virtual {v8, v2}, Lgz;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 126
    .line 127
    .line 128
    const v2, 0x7f1411dd

    .line 129
    .line 130
    .line 131
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-static {v8, v0}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 136
    .line 137
    .line 138
    iget-object v0, v1, Lhps;->g:Lhpz;

    .line 139
    .line 140
    iget-object v3, v0, Lhpz;->s:Lpqu;

    .line 141
    .line 142
    new-instance v0, Lfqt;

    .line 143
    .line 144
    const/16 v4, 0xb

    .line 145
    .line 146
    move-object v2, v8

    .line 147
    invoke-direct/range {v0 .. v5}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V

    .line 148
    .line 149
    .line 150
    move-object v7, v2

    .line 151
    invoke-virtual {v6, v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 152
    .line 153
    .line 154
    new-instance v0, Lfqt;

    .line 155
    .line 156
    const/16 v4, 0xc

    .line 157
    .line 158
    move-object/from16 v1, p0

    .line 159
    .line 160
    move-object v2, v6

    .line 161
    invoke-direct/range {v0 .. v5}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v7, v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 165
    .line 166
    .line 167
    iget-object v0, v1, Lhps;->f:Ljava/lang/String;

    .line 168
    .line 169
    invoke-virtual {v12, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    if-eqz v0, :cond_1

    .line 174
    .line 175
    invoke-direct {v1, v10}, Lhps;->D(Lhpr;)V

    .line 176
    .line 177
    .line 178
    :cond_1
    return-void
.end method

.method public final y()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhps;->d:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 8
    .line 9
    .line 10
    if-lez v1, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-virtual {p0, v0, v1}, Ljx;->gW(II)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final z(Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->toggle()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p2, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 13
    .line 14
    if-eqz p1, :cond_2

    .line 15
    .line 16
    sget-object p1, Lhwk;->e:Lomh;

    .line 17
    .line 18
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    iget-object p0, p0, Lhps;->h:Landroid/content/Context;

    .line 29
    .line 30
    if-eqz p1, :cond_1

    .line 31
    .line 32
    const-string p1, "com.google.android.inputmethod.latin.WRITING_HELPER"

    .line 33
    .line 34
    invoke-static {p0, v1, p1}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    const-string p2, "writing_helper_thumb_down"

    .line 39
    .line 40
    iput-object p2, p1, Llsl;->d:Ljava/lang/String;

    .line 41
    .line 42
    invoke-static {p0, p1}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    const/4 p1, -0x1

    .line 47
    const/4 p2, 0x0

    .line 48
    const-string v0, "thumb_up_toast"

    .line 49
    .line 50
    const v1, 0x7f1411df

    .line 51
    .line 52
    .line 53
    invoke-static {p0, v0, v1, p1, p2}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 54
    .line 55
    .line 56
    :cond_2
    :goto_0
    return-void
.end method
