.class public final Lghd;
.super Lpaf;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field static final a:Lghq;

.field public static final b:Lona;

.field public static final c:Lona;

.field private static final q:Lxhg;


# instance fields
.field private final A:Lgqi;

.field private final B:Lacjv;

.field public d:Lghl;

.field public final e:Landroid/content/Context;

.field public final f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field public g:Z

.field public h:I

.field public i:Lpgo;

.field public j:Lycb;

.field public k:Ljava/lang/Runnable;

.field public final l:Z

.field public m:Z

.field public final n:Lqzm;

.field public o:Z

.field private r:I

.field private s:Z

.field private t:Lghj;

.field private final u:Lghm;

.field private v:Lycb;

.field private final w:Lqhw;

.field private final x:Z

.field private y:Z

.field private final z:Lmrd;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/edittracker/EditTrackingController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lghd;->q:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lghq;->a:Lghq;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Laawz;->O()V

    .line 16
    .line 17
    .line 18
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 19
    .line 20
    check-cast v1, Lghq;

    .line 21
    .line 22
    iget v2, v1, Lghq;->b:I

    .line 23
    .line 24
    or-int/lit8 v2, v2, 0x4

    .line 25
    .line 26
    iput v2, v1, Lghq;->b:I

    .line 27
    .line 28
    const/16 v2, 0xc8

    .line 29
    .line 30
    iput v2, v1, Lghq;->e:I

    .line 31
    .line 32
    invoke-virtual {v0}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast v1, Lghq;

    .line 38
    .line 39
    iget v2, v1, Lghq;->b:I

    .line 40
    .line 41
    or-int/lit8 v2, v2, 0x1

    .line 42
    .line 43
    iput v2, v1, Lghq;->b:I

    .line 44
    .line 45
    const/4 v2, 0x3

    .line 46
    iput v2, v1, Lghq;->c:I

    .line 47
    .line 48
    invoke-virtual {v0}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v1, Lghq;

    .line 54
    .line 55
    iget v2, v1, Lghq;->b:I

    .line 56
    .line 57
    const/4 v3, 0x2

    .line 58
    or-int/2addr v2, v3

    .line 59
    iput v2, v1, Lghq;->b:I

    .line 60
    .line 61
    iput v3, v1, Lghq;->d:I

    .line 62
    .line 63
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Lghq;

    .line 68
    .line 69
    sput-object v0, Lghd;->a:Lghq;

    .line 70
    .line 71
    const-string v1, "track_stop_criteria_proofread"

    .line 72
    .line 73
    invoke-static {v1, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    sput-object v1, Lghd;->b:Lona;

    .line 78
    .line 79
    const-string v1, "track_stop_criteria_post_correction_v2"

    .line 80
    .line 81
    invoke-static {v1, v0}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    sput-object v0, Lghd;->c:Lona;

    .line 86
    .line 87
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpac;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lacjv;)V
    .locals 5

    .line 1
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {p2}, Lpac;->R()Lqhw;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-interface {p2}, Lpac;->dB()Lmrd;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-direct {p0, p2}, Lpaf;-><init>(Lpac;)V

    .line 14
    .line 15
    .line 16
    const/4 p2, 0x0

    .line 17
    iput p2, p0, Lghd;->r:I

    .line 18
    .line 19
    iput-boolean p2, p0, Lghd;->s:Z

    .line 20
    .line 21
    sget-object v3, Lybx;->a:Lycb;

    .line 22
    .line 23
    iput-object v3, p0, Lghd;->j:Lycb;

    .line 24
    .line 25
    new-instance v4, Lghm;

    .line 26
    .line 27
    invoke-direct {v4}, Lghm;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v4, p0, Lghd;->u:Lghm;

    .line 31
    .line 32
    iput-object v3, p0, Lghd;->v:Lycb;

    .line 33
    .line 34
    iput-object p1, p0, Lghd;->e:Landroid/content/Context;

    .line 35
    .line 36
    iput-object p3, p0, Lghd;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 37
    .line 38
    iput-object p4, p0, Lghd;->B:Lacjv;

    .line 39
    .line 40
    iget-boolean p1, p3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 41
    .line 42
    iput-boolean p1, p0, Lghd;->l:Z

    .line 43
    .line 44
    iput-object v0, p0, Lghd;->n:Lqzm;

    .line 45
    .line 46
    new-instance p1, Lgqi;

    .line 47
    .line 48
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 49
    .line 50
    .line 51
    iput-object p1, p0, Lghd;->A:Lgqi;

    .line 52
    .line 53
    iput-object v1, p0, Lghd;->w:Lqhw;

    .line 54
    .line 55
    iput-object v2, p0, Lghd;->z:Lmrd;

    .line 56
    .line 57
    iget-object p1, p3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 58
    .line 59
    const p3, 0x7f0b0301

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1, p3, p2}, Lqel;->d(IZ)Z

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    iput-boolean p1, p0, Lghd;->x:Z

    .line 67
    .line 68
    return-void
.end method

.method private static F(III)I
    .locals 0

    .line 1
    if-gtz p2, :cond_0

    .line 2
    .line 3
    add-int/2addr p0, p2

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    add-int/2addr p0, p1

    .line 6
    add-int/2addr p0, p2

    .line 7
    add-int/lit8 p0, p0, -0x1

    .line 8
    .line 9
    :goto_0
    return p0
.end method

.method private final S()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lghd;->i:Lpgo;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lghd;->d:Lghl;

    .line 12
    .line 13
    invoke-direct {p0, v1, v0}, Lghd;->U(Lghl;Lpgo;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lghd;->i:Lpgo;

    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method private final T()V
    .locals 1

    .line 1
    iget-object v0, p0, Lghd;->v:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lghd;->v:Lycb;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final U(Lghl;Lpgo;)V
    .locals 4

    .line 1
    iget v0, p1, Lghl;->a:I

    .line 2
    .line 3
    iget v1, p2, Lpgo;->e:I

    .line 4
    .line 5
    sub-int/2addr v0, v1

    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p2}, Lpgo;->e()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    sub-int/2addr v2, v0

    .line 16
    invoke-virtual {p1}, Lghl;->a()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    sub-int/2addr v2, v3

    .line 21
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    if-eqz v2, :cond_3

    .line 28
    .line 29
    move v0, v1

    .line 30
    :cond_0
    iget-object p2, p2, Lpgo;->b:Ljava/lang/CharSequence;

    .line 31
    .line 32
    invoke-interface {p2, v1, v0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    sub-int/2addr v3, v2

    .line 41
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-interface {p2, v3, v2}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    iget-object v3, p1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 54
    .line 55
    invoke-virtual {v3, v1, v0}, Landroid/text/SpannableStringBuilder;->insert(ILjava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3, p2}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 59
    .line 60
    .line 61
    if-lez v2, :cond_2

    .line 62
    .line 63
    iget-object p2, p1, Lghl;->b:Lghk;

    .line 64
    .line 65
    invoke-virtual {p2, v2}, Lghk;->c(I)V

    .line 66
    .line 67
    .line 68
    iget-object p2, p1, Lghl;->c:Lghk;

    .line 69
    .line 70
    invoke-virtual {p2, v2}, Lghk;->c(I)V

    .line 71
    .line 72
    .line 73
    iget-object p2, p1, Lghl;->d:Lghk;

    .line 74
    .line 75
    invoke-virtual {p2, v2}, Lghk;->c(I)V

    .line 76
    .line 77
    .line 78
    iget-object p2, p1, Lghl;->e:Ljava/util/ArrayList;

    .line 79
    .line 80
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    :goto_0
    if-ge v1, v0, :cond_1

    .line 85
    .line 86
    invoke-interface {p2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    check-cast v3, Lghj;

    .line 91
    .line 92
    iget-object v3, v3, Lghj;->a:Lghk;

    .line 93
    .line 94
    invoke-virtual {v3, v2}, Lghk;->c(I)V

    .line 95
    .line 96
    .line 97
    add-int/lit8 v1, v1, 0x1

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_1
    iget p2, p1, Lghl;->a:I

    .line 101
    .line 102
    sub-int/2addr p2, v2

    .line 103
    iput p2, p1, Lghl;->a:I

    .line 104
    .line 105
    :cond_2
    iget-object p2, p1, Lghl;->c:Lghk;

    .line 106
    .line 107
    iget v0, p2, Lghk;->a:I

    .line 108
    .line 109
    invoke-virtual {p1}, Lghl;->a()I

    .line 110
    .line 111
    .line 112
    move-result p1

    .line 113
    iget p2, p2, Lghk;->b:I

    .line 114
    .line 115
    sub-int/2addr p1, p2

    .line 116
    const/4 p2, 0x0

    .line 117
    invoke-super {p0, v0, p1, p2}, Lpaf;->t(IILjava/lang/CharSequence;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p0}, Lghd;->m()V

    .line 121
    .line 122
    .line 123
    :cond_3
    return-void
.end method

.method private static V(Lghl;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lghl;->b:Lghk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lghk;->e()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v0, 0x1

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    invoke-static {v0, p0}, Lghi;->d(ZZ)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-static {v0, v0}, Lghi;->d(ZZ)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-void
.end method

.method private static W(Lghl;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 2
    .line 3
    invoke-virtual {p0}, Lghl;->a()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const-class v1, Landroid/text/ParcelableSpan;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-virtual {v0, v2, p0, v1}, Landroid/text/SpannableStringBuilder;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, [Landroid/text/ParcelableSpan;

    .line 15
    .line 16
    if-eqz p0, :cond_1

    .line 17
    .line 18
    :goto_0
    array-length v1, p0

    .line 19
    if-ge v2, v1, :cond_1

    .line 20
    .line 21
    aget-object v1, p0, v2

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Landroid/text/SpannableStringBuilder;->getSpanFlags(Ljava/lang/Object;)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    and-int/lit16 v3, v3, 0x100

    .line 28
    .line 29
    if-eqz v3, :cond_0

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Landroid/text/SpannableStringBuilder;->removeSpan(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    return-void
.end method

.method private final X(Ljava/lang/CharSequence;)V
    .locals 10

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lghd;->z:Lmrd;

    .line 8
    .line 9
    invoke-interface {v0}, Lmrd;->t()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_3

    .line 14
    .line 15
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 16
    .line 17
    invoke-static {v0}, Lghd;->W(Lghl;)V

    .line 18
    .line 19
    .line 20
    iget-object v1, v0, Lghl;->b:Lghk;

    .line 21
    .line 22
    invoke-virtual {v1}, Lghk;->e()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_3

    .line 27
    .line 28
    iget-object v2, p0, Lghd;->t:Lghj;

    .line 29
    .line 30
    const/16 v3, 0x121

    .line 31
    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    new-instance p1, Landroid/text/style/UnderlineSpan;

    .line 35
    .line 36
    invoke-direct {p1}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 37
    .line 38
    .line 39
    iget-object v0, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 40
    .line 41
    iget-object p0, p0, Lghd;->t:Lghj;

    .line 42
    .line 43
    iget-object p0, p0, Lghj;->a:Lghk;

    .line 44
    .line 45
    iget v1, p0, Lghk;->a:I

    .line 46
    .line 47
    iget p0, p0, Lghk;->b:I

    .line 48
    .line 49
    invoke-virtual {v0, p1, v1, p0, v3}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 50
    .line 51
    .line 52
    goto :goto_2

    .line 53
    :cond_0
    instance-of p0, p1, Landroid/text/Spanned;

    .line 54
    .line 55
    const/4 v2, 0x0

    .line 56
    if-eqz p0, :cond_1

    .line 57
    .line 58
    move-object p0, p1

    .line 59
    check-cast p0, Landroid/text/Spanned;

    .line 60
    .line 61
    invoke-interface {p0}, Landroid/text/Spanned;->length()I

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    const-class v5, Landroid/text/ParcelableSpan;

    .line 66
    .line 67
    invoke-interface {p0, v2, v4, v5}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, [Landroid/text/ParcelableSpan;

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    const/4 p0, 0x0

    .line 75
    :goto_0
    if-eqz p0, :cond_2

    .line 76
    .line 77
    array-length v4, p0

    .line 78
    if-lez v4, :cond_2

    .line 79
    .line 80
    check-cast p1, Landroid/text/Spanned;

    .line 81
    .line 82
    :goto_1
    if-ge v2, v4, :cond_3

    .line 83
    .line 84
    aget-object v5, p0, v2

    .line 85
    .line 86
    iget-object v6, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 87
    .line 88
    iget v7, v1, Lghk;->a:I

    .line 89
    .line 90
    invoke-interface {p1, v5}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 91
    .line 92
    .line 93
    move-result v8

    .line 94
    add-int/2addr v7, v8

    .line 95
    iget v8, v1, Lghk;->a:I

    .line 96
    .line 97
    invoke-interface {p1, v5}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 98
    .line 99
    .line 100
    move-result v9

    .line 101
    add-int/2addr v8, v9

    .line 102
    invoke-virtual {v6, v5, v7, v8, v3}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 103
    .line 104
    .line 105
    add-int/lit8 v2, v2, 0x1

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_2
    iget-object p0, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 109
    .line 110
    new-instance p1, Landroid/text/style/UnderlineSpan;

    .line 111
    .line 112
    invoke-direct {p1}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 113
    .line 114
    .line 115
    iget v0, v1, Lghk;->a:I

    .line 116
    .line 117
    iget v1, v1, Lghk;->b:I

    .line 118
    .line 119
    invoke-virtual {p0, p1, v0, v1, v3}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 120
    .line 121
    .line 122
    :cond_3
    :goto_2
    return-void
.end method

.method private final Y()V
    .locals 5

    .line 1
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget v1, p0, Lghd;->r:I

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-lez v1, :cond_0

    .line 9
    .line 10
    move v1, v2

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v1, 0x0

    .line 13
    :goto_0
    if-nez v1, :cond_1

    .line 14
    .line 15
    invoke-super {p0}, Lpaf;->b()V

    .line 16
    .line 17
    .line 18
    :cond_1
    iget-object v3, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 19
    .line 20
    invoke-super {p0, v3, v2}, Lpaf;->u(Ljava/lang/CharSequence;I)V

    .line 21
    .line 22
    .line 23
    iget-object v0, v0, Lghl;->c:Lghk;

    .line 24
    .line 25
    invoke-virtual {v3}, Landroid/text/SpannableStringBuilder;->length()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    iget v3, v0, Lghk;->a:I

    .line 30
    .line 31
    if-ne v3, v2, :cond_2

    .line 32
    .line 33
    iget v4, v0, Lghk;->b:I

    .line 34
    .line 35
    if-eq v4, v2, :cond_3

    .line 36
    .line 37
    :cond_2
    iget v0, v0, Lghk;->b:I

    .line 38
    .line 39
    sub-int/2addr v0, v2

    .line 40
    sub-int/2addr v3, v2

    .line 41
    invoke-super {p0, v3, v0}, Lpaf;->n(II)V

    .line 42
    .line 43
    .line 44
    :cond_3
    if-nez v1, :cond_4

    .line 45
    .line 46
    invoke-super {p0}, Lpaf;->i()V

    .line 47
    .line 48
    .line 49
    :cond_4
    return-void
.end method

.method private static Z(Ljava/lang/CharSequence;II)Z
    .locals 1

    .line 1
    :goto_0
    if-ge p1, p2, :cond_1

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-static {v0}, Lrqg;->c(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_1

    .line 15
    :cond_0
    add-int/lit8 p1, p1, 0x1

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const/4 p0, 0x1

    .line 19
    :goto_1
    return p0
.end method

.method private final aa(II)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    if-ltz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Lghl;->a()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-le p2, v3, :cond_2

    .line 18
    .line 19
    :cond_0
    new-instance v3, Lghk;

    .line 20
    .line 21
    invoke-direct {v3, p1, p2}, Lghk;-><init>(II)V

    .line 22
    .line 23
    .line 24
    new-instance p1, Lghk;

    .line 25
    .line 26
    iget-object p2, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 27
    .line 28
    invoke-virtual {p2}, Landroid/text/SpannableStringBuilder;->length()I

    .line 29
    .line 30
    .line 31
    move-result p2

    .line 32
    invoke-direct {p1, v1, p2}, Lghk;-><init>(II)V

    .line 33
    .line 34
    .line 35
    invoke-static {v3, p1}, Lghk;->b(Lghk;Lghk;)Lghk;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    iget-object p2, v0, Lghl;->c:Lghk;

    .line 40
    .line 41
    iget v3, p2, Lghk;->a:I

    .line 42
    .line 43
    iget v4, p1, Lghk;->a:I

    .line 44
    .line 45
    sub-int/2addr v3, v4

    .line 46
    iget v4, p1, Lghk;->b:I

    .line 47
    .line 48
    iget p2, p2, Lghk;->b:I

    .line 49
    .line 50
    sub-int/2addr v4, p2

    .line 51
    iget-boolean p2, p0, Lghd;->s:Z

    .line 52
    .line 53
    if-eqz p2, :cond_1

    .line 54
    .line 55
    invoke-direct {p0}, Lghd;->Y()V

    .line 56
    .line 57
    .line 58
    iput-boolean v1, p0, Lghd;->s:Z

    .line 59
    .line 60
    :cond_1
    invoke-super {p0, v3, v4, v1}, Lpaf;->gq(III)Lpgo;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    iget-object v3, p0, Lghd;->u:Lghm;

    .line 65
    .line 66
    invoke-virtual {v3, v0, p2, p1}, Lghm;->d(Lghl;Lpgo;Lghk;)Z

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-eqz p1, :cond_3

    .line 71
    .line 72
    invoke-direct {p0, v0, p2}, Lghd;->U(Lghl;Lpgo;)V

    .line 73
    .line 74
    .line 75
    :cond_2
    move v1, v2

    .line 76
    :cond_3
    return v1
.end method

.method private final ab(Lghl;)Z
    .locals 1

    .line 1
    iget-object p1, p1, Lghl;->c:Lghk;

    .line 2
    .line 3
    iget v0, p1, Lghk;->a:I

    .line 4
    .line 5
    iget p1, p1, Lghk;->b:I

    .line 6
    .line 7
    invoke-direct {p0, v0, p1}, Lghd;->aa(II)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method private final ac(Lghl;IILjava/lang/CharSequence;)Z
    .locals 10

    .line 1
    iget-object p0, p0, Lghd;->u:Lghm;

    .line 2
    .line 3
    invoke-virtual {p0}, Lghm;->c()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-nez v0, :cond_9

    .line 10
    .line 11
    iget-object v0, p1, Lghl;->d:Lghk;

    .line 12
    .line 13
    iget v3, v0, Lghk;->a:I

    .line 14
    .line 15
    if-ge p2, v3, :cond_0

    .line 16
    .line 17
    if-gt p3, v3, :cond_1

    .line 18
    .line 19
    :cond_0
    iget v0, v0, Lghk;->b:I

    .line 20
    .line 21
    if-ge p2, v0, :cond_2

    .line 22
    .line 23
    if-le p3, v0, :cond_2

    .line 24
    .line 25
    :cond_1
    sget-object v0, Lghp;->a:Lghp;

    .line 26
    .line 27
    iput-object v0, p0, Lghm;->f:Lghp;

    .line 28
    .line 29
    goto/16 :goto_0

    .line 30
    .line 31
    :cond_2
    if-eq p2, p3, :cond_3

    .line 32
    .line 33
    if-lt p2, v3, :cond_3

    .line 34
    .line 35
    if-le p3, v0, :cond_9

    .line 36
    .line 37
    :cond_3
    if-ne p2, p3, :cond_4

    .line 38
    .line 39
    if-le p2, v3, :cond_4

    .line 40
    .line 41
    if-lt p3, v0, :cond_9

    .line 42
    .line 43
    :cond_4
    iget-object v0, p1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 44
    .line 45
    invoke-virtual {v0, p2, p3}, Landroid/text/SpannableStringBuilder;->subSequence(II)Ljava/lang/CharSequence;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-interface {p4}, Ljava/lang/CharSequence;->length()I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    if-nez v3, :cond_5

    .line 58
    .line 59
    if-eq p2, p3, :cond_9

    .line 60
    .line 61
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    invoke-virtual {v0, v2, v3}, Ljava/lang/String;->codePointCount(II)I

    .line 66
    .line 67
    .line 68
    move-result v3

    .line 69
    if-ne v3, v1, :cond_9

    .line 70
    .line 71
    invoke-virtual {v0, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    invoke-static {v0}, Lrqg;->c(I)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-nez v0, :cond_9

    .line 80
    .line 81
    invoke-virtual {p0, v2}, Lghm;->a(Z)V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_5
    invoke-interface {p4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    invoke-interface {p4}, Ljava/lang/CharSequence;->length()I

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    invoke-virtual {v3, v2, v4}, Ljava/lang/String;->codePointCount(II)I

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    if-ne v4, v1, :cond_7

    .line 98
    .line 99
    invoke-virtual {v3, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    invoke-static {v0}, Lrqg;->c(I)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_6

    .line 108
    .line 109
    iget v0, p0, Lghm;->c:I

    .line 110
    .line 111
    if-lez v0, :cond_9

    .line 112
    .line 113
    invoke-virtual {p0, v1}, Lghm;->b(I)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_6
    invoke-virtual {p0, v1}, Lghm;->a(Z)V

    .line 118
    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_7
    iget v4, p0, Lghm;->c:I

    .line 122
    .line 123
    if-lez v4, :cond_8

    .line 124
    .line 125
    invoke-static {v3}, Lnrp;->ar(Ljava/lang/String;)I

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    invoke-virtual {p0, v0}, Lghm;->b(I)V

    .line 130
    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_8
    invoke-static {v3}, Lnrp;->ar(Ljava/lang/String;)I

    .line 134
    .line 135
    .line 136
    move-result v3

    .line 137
    invoke-static {v0}, Lnrp;->ar(Ljava/lang/String;)I

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    sub-int/2addr v3, v0

    .line 142
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    invoke-virtual {p0, v0}, Lghm;->b(I)V

    .line 147
    .line 148
    .line 149
    :cond_9
    :goto_0
    invoke-virtual {p0}, Lghm;->c()Z

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-nez v0, :cond_11

    .line 154
    .line 155
    invoke-interface {p4}, Ljava/lang/CharSequence;->length()I

    .line 156
    .line 157
    .line 158
    invoke-interface {p4}, Ljava/lang/CharSequence;->length()I

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    sub-int/2addr v0, p3

    .line 163
    add-int/2addr v0, p2

    .line 164
    iget-object v3, p1, Lghl;->e:Ljava/util/ArrayList;

    .line 165
    .line 166
    invoke-virtual {v3}, Ljava/util/ArrayList;->listIterator()Ljava/util/ListIterator;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    new-instance v5, Ljava/lang/StringBuilder;

    .line 171
    .line 172
    iget-object v6, p1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 173
    .line 174
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 175
    .line 176
    .line 177
    invoke-interface {p4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v7

    .line 181
    invoke-virtual {v5, p2, p3, v7}, Ljava/lang/StringBuilder;->replace(IILjava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    :goto_1
    invoke-interface {v4}, Ljava/util/ListIterator;->hasNext()Z

    .line 185
    .line 186
    .line 187
    move-result v7

    .line 188
    if-eqz v7, :cond_f

    .line 189
    .line 190
    invoke-interface {v4}, Ljava/util/ListIterator;->next()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v7

    .line 194
    check-cast v7, Lghj;

    .line 195
    .line 196
    iget-object v7, v7, Lghj;->a:Lghk;

    .line 197
    .line 198
    iget v8, v7, Lghk;->b:I

    .line 199
    .line 200
    if-gt p2, v8, :cond_e

    .line 201
    .line 202
    if-ne p2, v8, :cond_a

    .line 203
    .line 204
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->length()I

    .line 205
    .line 206
    .line 207
    move-result v9

    .line 208
    if-eq v8, v9, :cond_e

    .line 209
    .line 210
    iget v8, v7, Lghk;->b:I

    .line 211
    .line 212
    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 213
    .line 214
    .line 215
    move-result v8

    .line 216
    invoke-static {v8}, Lrqg;->c(I)Z

    .line 217
    .line 218
    .line 219
    move-result v8

    .line 220
    if-nez v8, :cond_e

    .line 221
    .line 222
    :cond_a
    iget v8, v7, Lghk;->a:I

    .line 223
    .line 224
    if-ge p3, v8, :cond_b

    .line 225
    .line 226
    invoke-virtual {v7, v0}, Lghk;->c(I)V

    .line 227
    .line 228
    .line 229
    goto :goto_2

    .line 230
    :cond_b
    if-ne p3, v8, :cond_d

    .line 231
    .line 232
    add-int/2addr v8, v0

    .line 233
    if-eqz v8, :cond_c

    .line 234
    .line 235
    add-int/lit8 v8, v8, -0x1

    .line 236
    .line 237
    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->charAt(I)C

    .line 238
    .line 239
    .line 240
    move-result v8

    .line 241
    invoke-static {v8}, Lrqg;->c(I)Z

    .line 242
    .line 243
    .line 244
    move-result v8

    .line 245
    if-eqz v8, :cond_d

    .line 246
    .line 247
    :cond_c
    invoke-virtual {v7, v0}, Lghk;->c(I)V

    .line 248
    .line 249
    .line 250
    goto :goto_2

    .line 251
    :cond_d
    invoke-interface {v4}, Ljava/util/ListIterator;->remove()V

    .line 252
    .line 253
    .line 254
    const-class v8, Landroid/text/ParcelableSpan;

    .line 255
    .line 256
    invoke-virtual {p1, v7, v8}, Lghl;->b(Lghk;Ljava/lang/Class;)V

    .line 257
    .line 258
    .line 259
    :cond_e
    :goto_2
    goto :goto_1

    .line 260
    :cond_f
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 261
    .line 262
    .line 263
    move-result v3

    .line 264
    if-eqz v3, :cond_10

    .line 265
    .line 266
    invoke-virtual {p0}, Lghm;->c()Z

    .line 267
    .line 268
    .line 269
    move-result p1

    .line 270
    if-nez p1, :cond_11

    .line 271
    .line 272
    sget-object p1, Lghp;->h:Lghp;

    .line 273
    .line 274
    iput-object p1, p0, Lghm;->f:Lghp;

    .line 275
    .line 276
    goto :goto_3

    .line 277
    :cond_10
    invoke-virtual {v6, p2, p3, p4}, Landroid/text/SpannableStringBuilder;->replace(IILjava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 278
    .line 279
    .line 280
    iget-object p1, p1, Lghl;->d:Lghk;

    .line 281
    .line 282
    iget p3, p1, Lghk;->b:I

    .line 283
    .line 284
    if-ge p2, p3, :cond_11

    .line 285
    .line 286
    add-int/2addr p3, v0

    .line 287
    iput p3, p1, Lghk;->b:I

    .line 288
    .line 289
    :cond_11
    :goto_3
    invoke-virtual {p0}, Lghm;->c()Z

    .line 290
    .line 291
    .line 292
    move-result p0

    .line 293
    if-eqz p0, :cond_12

    .line 294
    .line 295
    move v1, v2

    .line 296
    :cond_12
    return v1
.end method

.method private final ad(Ljava/lang/CharSequence;I)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 9
    .line 10
    iget-object v2, v0, Lghl;->b:Lghk;

    .line 11
    .line 12
    invoke-virtual {v2}, Lghk;->e()Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    invoke-direct {p0}, Lghd;->S()V

    .line 17
    .line 18
    .line 19
    invoke-direct {p0, v0}, Lghd;->ab(Lghl;)Z

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-nez v4, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0}, Lghd;->q()V

    .line 26
    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_0
    if-nez v3, :cond_1

    .line 30
    .line 31
    move-object v3, v2

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget-object v3, v0, Lghl;->c:Lghk;

    .line 34
    .line 35
    :goto_0
    iget v4, v3, Lghk;->a:I

    .line 36
    .line 37
    iget v3, v3, Lghk;->b:I

    .line 38
    .line 39
    invoke-direct {p0, v0, v4, v3, p1}, Lghd;->ac(Lghl;IILjava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_2

    .line 44
    .line 45
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    invoke-static {v4, p1, p2}, Lghd;->F(III)I

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    iget-object p2, v0, Lghl;->c:Lghk;

    .line 54
    .line 55
    invoke-virtual {p2, p1, p1}, Lghk;->d(II)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, p1, p1}, Lghk;->d(II)V

    .line 59
    .line 60
    .line 61
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 62
    .line 63
    .line 64
    const/4 p1, 0x1

    .line 65
    invoke-virtual {p0, p1, v1}, Lghd;->y(ZZ)V

    .line 66
    .line 67
    .line 68
    invoke-static {v0}, Lghd;->W(Lghl;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p0}, Lghd;->m()V

    .line 72
    .line 73
    .line 74
    move v1, p1

    .line 75
    goto :goto_1

    .line 76
    :cond_2
    invoke-virtual {p0}, Lghd;->q()V

    .line 77
    .line 78
    .line 79
    :cond_3
    :goto_1
    return v1
.end method

.method private final ae(IILjava/lang/CharSequence;)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 9
    .line 10
    invoke-direct {p0}, Lghd;->S()V

    .line 11
    .line 12
    .line 13
    iget-object v2, v0, Lghl;->c:Lghk;

    .line 14
    .line 15
    iget v3, v2, Lghk;->a:I

    .line 16
    .line 17
    sub-int/2addr v3, p1

    .line 18
    iget v4, v2, Lghk;->b:I

    .line 19
    .line 20
    add-int/2addr v4, p2

    .line 21
    invoke-direct {p0, v3, v4}, Lghd;->aa(II)Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Lghd;->q()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget v3, v2, Lghk;->a:I

    .line 32
    .line 33
    sub-int/2addr v3, p1

    .line 34
    iget p1, v2, Lghk;->b:I

    .line 35
    .line 36
    add-int/2addr p1, p2

    .line 37
    invoke-direct {p0, v0, v3, p1, p3}, Lghd;->ac(Lghl;IILjava/lang/CharSequence;)Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-eqz p1, :cond_1

    .line 42
    .line 43
    invoke-interface {p3}, Ljava/lang/CharSequence;->length()I

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    add-int/2addr v3, p1

    .line 48
    invoke-virtual {v2, v3, v3}, Lghk;->d(II)V

    .line 49
    .line 50
    .line 51
    iget-object p1, v0, Lghl;->b:Lghk;

    .line 52
    .line 53
    invoke-virtual {p1, v3, v3}, Lghk;->d(II)V

    .line 54
    .line 55
    .line 56
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 57
    .line 58
    .line 59
    const/4 p1, 0x1

    .line 60
    invoke-virtual {p0, p1, v1}, Lghd;->y(ZZ)V

    .line 61
    .line 62
    .line 63
    invoke-static {v0}, Lghd;->W(Lghl;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0}, Lghd;->m()V

    .line 67
    .line 68
    .line 69
    move v1, p1

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    invoke-virtual {p0}, Lghd;->q()V

    .line 72
    .line 73
    .line 74
    :cond_2
    :goto_0
    return v1
.end method

.method private final af(Ljava/lang/CharSequence;I)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 9
    .line 10
    invoke-direct {p0}, Lghd;->S()V

    .line 11
    .line 12
    .line 13
    invoke-direct {p0, v0}, Lghd;->ab(Lghl;)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lghd;->q()V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_0
    iget-object v2, v0, Lghl;->b:Lghk;

    .line 24
    .line 25
    invoke-virtual {v2}, Lghk;->e()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-nez v3, :cond_1

    .line 30
    .line 31
    move-object v3, v2

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget-object v3, v0, Lghl;->c:Lghk;

    .line 34
    .line 35
    :goto_0
    iget v4, v3, Lghk;->a:I

    .line 36
    .line 37
    iget v3, v3, Lghk;->b:I

    .line 38
    .line 39
    invoke-direct {p0, v0, v4, v3, p1}, Lghd;->ac(Lghl;IILjava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_2

    .line 44
    .line 45
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    invoke-static {v4, v3, p2}, Lghd;->F(III)I

    .line 50
    .line 51
    .line 52
    move-result p2

    .line 53
    iget-object v3, v0, Lghl;->c:Lghk;

    .line 54
    .line 55
    invoke-virtual {v3, p2, p2}, Lghk;->d(II)V

    .line 56
    .line 57
    .line 58
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 59
    .line 60
    .line 61
    move-result p2

    .line 62
    add-int/2addr p2, v4

    .line 63
    invoke-virtual {v2, v4, p2}, Lghk;->d(II)V

    .line 64
    .line 65
    .line 66
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 67
    .line 68
    .line 69
    const/4 p2, 0x1

    .line 70
    invoke-virtual {p0, p2, v1}, Lghd;->y(ZZ)V

    .line 71
    .line 72
    .line 73
    invoke-direct {p0, p1}, Lghd;->X(Ljava/lang/CharSequence;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0}, Lghd;->m()V

    .line 77
    .line 78
    .line 79
    move v1, p2

    .line 80
    goto :goto_1

    .line 81
    :cond_2
    invoke-virtual {p0}, Lghd;->q()V

    .line 82
    .line 83
    .line 84
    :cond_3
    :goto_1
    return v1
.end method


# virtual methods
.method public final A(Lpgc;IILjava/lang/CharSequence;)Z
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v5, p4

    .line 8
    .line 9
    invoke-direct {v0}, Lghd;->T()V

    .line 10
    .line 11
    .line 12
    iget-boolean v3, v0, Lghd;->m:Z

    .line 13
    .line 14
    const/4 v9, 0x0

    .line 15
    if-eqz v3, :cond_16

    .line 16
    .line 17
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-nez v3, :cond_16

    .line 22
    .line 23
    instance-of v3, v5, Landroid/text/Spanned;

    .line 24
    .line 25
    if-eqz v3, :cond_16

    .line 26
    .line 27
    invoke-super/range {p0 .. p1}, Lpaf;->P(Lpgc;)Lpfg;

    .line 28
    .line 29
    .line 30
    move-result-object v10

    .line 31
    if-eqz v10, :cond_16

    .line 32
    .line 33
    const-string v3, "user_history_update_instruction"

    .line 34
    .line 35
    const-class v4, Lqhg;

    .line 36
    .line 37
    move-object/from16 v6, p1

    .line 38
    .line 39
    invoke-virtual {v6, v3, v4}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    move-object v11, v3

    .line 44
    check-cast v11, Lqhg;

    .line 45
    .line 46
    if-eqz v11, :cond_16

    .line 47
    .line 48
    move-object v12, v5

    .line 49
    check-cast v12, Landroid/text/Spanned;

    .line 50
    .line 51
    invoke-interface {v12}, Landroid/text/Spanned;->length()I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    const-class v4, Lqhf;

    .line 56
    .line 57
    invoke-interface {v12, v9, v3, v4}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    move-object v13, v3

    .line 62
    check-cast v13, [Lqhf;

    .line 63
    .line 64
    if-eqz v13, :cond_16

    .line 65
    .line 66
    array-length v14, v13

    .line 67
    if-eqz v14, :cond_16

    .line 68
    .line 69
    invoke-super {v0, v1, v2, v9}, Lpaf;->gq(III)Lpgo;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    iget v4, v3, Lpgo;->e:I

    .line 74
    .line 75
    if-ltz v4, :cond_15

    .line 76
    .line 77
    iget v3, v3, Lpgo;->c:I

    .line 78
    .line 79
    add-int/2addr v4, v3

    .line 80
    sub-int/2addr v4, v1

    .line 81
    new-instance v3, Lghl;

    .line 82
    .line 83
    new-instance v6, Lghk;

    .line 84
    .line 85
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    invoke-direct {v6, v7, v8}, Lghk;-><init>(II)V

    .line 94
    .line 95
    .line 96
    new-instance v7, Lghk;

    .line 97
    .line 98
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 99
    .line 100
    .line 101
    move-result v8

    .line 102
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 103
    .line 104
    .line 105
    move-result v15

    .line 106
    invoke-direct {v7, v8, v15}, Lghk;-><init>(II)V

    .line 107
    .line 108
    .line 109
    new-instance v8, Lghk;

    .line 110
    .line 111
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 112
    .line 113
    .line 114
    move-result v15

    .line 115
    invoke-direct {v8, v9, v15}, Lghk;-><init>(II)V

    .line 116
    .line 117
    .line 118
    invoke-direct/range {v3 .. v8}, Lghl;-><init>(ILjava/lang/CharSequence;Lghk;Lghk;Lghk;)V

    .line 119
    .line 120
    .line 121
    move v4, v9

    .line 122
    move v6, v4

    .line 123
    :goto_0
    if-ge v4, v14, :cond_6

    .line 124
    .line 125
    aget-object v15, v13, v4

    .line 126
    .line 127
    const/16 p1, 0x1

    .line 128
    .line 129
    invoke-interface {v12, v15}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 130
    .line 131
    .line 132
    move-result v8

    .line 133
    invoke-interface {v12, v15}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 134
    .line 135
    .line 136
    move-result v9

    .line 137
    invoke-interface {v5, v8, v9}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 138
    .line 139
    .line 140
    move-result-object v7

    .line 141
    move/from16 v18, v4

    .line 142
    .line 143
    iget-object v4, v15, Lqhf;->a:Ljava/lang/CharSequence;

    .line 144
    .line 145
    iget v15, v15, Lqhf;->b:I

    .line 146
    .line 147
    const/4 v5, 0x2

    .line 148
    if-ne v15, v5, :cond_3

    .line 149
    .line 150
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    .line 155
    .line 156
    .line 157
    move-result v15

    .line 158
    move-object/from16 v19, v13

    .line 159
    .line 160
    const/4 v13, 0x0

    .line 161
    const/16 v17, 0x0

    .line 162
    .line 163
    :goto_1
    if-ge v13, v5, :cond_0

    .line 164
    .line 165
    if-ge v13, v15, :cond_0

    .line 166
    .line 167
    move/from16 v20, v5

    .line 168
    .line 169
    invoke-interface {v4, v13}, Ljava/lang/CharSequence;->charAt(I)C

    .line 170
    .line 171
    .line 172
    move-result v5

    .line 173
    move/from16 v21, v14

    .line 174
    .line 175
    invoke-interface {v7, v13}, Ljava/lang/CharSequence;->charAt(I)C

    .line 176
    .line 177
    .line 178
    move-result v14

    .line 179
    if-ne v5, v14, :cond_1

    .line 180
    .line 181
    add-int/lit8 v17, v17, 0x1

    .line 182
    .line 183
    add-int/lit8 v13, v13, 0x1

    .line 184
    .line 185
    move/from16 v5, v20

    .line 186
    .line 187
    move/from16 v14, v21

    .line 188
    .line 189
    goto :goto_1

    .line 190
    :cond_0
    move/from16 v20, v5

    .line 191
    .line 192
    move/from16 v21, v14

    .line 193
    .line 194
    :cond_1
    sub-int v5, v20, v17

    .line 195
    .line 196
    sub-int v15, v15, v17

    .line 197
    .line 198
    move/from16 v13, p1

    .line 199
    .line 200
    const/4 v14, 0x0

    .line 201
    :goto_2
    if-gt v13, v5, :cond_2

    .line 202
    .line 203
    if-gt v13, v15, :cond_2

    .line 204
    .line 205
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 206
    .line 207
    .line 208
    move-result v20

    .line 209
    move/from16 v22, v5

    .line 210
    .line 211
    sub-int v5, v20, v13

    .line 212
    .line 213
    invoke-interface {v4, v5}, Ljava/lang/CharSequence;->charAt(I)C

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    .line 218
    .line 219
    .line 220
    move-result v20

    .line 221
    move/from16 v23, v13

    .line 222
    .line 223
    sub-int v13, v20, v23

    .line 224
    .line 225
    invoke-interface {v7, v13}, Ljava/lang/CharSequence;->charAt(I)C

    .line 226
    .line 227
    .line 228
    move-result v13

    .line 229
    if-ne v5, v13, :cond_2

    .line 230
    .line 231
    add-int/lit8 v14, v14, 0x1

    .line 232
    .line 233
    add-int/lit8 v13, v23, 0x1

    .line 234
    .line 235
    move/from16 v5, v22

    .line 236
    .line 237
    goto :goto_2

    .line 238
    :cond_2
    move/from16 v5, v17

    .line 239
    .line 240
    goto :goto_3

    .line 241
    :cond_3
    move-object/from16 v19, v13

    .line 242
    .line 243
    move/from16 v21, v14

    .line 244
    .line 245
    const/4 v5, 0x0

    .line 246
    const/4 v14, 0x0

    .line 247
    :goto_3
    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    .line 248
    .line 249
    .line 250
    move-result v13

    .line 251
    sub-int/2addr v13, v14

    .line 252
    invoke-static {v7, v5, v13}, Lghd;->Z(Ljava/lang/CharSequence;II)Z

    .line 253
    .line 254
    .line 255
    move-result v7

    .line 256
    if-eqz v7, :cond_4

    .line 257
    .line 258
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 259
    .line 260
    .line 261
    move-result v7

    .line 262
    sub-int/2addr v7, v14

    .line 263
    invoke-static {v4, v5, v7}, Lghd;->Z(Ljava/lang/CharSequence;II)Z

    .line 264
    .line 265
    .line 266
    move-result v5

    .line 267
    if-nez v5, :cond_5

    .line 268
    .line 269
    :cond_4
    new-instance v5, Lghj;

    .line 270
    .line 271
    invoke-interface {v4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v4

    .line 275
    add-int/lit8 v7, v6, 0x1

    .line 276
    .line 277
    invoke-direct {v5, v8, v9, v4, v6}, Lghj;-><init>(IILjava/lang/String;I)V

    .line 278
    .line 279
    .line 280
    iget-object v4, v3, Lghl;->e:Ljava/util/ArrayList;

    .line 281
    .line 282
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    iget-object v4, v3, Lghl;->f:Ljava/util/HashSet;

    .line 286
    .line 287
    iget v5, v5, Lghj;->c:I

    .line 288
    .line 289
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 290
    .line 291
    .line 292
    move-result-object v5

    .line 293
    invoke-virtual {v4, v5}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 294
    .line 295
    .line 296
    iget v4, v3, Lghl;->h:I

    .line 297
    .line 298
    add-int/lit8 v4, v4, 0x1

    .line 299
    .line 300
    iput v4, v3, Lghl;->h:I

    .line 301
    .line 302
    move v6, v7

    .line 303
    :cond_5
    add-int/lit8 v4, v18, 0x1

    .line 304
    .line 305
    move-object/from16 v5, p4

    .line 306
    .line 307
    move-object/from16 v13, v19

    .line 308
    .line 309
    move/from16 v14, v21

    .line 310
    .line 311
    goto/16 :goto_0

    .line 312
    .line 313
    :cond_6
    const/16 p1, 0x1

    .line 314
    .line 315
    invoke-virtual {v0}, Lghd;->B()Z

    .line 316
    .line 317
    .line 318
    move-result v4

    .line 319
    if-eqz v4, :cond_7

    .line 320
    .line 321
    invoke-virtual {v0}, Lghd;->w()V

    .line 322
    .line 323
    .line 324
    :cond_7
    iget-object v4, v3, Lghl;->e:Ljava/util/ArrayList;

    .line 325
    .line 326
    invoke-virtual {v4}, Ljava/util/ArrayList;->isEmpty()Z

    .line 327
    .line 328
    .line 329
    move-result v5

    .line 330
    if-eqz v5, :cond_8

    .line 331
    .line 332
    invoke-interface {v10}, Lpfg;->n()V

    .line 333
    .line 334
    .line 335
    invoke-interface {v10, v1, v2}, Lpfg;->G(II)Z

    .line 336
    .line 337
    .line 338
    invoke-interface/range {p4 .. p4}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    invoke-interface {v10, v0}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 343
    .line 344
    .line 345
    invoke-interface {v10}, Lpfg;->u()V

    .line 346
    .line 347
    .line 348
    move/from16 v9, p1

    .line 349
    .line 350
    return v9

    .line 351
    :cond_8
    invoke-static {v3}, Lghd;->V(Lghl;)V

    .line 352
    .line 353
    .line 354
    iput-object v3, v0, Lghd;->d:Lghl;

    .line 355
    .line 356
    invoke-virtual {v0}, Lghd;->B()Z

    .line 357
    .line 358
    .line 359
    move-result v5

    .line 360
    const/16 v7, 0x8

    .line 361
    .line 362
    if-eqz v5, :cond_a

    .line 363
    .line 364
    iget-object v5, v0, Lghd;->d:Lghl;

    .line 365
    .line 366
    iget v8, v0, Lghd;->h:I

    .line 367
    .line 368
    iget-object v9, v5, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 369
    .line 370
    invoke-virtual {v9}, Landroid/text/SpannableStringBuilder;->clearSpans()V

    .line 371
    .line 372
    .line 373
    iget v13, v11, Lqhg;->c:I

    .line 374
    .line 375
    if-ne v13, v7, :cond_9

    .line 376
    .line 377
    invoke-interface {v12}, Landroid/text/Spanned;->length()I

    .line 378
    .line 379
    .line 380
    move-result v13

    .line 381
    const-class v14, Landroid/text/ParcelableSpan;

    .line 382
    .line 383
    const/4 v15, 0x0

    .line 384
    invoke-interface {v12, v15, v13, v14}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object v13

    .line 388
    check-cast v13, [Landroid/text/ParcelableSpan;

    .line 389
    .line 390
    if-eqz v13, :cond_9

    .line 391
    .line 392
    array-length v14, v13

    .line 393
    if-lez v14, :cond_9

    .line 394
    .line 395
    const/4 v5, 0x0

    .line 396
    :goto_4
    if-ge v5, v14, :cond_a

    .line 397
    .line 398
    aget-object v8, v13, v5

    .line 399
    .line 400
    invoke-interface {v12, v8}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 401
    .line 402
    .line 403
    move-result v15

    .line 404
    invoke-interface {v12, v8}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 405
    .line 406
    .line 407
    move-result v7

    .line 408
    invoke-interface {v12, v8}, Landroid/text/Spanned;->getSpanFlags(Ljava/lang/Object;)I

    .line 409
    .line 410
    .line 411
    move-result v6

    .line 412
    invoke-virtual {v9, v8, v15, v7, v6}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 413
    .line 414
    .line 415
    add-int/lit8 v5, v5, 0x1

    .line 416
    .line 417
    goto :goto_4

    .line 418
    :cond_9
    iget-object v5, v5, Lghl;->e:Ljava/util/ArrayList;

    .line 419
    .line 420
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 421
    .line 422
    .line 423
    move-result v6

    .line 424
    const/4 v7, 0x0

    .line 425
    :goto_5
    if-ge v7, v6, :cond_a

    .line 426
    .line 427
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object v12

    .line 431
    check-cast v12, Lghj;

    .line 432
    .line 433
    new-instance v13, Landroid/text/style/BackgroundColorSpan;

    .line 434
    .line 435
    invoke-direct {v13, v8}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 436
    .line 437
    .line 438
    iget-object v12, v12, Lghj;->a:Lghk;

    .line 439
    .line 440
    iget v14, v12, Lghk;->a:I

    .line 441
    .line 442
    iget v12, v12, Lghk;->b:I

    .line 443
    .line 444
    const/16 v15, 0x21

    .line 445
    .line 446
    invoke-virtual {v9, v13, v14, v12, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 447
    .line 448
    .line 449
    add-int/lit8 v7, v7, 0x1

    .line 450
    .line 451
    goto :goto_5

    .line 452
    :cond_a
    invoke-interface {v10}, Lpfg;->n()V

    .line 453
    .line 454
    .line 455
    invoke-interface {v10, v1, v2}, Lpfg;->G(II)Z

    .line 456
    .line 457
    .line 458
    iget v1, v11, Lqhg;->c:I

    .line 459
    .line 460
    const/16 v2, 0x8

    .line 461
    .line 462
    if-ne v1, v2, :cond_b

    .line 463
    .line 464
    move/from16 v2, p1

    .line 465
    .line 466
    move v5, v2

    .line 467
    goto :goto_6

    .line 468
    :cond_b
    move/from16 v5, p1

    .line 469
    .line 470
    const/4 v2, 0x0

    .line 471
    :goto_6
    if-eq v1, v5, :cond_c

    .line 472
    .line 473
    if-nez v2, :cond_c

    .line 474
    .line 475
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 476
    .line 477
    .line 478
    move-result-object v5

    .line 479
    new-instance v6, Lfoh;

    .line 480
    .line 481
    const/16 v7, 0x14

    .line 482
    .line 483
    invoke-direct {v6, v7}, Lfoh;-><init>(I)V

    .line 484
    .line 485
    .line 486
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 487
    .line 488
    .line 489
    move-result-object v5

    .line 490
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 491
    .line 492
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v5

    .line 496
    check-cast v5, Lwyx;

    .line 497
    .line 498
    new-instance v6, Lrhq;

    .line 499
    .line 500
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 501
    .line 502
    .line 503
    move-result-object v7

    .line 504
    invoke-direct {v6, v5, v7}, Lrhq;-><init>(Lwyx;Lj$/time/Instant;)V

    .line 505
    .line 506
    .line 507
    iget-object v5, v3, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 508
    .line 509
    new-instance v7, Landroid/text/SpannableStringBuilder;

    .line 510
    .line 511
    invoke-direct {v7, v5}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 512
    .line 513
    .line 514
    invoke-virtual {v7}, Landroid/text/SpannableStringBuilder;->length()I

    .line 515
    .line 516
    .line 517
    move-result v5

    .line 518
    const/4 v8, 0x0

    .line 519
    const/16 v15, 0x21

    .line 520
    .line 521
    invoke-virtual {v7, v6, v8, v5, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 522
    .line 523
    .line 524
    goto :goto_7

    .line 525
    :cond_c
    const/4 v8, 0x0

    .line 526
    iget-object v7, v3, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 527
    .line 528
    :goto_7
    invoke-interface {v10, v7}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 529
    .line 530
    .line 531
    invoke-interface {v10}, Lpfg;->u()V

    .line 532
    .line 533
    .line 534
    invoke-virtual {v0, v8, v8}, Lghd;->y(ZZ)V

    .line 535
    .line 536
    .line 537
    const-wide/16 v5, 0x0

    .line 538
    .line 539
    const/4 v7, 0x3

    .line 540
    if-eqz v2, :cond_d

    .line 541
    .line 542
    sget-object v2, Lnqi;->b:Lnqi;

    .line 543
    .line 544
    new-instance v8, Lghc;

    .line 545
    .line 546
    const/4 v9, 0x1

    .line 547
    invoke-direct {v8, v0, v9}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 548
    .line 549
    .line 550
    const-wide/16 v9, 0x578

    .line 551
    .line 552
    sget-object v11, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 553
    .line 554
    invoke-interface {v2, v8, v9, v10, v11}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 555
    .line 556
    .line 557
    move-result-object v2

    .line 558
    iput-object v2, v0, Lghd;->v:Lycb;

    .line 559
    .line 560
    goto :goto_8

    .line 561
    :cond_d
    if-ne v1, v7, :cond_e

    .line 562
    .line 563
    sget-object v2, Lfxe;->g:Lomh;

    .line 564
    .line 565
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    move-result-object v2

    .line 569
    check-cast v2, Ljava/lang/Long;

    .line 570
    .line 571
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 572
    .line 573
    .line 574
    move-result-wide v8

    .line 575
    cmp-long v2, v8, v5

    .line 576
    .line 577
    if-lez v2, :cond_e

    .line 578
    .line 579
    sget-object v2, Lnqi;->b:Lnqi;

    .line 580
    .line 581
    new-instance v10, Lghc;

    .line 582
    .line 583
    const/4 v15, 0x0

    .line 584
    invoke-direct {v10, v0, v15}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 585
    .line 586
    .line 587
    sget-object v11, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 588
    .line 589
    invoke-interface {v2, v10, v8, v9, v11}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 590
    .line 591
    .line 592
    move-result-object v2

    .line 593
    iput-object v2, v0, Lghd;->v:Lycb;

    .line 594
    .line 595
    :cond_e
    :goto_8
    add-int/lit8 v1, v1, -0x1

    .line 596
    .line 597
    if-eqz v1, :cond_11

    .line 598
    .line 599
    const/4 v9, 0x1

    .line 600
    if-eq v1, v9, :cond_11

    .line 601
    .line 602
    const/4 v2, 0x2

    .line 603
    if-eq v1, v2, :cond_10

    .line 604
    .line 605
    if-eq v1, v7, :cond_f

    .line 606
    .line 607
    const/4 v2, 0x4

    .line 608
    if-eq v1, v2, :cond_f

    .line 609
    .line 610
    const/4 v2, 0x5

    .line 611
    if-eq v1, v2, :cond_f

    .line 612
    .line 613
    sget-object v2, Lgho;->d:Lgho;

    .line 614
    .line 615
    goto :goto_9

    .line 616
    :cond_f
    sget-object v2, Lgho;->c:Lgho;

    .line 617
    .line 618
    goto :goto_9

    .line 619
    :cond_10
    sget-object v2, Lgho;->b:Lgho;

    .line 620
    .line 621
    goto :goto_9

    .line 622
    :cond_11
    sget-object v2, Lgho;->a:Lgho;

    .line 623
    .line 624
    :goto_9
    iget-object v8, v0, Lghd;->u:Lghm;

    .line 625
    .line 626
    sget-object v9, Lghd;->a:Lghq;

    .line 627
    .line 628
    const/4 v10, 0x1

    .line 629
    if-eq v1, v10, :cond_12

    .line 630
    .line 631
    const/4 v10, 0x2

    .line 632
    if-ne v1, v10, :cond_13

    .line 633
    .line 634
    sget-object v1, Lghd;->c:Lona;

    .line 635
    .line 636
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 637
    .line 638
    .line 639
    move-result-object v1

    .line 640
    move-object v9, v1

    .line 641
    check-cast v9, Lghq;

    .line 642
    .line 643
    goto :goto_a

    .line 644
    :cond_12
    sget-object v1, Lghd;->b:Lona;

    .line 645
    .line 646
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 647
    .line 648
    .line 649
    move-result-object v1

    .line 650
    move-object v9, v1

    .line 651
    check-cast v9, Lghq;

    .line 652
    .line 653
    :cond_13
    :goto_a
    iget-boolean v1, v0, Lghd;->o:Z

    .line 654
    .line 655
    if-nez v1, :cond_14

    .line 656
    .line 657
    invoke-virtual {v9}, Laaxe;->q()Laawz;

    .line 658
    .line 659
    .line 660
    move-result-object v1

    .line 661
    invoke-virtual {v1}, Laawz;->O()V

    .line 662
    .line 663
    .line 664
    iget-object v9, v1, Laawz;->b:Laaxe;

    .line 665
    .line 666
    check-cast v9, Lghq;

    .line 667
    .line 668
    iget v10, v9, Lghq;->b:I

    .line 669
    .line 670
    const/16 v11, 0x8

    .line 671
    .line 672
    or-int/2addr v10, v11

    .line 673
    iput v10, v9, Lghq;->b:I

    .line 674
    .line 675
    const/4 v10, 0x1

    .line 676
    iput-boolean v10, v9, Lghq;->f:Z

    .line 677
    .line 678
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 679
    .line 680
    .line 681
    move-result-object v1

    .line 682
    move-object v9, v1

    .line 683
    check-cast v9, Lghq;

    .line 684
    .line 685
    :cond_14
    const/4 v1, 0x0

    .line 686
    iput-object v1, v8, Lghm;->f:Lghp;

    .line 687
    .line 688
    const/4 v15, 0x0

    .line 689
    iput v15, v8, Lghm;->c:I

    .line 690
    .line 691
    iput v15, v8, Lghm;->a:I

    .line 692
    .line 693
    iput v15, v8, Lghm;->b:I

    .line 694
    .line 695
    iput-object v2, v8, Lghm;->d:Lgho;

    .line 696
    .line 697
    iput-object v9, v8, Lghm;->e:Lghq;

    .line 698
    .line 699
    iget-object v1, v0, Lghd;->n:Lqzm;

    .line 700
    .line 701
    const v8, 0x7f140a4c

    .line 702
    .line 703
    .line 704
    invoke-virtual {v1, v8, v5, v6}, Lcgm;->m(IJ)J

    .line 705
    .line 706
    .line 707
    move-result-wide v5

    .line 708
    const-wide/16 v9, 0x1

    .line 709
    .line 710
    add-long/2addr v5, v9

    .line 711
    invoke-virtual {v1, v8, v5, v6}, Lcgm;->s(IJ)V

    .line 712
    .line 713
    .line 714
    iget-object v0, v0, Lghd;->w:Lqhw;

    .line 715
    .line 716
    sget-object v1, Lghn;->a:Lghn;

    .line 717
    .line 718
    iget-object v3, v3, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 719
    .line 720
    invoke-virtual {v3}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v3

    .line 724
    new-array v5, v7, [Ljava/lang/Object;

    .line 725
    .line 726
    const/4 v9, 0x1

    .line 727
    aput-object v3, v5, v9

    .line 728
    .line 729
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 730
    .line 731
    .line 732
    move-result v3

    .line 733
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 734
    .line 735
    .line 736
    move-result-object v3

    .line 737
    const/16 v16, 0x0

    .line 738
    .line 739
    aput-object v2, v5, v16

    .line 740
    .line 741
    const/16 v17, 0x2

    .line 742
    .line 743
    aput-object v3, v5, v17

    .line 744
    .line 745
    invoke-interface {v0, v1, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 746
    .line 747
    .line 748
    goto :goto_b

    .line 749
    :cond_15
    sget-object v0, Lghd;->q:Lxhg;

    .line 750
    .line 751
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 752
    .line 753
    .line 754
    move-result-object v0

    .line 755
    check-cast v0, Lxhd;

    .line 756
    .line 757
    const/16 v1, 0x2ab

    .line 758
    .line 759
    const-string v2, "EditTrackingController.java"

    .line 760
    .line 761
    const-string v3, "com/google/android/apps/inputmethod/libs/edittracker/EditTrackingController"

    .line 762
    .line 763
    const-string v5, "applyAndStartTracking"

    .line 764
    .line 765
    invoke-interface {v0, v3, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 766
    .line 767
    .line 768
    move-result-object v0

    .line 769
    check-cast v0, Lxhd;

    .line 770
    .line 771
    const-string v1, "Invalid surrounding text offset: %d"

    .line 772
    .line 773
    invoke-interface {v0, v1, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 774
    .line 775
    .line 776
    goto :goto_b

    .line 777
    :cond_16
    move/from16 v16, v9

    .line 778
    .line 779
    move/from16 v9, v16

    .line 780
    .line 781
    :goto_b
    return v9
.end method

.method public final B()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lghd;->d:Lghl;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final C(Lozm;Z)Z
    .locals 12

    .line 1
    invoke-virtual {p0}, Lghd;->s()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lghd;->B()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_5

    .line 10
    .line 11
    iget-object v0, p0, Lghd;->t:Lghj;

    .line 12
    .line 13
    if-eqz v0, :cond_5

    .line 14
    .line 15
    iget-object v2, p0, Lghd;->d:Lghl;

    .line 16
    .line 17
    iget-object v3, v0, Lghj;->b:Ljava/lang/String;

    .line 18
    .line 19
    invoke-static {v3}, Lrfl;->O(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    const/4 v5, 0x1

    .line 28
    if-eqz v4, :cond_1

    .line 29
    .line 30
    iget v4, p1, Lozm;->w:I

    .line 31
    .line 32
    const/16 v6, 0xb

    .line 33
    .line 34
    if-ne v4, v6, :cond_0

    .line 35
    .line 36
    move v4, v5

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move v4, v1

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object v4, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 41
    .line 42
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    :goto_0
    if-eqz v4, :cond_2

    .line 47
    .line 48
    if-nez p2, :cond_3

    .line 49
    .line 50
    move p2, v1

    .line 51
    :cond_2
    sget-object v6, Lghd;->q:Lxhg;

    .line 52
    .line 53
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    check-cast v6, Lxhd;

    .line 58
    .line 59
    const/16 v7, 0x15a

    .line 60
    .line 61
    const-string v8, "EditTrackingController.java"

    .line 62
    .line 63
    const-string v9, "com/google/android/apps/inputmethod/libs/edittracker/EditTrackingController"

    .line 64
    .line 65
    const-string v10, "selectTextCandidate"

    .line 66
    .line 67
    invoke-interface {v6, v9, v10, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    check-cast v6, Lxhd;

    .line 72
    .line 73
    iget-object p1, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 74
    .line 75
    invoke-static {v3, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    const-string v7, "Unexpected candidate selected: %b, %b"

    .line 80
    .line 81
    invoke-interface {v6, v7, p1, p2}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 82
    .line 83
    .line 84
    :cond_3
    iget-object p1, v0, Lghj;->a:Lghk;

    .line 85
    .line 86
    const-class p2, Landroid/text/ParcelableSpan;

    .line 87
    .line 88
    invoke-virtual {v2, p1, p2}, Lghl;->b(Lghk;Ljava/lang/Class;)V

    .line 89
    .line 90
    .line 91
    iget-object p2, v2, Lghl;->e:Ljava/util/ArrayList;

    .line 92
    .line 93
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    if-eqz v4, :cond_4

    .line 97
    .line 98
    iget p2, v2, Lghl;->g:I

    .line 99
    .line 100
    add-int/2addr p2, v5

    .line 101
    iput p2, v2, Lghl;->g:I

    .line 102
    .line 103
    :cond_4
    iget-object p2, p0, Lghd;->B:Lacjv;

    .line 104
    .line 105
    iget-object v0, v2, Lghl;->c:Lghk;

    .line 106
    .line 107
    iget v2, v0, Lghk;->a:I

    .line 108
    .line 109
    iget v4, p1, Lghk;->a:I

    .line 110
    .line 111
    sub-int/2addr v2, v4

    .line 112
    iget p1, p1, Lghk;->b:I

    .line 113
    .line 114
    iget v0, v0, Lghk;->b:I

    .line 115
    .line 116
    sub-int/2addr p1, v0

    .line 117
    iget-object p2, p2, Lacjv;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p2, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 120
    .line 121
    iget-object p2, p2, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->a:Lozy;

    .line 122
    .line 123
    new-instance v0, Lqey;

    .line 124
    .line 125
    sget-object v4, Lqex;->b:Lqex;

    .line 126
    .line 127
    new-instance v6, Lqgp;

    .line 128
    .line 129
    invoke-direct {v6}, Lqgp;-><init>()V

    .line 130
    .line 131
    .line 132
    invoke-virtual {v6, v3}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v6, v2}, Lqgp;->c(I)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v6, p1}, Lqgp;->b(I)V

    .line 139
    .line 140
    .line 141
    iput-boolean v5, v6, Lqgp;->a:Z

    .line 142
    .line 143
    sget-object p1, Lzgi;->i:Lzgi;

    .line 144
    .line 145
    iput-object p1, v6, Lqgp;->b:Lzgi;

    .line 146
    .line 147
    invoke-virtual {v6}, Lqgp;->a()Lqgq;

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    const v2, 0x7fffffff

    .line 152
    .line 153
    .line 154
    const/16 v3, -0x279d

    .line 155
    .line 156
    invoke-direct {v0, v3, v4, p1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    invoke-interface {p2, p1}, Lozy;->p(Lojj;)Z

    .line 164
    .line 165
    .line 166
    iget-object p1, p0, Lghd;->n:Lqzm;

    .line 167
    .line 168
    const p2, 0x7f140a4c

    .line 169
    .line 170
    .line 171
    const-wide/16 v2, 0x0

    .line 172
    .line 173
    invoke-virtual {p1, p2, v2, v3}, Lcgm;->m(IJ)J

    .line 174
    .line 175
    .line 176
    move-result-wide v6

    .line 177
    const p2, 0x7f140a4e

    .line 178
    .line 179
    .line 180
    invoke-virtual {p1, p2, v2, v3}, Lcgm;->m(IJ)J

    .line 181
    .line 182
    .line 183
    move-result-wide v8

    .line 184
    long-to-double v8, v8

    .line 185
    long-to-double v6, v6

    .line 186
    iget-object p2, p0, Lghd;->w:Lqhw;

    .line 187
    .line 188
    sget-object v0, Lghn;->c:Lghn;

    .line 189
    .line 190
    div-double/2addr v8, v6

    .line 191
    const-wide v10, 0x408f400000000000L    # 1000.0

    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    mul-double/2addr v8, v10

    .line 197
    double-to-long v8, v8

    .line 198
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 199
    .line 200
    .line 201
    move-result-object v4

    .line 202
    new-array v8, v5, [Ljava/lang/Object;

    .line 203
    .line 204
    aput-object v4, v8, v1

    .line 205
    .line 206
    invoke-interface {p2, v0, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 207
    .line 208
    .line 209
    const v0, 0x7f140a4d

    .line 210
    .line 211
    .line 212
    invoke-virtual {p1, v0, v2, v3}, Lcgm;->m(IJ)J

    .line 213
    .line 214
    .line 215
    move-result-wide v2

    .line 216
    long-to-double v2, v2

    .line 217
    sget-object p1, Lghn;->d:Lghn;

    .line 218
    .line 219
    div-double/2addr v2, v6

    .line 220
    mul-double/2addr v2, v10

    .line 221
    double-to-long v2, v2

    .line 222
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    new-array v2, v5, [Ljava/lang/Object;

    .line 227
    .line 228
    aput-object v0, v2, v1

    .line 229
    .line 230
    invoke-interface {p2, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    invoke-super {p0, v1}, Lpaf;->x(Z)V

    .line 234
    .line 235
    .line 236
    move v1, v5

    .line 237
    :cond_5
    return v1
.end method

.method final D(Z)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lghd;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 4
    .line 5
    const-string v1, "ja"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lskw;->v(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-static {}, Lmtq;->y()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    if-nez p1, :cond_2

    .line 21
    .line 22
    :cond_0
    iget-boolean p0, p0, Lghd;->g:Z

    .line 23
    .line 24
    if-eqz p0, :cond_2

    .line 25
    .line 26
    invoke-static {}, Lmtq;->y()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    const/4 v0, 0x1

    .line 31
    if-nez p0, :cond_1

    .line 32
    .line 33
    if-eqz p1, :cond_2

    .line 34
    .line 35
    :cond_1
    move v1, v0

    .line 36
    :cond_2
    return v1
.end method

.method public final E(I)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lghd;->t:Lghj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lghd;->B()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    if-lez p1, :cond_1

    .line 13
    .line 14
    iget-object p1, p0, Lghd;->d:Lghl;

    .line 15
    .line 16
    iget-object v1, v0, Lghj;->b:Ljava/lang/String;

    .line 17
    .line 18
    invoke-static {v1}, Lrfl;->O(Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    const/4 v4, 0x1

    .line 27
    if-eqz v3, :cond_0

    .line 28
    .line 29
    iget-object p1, p1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 30
    .line 31
    iget-object v0, v0, Lghj;->a:Lghk;

    .line 32
    .line 33
    iget v1, v0, Lghk;->a:I

    .line 34
    .line 35
    iget v0, v0, Lghk;->b:I

    .line 36
    .line 37
    invoke-virtual {p1, v1, v0}, Landroid/text/SpannableStringBuilder;->subSequence(II)Ljava/lang/CharSequence;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    new-instance v0, Lozj;

    .line 46
    .line 47
    invoke-direct {v0}, Lozj;-><init>()V

    .line 48
    .line 49
    .line 50
    iput-object p1, v0, Lozj;->a:Ljava/lang/CharSequence;

    .line 51
    .line 52
    const/16 p1, 0xb

    .line 53
    .line 54
    iput p1, v0, Lozj;->w:I

    .line 55
    .line 56
    iput-boolean v4, v0, Lozj;->h:Z

    .line 57
    .line 58
    invoke-virtual {v0}, Lozj;->a()Lozm;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    goto :goto_0

    .line 67
    :cond_0
    new-instance p1, Lozj;

    .line 68
    .line 69
    invoke-direct {p1}, Lozj;-><init>()V

    .line 70
    .line 71
    .line 72
    iput-object v1, p1, Lozj;->a:Ljava/lang/CharSequence;

    .line 73
    .line 74
    iput-boolean v4, p1, Lozj;->h:Z

    .line 75
    .line 76
    invoke-virtual {p1}, Lozj;->a()Lozm;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    :goto_0
    const/4 v0, 0x0

    .line 85
    invoke-super {p0, p1, v0, v2}, Lpaf;->a(Ljava/util/List;Lozm;Z)V

    .line 86
    .line 87
    .line 88
    move v2, v4

    .line 89
    :cond_1
    return v2
.end method

.method public final a(Ljava/util/List;Lozm;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lghd;->t:Lghj;

    .line 8
    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    :cond_0
    invoke-super {p0, p1, p2, p3}, Lpaf;->a(Ljava/util/List;Lozm;Z)V

    .line 12
    .line 13
    .line 14
    :cond_1
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget v0, p0, Lghd;->r:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lghd;->r:I

    .line 6
    .line 7
    invoke-super {p0}, Lpaf;->b()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lghd;->j:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Lghd;->k:Ljava/lang/Runnable;

    .line 9
    .line 10
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lghd;->c()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lghd;->T()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final d(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-static {p1}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-direct {p0, v0, p2}, Lghd;->ad(Ljava/lang/CharSequence;I)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    invoke-super {p0, p1, p2}, Lpaf;->d(Ljava/lang/CharSequence;I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final e(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-static {p1}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-direct {p0, v0, p2}, Lghd;->ad(Ljava/lang/CharSequence;I)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    invoke-super {p0, p1, p2}, Lpaf;->e(Ljava/lang/CharSequence;I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    const-string v0, ""

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-direct {p0, v1, v1, v0}, Lghd;->ae(IILjava/lang/CharSequence;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    invoke-super {p0}, Lpaf;->f()V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final g(II)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lghd;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_4

    .line 15
    .line 16
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 17
    .line 18
    iget-object v1, v0, Lghl;->b:Lghk;

    .line 19
    .line 20
    invoke-virtual {v1}, Lghk;->e()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_1

    .line 25
    .line 26
    invoke-virtual {p0}, Lghd;->q()V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    invoke-direct {p0}, Lghd;->S()V

    .line 31
    .line 32
    .line 33
    iget-object v2, v0, Lghl;->c:Lghk;

    .line 34
    .line 35
    iget v3, v2, Lghk;->a:I

    .line 36
    .line 37
    sub-int/2addr v3, p1

    .line 38
    iget v4, v2, Lghk;->b:I

    .line 39
    .line 40
    add-int/2addr v4, p2

    .line 41
    invoke-direct {p0, v3, v4}, Lghd;->aa(II)Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-nez v3, :cond_2

    .line 46
    .line 47
    invoke-virtual {p0}, Lghd;->q()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_2
    iget v3, v2, Lghk;->a:I

    .line 52
    .line 53
    sub-int v4, v3, p1

    .line 54
    .line 55
    iget v5, v2, Lghk;->b:I

    .line 56
    .line 57
    add-int v6, v5, p2

    .line 58
    .line 59
    iget-object v7, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 60
    .line 61
    invoke-virtual {v7}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    invoke-virtual {v7, v3, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-direct {p0, v0, v4, v6, v3}, Lghd;->ac(Lghl;IILjava/lang/CharSequence;)Z

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-eqz v3, :cond_3

    .line 74
    .line 75
    neg-int p1, p1

    .line 76
    invoke-virtual {v2, p1}, Lghk;->c(I)V

    .line 77
    .line 78
    .line 79
    iget p1, v2, Lghk;->b:I

    .line 80
    .line 81
    invoke-virtual {v1, p1, p1}, Lghk;->d(II)V

    .line 82
    .line 83
    .line 84
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 85
    .line 86
    .line 87
    const/4 p1, 0x1

    .line 88
    const/4 p2, 0x0

    .line 89
    invoke-virtual {p0, p1, p2}, Lghd;->y(ZZ)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0}, Lghd;->m()V

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    invoke-virtual {p0}, Lghd;->q()V

    .line 97
    .line 98
    .line 99
    :cond_4
    :goto_0
    invoke-super {p0, p1, p2}, Lpaf;->g(II)V

    .line 100
    .line 101
    .line 102
    :goto_1
    return-void
.end method

.method public final h(Lojj;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Lojj;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/16 v1, -0x27b9

    .line 12
    .line 13
    if-ne v0, v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v0, Lojj;

    .line 22
    .line 23
    iget-wide v0, v0, Lojj;->j:J

    .line 24
    .line 25
    const-wide/16 v2, 0x0

    .line 26
    .line 27
    cmp-long v0, v0, v2

    .line 28
    .line 29
    if-lez v0, :cond_1

    .line 30
    .line 31
    invoke-virtual {p0}, Lghd;->p()V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const/16 v1, 0x42

    .line 36
    .line 37
    if-ne v0, v1, :cond_1

    .line 38
    .line 39
    invoke-virtual {p0}, Lghd;->p()V

    .line 40
    .line 41
    .line 42
    :cond_1
    :goto_0
    invoke-super {p0, p1}, Lpaf;->h(Lojj;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final i()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lghd;->r:I

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_0

    .line 11
    .line 12
    iget-boolean v0, p0, Lghd;->s:Z

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-direct {p0}, Lghd;->Y()V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-boolean v0, p0, Lghd;->s:Z

    .line 21
    .line 22
    :cond_0
    invoke-super {p0}, Lpaf;->i()V

    .line 23
    .line 24
    .line 25
    iget v0, p0, Lghd;->r:I

    .line 26
    .line 27
    add-int/lit8 v0, v0, -0x1

    .line 28
    .line 29
    iput v0, p0, Lghd;->r:I

    .line 30
    .line 31
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lghd;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 17
    .line 18
    iget-object v1, v0, Lghl;->b:Lghk;

    .line 19
    .line 20
    invoke-virtual {v1}, Lghk;->e()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_2

    .line 25
    .line 26
    iget v2, v1, Lghk;->b:I

    .line 27
    .line 28
    iput v2, v1, Lghk;->a:I

    .line 29
    .line 30
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lghd;->z:Lmrd;

    .line 34
    .line 35
    invoke-interface {v0}, Lmrd;->t()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-nez v0, :cond_2

    .line 40
    .line 41
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 42
    .line 43
    invoke-static {v0}, Lghd;->W(Lghl;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0}, Lghd;->m()V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    invoke-super {p0}, Lpaf;->j()V

    .line 51
    .line 52
    .line 53
    :cond_2
    :goto_0
    return-void
.end method

.method public final synthetic k()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->w()V

    .line 8
    .line 9
    .line 10
    invoke-super {p0}, Lpaf;->j()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final synthetic l(Lpgc;)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_8

    .line 6
    .line 7
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 8
    .line 9
    const/4 v1, -0x1

    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-super {p0, v1, v1, v2}, Lpaf;->gq(III)Lpgo;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iget v3, v1, Lpgo;->c:I

    .line 16
    .line 17
    iget v4, v1, Lpgo;->d:I

    .line 18
    .line 19
    new-instance v5, Lghk;

    .line 20
    .line 21
    invoke-direct {v5, v3, v4}, Lghk;-><init>(II)V

    .line 22
    .line 23
    .line 24
    iget v1, v1, Lpgo;->e:I

    .line 25
    .line 26
    iget v3, v0, Lghl;->a:I

    .line 27
    .line 28
    sub-int/2addr v1, v3

    .line 29
    invoke-virtual {v5, v1}, Lghk;->c(I)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lghd;->u:Lghm;

    .line 33
    .line 34
    invoke-virtual {v1}, Lghm;->c()Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-nez v3, :cond_4

    .line 39
    .line 40
    iget-object v3, p1, Lpgc;->i:Lpgb;

    .line 41
    .line 42
    sget-object v4, Lpgb;->e:Lpgb;

    .line 43
    .line 44
    if-ne v3, v4, :cond_0

    .line 45
    .line 46
    sget-object v3, Lghp;->e:Lghp;

    .line 47
    .line 48
    iput-object v3, v1, Lghm;->f:Lghp;

    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_0
    sget-object v4, Lpgb;->d:Lpgb;

    .line 52
    .line 53
    if-ne v3, v4, :cond_3

    .line 54
    .line 55
    iget-object v3, v1, Lghm;->e:Lghq;

    .line 56
    .line 57
    iget v3, v3, Lghq;->e:I

    .line 58
    .line 59
    if-lez v3, :cond_3

    .line 60
    .line 61
    iget-object v4, v0, Lghl;->d:Lghk;

    .line 62
    .line 63
    iget v6, v5, Lghk;->b:I

    .line 64
    .line 65
    iget v7, v4, Lghk;->a:I

    .line 66
    .line 67
    if-gt v6, v7, :cond_1

    .line 68
    .line 69
    sub-int/2addr v7, v6

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    iget v4, v4, Lghk;->b:I

    .line 72
    .line 73
    iget v6, v5, Lghk;->a:I

    .line 74
    .line 75
    if-gt v4, v6, :cond_2

    .line 76
    .line 77
    sub-int v7, v6, v4

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    move v7, v2

    .line 81
    :goto_0
    if-lt v7, v3, :cond_3

    .line 82
    .line 83
    sget-object v3, Lghp;->f:Lghp;

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_3
    iget-object v3, v1, Lghm;->e:Lghq;

    .line 87
    .line 88
    iget-boolean v3, v3, Lghq;->f:Z

    .line 89
    .line 90
    if-eqz v3, :cond_4

    .line 91
    .line 92
    invoke-virtual {v5}, Lghk;->e()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    if-nez v3, :cond_4

    .line 97
    .line 98
    sget-object v3, Lghp;->g:Lghp;

    .line 99
    .line 100
    :goto_1
    iput-object v3, v1, Lghm;->f:Lghp;

    .line 101
    .line 102
    :cond_4
    :goto_2
    invoke-virtual {v1}, Lghm;->c()Z

    .line 103
    .line 104
    .line 105
    move-result v3

    .line 106
    if-eqz v3, :cond_5

    .line 107
    .line 108
    invoke-super {p0}, Lpaf;->j()V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p0}, Lghd;->w()V

    .line 112
    .line 113
    .line 114
    goto :goto_4

    .line 115
    :cond_5
    iget-object v3, p1, Lpgc;->i:Lpgb;

    .line 116
    .line 117
    sget-object v4, Lpgb;->b:Lpgb;

    .line 118
    .line 119
    if-eq v3, v4, :cond_8

    .line 120
    .line 121
    new-instance v3, Lghk;

    .line 122
    .line 123
    iget-object v4, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 124
    .line 125
    invoke-virtual {v4}, Landroid/text/SpannableStringBuilder;->length()I

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    invoke-direct {v3, v2, v4}, Lghk;-><init>(II)V

    .line 130
    .line 131
    .line 132
    invoke-static {v5, v3}, Lghk;->b(Lghk;Lghk;)Lghk;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    iget v4, v5, Lghk;->a:I

    .line 137
    .line 138
    iget v6, v3, Lghk;->a:I

    .line 139
    .line 140
    sub-int/2addr v4, v6

    .line 141
    iget v6, v3, Lghk;->b:I

    .line 142
    .line 143
    iget v7, v5, Lghk;->b:I

    .line 144
    .line 145
    sub-int/2addr v6, v7

    .line 146
    invoke-super {p0, v4, v6, v2}, Lpaf;->gq(III)Lpgo;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    invoke-virtual {v1, v0, v2, v3}, Lghm;->d(Lghl;Lpgo;Lghk;)Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    if-nez v1, :cond_6

    .line 155
    .line 156
    invoke-super {p0}, Lpaf;->j()V

    .line 157
    .line 158
    .line 159
    invoke-virtual {p0}, Lghd;->w()V

    .line 160
    .line 161
    .line 162
    goto :goto_4

    .line 163
    :cond_6
    iget v1, v3, Lghk;->a:I

    .line 164
    .line 165
    if-nez v1, :cond_7

    .line 166
    .line 167
    iget v1, v3, Lghk;->b:I

    .line 168
    .line 169
    invoke-virtual {v0}, Lghl;->a()I

    .line 170
    .line 171
    .line 172
    move-result v3

    .line 173
    if-ne v1, v3, :cond_7

    .line 174
    .line 175
    iget-object v0, v0, Lghl;->c:Lghk;

    .line 176
    .line 177
    iget v1, v2, Lpgo;->c:I

    .line 178
    .line 179
    iput v1, v0, Lghk;->a:I

    .line 180
    .line 181
    iget v1, v2, Lpgo;->d:I

    .line 182
    .line 183
    iput v1, v0, Lghk;->b:I

    .line 184
    .line 185
    const/4 v0, 0x0

    .line 186
    iput-object v0, p0, Lghd;->i:Lpgo;

    .line 187
    .line 188
    goto :goto_3

    .line 189
    :cond_7
    iput-object v2, p0, Lghd;->i:Lpgo;

    .line 190
    .line 191
    iget-object v0, v0, Lghl;->c:Lghk;

    .line 192
    .line 193
    iget v1, v5, Lghk;->a:I

    .line 194
    .line 195
    iput v1, v0, Lghk;->a:I

    .line 196
    .line 197
    iget v1, v5, Lghk;->b:I

    .line 198
    .line 199
    iput v1, v0, Lghk;->b:I

    .line 200
    .line 201
    :goto_3
    invoke-static {p1}, Lpgc;->c(Lpgc;)Z

    .line 202
    .line 203
    .line 204
    move-result p1

    .line 205
    const/4 v0, 0x1

    .line 206
    xor-int/2addr p1, v0

    .line 207
    invoke-virtual {p0, v0, p1}, Lghd;->y(ZZ)V

    .line 208
    .line 209
    .line 210
    :cond_8
    :goto_4
    return-void
.end method

.method public final m()V
    .locals 1

    .line 1
    iget v0, p0, Lghd;->r:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lghd;->s:Z

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-direct {p0}, Lghd;->Y()V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method

.method public final n(II)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lghd;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    invoke-super {p0, p1, p2}, Lpaf;->n(II)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 21
    .line 22
    invoke-direct {p0}, Lghd;->S()V

    .line 23
    .line 24
    .line 25
    iget-object v0, v0, Lghl;->c:Lghk;

    .line 26
    .line 27
    iget v1, v0, Lghk;->a:I

    .line 28
    .line 29
    add-int/2addr v1, p1

    .line 30
    iget v2, v0, Lghk;->b:I

    .line 31
    .line 32
    add-int/2addr v2, p2

    .line 33
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    invoke-virtual {v0, v3, v1}, Lghk;->d(II)V

    .line 42
    .line 43
    .line 44
    iget-boolean v0, p0, Lghd;->s:Z

    .line 45
    .line 46
    if-nez v0, :cond_2

    .line 47
    .line 48
    invoke-super {p0, p1, p2}, Lpaf;->n(II)V

    .line 49
    .line 50
    .line 51
    :cond_2
    const/4 p1, 0x1

    .line 52
    const/4 p2, 0x0

    .line 53
    invoke-virtual {p0, p1, p2}, Lghd;->y(ZZ)V

    .line 54
    .line 55
    .line 56
    :goto_0
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->c()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lghd;->B()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-super {p0}, Lpaf;->j()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lghd;->w()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->c()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lghd;->B()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-super {p0}, Lpaf;->j()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lghd;->w()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final q()V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 8
    .line 9
    iget-object v1, p0, Lghd;->u:Lghm;

    .line 10
    .line 11
    iget-object v1, v1, Lghm;->d:Lgho;

    .line 12
    .line 13
    sget-object v2, Lgho;->b:Lgho;

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    if-ne v1, v2, :cond_0

    .line 17
    .line 18
    sget-object v1, Lrhp;->b:Lomh;

    .line 19
    .line 20
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_0

    .line 31
    .line 32
    invoke-virtual {v0}, Lghl;->c()Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    iput-boolean v3, p0, Lghd;->s:Z

    .line 39
    .line 40
    :cond_0
    iget v1, p0, Lghd;->r:I

    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    if-lez v1, :cond_1

    .line 44
    .line 45
    iget-boolean v1, p0, Lghd;->s:Z

    .line 46
    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    move v1, v3

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    move v1, v2

    .line 52
    :goto_0
    invoke-super {p0}, Lpaf;->b()V

    .line 53
    .line 54
    .line 55
    if-eqz v1, :cond_4

    .line 56
    .line 57
    iget-object v1, v0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 58
    .line 59
    invoke-super {p0, v1, v3}, Lpaf;->u(Ljava/lang/CharSequence;I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1}, Landroid/text/SpannableStringBuilder;->length()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    iget-object v3, v0, Lghl;->c:Lghk;

    .line 67
    .line 68
    iget v4, v3, Lghk;->a:I

    .line 69
    .line 70
    if-ne v4, v1, :cond_2

    .line 71
    .line 72
    iget v5, v3, Lghk;->b:I

    .line 73
    .line 74
    if-eq v5, v1, :cond_3

    .line 75
    .line 76
    :cond_2
    iget v3, v3, Lghk;->b:I

    .line 77
    .line 78
    sub-int/2addr v3, v1

    .line 79
    sub-int/2addr v4, v1

    .line 80
    invoke-super {p0, v4, v3}, Lpaf;->n(II)V

    .line 81
    .line 82
    .line 83
    :cond_3
    iput-boolean v2, p0, Lghd;->s:Z

    .line 84
    .line 85
    :cond_4
    invoke-super {p0}, Lpaf;->j()V

    .line 86
    .line 87
    .line 88
    iget-object v1, v0, Lghl;->c:Lghk;

    .line 89
    .line 90
    iget v2, v1, Lghk;->a:I

    .line 91
    .line 92
    iget-object v0, v0, Lghl;->b:Lghk;

    .line 93
    .line 94
    iget v3, v0, Lghk;->a:I

    .line 95
    .line 96
    sub-int/2addr v2, v3

    .line 97
    iget v0, v0, Lghk;->b:I

    .line 98
    .line 99
    iget v1, v1, Lghk;->b:I

    .line 100
    .line 101
    sub-int/2addr v0, v1

    .line 102
    const/4 v1, 0x0

    .line 103
    invoke-super {p0, v2, v0, v1}, Lpaf;->t(IILjava/lang/CharSequence;)V

    .line 104
    .line 105
    .line 106
    invoke-super {p0}, Lpaf;->i()V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0}, Lghd;->w()V

    .line 110
    .line 111
    .line 112
    :cond_5
    return-void
.end method

.method public final r(IILjava/lang/CharSequence;ZZ)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-static {p3}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-direct {p0, p1, p2, v0}, Lghd;->ae(IILjava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    invoke-super/range {p0 .. p5}, Lpaf;->r(IILjava/lang/CharSequence;ZZ)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final s()V
    .locals 2

    .line 1
    iget-object v0, p0, Lghd;->k:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lghd;->k:Ljava/lang/Runnable;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lghd;->j:Lycb;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final t(IILjava/lang/CharSequence;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lghd;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_3

    .line 15
    .line 16
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 17
    .line 18
    invoke-direct {p0}, Lghd;->S()V

    .line 19
    .line 20
    .line 21
    iget-object v1, v0, Lghl;->c:Lghk;

    .line 22
    .line 23
    iget v2, v1, Lghk;->a:I

    .line 24
    .line 25
    sub-int/2addr v2, p1

    .line 26
    iget v1, v1, Lghk;->b:I

    .line 27
    .line 28
    add-int/2addr v1, p2

    .line 29
    iget-object v3, v0, Lghl;->b:Lghk;

    .line 30
    .line 31
    iget v4, v3, Lghk;->a:I

    .line 32
    .line 33
    if-ne v4, v2, :cond_1

    .line 34
    .line 35
    iget v4, v3, Lghk;->b:I

    .line 36
    .line 37
    if-eq v4, v1, :cond_4

    .line 38
    .line 39
    :cond_1
    if-ltz v2, :cond_2

    .line 40
    .line 41
    invoke-virtual {v0}, Lghl;->a()I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-gt v1, v4, :cond_2

    .line 46
    .line 47
    invoke-virtual {v3, v2, v1}, Lghk;->d(II)V

    .line 48
    .line 49
    .line 50
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 51
    .line 52
    .line 53
    iget-object p1, p0, Lghd;->z:Lmrd;

    .line 54
    .line 55
    invoke-interface {p1}, Lmrd;->t()Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-nez p1, :cond_4

    .line 60
    .line 61
    invoke-direct {p0, p3}, Lghd;->X(Ljava/lang/CharSequence;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Lghd;->m()V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_2
    invoke-virtual {p0}, Lghd;->q()V

    .line 69
    .line 70
    .line 71
    :cond_3
    invoke-super {p0, p1, p2, p3}, Lpaf;->t(IILjava/lang/CharSequence;)V

    .line 72
    .line 73
    .line 74
    :cond_4
    :goto_0
    return-void
.end method

.method public final u(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-static {p1}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-direct {p0, v0, p2}, Lghd;->af(Ljava/lang/CharSequence;I)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    invoke-super {p0, p1, p2}, Lpaf;->u(Ljava/lang/CharSequence;I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final v(Ljava/lang/CharSequence;ILjava/lang/Object;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-static {p1}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-direct {p0, v0, p2}, Lghd;->af(Ljava/lang/CharSequence;I)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    invoke-super {p0, p1, p2, p3}, Lpaf;->v(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final w()V
    .locals 14

    .line 1
    invoke-direct {p0}, Lghd;->T()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lghd;->u:Lghm;

    .line 5
    .line 6
    invoke-virtual {v0}, Lghm;->c()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    sget-object v1, Lghp;->i:Lghp;

    .line 13
    .line 14
    iput-object v1, v0, Lghm;->f:Lghp;

    .line 15
    .line 16
    :cond_0
    iget-object v1, v0, Lghm;->f:Lghp;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {v1}, Lghp;->name()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-object v1, p0, Lghd;->d:Lghl;

    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    if-eqz v1, :cond_6

    .line 27
    .line 28
    iget-object v3, v1, Lghl;->e:Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    iget v4, v1, Lghl;->h:I

    .line 35
    .line 36
    sub-int/2addr v4, v3

    .line 37
    iget v5, v1, Lghl;->g:I

    .line 38
    .line 39
    sub-int/2addr v4, v5

    .line 40
    iget-object v5, v1, Lghl;->f:Ljava/util/HashSet;

    .line 41
    .line 42
    invoke-virtual {v5}, Ljava/util/HashSet;->size()I

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    iget v6, v1, Lghl;->g:I

    .line 47
    .line 48
    const-wide/16 v7, 0x1

    .line 49
    .line 50
    const-wide/16 v9, 0x0

    .line 51
    .line 52
    if-lez v6, :cond_2

    .line 53
    .line 54
    iget-object v6, p0, Lghd;->n:Lqzm;

    .line 55
    .line 56
    const v11, 0x7f140a4e

    .line 57
    .line 58
    .line 59
    invoke-virtual {v6, v11, v9, v10}, Lcgm;->m(IJ)J

    .line 60
    .line 61
    .line 62
    move-result-wide v12

    .line 63
    add-long/2addr v12, v7

    .line 64
    invoke-virtual {v6, v11, v12, v13}, Lcgm;->s(IJ)V

    .line 65
    .line 66
    .line 67
    :cond_2
    iget v6, v1, Lghl;->g:I

    .line 68
    .line 69
    if-gtz v6, :cond_3

    .line 70
    .line 71
    if-lez v4, :cond_4

    .line 72
    .line 73
    :cond_3
    iget-object v6, p0, Lghd;->n:Lqzm;

    .line 74
    .line 75
    const v11, 0x7f140a4d

    .line 76
    .line 77
    .line 78
    invoke-virtual {v6, v11, v9, v10}, Lcgm;->m(IJ)J

    .line 79
    .line 80
    .line 81
    move-result-wide v9

    .line 82
    add-long/2addr v9, v7

    .line 83
    invoke-virtual {v6, v11, v9, v10}, Lcgm;->s(IJ)V

    .line 84
    .line 85
    .line 86
    :cond_4
    iget-object v6, p0, Lghd;->w:Lqhw;

    .line 87
    .line 88
    sget-object v7, Lghn;->b:Lghn;

    .line 89
    .line 90
    iget-object v8, v0, Lghm;->d:Lgho;

    .line 91
    .line 92
    iget-object v0, v0, Lghm;->f:Lghp;

    .line 93
    .line 94
    sget-object v9, Lghp;->e:Lghp;

    .line 95
    .line 96
    if-ne v0, v9, :cond_5

    .line 97
    .line 98
    const/4 v9, -0x1

    .line 99
    invoke-virtual {p0, v9, v9, v2}, Lpaf;->gq(III)Lpgo;

    .line 100
    .line 101
    .line 102
    move-result-object v9

    .line 103
    invoke-virtual {v9}, Lpgo;->toString()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v9

    .line 107
    goto :goto_0

    .line 108
    :cond_5
    iget-object v9, v1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 109
    .line 110
    invoke-virtual {v9}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v9

    .line 114
    :goto_0
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    const/16 v10, 0x8

    .line 119
    .line 120
    new-array v10, v10, [Ljava/lang/Object;

    .line 121
    .line 122
    const/4 v11, 0x3

    .line 123
    aput-object v3, v10, v11

    .line 124
    .line 125
    iget v3, v1, Lghl;->g:I

    .line 126
    .line 127
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    const/4 v11, 0x4

    .line 132
    aput-object v3, v10, v11

    .line 133
    .line 134
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 135
    .line 136
    .line 137
    move-result-object v3

    .line 138
    const/4 v4, 0x5

    .line 139
    aput-object v3, v10, v4

    .line 140
    .line 141
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    const/4 v4, 0x6

    .line 146
    aput-object v3, v10, v4

    .line 147
    .line 148
    iget v1, v1, Lghl;->i:I

    .line 149
    .line 150
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 151
    .line 152
    .line 153
    move-result-object v1

    .line 154
    aput-object v8, v10, v2

    .line 155
    .line 156
    const/4 v3, 0x1

    .line 157
    aput-object v0, v10, v3

    .line 158
    .line 159
    const/4 v0, 0x2

    .line 160
    aput-object v9, v10, v0

    .line 161
    .line 162
    const/4 v0, 0x7

    .line 163
    aput-object v1, v10, v0

    .line 164
    .line 165
    invoke-interface {v6, v7, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    :cond_6
    const/4 v0, 0x0

    .line 169
    iput-object v0, p0, Lghd;->d:Lghl;

    .line 170
    .line 171
    iget-object v1, p0, Lghd;->t:Lghj;

    .line 172
    .line 173
    if-eqz v1, :cond_7

    .line 174
    .line 175
    iput-object v0, p0, Lghd;->t:Lghj;

    .line 176
    .line 177
    invoke-super {p0, v2}, Lpaf;->x(Z)V

    .line 178
    .line 179
    .line 180
    :cond_7
    iput v2, p0, Lghd;->r:I

    .line 181
    .line 182
    iput-object v0, p0, Lghd;->i:Lpgo;

    .line 183
    .line 184
    iput-boolean v2, p0, Lghd;->s:Z

    .line 185
    .line 186
    invoke-static {v2, v2}, Lghi;->d(ZZ)V

    .line 187
    .line 188
    .line 189
    return-void
.end method

.method public final x(Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lghd;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lghd;->t:Lghj;

    .line 17
    .line 18
    if-nez v0, :cond_2

    .line 19
    .line 20
    :cond_1
    invoke-super {p0, p1}, Lpaf;->x(Z)V

    .line 21
    .line 22
    .line 23
    :cond_2
    return-void
.end method

.method public final y(ZZ)V
    .locals 12

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    iget-boolean v0, p0, Lghd;->y:Z

    .line 8
    .line 9
    iget-object v1, p0, Lghd;->d:Lghl;

    .line 10
    .line 11
    iget-object v2, v1, Lghl;->c:Lghk;

    .line 12
    .line 13
    invoke-virtual {v2}, Lghk;->e()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const/4 v4, 0x0

    .line 18
    const/4 v5, 0x0

    .line 19
    if-eqz v3, :cond_1

    .line 20
    .line 21
    iget-object v3, v1, Lghl;->e:Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    move v7, v5

    .line 28
    :goto_0
    if-ge v7, v6, :cond_1

    .line 29
    .line 30
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v8

    .line 34
    check-cast v8, Lghj;

    .line 35
    .line 36
    iget v9, v2, Lghk;->a:I

    .line 37
    .line 38
    iget-object v10, v8, Lghj;->a:Lghk;

    .line 39
    .line 40
    iget v11, v10, Lghk;->b:I

    .line 41
    .line 42
    add-int/lit8 v7, v7, 0x1

    .line 43
    .line 44
    if-gt v9, v11, :cond_0

    .line 45
    .line 46
    iget v2, v10, Lghk;->a:I

    .line 47
    .line 48
    if-lt v9, v2, :cond_1

    .line 49
    .line 50
    move-object v4, v8

    .line 51
    goto :goto_1

    .line 52
    :cond_0
    goto :goto_0

    .line 53
    :cond_1
    :goto_1
    iput-object v4, p0, Lghd;->t:Lghj;

    .line 54
    .line 55
    if-eqz v4, :cond_4

    .line 56
    .line 57
    invoke-virtual {p0, p2}, Lghd;->D(Z)Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    invoke-super {p0, v0}, Lpaf;->x(Z)V

    .line 62
    .line 63
    .line 64
    if-eqz p1, :cond_3

    .line 65
    .line 66
    sget-object p1, Lrhp;->a:Lomh;

    .line 67
    .line 68
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Ljava/lang/Boolean;

    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    if-eqz p1, :cond_3

    .line 79
    .line 80
    iget-object p1, p0, Lghd;->u:Lghm;

    .line 81
    .line 82
    iget-object p1, p1, Lghm;->d:Lgho;

    .line 83
    .line 84
    sget-object v0, Lgho;->b:Lgho;

    .line 85
    .line 86
    if-ne p1, v0, :cond_3

    .line 87
    .line 88
    iget-object p1, v1, Lghl;->f:Ljava/util/HashSet;

    .line 89
    .line 90
    iget v0, v4, Lghj;->c:I

    .line 91
    .line 92
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {p1, v0}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    if-eqz v2, :cond_3

    .line 101
    .line 102
    invoke-virtual {p1, v0}, Ljava/util/HashSet;->remove(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    iget-object p1, v4, Lghj;->a:Lghk;

    .line 106
    .line 107
    const-class v0, Landroid/text/style/BackgroundColorSpan;

    .line 108
    .line 109
    invoke-virtual {v1, p1, v0}, Lghl;->b(Lghk;Ljava/lang/Class;)V

    .line 110
    .line 111
    .line 112
    iget-object v0, v1, Lghl;->d:Lghk;

    .line 113
    .line 114
    const-class v2, Lrhr;

    .line 115
    .line 116
    invoke-virtual {v1, v0, v2}, Lghl;->b(Lghk;Ljava/lang/Class;)V

    .line 117
    .line 118
    .line 119
    iget v2, p1, Lghk;->a:I

    .line 120
    .line 121
    iget v3, v0, Lghk;->a:I

    .line 122
    .line 123
    sub-int/2addr v2, v3

    .line 124
    iget v4, p1, Lghk;->b:I

    .line 125
    .line 126
    sub-int/2addr v4, v3

    .line 127
    iget-object v3, v1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 128
    .line 129
    add-int/lit8 v4, v4, -0x1

    .line 130
    .line 131
    new-instance v6, Lrhr;

    .line 132
    .line 133
    new-instance v7, Laczp;

    .line 134
    .line 135
    invoke-direct {v7, v2, v4}, Laczp;-><init>(II)V

    .line 136
    .line 137
    .line 138
    invoke-static {v7}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    iget-object v4, v1, Lghl;->k:Lmph;

    .line 143
    .line 144
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    invoke-direct {v6, v2, v4}, Lrhr;-><init>(Lwyx;Lj$/time/Instant;)V

    .line 149
    .line 150
    .line 151
    iget v2, v0, Lghk;->a:I

    .line 152
    .line 153
    iget v0, v0, Lghk;->b:I

    .line 154
    .line 155
    const/16 v4, 0x21

    .line 156
    .line 157
    invoke-virtual {v3, v6, v2, v0, v4}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 158
    .line 159
    .line 160
    new-instance v0, Landroid/text/style/BackgroundColorSpan;

    .line 161
    .line 162
    invoke-direct {v0, v5}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 163
    .line 164
    .line 165
    iget v2, p1, Lghk;->a:I

    .line 166
    .line 167
    iget p1, p1, Lghk;->b:I

    .line 168
    .line 169
    invoke-virtual {v3, v0, v2, p1, v4}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 170
    .line 171
    .line 172
    if-eqz p2, :cond_2

    .line 173
    .line 174
    iget p1, v1, Lghl;->i:I

    .line 175
    .line 176
    add-int/lit8 p1, p1, 0x1

    .line 177
    .line 178
    iput p1, v1, Lghl;->i:I

    .line 179
    .line 180
    :cond_2
    invoke-virtual {p0}, Lghd;->m()V

    .line 181
    .line 182
    .line 183
    :cond_3
    invoke-virtual {p0, p2}, Lghd;->D(Z)Z

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    iput-boolean p1, p0, Lghd;->y:Z

    .line 188
    .line 189
    goto :goto_2

    .line 190
    :cond_4
    if-eqz v0, :cond_5

    .line 191
    .line 192
    iget-boolean p1, p0, Lghd;->x:Z

    .line 193
    .line 194
    if-eqz p1, :cond_5

    .line 195
    .line 196
    invoke-super {p0, v5}, Lpaf;->x(Z)V

    .line 197
    .line 198
    .line 199
    :cond_5
    iput-boolean v5, p0, Lghd;->y:Z

    .line 200
    .line 201
    :cond_6
    :goto_2
    return-void
.end method

.method public final z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Lghd;->B()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lghd;->s()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lghd;->B()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_5

    .line 15
    .line 16
    iget-object v0, p0, Lghd;->d:Lghl;

    .line 17
    .line 18
    invoke-direct {p0}, Lghd;->S()V

    .line 19
    .line 20
    .line 21
    iget-object v1, v0, Lghl;->c:Lghk;

    .line 22
    .line 23
    invoke-virtual {v1}, Lghk;->e()Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_1

    .line 28
    .line 29
    iget-object v2, v0, Lghl;->b:Lghk;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    move-object v2, v1

    .line 33
    :goto_0
    iget v3, v2, Lghk;->a:I

    .line 34
    .line 35
    sub-int/2addr v3, p1

    .line 36
    iget v2, v2, Lghk;->b:I

    .line 37
    .line 38
    add-int/2addr v2, p2

    .line 39
    invoke-direct {p0, v3, v2}, Lghd;->aa(II)Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_2

    .line 44
    .line 45
    invoke-virtual {p0}, Lghd;->q()V

    .line 46
    .line 47
    .line 48
    goto :goto_2

    .line 49
    :cond_2
    invoke-virtual {v1}, Lghk;->e()Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-eqz v2, :cond_3

    .line 54
    .line 55
    iget-object v2, v0, Lghl;->b:Lghk;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_3
    move-object v2, v1

    .line 59
    :goto_1
    iget v3, v2, Lghk;->a:I

    .line 60
    .line 61
    sub-int/2addr v3, p1

    .line 62
    iget v2, v2, Lghk;->b:I

    .line 63
    .line 64
    add-int/2addr v2, p2

    .line 65
    invoke-interface {p3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    invoke-static {p6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    invoke-static/range {p7 .. p7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    invoke-static {p5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    new-instance v8, Ljava/lang/StringBuilder;

    .line 82
    .line 83
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    invoke-direct {p0, v0, v3, v2, v4}, Lghd;->ac(Lghl;IILjava/lang/CharSequence;)Z

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    if-eqz v2, :cond_4

    .line 107
    .line 108
    invoke-interface {p3}, Ljava/lang/CharSequence;->length()I

    .line 109
    .line 110
    .line 111
    move-result p1

    .line 112
    add-int/2addr v3, p1

    .line 113
    invoke-interface {p6}, Ljava/lang/CharSequence;->length()I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    add-int/2addr p1, v3

    .line 118
    invoke-interface/range {p7 .. p7}, Ljava/lang/CharSequence;->length()I

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    add-int/2addr p2, p1

    .line 123
    iget-object p3, v0, Lghl;->b:Lghk;

    .line 124
    .line 125
    invoke-virtual {p3, v3, p2}, Lghk;->d(II)V

    .line 126
    .line 127
    .line 128
    invoke-static {v0}, Lghd;->V(Lghl;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v1, p1, p1}, Lghk;->d(II)V

    .line 132
    .line 133
    .line 134
    const/4 p1, 0x1

    .line 135
    const/4 p2, 0x0

    .line 136
    invoke-virtual {p0, p1, p2}, Lghd;->y(ZZ)V

    .line 137
    .line 138
    .line 139
    const/4 p3, 0x2

    .line 140
    new-array p3, p3, [Ljava/lang/CharSequence;

    .line 141
    .line 142
    aput-object p6, p3, p2

    .line 143
    .line 144
    aput-object p7, p3, p1

    .line 145
    .line 146
    invoke-static {p3}, Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    invoke-direct {p0, p1}, Lghd;->X(Ljava/lang/CharSequence;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {p0}, Lghd;->m()V

    .line 154
    .line 155
    .line 156
    goto :goto_3

    .line 157
    :cond_4
    invoke-virtual {p0}, Lghd;->q()V

    .line 158
    .line 159
    .line 160
    :cond_5
    :goto_2
    invoke-super/range {p0 .. p7}, Lpaf;->z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 161
    .line 162
    .line 163
    :goto_3
    return-void
.end method
