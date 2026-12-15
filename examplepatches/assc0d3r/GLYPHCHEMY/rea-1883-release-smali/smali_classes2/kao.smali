.class final Lkao;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lojl;


# static fields
.field private static final C:Lomh;

.field public static final a:Lxhg;


# instance fields
.field public final A:Lqhw;

.field public final B:Lacjv;

.field private D:Z

.field private E:J

.field private final F:Lpgl;

.field private G:Z

.field protected final b:Ljava/util/concurrent/ExecutorService;

.field protected final c:Ljava/util/concurrent/ExecutorService;

.field public final d:Lkay;

.field public e:Ljava/util/ArrayList;

.field public f:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

.field public g:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;

.field public h:Lmqo;

.field public i:Lpfg;

.field public j:Landroid/os/CancellationSignal;

.field public k:Landroid/os/CancellationSignal;

.field public l:Landroid/graphics/RectF;

.field public m:Ljava/lang/String;

.field public final n:Lkau;

.field public o:Z

.field public final p:Lqzm;

.field public final q:Ljava/util/ArrayList;

.field public r:Lmqn;

.field public s:Z

.field public t:Z

.field public u:Z

.field public v:Ljava/lang/String;

.field w:Lj$/time/Instant;

.field public final x:Ljava/lang/Runnable;

.field public y:Ljava/util/List;

.field public z:Ljava/util/Set;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkao;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "force_auto_space_in_scribe"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lkao;->C:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lacjv;Lhjf;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const/4 v1, 0x2

    .line 9
    invoke-virtual {v0, v1}, Lnqa;->b(I)Lycf;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lkao;->b:Ljava/util/concurrent/ExecutorService;

    .line 14
    .line 15
    sget-object v1, Lnqi;->b:Lnqi;

    .line 16
    .line 17
    iput-object v1, p0, Lkao;->c:Ljava/util/concurrent/ExecutorService;

    .line 18
    .line 19
    new-instance v2, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v2, p0, Lkao;->e:Ljava/util/ArrayList;

    .line 25
    .line 26
    new-instance v2, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v2, p0, Lkao;->q:Ljava/util/ArrayList;

    .line 32
    .line 33
    new-instance v2, Lkan;

    .line 34
    .line 35
    invoke-direct {v2, p0}, Lkan;-><init>(Lkao;)V

    .line 36
    .line 37
    .line 38
    iput-object v2, p0, Lkao;->F:Lpgl;

    .line 39
    .line 40
    new-instance v3, Lkai;

    .line 41
    .line 42
    const/4 v4, 0x0

    .line 43
    invoke-direct {v3, p0, v4}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    iput-object v3, p0, Lkao;->x:Ljava/lang/Runnable;

    .line 47
    .line 48
    new-instance v3, Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 51
    .line 52
    .line 53
    iput-object v3, p0, Lkao;->y:Ljava/util/List;

    .line 54
    .line 55
    new-instance v3, Lazq;

    .line 56
    .line 57
    invoke-direct {v3, v4}, Lazq;-><init>(I)V

    .line 58
    .line 59
    .line 60
    iput-object v3, p0, Lkao;->z:Ljava/util/Set;

    .line 61
    .line 62
    iput-object p2, p0, Lkao;->A:Lqhw;

    .line 63
    .line 64
    iput-object p3, p0, Lkao;->B:Lacjv;

    .line 65
    .line 66
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    iput-object v3, p0, Lkao;->p:Lqzm;

    .line 71
    .line 72
    new-instance v3, Lkay;

    .line 73
    .line 74
    new-instance v5, Lacjv;

    .line 75
    .line 76
    invoke-direct {v5, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    invoke-direct {v3, v5, v0, v1, p4}, Lkay;-><init>(Lacjv;Ljava/util/concurrent/ExecutorService;Ljava/util/concurrent/ExecutorService;Lhjf;)V

    .line 80
    .line 81
    .line 82
    iput-object v3, p0, Lkao;->d:Lkay;

    .line 83
    .line 84
    invoke-virtual {v2, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 85
    .line 86
    .line 87
    new-instance p4, Lkau;

    .line 88
    .line 89
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    new-instance v0, Lkak;

    .line 93
    .line 94
    invoke-direct {v0, p3, v4}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    invoke-direct {p4, p1, p2, v0}, Lkau;-><init>(Landroid/content/Context;Lqhw;Ljava/util/function/Consumer;)V

    .line 98
    .line 99
    .line 100
    iput-object p4, p0, Lkao;->n:Lkau;

    .line 101
    .line 102
    return-void
.end method

.method public static l(Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;)Z
    .locals 3

    .line 1
    iget v0, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->text:Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 8
    .line 9
    iget-object v0, v0, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->a:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->text:Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 18
    .line 19
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->b(I)Lmql;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    iget-object p0, p0, Lmql;->a:Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_0

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    :cond_0
    return v2
.end method

.method private final p(Landroid/graphics/RectF;)V
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lkao;->a(Landroid/graphics/RectF;)F

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    cmpl-float v1, p0, v0

    .line 7
    .line 8
    if-lez v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/graphics/RectF;->height()F

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/high16 v2, 0x40000000    # 2.0f

    .line 15
    .line 16
    div-float v2, p0, v2

    .line 17
    .line 18
    cmpg-float v1, v1, v2

    .line 19
    .line 20
    if-gez v1, :cond_0

    .line 21
    .line 22
    const/high16 v1, 0x40800000    # 4.0f

    .line 23
    .line 24
    div-float/2addr p0, v1

    .line 25
    neg-float p0, p0

    .line 26
    invoke-virtual {p1, v0, p0}, Landroid/graphics/RectF;->inset(FF)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/RectF;)F
    .locals 8

    .line 1
    iget-object p0, p0, Lkao;->q:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    new-instance v0, Landroid/graphics/RectF;

    .line 11
    .line 12
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    const/4 v3, 0x0

    .line 20
    move v4, v3

    .line 21
    move v3, v1

    .line 22
    :goto_0
    if-ge v4, v2, :cond_1

    .line 23
    .line 24
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    check-cast v5, Landroid/graphics/RectF;

    .line 29
    .line 30
    invoke-virtual {v0, v5, p1}, Landroid/graphics/RectF;->setIntersect(Landroid/graphics/RectF;Landroid/graphics/RectF;)Z

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0}, Landroid/graphics/RectF;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    if-nez v6, :cond_0

    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/graphics/RectF;->height()F

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    cmpl-float v6, v6, v3

    .line 44
    .line 45
    if-lez v6, :cond_0

    .line 46
    .line 47
    invoke-virtual {v0}, Landroid/graphics/RectF;->height()F

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    invoke-virtual {v5}, Landroid/graphics/RectF;->height()F

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    move v7, v3

    .line 56
    move v3, v1

    .line 57
    move v1, v7

    .line 58
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    return v1
.end method

.method final b(Lmqo;)Landroid/graphics/RectF;
    .locals 6

    .line 1
    new-instance p0, Landroid/graphics/RectF;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/high16 v1, -0x31000000

    .line 5
    .line 6
    invoke-direct {p0, v1, v0, v0, v0}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 7
    .line 8
    .line 9
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v2, 0x0

    .line 14
    :goto_0
    if-ge v2, v0, :cond_2

    .line 15
    .line 16
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    check-cast v3, Lmqn;

    .line 21
    .line 22
    invoke-virtual {v3}, Lmqn;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    add-int/lit8 v5, v2, 0x1

    .line 31
    .line 32
    if-eqz v4, :cond_1

    .line 33
    .line 34
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    check-cast v4, Lmqm;

    .line 39
    .line 40
    iget v5, p0, Landroid/graphics/RectF;->left:F

    .line 41
    .line 42
    cmpl-float v5, v5, v1

    .line 43
    .line 44
    if-nez v5, :cond_0

    .line 45
    .line 46
    iget v5, v4, Lmqm;->a:F

    .line 47
    .line 48
    iget v4, v4, Lmqm;->b:F

    .line 49
    .line 50
    invoke-virtual {p0, v5, v4, v5, v4}, Landroid/graphics/RectF;->set(FFFF)V

    .line 51
    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_0
    iget v5, v4, Lmqm;->a:F

    .line 55
    .line 56
    iget v4, v4, Lmqm;->b:F

    .line 57
    .line 58
    invoke-virtual {p0, v5, v4}, Landroid/graphics/RectF;->union(FF)V

    .line 59
    .line 60
    .line 61
    :goto_2
    goto :goto_1

    .line 62
    :cond_1
    move v2, v5

    .line 63
    goto :goto_0

    .line 64
    :cond_2
    return-object p0
.end method

.method public final c(Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;Ljava/lang/String;Landroid/graphics/RectF;Lmqo;)Landroid/view/inputmethod/HandwritingGesture;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    iget-object v3, v0, Lkao;->k:Landroid/os/CancellationSignal;

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    if-eqz v3, :cond_0

    .line 11
    .line 12
    invoke-virtual {v3}, Landroid/os/CancellationSignal;->isCanceled()Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    if-nez v3, :cond_0

    .line 17
    .line 18
    move-object v0, v4

    .line 19
    check-cast v0, Landroid/view/inputmethod/HandwritingGesture;

    .line 20
    .line 21
    return-object v4

    .line 22
    :cond_0
    move-object/from16 v3, p1

    .line 23
    .line 24
    iget v3, v3, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI$ScribeRecognitionCandidate;->gesture:I

    .line 25
    .line 26
    const/4 v5, 0x2

    .line 27
    const/4 v6, 0x0

    .line 28
    const/4 v7, 0x1

    .line 29
    packed-switch v3, :pswitch_data_0

    .line 30
    .line 31
    .line 32
    :pswitch_0
    move-object v0, v4

    .line 33
    check-cast v0, Landroid/view/inputmethod/HandwritingGesture;

    .line 34
    .line 35
    return-object v4

    .line 36
    :pswitch_1
    const/16 v0, 0xa

    .line 37
    .line 38
    if-ne v3, v0, :cond_1

    .line 39
    .line 40
    iget v0, v2, Landroid/graphics/RectF;->bottom:F

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    iget v0, v2, Landroid/graphics/RectF;->top:F

    .line 44
    .line 45
    :goto_0
    new-instance v3, Landroid/view/inputmethod/RemoveSpaceGesture$Builder;

    .line 46
    .line 47
    invoke-direct {v3}, Landroid/view/inputmethod/RemoveSpaceGesture$Builder;-><init>()V

    .line 48
    .line 49
    .line 50
    new-instance v4, Landroid/graphics/PointF;

    .line 51
    .line 52
    iget v5, v2, Landroid/graphics/RectF;->left:F

    .line 53
    .line 54
    invoke-direct {v4, v5, v0}, Landroid/graphics/PointF;-><init>(FF)V

    .line 55
    .line 56
    .line 57
    new-instance v5, Landroid/graphics/PointF;

    .line 58
    .line 59
    iget v2, v2, Landroid/graphics/RectF;->right:F

    .line 60
    .line 61
    invoke-direct {v5, v2, v0}, Landroid/graphics/PointF;-><init>(FF)V

    .line 62
    .line 63
    .line 64
    invoke-static {v3, v4, v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/RemoveSpaceGesture$Builder;Landroid/graphics/PointF;Landroid/graphics/PointF;)Landroid/view/inputmethod/RemoveSpaceGesture$Builder;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/RemoveSpaceGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/RemoveSpaceGesture$Builder;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/RemoveSpaceGesture$Builder;)Landroid/view/inputmethod/RemoveSpaceGesture;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    move-object v4, v0

    .line 77
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 78
    .line 79
    return-object v4

    .line 80
    :pswitch_2
    new-instance v0, Landroid/view/inputmethod/InsertGesture$Builder;

    .line 81
    .line 82
    invoke-direct {v0}, Landroid/view/inputmethod/InsertGesture$Builder;-><init>()V

    .line 83
    .line 84
    .line 85
    new-instance v1, Landroid/graphics/PointF;

    .line 86
    .line 87
    iget v3, v2, Landroid/graphics/RectF;->right:F

    .line 88
    .line 89
    invoke-virtual {v2}, Landroid/graphics/RectF;->centerY()F

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    invoke-direct {v1, v3, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 94
    .line 95
    .line 96
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    const-string v1, "\n"

    .line 101
    .line 102
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/inputmethod/InsertGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;)Landroid/view/inputmethod/InsertGesture;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    move-object v4, v0

    .line 115
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 116
    .line 117
    return-object v4

    .line 118
    :pswitch_3
    new-instance v0, Landroid/graphics/PointF;

    .line 119
    .line 120
    invoke-virtual {v2}, Landroid/graphics/RectF;->centerX()F

    .line 121
    .line 122
    .line 123
    move-result v3

    .line 124
    invoke-virtual {v2}, Landroid/graphics/RectF;->centerY()F

    .line 125
    .line 126
    .line 127
    move-result v2

    .line 128
    invoke-direct {v0, v3, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 129
    .line 130
    .line 131
    new-instance v2, Landroid/view/inputmethod/JoinOrSplitGesture$Builder;

    .line 132
    .line 133
    invoke-direct {v2}, Landroid/view/inputmethod/JoinOrSplitGesture$Builder;-><init>()V

    .line 134
    .line 135
    .line 136
    invoke-static {v2, v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/JoinOrSplitGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/JoinOrSplitGesture$Builder;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/JoinOrSplitGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/JoinOrSplitGesture$Builder;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/JoinOrSplitGesture$Builder;)Landroid/view/inputmethod/JoinOrSplitGesture;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    move-object v4, v0

    .line 149
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 150
    .line 151
    return-object v4

    .line 152
    :pswitch_4
    const/4 v2, 0x6

    .line 153
    if-ne v3, v2, :cond_2

    .line 154
    .line 155
    move v2, v7

    .line 156
    goto :goto_1

    .line 157
    :cond_2
    move v2, v6

    .line 158
    :goto_1
    invoke-virtual/range {p4 .. p4}, Lmqo;->size()I

    .line 159
    .line 160
    .line 161
    move-result v3

    .line 162
    if-ne v3, v7, :cond_7

    .line 163
    .line 164
    move-object/from16 v3, p4

    .line 165
    .line 166
    invoke-virtual {v3, v6}, Lmqo;->get(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    check-cast v3, Lmqn;

    .line 171
    .line 172
    move-object v8, v4

    .line 173
    move v5, v6

    .line 174
    :goto_2
    invoke-virtual {v3}, Lmqn;->a()I

    .line 175
    .line 176
    .line 177
    move-result v9

    .line 178
    if-ge v5, v9, :cond_6

    .line 179
    .line 180
    invoke-virtual {v3, v5}, Lmqn;->b(I)Lmqm;

    .line 181
    .line 182
    .line 183
    move-result-object v9

    .line 184
    if-eqz v8, :cond_4

    .line 185
    .line 186
    iget v10, v9, Lmqm;->b:F

    .line 187
    .line 188
    iget v11, v8, Lmqm;->b:F

    .line 189
    .line 190
    cmpl-float v10, v10, v11

    .line 191
    .line 192
    if-gtz v10, :cond_3

    .line 193
    .line 194
    move v10, v6

    .line 195
    goto :goto_3

    .line 196
    :cond_3
    move v10, v7

    .line 197
    :goto_3
    if-ne v10, v2, :cond_5

    .line 198
    .line 199
    :cond_4
    move-object v8, v9

    .line 200
    :cond_5
    add-int/lit8 v5, v5, 0x1

    .line 201
    .line 202
    goto :goto_2

    .line 203
    :cond_6
    if-nez v8, :cond_8

    .line 204
    .line 205
    :cond_7
    move-object v0, v4

    .line 206
    check-cast v0, Landroid/view/inputmethod/HandwritingGesture;

    .line 207
    .line 208
    return-object v4

    .line 209
    :cond_8
    iget-object v0, v0, Lkao;->q:Ljava/util/ArrayList;

    .line 210
    .line 211
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 212
    .line 213
    .line 214
    move-result v3

    .line 215
    if-le v3, v7, :cond_c

    .line 216
    .line 217
    xor-int/lit8 v3, v2, 0x1

    .line 218
    .line 219
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 220
    .line 221
    .line 222
    move-result v4

    .line 223
    sub-int/2addr v4, v2

    .line 224
    :goto_4
    if-ge v3, v4, :cond_c

    .line 225
    .line 226
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    check-cast v5, Landroid/graphics/RectF;

    .line 231
    .line 232
    iget v10, v8, Lmqm;->a:F

    .line 233
    .line 234
    iget v6, v8, Lmqm;->b:F

    .line 235
    .line 236
    invoke-virtual {v5, v10, v6}, Landroid/graphics/RectF;->contains(FF)Z

    .line 237
    .line 238
    .line 239
    move-result v9

    .line 240
    if-eqz v9, :cond_b

    .line 241
    .line 242
    float-to-double v11, v6

    .line 243
    if-eqz v2, :cond_9

    .line 244
    .line 245
    iget v6, v5, Landroid/graphics/RectF;->top:F

    .line 246
    .line 247
    float-to-double v13, v6

    .line 248
    invoke-virtual {v5}, Landroid/graphics/RectF;->height()F

    .line 249
    .line 250
    .line 251
    move-result v5

    .line 252
    float-to-double v5, v5

    .line 253
    const-wide/high16 v15, 0x3fe8000000000000L    # 0.75

    .line 254
    .line 255
    mul-double/2addr v5, v15

    .line 256
    add-double/2addr v13, v5

    .line 257
    cmpl-double v5, v11, v13

    .line 258
    .line 259
    if-lez v5, :cond_c

    .line 260
    .line 261
    goto :goto_5

    .line 262
    :cond_9
    iget v6, v5, Landroid/graphics/RectF;->top:F

    .line 263
    .line 264
    float-to-double v13, v6

    .line 265
    invoke-virtual {v5}, Landroid/graphics/RectF;->height()F

    .line 266
    .line 267
    .line 268
    move-result v5

    .line 269
    float-to-double v5, v5

    .line 270
    const-wide/high16 v15, 0x3fd0000000000000L    # 0.25

    .line 271
    .line 272
    mul-double/2addr v5, v15

    .line 273
    add-double/2addr v13, v5

    .line 274
    cmpg-double v5, v11, v13

    .line 275
    .line 276
    if-gez v5, :cond_c

    .line 277
    .line 278
    :goto_5
    if-eq v7, v2, :cond_a

    .line 279
    .line 280
    const/4 v5, -0x1

    .line 281
    goto :goto_6

    .line 282
    :cond_a
    move v5, v7

    .line 283
    :goto_6
    add-int/2addr v5, v3

    .line 284
    invoke-virtual {v0, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v5

    .line 288
    check-cast v5, Landroid/graphics/RectF;

    .line 289
    .line 290
    invoke-virtual {v5}, Landroid/graphics/RectF;->centerY()F

    .line 291
    .line 292
    .line 293
    move-result v6

    .line 294
    invoke-virtual {v5, v10, v6}, Landroid/graphics/RectF;->contains(FF)Z

    .line 295
    .line 296
    .line 297
    move-result v6

    .line 298
    if-eqz v6, :cond_b

    .line 299
    .line 300
    new-instance v9, Lmqm;

    .line 301
    .line 302
    invoke-virtual {v5}, Landroid/graphics/RectF;->centerY()F

    .line 303
    .line 304
    .line 305
    move-result v11

    .line 306
    const-wide/16 v12, -0x1

    .line 307
    .line 308
    const/4 v14, 0x0

    .line 309
    invoke-direct/range {v9 .. v14}, Lmqm;-><init>(FFJF)V

    .line 310
    .line 311
    .line 312
    move-object v8, v9

    .line 313
    goto :goto_7

    .line 314
    :cond_b
    add-int/lit8 v3, v3, 0x1

    .line 315
    .line 316
    goto :goto_4

    .line 317
    :cond_c
    :goto_7
    new-instance v0, Landroid/os/CancellationSignal;

    .line 318
    .line 319
    invoke-direct {v0}, Landroid/os/CancellationSignal;-><init>()V

    .line 320
    .line 321
    .line 322
    new-instance v2, Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 323
    .line 324
    invoke-direct {v2}, Landroid/view/inputmethod/InsertModeGesture$Builder;-><init>()V

    .line 325
    .line 326
    .line 327
    new-instance v3, Landroid/graphics/PointF;

    .line 328
    .line 329
    iget v4, v8, Lmqm;->a:F

    .line 330
    .line 331
    iget v5, v8, Lmqm;->b:F

    .line 332
    .line 333
    invoke-direct {v3, v4, v5}, Landroid/graphics/PointF;-><init>(FF)V

    .line 334
    .line 335
    .line 336
    invoke-static {v2, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 337
    .line 338
    .line 339
    move-result-object v2

    .line 340
    invoke-static {v2, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 341
    .line 342
    .line 343
    move-result-object v1

    .line 344
    invoke-static {v1, v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Landroid/os/CancellationSignal;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;)Landroid/view/inputmethod/InsertModeGesture;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    move-object v4, v0

    .line 353
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 354
    .line 355
    return-object v4

    .line 356
    :pswitch_5
    new-instance v3, Landroid/view/inputmethod/SelectGesture$Builder;

    .line 357
    .line 358
    invoke-direct {v3}, Landroid/view/inputmethod/SelectGesture$Builder;-><init>()V

    .line 359
    .line 360
    .line 361
    iget-boolean v0, v0, Lkao;->o:Z

    .line 362
    .line 363
    if-ne v7, v0, :cond_d

    .line 364
    .line 365
    move v5, v7

    .line 366
    :cond_d
    invoke-static {v3, v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;I)Landroid/view/inputmethod/SelectGesture$Builder;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/SelectGesture$Builder;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    invoke-static {v0, v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;Landroid/graphics/RectF;)Landroid/view/inputmethod/SelectGesture$Builder;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;)Landroid/view/inputmethod/SelectGesture;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    move-object v4, v0

    .line 383
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 384
    .line 385
    goto :goto_8

    .line 386
    :pswitch_6
    invoke-direct {v0, v2}, Lkao;->p(Landroid/graphics/RectF;)V

    .line 387
    .line 388
    .line 389
    new-instance v3, Landroid/view/inputmethod/SelectGesture$Builder;

    .line 390
    .line 391
    invoke-direct {v3}, Landroid/view/inputmethod/SelectGesture$Builder;-><init>()V

    .line 392
    .line 393
    .line 394
    iget-boolean v0, v0, Lkao;->o:Z

    .line 395
    .line 396
    if-ne v7, v0, :cond_e

    .line 397
    .line 398
    move v5, v7

    .line 399
    :cond_e
    invoke-static {v3, v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;I)Landroid/view/inputmethod/SelectGesture$Builder;

    .line 400
    .line 401
    .line 402
    move-result-object v0

    .line 403
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/SelectGesture$Builder;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    invoke-static {v0, v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;Landroid/graphics/RectF;)Landroid/view/inputmethod/SelectGesture$Builder;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/SelectGesture$Builder;)Landroid/view/inputmethod/SelectGesture;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    move-object v4, v0

    .line 416
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 417
    .line 418
    goto :goto_8

    .line 419
    :pswitch_7
    invoke-direct {v0, v2}, Lkao;->p(Landroid/graphics/RectF;)V

    .line 420
    .line 421
    .line 422
    iget-boolean v3, v0, Lkao;->o:Z

    .line 423
    .line 424
    if-eqz v3, :cond_10

    .line 425
    .line 426
    sget-object v3, Lrjt;->a:Lomh;

    .line 427
    .line 428
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 429
    .line 430
    .line 431
    move-result-object v3

    .line 432
    check-cast v3, Ljava/lang/Boolean;

    .line 433
    .line 434
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 435
    .line 436
    .line 437
    move-result v3

    .line 438
    if-nez v3, :cond_f

    .line 439
    .line 440
    iget-object v3, v0, Lkao;->q:Ljava/util/ArrayList;

    .line 441
    .line 442
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 443
    .line 444
    .line 445
    move-result v3

    .line 446
    if-nez v3, :cond_10

    .line 447
    .line 448
    iget-object v3, v0, Lkao;->p:Lqzm;

    .line 449
    .line 450
    const v4, 0x7f140ab3

    .line 451
    .line 452
    .line 453
    invoke-virtual {v3, v4, v6}, Lqzm;->B(II)I

    .line 454
    .line 455
    .line 456
    move-result v3

    .line 457
    if-eqz v3, :cond_10

    .line 458
    .line 459
    invoke-virtual {v0, v2}, Lkao;->a(Landroid/graphics/RectF;)F

    .line 460
    .line 461
    .line 462
    move-result v0

    .line 463
    const/4 v4, 0x0

    .line 464
    cmpl-float v4, v0, v4

    .line 465
    .line 466
    if-lez v4, :cond_10

    .line 467
    .line 468
    invoke-virtual {v2}, Landroid/graphics/RectF;->width()F

    .line 469
    .line 470
    .line 471
    move-result v4

    .line 472
    int-to-float v3, v3

    .line 473
    mul-float/2addr v3, v0

    .line 474
    cmpl-float v0, v4, v3

    .line 475
    .line 476
    if-lez v0, :cond_10

    .line 477
    .line 478
    :cond_f
    move v6, v7

    .line 479
    :cond_10
    new-instance v0, Landroid/view/inputmethod/DeleteGesture$Builder;

    .line 480
    .line 481
    invoke-direct {v0}, Landroid/view/inputmethod/DeleteGesture$Builder;-><init>()V

    .line 482
    .line 483
    .line 484
    if-ne v7, v6, :cond_11

    .line 485
    .line 486
    move v5, v7

    .line 487
    :cond_11
    invoke-static {v0, v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/DeleteGesture$Builder;I)Landroid/view/inputmethod/DeleteGesture$Builder;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    if-ne v7, v6, :cond_12

    .line 492
    .line 493
    const-string v1, ""

    .line 494
    .line 495
    :cond_12
    invoke-static {v0, v1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/DeleteGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/DeleteGesture$Builder;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    invoke-static {v0, v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/DeleteGesture$Builder;Landroid/graphics/RectF;)Landroid/view/inputmethod/DeleteGesture$Builder;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/DeleteGesture$Builder;)Landroid/view/inputmethod/DeleteGesture;

    .line 504
    .line 505
    .line 506
    move-result-object v0

    .line 507
    move-object v4, v0

    .line 508
    check-cast v4, Landroid/view/inputmethod/HandwritingGesture;

    .line 509
    .line 510
    :goto_8
    return-object v4

    .line 511
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_0
        :pswitch_0
        :pswitch_4
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_1
    .end packed-switch
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkao;->d:Lkay;

    .line 2
    .line 3
    invoke-virtual {v0}, Lkay;->close()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lkao;->F:Lpgl;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpgl;->j()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lkao;->w:Lj$/time/Instant;

    .line 13
    .line 14
    return-void
.end method

.method public final d()Lpgo;
    .locals 2

    .line 1
    iget-object p0, p0, Lkao;->i:Lpfg;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x258

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-interface {p0, v0, v0, v1}, Lpfg;->m(III)Lpgo;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkao;->j:Landroid/os/CancellationSignal;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/os/CancellationSignal;->cancel()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lkao;->j:Landroid/os/CancellationSignal;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final f(Ljava/lang/String;Z)V
    .locals 8

    .line 1
    sget-object v0, Lkao;->a:Lxhg;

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
    const/16 v1, 0x38e

    .line 10
    .line 11
    const-string v2, "HandwritingEventHandler.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 14
    .line 15
    const-string v4, "commit"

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
    const-string v1, "Commit partially = %b"

    .line 24
    .line 25
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_3

    .line 37
    .line 38
    const-wide/16 v0, 0x0

    .line 39
    .line 40
    if-nez p2, :cond_0

    .line 41
    .line 42
    iget-object v2, p0, Lkao;->w:Lj$/time/Instant;

    .line 43
    .line 44
    if-eqz v2, :cond_0

    .line 45
    .line 46
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 47
    .line 48
    .line 49
    move-result-wide v2

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    move-wide v2, v0

    .line 52
    :goto_0
    new-instance v4, Lqey;

    .line 53
    .line 54
    sget-object v5, Lqex;->b:Lqex;

    .line 55
    .line 56
    new-instance v6, Lqgp;

    .line 57
    .line 58
    invoke-direct {v6}, Lqgp;-><init>()V

    .line 59
    .line 60
    .line 61
    if-nez p2, :cond_1

    .line 62
    .line 63
    iget-boolean v7, p0, Lkao;->G:Z

    .line 64
    .line 65
    if-nez v7, :cond_1

    .line 66
    .line 67
    sget-object v7, Lzgi;->d:Lzgi;

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_1
    sget-object v7, Lzgi;->e:Lzgi;

    .line 71
    .line 72
    :goto_1
    iput-object v7, v6, Lqgp;->b:Lzgi;

    .line 73
    .line 74
    invoke-virtual {v6, p1}, Lqgp;->d(Ljava/lang/CharSequence;)V

    .line 75
    .line 76
    .line 77
    const/4 p1, 0x0

    .line 78
    invoke-virtual {v6, p1}, Lqgp;->c(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v6, p1}, Lqgp;->b(I)V

    .line 82
    .line 83
    .line 84
    const/4 p1, 0x1

    .line 85
    iput-boolean p1, v6, Lqgp;->a:Z

    .line 86
    .line 87
    iput-boolean p1, v6, Lqgp;->d:Z

    .line 88
    .line 89
    sget-object p1, Lkao;->C:Lomh;

    .line 90
    .line 91
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    check-cast p1, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    iput-boolean p1, v6, Lqgp;->c:Z

    .line 102
    .line 103
    invoke-virtual {v6}, Lqgp;->a()Lqgq;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    const v6, 0x7fffffff

    .line 108
    .line 109
    .line 110
    const/16 v7, -0x279d

    .line 111
    .line 112
    invoke-direct {v4, v7, v5, p1, v6}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    invoke-static {v4}, Lojj;->d(Lqey;)Lojj;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    cmp-long v0, v2, v0

    .line 120
    .line 121
    if-lez v0, :cond_2

    .line 122
    .line 123
    iput-wide v2, p1, Lojj;->j:J

    .line 124
    .line 125
    :cond_2
    iget-object v0, p0, Lkao;->B:Lacjv;

    .line 126
    .line 127
    invoke-virtual {v0, p1}, Lacjv;->W(Lojj;)V

    .line 128
    .line 129
    .line 130
    :cond_3
    if-nez p2, :cond_4

    .line 131
    .line 132
    const/4 p1, 0x0

    .line 133
    iput-object p1, p0, Lkao;->w:Lj$/time/Instant;

    .line 134
    .line 135
    :cond_4
    iput-boolean p2, p0, Lkao;->G:Z

    .line 136
    .line 137
    return-void
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkao;->x:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-static {p0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkao;->d:Lkay;

    .line 2
    .line 3
    invoke-virtual {v0}, Lkay;->c()V

    .line 4
    .line 5
    .line 6
    iget-boolean v1, p0, Lkao;->D:Z

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    const-string p0, "0"

    .line 11
    .line 12
    goto :goto_2

    .line 13
    :cond_0
    iget-object p0, p0, Lkao;->B:Lacjv;

    .line 14
    .line 15
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lkbe;

    .line 18
    .line 19
    iget-boolean p0, p0, Lkbe;->f:Z

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    :goto_0
    if-nez p0, :cond_2

    .line 33
    .line 34
    const-string p0, ""

    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_2
    invoke-virtual {p0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    :goto_1
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_2
    invoke-virtual {v0, p0}, Lkay;->f(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final i(Landroid/graphics/RectF;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkao;->d:Lkay;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lkay;->d(Landroid/graphics/RectF;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkao;->l:Landroid/graphics/RectF;

    .line 7
    .line 8
    return-void
.end method

.method public final j(Ljava/util/List;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkao;->d:Lkay;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lkay;->e(Ljava/util/List;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lkao;->q:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method final k(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-static {p1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    invoke-static {p1}, Lodi;->Y(Landroid/view/inputmethod/EditorInfo;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final m(Lojj;)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const/4 v1, 0x1

    .line 10
    const/4 v2, 0x0

    .line 11
    const/16 v3, -0x2727

    .line 12
    .line 13
    if-ne v0, v3, :cond_2

    .line 14
    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 18
    .line 19
    instance-of v0, p1, Lmqo;

    .line 20
    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    sget-object p0, Lkao;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const/16 p1, 0x288

    .line 32
    .line 33
    const-string v0, "HandwritingEventHandler.java"

    .line 34
    .line 35
    const-string v1, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 36
    .line 37
    const-string v3, "handleStrokeList"

    .line 38
    .line 39
    invoke-interface {p0, v1, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const-string p1, "handleStrokeList(): invalid data"

    .line 46
    .line 47
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v0, p0, Lkao;->d:Lkay;

    .line 52
    .line 53
    invoke-virtual {v0, p1}, Lkay;->a(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object p0, p0, Lkao;->A:Lqhw;

    .line 57
    .line 58
    sget-object p1, Lhid;->a:Lhid;

    .line 59
    .line 60
    iget-object v0, v0, Lkay;->d:Lskw;

    .line 61
    .line 62
    const/4 v3, -0x1

    .line 63
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    const/4 v4, 0x4

    .line 68
    new-array v4, v4, [Ljava/lang/Object;

    .line 69
    .line 70
    const/4 v5, 0x2

    .line 71
    aput-object v3, v4, v5

    .line 72
    .line 73
    sget-object v3, Lxra;->f:Lxra;

    .line 74
    .line 75
    aput-object v3, v4, v2

    .line 76
    .line 77
    aput-object v0, v4, v1

    .line 78
    .line 79
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 80
    .line 81
    const/4 v2, 0x3

    .line 82
    aput-object v0, v4, v2

    .line 83
    .line 84
    invoke-interface {p0, p1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_1
    move v0, v3

    .line 89
    :cond_2
    const/16 v3, -0x27a4

    .line 90
    .line 91
    if-ne v0, v3, :cond_3

    .line 92
    .line 93
    if-eqz p1, :cond_4

    .line 94
    .line 95
    iget-boolean v0, p0, Lkao;->u:Z

    .line 96
    .line 97
    if-nez v0, :cond_4

    .line 98
    .line 99
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 100
    .line 101
    instance-of v0, p1, Lmqo;

    .line 102
    .line 103
    if-eqz v0, :cond_4

    .line 104
    .line 105
    iget-object p0, p0, Lkao;->d:Lkay;

    .line 106
    .line 107
    check-cast p1, Lmqo;

    .line 108
    .line 109
    invoke-virtual {p0, p1}, Lkay;->g(Lmqo;)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_3
    const/16 p1, -0x27a5

    .line 114
    .line 115
    if-ne v0, p1, :cond_4

    .line 116
    .line 117
    iget-boolean p1, p0, Lkao;->u:Z

    .line 118
    .line 119
    if-nez p1, :cond_4

    .line 120
    .line 121
    invoke-virtual {p0}, Lkao;->e()V

    .line 122
    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_4
    :goto_0
    move v1, v2

    .line 126
    :goto_1
    return v1
.end method

.method final n(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lkao;->k(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lkao;->d:Lkay;

    .line 9
    .line 10
    iget-object v0, v0, Lkay;->k:Lkax;

    .line 11
    .line 12
    sget-object v2, Lkax;->b:Lkax;

    .line 13
    .line 14
    if-ne v0, v2, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p0, p1, v1}, Lkao;->o(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    :cond_1
    :goto_0
    return v1
.end method

.method final o(Landroid/view/inputmethod/EditorInfo;Z)Z
    .locals 13

    .line 1
    iput-boolean p2, p0, Lkao;->u:Z

    .line 2
    .line 3
    invoke-static {p1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 4
    .line 5
    .line 6
    move-result p2

    .line 7
    const/4 v0, 0x0

    .line 8
    if-nez p2, :cond_11

    .line 9
    .line 10
    const/16 p2, 0x22

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    if-eqz p1, :cond_2

    .line 14
    .line 15
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 16
    .line 17
    if-lt v2, p2, :cond_2

    .line 18
    .line 19
    invoke-static {p1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iput-object v2, p0, Lkao;->y:Ljava/util/List;

    .line 24
    .line 25
    invoke-static {p1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/util/Set;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iput-object v2, p0, Lkao;->z:Ljava/util/Set;

    .line 30
    .line 31
    iget-object v2, p0, Lkao;->n:Lkau;

    .line 32
    .line 33
    invoke-static {p1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-static {p1}, Lodi;->ab(Landroid/view/inputmethod/EditorInfo;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-nez v4, :cond_1

    .line 42
    .line 43
    invoke-static {}, Laov$$ExternalSyntheticApiModelOutline0;->m$1()Ljava/lang/Class;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    if-eqz v4, :cond_0

    .line 52
    .line 53
    invoke-static {}, Laov$$ExternalSyntheticApiModelOutline0;->m$2()Ljava/lang/Class;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    invoke-interface {v3, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-eqz v3, :cond_1

    .line 62
    .line 63
    :cond_0
    move v3, v0

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    move v3, v1

    .line 66
    :goto_0
    iput-boolean v3, v2, Lkau;->c:Z

    .line 67
    .line 68
    :cond_2
    invoke-static {p1}, Lodi;->J(Landroid/view/inputmethod/EditorInfo;)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    const/4 v3, 0x0

    .line 73
    if-eqz v2, :cond_3

    .line 74
    .line 75
    iput-object v3, p0, Lkao;->m:Ljava/lang/String;

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    invoke-static {p1}, Lodi;->k(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    iput-object v2, p0, Lkao;->m:Ljava/lang/String;

    .line 83
    .line 84
    :goto_1
    iget-object v2, p0, Lkao;->x:Ljava/lang/Runnable;

    .line 85
    .line 86
    invoke-static {v2}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 87
    .line 88
    .line 89
    invoke-static {p1}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    if-nez v2, :cond_4

    .line 94
    .line 95
    invoke-static {p1}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    if-nez v2, :cond_4

    .line 100
    .line 101
    move v2, v0

    .line 102
    goto :goto_2

    .line 103
    :cond_4
    move v2, v1

    .line 104
    :goto_2
    iput-boolean v2, p0, Lkao;->D:Z

    .line 105
    .line 106
    invoke-static {}, Laakf;->l()Lpho;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    if-eqz v2, :cond_11

    .line 111
    .line 112
    if-eqz p1, :cond_11

    .line 113
    .line 114
    invoke-interface {v2}, Lpho;->a()Landroid/content/Context;

    .line 115
    .line 116
    .line 117
    move-result-object v4

    .line 118
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 119
    .line 120
    if-lt v5, p2, :cond_5

    .line 121
    .line 122
    invoke-static {v4}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 123
    .line 124
    .line 125
    move-result-object p2

    .line 126
    invoke-static {p2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/ViewConfiguration;)I

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    goto :goto_3

    .line 131
    :cond_5
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 132
    .line 133
    .line 134
    move-result-object p2

    .line 135
    invoke-virtual {p2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 136
    .line 137
    .line 138
    move-result-object p2

    .line 139
    const/high16 v5, 0x40800000    # 4.0f

    .line 140
    .line 141
    invoke-static {v1, v5, p2}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 142
    .line 143
    .line 144
    move-result p2

    .line 145
    float-to-int p2, p2

    .line 146
    :goto_3
    iget-object v5, p0, Lkao;->d:Lkay;

    .line 147
    .line 148
    invoke-virtual {v5, p2}, Lkay;->h(I)V

    .line 149
    .line 150
    .line 151
    invoke-static {v2}, Lhjc;->a(Lpho;)Lskw;

    .line 152
    .line 153
    .line 154
    move-result-object p2

    .line 155
    iget-object v6, v5, Lkay;->d:Lskw;

    .line 156
    .line 157
    invoke-virtual {p2, v6}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v6

    .line 161
    const/4 v7, 0x3

    .line 162
    if-eqz v6, :cond_6

    .line 163
    .line 164
    iget-object v6, v5, Lkay;->k:Lkax;

    .line 165
    .line 166
    sget-object v8, Lkax;->a:Lkax;

    .line 167
    .line 168
    if-eq v6, v8, :cond_a

    .line 169
    .line 170
    iget-object v6, v5, Lkay;->k:Lkax;

    .line 171
    .line 172
    sget-object v8, Lkax;->b:Lkax;

    .line 173
    .line 174
    if-eq v6, v8, :cond_a

    .line 175
    .line 176
    :cond_6
    iput-object p2, v5, Lkay;->d:Lskw;

    .line 177
    .line 178
    iget-object v6, v5, Lkay;->a:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;

    .line 179
    .line 180
    if-eqz v6, :cond_7

    .line 181
    .line 182
    invoke-virtual {v6}, Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;->a()V

    .line 183
    .line 184
    .line 185
    iput-object v3, v5, Lkay;->a:Lcom/google/android/libraries/handwriting/classifiers/ScribeRecognizerJNI;

    .line 186
    .line 187
    :cond_7
    iget-object v3, v5, Lkay;->i:Lhjf;

    .line 188
    .line 189
    iget-object v6, v3, Lhjf;->b:Ljava/util/Set;

    .line 190
    .line 191
    iget-object v8, p2, Lskw;->n:Ljava/lang/String;

    .line 192
    .line 193
    invoke-interface {v6, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v6

    .line 197
    if-nez v6, :cond_8

    .line 198
    .line 199
    sget-object v3, Lkax;->c:Lkax;

    .line 200
    .line 201
    iput-object v3, v5, Lkay;->k:Lkax;

    .line 202
    .line 203
    goto :goto_4

    .line 204
    :cond_8
    iget-object v3, v3, Lhjf;->c:Ljava/util/Set;

    .line 205
    .line 206
    invoke-interface {v3, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 207
    .line 208
    .line 209
    move-result v3

    .line 210
    if-nez v3, :cond_9

    .line 211
    .line 212
    sget-object v3, Lkax;->d:Lkax;

    .line 213
    .line 214
    iput-object v3, v5, Lkay;->k:Lkax;

    .line 215
    .line 216
    goto :goto_4

    .line 217
    :cond_9
    sget-object v3, Lkax;->a:Lkax;

    .line 218
    .line 219
    iput-object v3, v5, Lkay;->k:Lkax;

    .line 220
    .line 221
    iget-object v3, v5, Lkay;->b:Ljava/util/concurrent/ExecutorService;

    .line 222
    .line 223
    new-instance v6, Lkai;

    .line 224
    .line 225
    invoke-direct {v6, v5, v7}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 226
    .line 227
    .line 228
    invoke-interface {v3, v6}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 229
    .line 230
    .line 231
    :cond_a
    :goto_4
    iget-object p2, p2, Lskw;->g:Ljava/lang/String;

    .line 232
    .line 233
    if-eqz p2, :cond_b

    .line 234
    .line 235
    const-string v3, "zh"

    .line 236
    .line 237
    invoke-virtual {p2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    move-result v3

    .line 241
    if-nez v3, :cond_b

    .line 242
    .line 243
    const-string v3, "ja"

    .line 244
    .line 245
    invoke-virtual {p2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 246
    .line 247
    .line 248
    move-result p2

    .line 249
    if-nez p2, :cond_b

    .line 250
    .line 251
    move p2, v1

    .line 252
    goto :goto_5

    .line 253
    :cond_b
    move p2, v0

    .line 254
    :goto_5
    iput-boolean p2, p0, Lkao;->o:Z

    .line 255
    .line 256
    iget-object p2, v5, Lkay;->k:Lkax;

    .line 257
    .line 258
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 259
    .line 260
    .line 261
    move-result-object v3

    .line 262
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    iget-object v4, p0, Lkao;->A:Lqhw;

    .line 267
    .line 268
    sget-object v5, Lrlj;->a:Lrlj;

    .line 269
    .line 270
    invoke-virtual {p0}, Lkao;->d()Lpgo;

    .line 271
    .line 272
    .line 273
    move-result-object v6

    .line 274
    const/4 v8, 0x4

    .line 275
    new-array v9, v8, [Ljava/lang/Object;

    .line 276
    .line 277
    aput-object v6, v9, v1

    .line 278
    .line 279
    iget v6, v3, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 280
    .line 281
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    const/4 v10, 0x2

    .line 286
    aput-object v6, v9, v10

    .line 287
    .line 288
    iget v3, v3, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 289
    .line 290
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 291
    .line 292
    .line 293
    move-result-object v3

    .line 294
    aput-object p1, v9, v0

    .line 295
    .line 296
    aput-object v3, v9, v7

    .line 297
    .line 298
    invoke-interface {v4, v5, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    sget-object p1, Lkax;->b:Lkax;

    .line 302
    .line 303
    if-ne p2, p1, :cond_c

    .line 304
    .line 305
    invoke-virtual {p0}, Lkao;->h()V

    .line 306
    .line 307
    .line 308
    goto :goto_7

    .line 309
    :cond_c
    sget-object p1, Lkax;->a:Lkax;

    .line 310
    .line 311
    if-eq p2, p1, :cond_10

    .line 312
    .line 313
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 314
    .line 315
    .line 316
    move-result-wide v3

    .line 317
    iget-wide v5, p0, Lkao;->E:J

    .line 318
    .line 319
    const-wide/16 v11, 0xbb8

    .line 320
    .line 321
    add-long/2addr v5, v11

    .line 322
    cmp-long p1, v3, v5

    .line 323
    .line 324
    if-ltz p1, :cond_f

    .line 325
    .line 326
    iput-wide v3, p0, Lkao;->E:J

    .line 327
    .line 328
    invoke-interface {v2}, Lpho;->a()Landroid/content/Context;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    invoke-interface {v2, v1}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 333
    .line 334
    .line 335
    move-result-object p1

    .line 336
    invoke-virtual {p2}, Lkax;->ordinal()I

    .line 337
    .line 338
    .line 339
    move-result v2

    .line 340
    if-eq v2, v10, :cond_e

    .line 341
    .line 342
    if-eq v2, v7, :cond_d

    .line 343
    .line 344
    if-ne v2, v8, :cond_f

    .line 345
    .line 346
    new-array v1, v1, [Ljava/lang/Object;

    .line 347
    .line 348
    aput-object p1, v1, v0

    .line 349
    .line 350
    const p1, 0x7f140b10

    .line 351
    .line 352
    .line 353
    invoke-static {p0, v0, p1, v1}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 354
    .line 355
    .line 356
    goto :goto_6

    .line 357
    :cond_d
    const p1, 0x7f140b11

    .line 358
    .line 359
    .line 360
    new-array v1, v0, [Ljava/lang/Object;

    .line 361
    .line 362
    invoke-static {p0, v0, p1, v1}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    goto :goto_6

    .line 366
    :cond_e
    new-array v1, v1, [Ljava/lang/Object;

    .line 367
    .line 368
    aput-object p1, v1, v0

    .line 369
    .line 370
    const p1, 0x7f140b12

    .line 371
    .line 372
    .line 373
    invoke-static {p0, v0, p1, v1}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    :cond_f
    :goto_6
    sget-object p0, Lkao;->a:Lxhg;

    .line 377
    .line 378
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 379
    .line 380
    .line 381
    move-result-object p0

    .line 382
    check-cast p0, Lxhd;

    .line 383
    .line 384
    const/16 p1, 0x129

    .line 385
    .line 386
    const-string v1, "HandwritingEventHandler.java"

    .line 387
    .line 388
    const-string v2, "com/google/android/apps/inputmethod/libs/stylus/HandwritingEventHandler"

    .line 389
    .line 390
    const-string v3, "startStylusHandwriting"

    .line 391
    .line 392
    invoke-interface {p0, v2, v3, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    check-cast p0, Lxhd;

    .line 397
    .line 398
    const-string p1, "failed to start handwriting status = %s"

    .line 399
    .line 400
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 401
    .line 402
    .line 403
    goto :goto_8

    .line 404
    :cond_10
    :goto_7
    move v0, v1

    .line 405
    :cond_11
    :goto_8
    return v0
.end method
