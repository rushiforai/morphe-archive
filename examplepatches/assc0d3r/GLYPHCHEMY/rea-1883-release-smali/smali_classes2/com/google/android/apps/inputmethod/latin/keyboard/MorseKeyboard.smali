.class public final Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;
.super Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;
.source "PG"

# interfaces
.implements Lezt;


# static fields
.field private static final k:Lxhg;


# instance fields
.field private J:I

.field private K:Z

.field private L:I

.field private M:Landroid/media/ToneGenerator;

.field private N:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public final a:Landroid/os/Handler;

.field public b:I

.field public i:I

.field public j:Lezx;

.field private final l:Lezu;

.field private final m:Lezy;

.field private final n:Lezy;

.field private final o:Lpxm;

.field private final p:Lezr;

.field private q:Z

.field private r:Z

.field private s:I

.field private t:Z

.field private u:I

.field private v:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->k:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 0

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->a:Landroid/os/Handler;

    .line 10
    .line 11
    new-instance p1, Lezy;

    .line 12
    .line 13
    invoke-direct {p1, p0}, Lezy;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->m:Lezy;

    .line 17
    .line 18
    new-instance p1, Lezy;

    .line 19
    .line 20
    invoke-direct {p1, p0}, Lezy;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;)V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->n:Lezy;

    .line 24
    .line 25
    new-instance p1, Lezr;

    .line 26
    .line 27
    invoke-interface {p2}, Lpnq;->dB()Lmrd;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-direct {p1, p2}, Lezr;-><init>(Lmrd;)V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->p:Lezr;

    .line 35
    .line 36
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 37
    .line 38
    instance-of p3, p2, Lezs;

    .line 39
    .line 40
    if-eqz p3, :cond_0

    .line 41
    .line 42
    check-cast p2, Lezs;

    .line 43
    .line 44
    iput-object p2, p1, Lezr;->b:Lezs;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->k:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lxhd;

    .line 54
    .line 55
    const/16 p2, 0x62

    .line 56
    .line 57
    const-string p3, "MorseKeyboard.java"

    .line 58
    .line 59
    const-string p4, "com/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard"

    .line 60
    .line 61
    const-string p5, "<init>"

    .line 62
    .line 63
    invoke-interface {p1, p4, p5, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    check-cast p1, Lxhd;

    .line 68
    .line 69
    const-string p2, "CandidatesViewController should be MorseCandidatesViewController!"

    .line 70
    .line 71
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    :goto_0
    new-instance p1, Lezu;

    .line 75
    .line 76
    invoke-direct {p1, p0}, Lezu;-><init>(Lezt;)V

    .line 77
    .line 78
    .line 79
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 80
    .line 81
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->o:Lpxm;

    .line 86
    .line 87
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->x:Lqzm;

    .line 88
    .line 89
    const p2, 0x7f140a30

    .line 90
    .line 91
    .line 92
    const/4 p3, 0x0

    .line 93
    invoke-virtual {p1, p2, p3}, Lcgm;->x(IZ)Z

    .line 94
    .line 95
    .line 96
    move-result p1

    .line 97
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->K:Z

    .line 98
    .line 99
    return-void
.end method

.method private final G(Lojj;Lezy;I)Z
    .locals 4

    .line 1
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 2
    .line 3
    sget-object v1, Lqdz;->a:Lqdz;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-ne v0, v1, :cond_4

    .line 8
    .line 9
    iget v0, p1, Lojj;->k:I

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p1, Lojj;->l:Ljava/lang/Object;

    .line 14
    .line 15
    if-ne v0, p0, :cond_2

    .line 16
    .line 17
    :cond_0
    iget-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->r:Z

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->M:Landroid/media/ToneGenerator;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    const/16 v1, 0x96

    .line 26
    .line 27
    invoke-virtual {v0, p3, v1}, Landroid/media/ToneGenerator;->startTone(II)Z

    .line 28
    .line 29
    .line 30
    :cond_1
    iget-object p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->o:Lpxm;

    .line 31
    .line 32
    sget-object v0, Lqgi;->b:Lqgi;

    .line 33
    .line 34
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eW(Lqgi;)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {p3, v0, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 39
    .line 40
    .line 41
    :cond_2
    iget p3, p1, Lojj;->k:I

    .line 42
    .line 43
    if-lez p3, :cond_3

    .line 44
    .line 45
    iget-object p1, p1, Lojj;->l:Ljava/lang/Object;

    .line 46
    .line 47
    if-eq p1, p0, :cond_5

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_3
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->q:Z

    .line 51
    .line 52
    if-eqz p0, :cond_5

    .line 53
    .line 54
    invoke-static {p1}, Lojj;->c(Lojj;)Lojj;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    iput-object p0, p2, Lezy;->a:Lojj;

    .line 59
    .line 60
    iget-boolean p0, p2, Lezy;->b:Z

    .line 61
    .line 62
    if-nez p0, :cond_5

    .line 63
    .line 64
    iget-object p0, p2, Lezy;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;

    .line 65
    .line 66
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->a:Landroid/os/Handler;

    .line 67
    .line 68
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->b:I

    .line 69
    .line 70
    int-to-long v0, p0

    .line 71
    invoke-virtual {p1, p2, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 72
    .line 73
    .line 74
    iput-boolean v2, p2, Lezy;->b:Z

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_4
    sget-object p1, Lqdz;->i:Lqdz;

    .line 78
    .line 79
    if-ne v0, p1, :cond_5

    .line 80
    .line 81
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->q:Z

    .line 82
    .line 83
    if-eqz p0, :cond_6

    .line 84
    .line 85
    invoke-virtual {p2}, Lezy;->a()V

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_5
    :goto_0
    move v2, v3

    .line 90
    :cond_6
    :goto_1
    return v2
.end method


# virtual methods
.method protected final A()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->p:Lezr;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-object v1, v0, Lezr;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 5
    .line 6
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->N:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 7
    .line 8
    return-void
.end method

.method protected final C()J
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 12
    .line 13
    invoke-static {v0}, Lodi;->c(Landroid/view/inputmethod/EditorInfo;)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    const/16 v1, 0x40

    .line 18
    .line 19
    if-ne v0, v1, :cond_0

    .line 20
    .line 21
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 22
    .line 23
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 24
    .line 25
    iput v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->L:I

    .line 26
    .line 27
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 28
    .line 29
    iget v1, v0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 30
    .line 31
    const v2, -0x40000001    # -1.9999999f

    .line 32
    .line 33
    .line 34
    and-int/2addr v1, v2

    .line 35
    iput v1, v0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 36
    .line 37
    invoke-super {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->C()J

    .line 38
    .line 39
    .line 40
    move-result-wide v0

    .line 41
    const-wide v2, -0x4200008001L

    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    invoke-super {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->C()J

    .line 48
    .line 49
    .line 50
    move-result-wide v0

    .line 51
    const-wide v2, -0x4200000001L

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    :goto_0
    and-long/2addr v0, v2

    .line 57
    return-wide v0
.end method

.method public final c(Ljava/util/List;Lozm;Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->c(Ljava/util/List;Lozm;Z)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 5
    .line 6
    invoke-virtual {p0}, Lezu;->f()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-wide/16 v0, 0x1f4

    .line 6
    .line 7
    invoke-virtual {p0, v0, v1}, Lezx;->b(J)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 4

    .line 1
    invoke-super {p0, p1, p2}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->x:Lqzm;

    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    const p2, 0x7f140a2f

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p1, p2, v0}, Lcgm;->x(IZ)Z

    .line 13
    .line 14
    .line 15
    move-result p2

    .line 16
    iput-boolean p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->q:Z

    .line 17
    .line 18
    const p2, 0x7f140a33

    .line 19
    .line 20
    .line 21
    const/16 v1, 0x1f4

    .line 22
    .line 23
    invoke-virtual {p1, p2, v1}, Lqzm;->B(II)I

    .line 24
    .line 25
    .line 26
    move-result p2

    .line 27
    iput p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->b:I

    .line 28
    .line 29
    const p2, 0x7f140a32

    .line 30
    .line 31
    .line 32
    const/16 v1, 0xc8

    .line 33
    .line 34
    invoke-virtual {p1, p2, v1}, Lqzm;->B(II)I

    .line 35
    .line 36
    .line 37
    move-result p2

    .line 38
    iput p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->i:I

    .line 39
    .line 40
    const p2, 0x7f140974

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, p2, v0}, Lcgm;->x(IZ)Z

    .line 44
    .line 45
    .line 46
    move-result p2

    .line 47
    iput-boolean p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->r:Z

    .line 48
    .line 49
    const p2, 0x7f140a8b

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1, p2}, Lcgm;->y(I)F

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    const/high16 v1, 0x42c80000    # 100.0f

    .line 57
    .line 58
    mul-float/2addr p2, v1

    .line 59
    float-to-int p2, p2

    .line 60
    iput p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->s:I

    .line 61
    .line 62
    if-gez p2, :cond_0

    .line 63
    .line 64
    const/16 p2, 0x32

    .line 65
    .line 66
    iput p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->s:I

    .line 67
    .line 68
    :cond_0
    const p2, 0x7f140a2e

    .line 69
    .line 70
    .line 71
    invoke-virtual {p1, p2, v0}, Lcgm;->x(IZ)Z

    .line 72
    .line 73
    .line 74
    move-result p2

    .line 75
    iput-boolean p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->t:Z

    .line 76
    .line 77
    const p2, 0x7f140a1f

    .line 78
    .line 79
    .line 80
    invoke-virtual {p1, p2, v0}, Lqzm;->B(II)I

    .line 81
    .line 82
    .line 83
    move-result p2

    .line 84
    iput p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->u:I

    .line 85
    .line 86
    const p2, 0x7f140a31

    .line 87
    .line 88
    .line 89
    invoke-virtual {p1, p2, v0}, Lcgm;->x(IZ)Z

    .line 90
    .line 91
    .line 92
    move-result p2

    .line 93
    iput-boolean p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->v:Z

    .line 94
    .line 95
    const p2, 0x7f140a20

    .line 96
    .line 97
    .line 98
    invoke-virtual {p1, p2, v0}, Lqzm;->B(II)I

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    iput p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->J:I

    .line 103
    .line 104
    const p2, 0x7f140a30

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, p2, v0}, Lcgm;->x(IZ)Z

    .line 108
    .line 109
    .line 110
    move-result p1

    .line 111
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->K:Z

    .line 112
    .line 113
    :cond_1
    new-instance p1, Landroid/media/ToneGenerator;

    .line 114
    .line 115
    iget p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->s:I

    .line 116
    .line 117
    const/4 v0, 0x1

    .line 118
    invoke-direct {p1, v0, p2}, Landroid/media/ToneGenerator;-><init>(II)V

    .line 119
    .line 120
    .line 121
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->M:Landroid/media/ToneGenerator;

    .line 122
    .line 123
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 124
    .line 125
    iget-boolean p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->t:Z

    .line 126
    .line 127
    iget v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->u:I

    .line 128
    .line 129
    iget-boolean v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->v:Z

    .line 130
    .line 131
    iget v3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->J:I

    .line 132
    .line 133
    iput-boolean p2, p1, Lezu;->f:Z

    .line 134
    .line 135
    iput v1, p1, Lezu;->h:I

    .line 136
    .line 137
    iput-boolean v2, p1, Lezu;->g:Z

    .line 138
    .line 139
    iput v3, p1, Lezu;->i:I

    .line 140
    .line 141
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->y:Landroid/content/Context;

    .line 142
    .line 143
    const v1, 0x7f140a2b

    .line 144
    .line 145
    .line 146
    invoke-static {p2, v1}, Ligj;->b(Landroid/content/Context;I)Lxaf;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    const v2, 0x7f140a28

    .line 151
    .line 152
    .line 153
    invoke-static {p2, v2}, Ligj;->b(Landroid/content/Context;I)Lxaf;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    iput-object v1, p1, Lezu;->l:Lxaf;

    .line 158
    .line 159
    iput-object v2, p1, Lezu;->m:Lxaf;

    .line 160
    .line 161
    sget-object v1, Lqgi;->b:Lqgi;

    .line 162
    .line 163
    iget-boolean v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->K:Z

    .line 164
    .line 165
    if-eq v0, v2, :cond_2

    .line 166
    .line 167
    const v2, 0x7f0b021e

    .line 168
    .line 169
    .line 170
    goto :goto_0

    .line 171
    :cond_2
    const v2, 0x7f0b065f

    .line 172
    .line 173
    .line 174
    :goto_0
    invoke-virtual {p0, v1, v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ai(Lqgi;I)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B()V

    .line 178
    .line 179
    .line 180
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 181
    .line 182
    if-nez v1, :cond_3

    .line 183
    .line 184
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->z:Lpnq;

    .line 185
    .line 186
    new-instance v2, Lezx;

    .line 187
    .line 188
    invoke-direct {v2, p2, p0, v1}, Lezx;-><init>(Landroid/content/Context;Lpnp;Lpnq;)V

    .line 189
    .line 190
    .line 191
    iput-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 192
    .line 193
    :cond_3
    iput-boolean v0, p1, Lezu;->o:Z

    .line 194
    .line 195
    return-void
.end method

.method protected final eH(JJ)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->eH(JJ)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 5
    .line 6
    iget-wide p1, p0, Lezu;->b:J

    .line 7
    .line 8
    cmp-long p1, p1, p3

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iput-wide p3, p0, Lezu;->b:J

    .line 13
    .line 14
    invoke-virtual {p0}, Lezu;->b()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iput-object p1, p0, Lezu;->e:Ljava/lang/String;

    .line 19
    .line 20
    invoke-virtual {p0}, Lezu;->f()V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method protected final ew(Lqgi;)I
    .locals 2

    .line 1
    sget-object v0, Lqgi;->b:Lqgi;

    .line 2
    .line 3
    const v1, 0x7f0b021e

    .line 4
    .line 5
    .line 6
    if-ne p1, v0, :cond_0

    .line 7
    .line 8
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->K:Z

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const v1, 0x7f0b065f

    .line 13
    .line 14
    .line 15
    :cond_0
    return v1
.end method

.method public final f()V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->m:Lezy;

    .line 2
    .line 3
    invoke-virtual {v0}, Lezy;->a()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->n:Lezy;

    .line 7
    .line 8
    invoke-virtual {v0}, Lezy;->a()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->M:Landroid/media/ToneGenerator;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/media/ToneGenerator;->release()V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->M:Landroid/media/ToneGenerator;

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 22
    .line 23
    iget-object v1, v0, Lezu;->j:Landroid/os/Handler;

    .line 24
    .line 25
    iget-object v2, v0, Lezu;->k:Ljava/lang/Runnable;

    .line 26
    .line 27
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Lezu;->c()V

    .line 31
    .line 32
    .line 33
    iget-wide v1, v0, Lezu;->c:J

    .line 34
    .line 35
    const-wide/16 v3, 0x0

    .line 36
    .line 37
    cmp-long v1, v1, v3

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    iget-object v1, v0, Lezu;->n:Lezt;

    .line 43
    .line 44
    sget-wide v5, Lqgd;->r:J

    .line 45
    .line 46
    invoke-interface {v1, v5, v6, v2}, Lezt;->eE(JZ)V

    .line 47
    .line 48
    .line 49
    iget-wide v5, v0, Lezu;->c:J

    .line 50
    .line 51
    const/4 v7, 0x1

    .line 52
    invoke-interface {v1, v5, v6, v7}, Lezt;->eE(JZ)V

    .line 53
    .line 54
    .line 55
    iput-wide v3, v0, Lezu;->c:J

    .line 56
    .line 57
    :cond_1
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->L:I

    .line 58
    .line 59
    if-lez v0, :cond_2

    .line 60
    .line 61
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 62
    .line 63
    iput v0, v1, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 64
    .line 65
    iput v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->L:I

    .line 66
    .line 67
    :cond_2
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 68
    .line 69
    if-eqz v0, :cond_3

    .line 70
    .line 71
    const-wide/16 v1, 0x1f4

    .line 72
    .line 73
    invoke-virtual {v0, v1, v2}, Lezx;->b(J)V

    .line 74
    .line 75
    .line 76
    :cond_3
    invoke-super {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->f()V

    .line 77
    .line 78
    .line 79
    return-void
.end method

.method public final g(ILqex;Ljava/lang/Object;Lqdz;)V
    .locals 2

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    invoke-direct {v0, p1, p2, p3, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    const/4 p2, 0x2

    .line 14
    iput p2, p1, Lojj;->w:I

    .line 15
    .line 16
    if-eqz p4, :cond_0

    .line 17
    .line 18
    iput-object p4, p1, Lojj;->a:Lqdz;

    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->z:Lpnq;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final h(ILjava/lang/Object;)V
    .locals 3

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    invoke-direct {v0, p1, v1, p2, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->m(Lojj;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 10

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/16 v2, -0x2775

    .line 7
    .line 8
    const/16 v3, -0x277d

    .line 9
    .line 10
    const/16 v4, -0x277e

    .line 11
    .line 12
    const/4 v5, 0x0

    .line 13
    if-eqz v0, :cond_6

    .line 14
    .line 15
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 16
    .line 17
    invoke-virtual {v0, p1}, Lezu;->a(Lojj;)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eq v0, v4, :cond_5

    .line 22
    .line 23
    if-eq v0, v3, :cond_4

    .line 24
    .line 25
    const/16 v6, -0x277b

    .line 26
    .line 27
    if-eq v0, v6, :cond_3

    .line 28
    .line 29
    const/16 v6, -0x277a

    .line 30
    .line 31
    if-eq v0, v6, :cond_2

    .line 32
    .line 33
    if-ne v0, v2, :cond_6

    .line 34
    .line 35
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->N:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 36
    .line 37
    if-eqz p1, :cond_0

    .line 38
    .line 39
    sget-object v0, Lqdz;->a:Lqdz;

    .line 40
    .line 41
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    :cond_0
    if-nez v5, :cond_1

    .line 46
    .line 47
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->k:Lxhg;

    .line 48
    .line 49
    sget-object p1, Lood;->a:Lood;

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const/16 p1, 0x163

    .line 56
    .line 57
    const-string v0, "MorseKeyboard.java"

    .line 58
    .line 59
    const-string v2, "com/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard"

    .line 60
    .line 61
    const-string v3, "triggerImeActionKey"

    .line 62
    .line 63
    invoke-interface {p0, v2, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Lxhd;

    .line 68
    .line 69
    const-string p1, "Enter key is not defined correctly."

    .line 70
    .line 71
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    return v1

    .line 75
    :cond_1
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->z:Lpnq;

    .line 76
    .line 77
    invoke-static {}, Lojj;->b()Lojj;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    sget-object v2, Lqdz;->a:Lqdz;

    .line 82
    .line 83
    iput-object v2, v0, Lojj;->a:Lqdz;

    .line 84
    .line 85
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    invoke-virtual {v0, v2}, Lojj;->o(Lqey;)V

    .line 90
    .line 91
    .line 92
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->N:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 93
    .line 94
    iget-object v3, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 95
    .line 96
    iput-object v3, v0, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 97
    .line 98
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getId()I

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    iput v2, v0, Lojj;->e:I

    .line 103
    .line 104
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->N:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 105
    .line 106
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i:Z

    .line 107
    .line 108
    iput-boolean p0, v0, Lojj;->f:Z

    .line 109
    .line 110
    invoke-virtual {v0}, Lojj;->r()V

    .line 111
    .line 112
    .line 113
    invoke-interface {p1, v0}, Lpnq;->O(Lojj;)V

    .line 114
    .line 115
    .line 116
    return v1

    .line 117
    :cond_2
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 118
    .line 119
    if-eqz p0, :cond_13

    .line 120
    .line 121
    invoke-virtual {p0}, Lezx;->c()V

    .line 122
    .line 123
    .line 124
    return v1

    .line 125
    :cond_3
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 126
    .line 127
    if-eqz p0, :cond_13

    .line 128
    .line 129
    const-wide/16 v2, 0x1f4

    .line 130
    .line 131
    invoke-virtual {p0, v2, v3}, Lezx;->b(J)V

    .line 132
    .line 133
    .line 134
    return v1

    .line 135
    :cond_4
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->m:Lezy;

    .line 136
    .line 137
    const/16 v6, 0xe

    .line 138
    .line 139
    invoke-direct {p0, p1, v0, v6}, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G(Lojj;Lezy;I)Z

    .line 140
    .line 141
    .line 142
    move-result v0

    .line 143
    goto :goto_0

    .line 144
    :cond_5
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->n:Lezy;

    .line 145
    .line 146
    const/16 v6, 0xc

    .line 147
    .line 148
    invoke-direct {p0, p1, v0, v6}, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->G(Lojj;Lezy;I)Z

    .line 149
    .line 150
    .line 151
    move-result v0

    .line 152
    :goto_0
    if-nez v0, :cond_13

    .line 153
    .line 154
    :cond_6
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->p:Lezr;

    .line 155
    .line 156
    invoke-virtual {v0, p1}, Lezr;->m(Lojj;)Z

    .line 157
    .line 158
    .line 159
    move-result v0

    .line 160
    if-nez v0, :cond_13

    .line 161
    .line 162
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->l:Lezu;

    .line 163
    .line 164
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    const/4 v7, 0x0

    .line 169
    if-eqz v6, :cond_12

    .line 170
    .line 171
    iget-object v6, p1, Lojj;->a:Lqdz;

    .line 172
    .line 173
    sget-object v8, Lqdz;->a:Lqdz;

    .line 174
    .line 175
    if-ne v6, v8, :cond_12

    .line 176
    .line 177
    iget-object v6, v0, Lezu;->j:Landroid/os/Handler;

    .line 178
    .line 179
    iget-object v9, v0, Lezu;->k:Ljava/lang/Runnable;

    .line 180
    .line 181
    invoke-virtual {v6, v9}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v0, p1}, Lezu;->a(Lojj;)I

    .line 185
    .line 186
    .line 187
    move-result v6

    .line 188
    if-eq v6, v4, :cond_e

    .line 189
    .line 190
    if-eq v6, v3, :cond_e

    .line 191
    .line 192
    const/16 v3, 0x3e

    .line 193
    .line 194
    const/16 v4, 0x43

    .line 195
    .line 196
    const/16 v9, 0x42

    .line 197
    .line 198
    if-eq v6, v3, :cond_8

    .line 199
    .line 200
    if-eq v6, v9, :cond_8

    .line 201
    .line 202
    if-eq v6, v4, :cond_7

    .line 203
    .line 204
    if-lez v6, :cond_12

    .line 205
    .line 206
    iget-object v0, v0, Lezu;->n:Lezt;

    .line 207
    .line 208
    invoke-interface {v0}, Lezt;->d()V

    .line 209
    .line 210
    .line 211
    goto/16 :goto_4

    .line 212
    .line 213
    :cond_7
    iget-object v2, v0, Lezu;->n:Lezt;

    .line 214
    .line 215
    invoke-interface {v2}, Lezt;->d()V

    .line 216
    .line 217
    .line 218
    iget-object v2, v0, Lezu;->d:Ljava/lang/StringBuilder;

    .line 219
    .line 220
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I

    .line 221
    .line 222
    .line 223
    move-result v3

    .line 224
    if-lez v3, :cond_12

    .line 225
    .line 226
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I

    .line 227
    .line 228
    .line 229
    move-result p0

    .line 230
    add-int/lit8 p0, p0, -0x1

    .line 231
    .line 232
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {v0}, Lezu;->b()Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    iput-object p0, v0, Lezu;->e:Ljava/lang/String;

    .line 240
    .line 241
    invoke-virtual {v0}, Lezu;->e()V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v0}, Lezu;->f()V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->length()I

    .line 248
    .line 249
    .line 250
    move-result p0

    .line 251
    if-lez p0, :cond_13

    .line 252
    .line 253
    iget-boolean p0, v0, Lezu;->f:Z

    .line 254
    .line 255
    if-eqz p0, :cond_13

    .line 256
    .line 257
    iget p0, v0, Lezu;->h:I

    .line 258
    .line 259
    invoke-virtual {v0, p0}, Lezu;->d(I)V

    .line 260
    .line 261
    .line 262
    return v1

    .line 263
    :cond_8
    iget-object v3, v0, Lezu;->d:Ljava/lang/StringBuilder;

    .line 264
    .line 265
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->length()I

    .line 266
    .line 267
    .line 268
    move-result v3

    .line 269
    if-nez v3, :cond_9

    .line 270
    .line 271
    iget-object v0, v0, Lezu;->n:Lezt;

    .line 272
    .line 273
    invoke-interface {v0}, Lezt;->d()V

    .line 274
    .line 275
    .line 276
    goto/16 :goto_4

    .line 277
    .line 278
    :cond_9
    const-string v3, "[enter]"

    .line 279
    .line 280
    if-ne v6, v9, :cond_a

    .line 281
    .line 282
    iget-object v6, v0, Lezu;->e:Ljava/lang/String;

    .line 283
    .line 284
    invoke-static {v6, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    move-result v6

    .line 288
    if-nez v6, :cond_12

    .line 289
    .line 290
    :cond_a
    iget-object p0, v0, Lezu;->e:Ljava/lang/String;

    .line 291
    .line 292
    if-eqz p0, :cond_d

    .line 293
    .line 294
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 295
    .line 296
    .line 297
    move-result p1

    .line 298
    const/16 v6, -0x2719

    .line 299
    .line 300
    const/16 v7, -0x2773

    .line 301
    .line 302
    sparse-switch p1, :sswitch_data_0

    .line 303
    .line 304
    .line 305
    goto/16 :goto_1

    .line 306
    .line 307
    :sswitch_0
    const-string p1, "[candidate 4]"

    .line 308
    .line 309
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 310
    .line 311
    .line 312
    move-result p1

    .line 313
    if-eqz p1, :cond_c

    .line 314
    .line 315
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 316
    .line 317
    const/4 p1, 0x4

    .line 318
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 319
    .line 320
    .line 321
    move-result-object p1

    .line 322
    invoke-interface {p0, v7, p1}, Lezt;->h(ILjava/lang/Object;)V

    .line 323
    .line 324
    .line 325
    goto/16 :goto_2

    .line 326
    .line 327
    :sswitch_1
    const-string p1, "[candidate 3]"

    .line 328
    .line 329
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 330
    .line 331
    .line 332
    move-result p1

    .line 333
    if-eqz p1, :cond_c

    .line 334
    .line 335
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 336
    .line 337
    const/4 p1, 0x3

    .line 338
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 339
    .line 340
    .line 341
    move-result-object p1

    .line 342
    invoke-interface {p0, v7, p1}, Lezt;->h(ILjava/lang/Object;)V

    .line 343
    .line 344
    .line 345
    goto/16 :goto_2

    .line 346
    .line 347
    :sswitch_2
    const-string p1, "[candidate 2]"

    .line 348
    .line 349
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 350
    .line 351
    .line 352
    move-result p1

    .line 353
    if-eqz p1, :cond_c

    .line 354
    .line 355
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 356
    .line 357
    const/4 p1, 0x2

    .line 358
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    invoke-interface {p0, v7, p1}, Lezt;->h(ILjava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    goto/16 :goto_2

    .line 366
    .line 367
    :sswitch_3
    const-string p1, "[candidate 1]"

    .line 368
    .line 369
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 370
    .line 371
    .line 372
    move-result p1

    .line 373
    if-eqz p1, :cond_c

    .line 374
    .line 375
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 376
    .line 377
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 378
    .line 379
    .line 380
    move-result-object p1

    .line 381
    invoke-interface {p0, v7, p1}, Lezt;->h(ILjava/lang/Object;)V

    .line 382
    .line 383
    .line 384
    goto/16 :goto_2

    .line 385
    .line 386
    :sswitch_4
    const-string p1, "[backspace]"

    .line 387
    .line 388
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 389
    .line 390
    .line 391
    move-result p1

    .line 392
    if-eqz p1, :cond_c

    .line 393
    .line 394
    invoke-virtual {v0}, Lezu;->c()V

    .line 395
    .line 396
    .line 397
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 398
    .line 399
    invoke-interface {p0, v4, v5, v5, v5}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 400
    .line 401
    .line 402
    const/16 p1, -0x2747

    .line 403
    .line 404
    invoke-interface {p0, p1, v5, v5, v5}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 405
    .line 406
    .line 407
    goto/16 :goto_2

    .line 408
    .line 409
    :sswitch_5
    const-string p1, "[hint]"

    .line 410
    .line 411
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 412
    .line 413
    .line 414
    move-result p1

    .line 415
    if-eqz p1, :cond_c

    .line 416
    .line 417
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 418
    .line 419
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;

    .line 420
    .line 421
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->j:Lezx;

    .line 422
    .line 423
    if-eqz p0, :cond_d

    .line 424
    .line 425
    invoke-virtual {p0}, Lezx;->c()V

    .line 426
    .line 427
    .line 428
    goto :goto_2

    .line 429
    :sswitch_6
    const-string p1, "[space]"

    .line 430
    .line 431
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 432
    .line 433
    .line 434
    move-result p1

    .line 435
    if-eqz p1, :cond_c

    .line 436
    .line 437
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 438
    .line 439
    sget-object p1, Lqex;->b:Lqex;

    .line 440
    .line 441
    const-string v2, " "

    .line 442
    .line 443
    invoke-interface {p0, v6, p1, v2, v5}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 444
    .line 445
    .line 446
    goto :goto_2

    .line 447
    :sswitch_7
    const-string p1, "[shift]"

    .line 448
    .line 449
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 450
    .line 451
    .line 452
    move-result p1

    .line 453
    if-eqz p1, :cond_c

    .line 454
    .line 455
    iget-wide p0, v0, Lezu;->b:J

    .line 456
    .line 457
    invoke-static {p0, p1}, Lqev;->v(J)Z

    .line 458
    .line 459
    .line 460
    move-result p0

    .line 461
    const/16 p1, -0x2731

    .line 462
    .line 463
    const/16 v2, -0x2730

    .line 464
    .line 465
    if-eqz p0, :cond_b

    .line 466
    .line 467
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 468
    .line 469
    sget-object v3, Lqdz;->h:Lqdz;

    .line 470
    .line 471
    invoke-interface {p0, v2, v5, v5, v3}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 472
    .line 473
    .line 474
    const/16 v2, 0x73

    .line 475
    .line 476
    invoke-interface {p0, v2, v5, v5, v8}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 477
    .line 478
    .line 479
    sget-object v2, Lqdz;->i:Lqdz;

    .line 480
    .line 481
    invoke-interface {p0, p1, v5, v5, v2}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 482
    .line 483
    .line 484
    goto :goto_2

    .line 485
    :cond_b
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 486
    .line 487
    sget-object v3, Lqdz;->h:Lqdz;

    .line 488
    .line 489
    invoke-interface {p0, v2, v5, v5, v3}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 490
    .line 491
    .line 492
    const/16 v2, 0x3b

    .line 493
    .line 494
    invoke-interface {p0, v2, v5, v5, v8}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 495
    .line 496
    .line 497
    sget-object v2, Lqdz;->i:Lqdz;

    .line 498
    .line 499
    invoke-interface {p0, p1, v5, v5, v2}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 500
    .line 501
    .line 502
    goto :goto_2

    .line 503
    :sswitch_8
    invoke-virtual {p0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 504
    .line 505
    .line 506
    move-result p1

    .line 507
    if-eqz p1, :cond_c

    .line 508
    .line 509
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 510
    .line 511
    invoke-interface {p0, v2, v5}, Lezt;->h(ILjava/lang/Object;)V

    .line 512
    .line 513
    .line 514
    goto :goto_2

    .line 515
    :cond_c
    :goto_1
    iget-object p1, v0, Lezu;->n:Lezt;

    .line 516
    .line 517
    sget-object v2, Lqex;->b:Lqex;

    .line 518
    .line 519
    invoke-interface {p1, v6, v2, p0, v5}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 520
    .line 521
    .line 522
    iget-boolean p0, v0, Lezu;->g:Z

    .line 523
    .line 524
    if-eqz p0, :cond_d

    .line 525
    .line 526
    iget p0, v0, Lezu;->i:I

    .line 527
    .line 528
    invoke-virtual {v0, p0}, Lezu;->d(I)V

    .line 529
    .line 530
    .line 531
    :cond_d
    :goto_2
    invoke-virtual {v0}, Lezu;->c()V

    .line 532
    .line 533
    .line 534
    invoke-virtual {v0}, Lezu;->f()V

    .line 535
    .line 536
    .line 537
    goto :goto_5

    .line 538
    :cond_e
    iget-object p0, v0, Lezu;->n:Lezt;

    .line 539
    .line 540
    invoke-interface {p0}, Lezt;->d()V

    .line 541
    .line 542
    .line 543
    if-ne v6, v3, :cond_f

    .line 544
    .line 545
    iget-object p0, v0, Lezu;->d:Ljava/lang/StringBuilder;

    .line 546
    .line 547
    const/16 p1, 0x2e

    .line 548
    .line 549
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 550
    .line 551
    .line 552
    goto :goto_3

    .line 553
    :cond_f
    if-ne v6, v4, :cond_10

    .line 554
    .line 555
    iget-object p0, v0, Lezu;->d:Ljava/lang/StringBuilder;

    .line 556
    .line 557
    const/16 p1, 0x2d

    .line 558
    .line 559
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 560
    .line 561
    .line 562
    :cond_10
    :goto_3
    iget-object p0, v0, Lezu;->d:Ljava/lang/StringBuilder;

    .line 563
    .line 564
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->length()I

    .line 565
    .line 566
    .line 567
    move-result p1

    .line 568
    sget v2, Lezu;->a:I

    .line 569
    .line 570
    if-le p1, v2, :cond_11

    .line 571
    .line 572
    invoke-virtual {p0, v7}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 573
    .line 574
    .line 575
    :cond_11
    invoke-virtual {v0}, Lezu;->b()Ljava/lang/String;

    .line 576
    .line 577
    .line 578
    move-result-object p1

    .line 579
    iput-object p1, v0, Lezu;->e:Ljava/lang/String;

    .line 580
    .line 581
    invoke-virtual {v0}, Lezu;->e()V

    .line 582
    .line 583
    .line 584
    invoke-virtual {v0}, Lezu;->f()V

    .line 585
    .line 586
    .line 587
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->length()I

    .line 588
    .line 589
    .line 590
    move-result p0

    .line 591
    if-lez p0, :cond_13

    .line 592
    .line 593
    iget-boolean p0, v0, Lezu;->f:Z

    .line 594
    .line 595
    if-eqz p0, :cond_13

    .line 596
    .line 597
    iget p0, v0, Lezu;->h:I

    .line 598
    .line 599
    invoke-virtual {v0, p0}, Lezu;->d(I)V

    .line 600
    .line 601
    .line 602
    goto :goto_5

    .line 603
    :cond_12
    :goto_4
    invoke-super {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->m(Lojj;)Z

    .line 604
    .line 605
    .line 606
    move-result p0

    .line 607
    if-nez p0, :cond_13

    .line 608
    .line 609
    move v1, v7

    .line 610
    :cond_13
    :goto_5
    return v1

    .line 611
    :sswitch_data_0
    .sparse-switch
        -0x7f8b1b60 -> :sswitch_8
        -0x6800cbca -> :sswitch_7
        -0x6793bfce -> :sswitch_6
        -0x5ecc0cc5 -> :sswitch_5
        -0x4dc4c9a7 -> :sswitch_4
        0x99a5e4 -> :sswitch_3
        0x99a603 -> :sswitch_2
        0x99a622 -> :sswitch_1
        0x99a641 -> :sswitch_0
    .end sparse-switch
.end method

.method protected final w()Lpnk;
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lezs;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->y:Landroid/content/Context;

    .line 11
    .line 12
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 13
    .line 14
    invoke-direct {v1, p0, v0, v2}, Lezs;-><init>(Lpnj;Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 15
    .line 16
    .line 17
    return-object v1
.end method

.method protected final z(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 2

    .line 1
    const v0, 0x7f0b0545

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 9
    .line 10
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->p:Lezr;

    .line 11
    .line 12
    iput-object v0, v1, Lezr;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 13
    .line 14
    const v0, 0x7f0b0505

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 22
    .line 23
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/MorseKeyboard;->N:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 24
    .line 25
    return-void
.end method
