.class public final Lpcm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final c:Lxhg;


# instance fields
.field public a:Z

.field public b:Z

.field private final d:Lpac;

.field private e:Ljava/lang/CharSequence;

.field private f:I

.field private final g:Ljava/util/ArrayList;

.field private h:I

.field private i:I

.field private j:I

.field private final k:Lqhw;

.field private final l:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/ime/scrub/ScrubDeleteHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpcm;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lpac;Z)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lpcm;->a:Z

    .line 6
    .line 7
    new-instance v1, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lpcm;->g:Ljava/util/ArrayList;

    .line 13
    .line 14
    iput v0, p0, Lpcm;->h:I

    .line 15
    .line 16
    iput-boolean v0, p0, Lpcm;->b:Z

    .line 17
    .line 18
    iput v0, p0, Lpcm;->i:I

    .line 19
    .line 20
    iput v0, p0, Lpcm;->j:I

    .line 21
    .line 22
    iput-object p1, p0, Lpcm;->d:Lpac;

    .line 23
    .line 24
    invoke-interface {p1}, Lpac;->R()Lqhw;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iput-object p1, p0, Lpcm;->k:Lqhw;

    .line 29
    .line 30
    iput-boolean p2, p0, Lpcm;->l:Z

    .line 31
    .line 32
    return-void
.end method

.method private static f(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 5

    .line 1
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    sget-object v1, Lodj;->c:Lodj;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lodj;->a(Landroid/view/inputmethod/EditorInfo;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    :goto_0
    const/16 v2, 0xa

    .line 21
    .line 22
    if-ge v1, v0, :cond_0

    .line 23
    .line 24
    invoke-interface {p0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-ne v3, v2, :cond_0

    .line 29
    .line 30
    add-int/lit8 v1, v1, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    :goto_1
    if-le v0, v1, :cond_1

    .line 34
    .line 35
    add-int/lit8 v3, v0, -0x1

    .line 36
    .line 37
    invoke-interface {p0, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-ne v4, v2, :cond_1

    .line 42
    .line 43
    move v0, v3

    .line 44
    goto :goto_1

    .line 45
    :cond_1
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    sub-int v3, v0, v1

    .line 50
    .line 51
    if-eq v3, v2, :cond_2

    .line 52
    .line 53
    invoke-interface {p0, v1, v0}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :cond_2
    return-object p0
.end method


# virtual methods
.method public final a(I)Ljava/lang/CharSequence;
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpcm;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string p0, ""

    .line 6
    .line 7
    goto :goto_1

    .line 8
    :cond_0
    iget-object v0, p0, Lpcm;->d:Lpac;

    .line 9
    .line 10
    invoke-interface {v0}, Lpac;->b()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lpcm;->e(I)V

    .line 14
    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput-boolean p1, p0, Lpcm;->a:Z

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    invoke-interface {v0, p1, p1, v1}, Lpac;->gq(III)Lpgo;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-interface {v0}, Lpac;->i()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v2}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object p0, p0, Lpcm;->k:Lqhw;

    .line 32
    .line 33
    sget-object v2, Lpah;->a:Lpah;

    .line 34
    .line 35
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-eqz v3, :cond_1

    .line 40
    .line 41
    move v3, p1

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    invoke-virtual {v3, p1, v4}, Ljava/lang/String;->codePointCount(II)I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    :goto_0
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    new-array v1, v1, [Ljava/lang/Object;

    .line 60
    .line 61
    aput-object v3, v1, p1

    .line 62
    .line 63
    invoke-interface {p0, v2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    move-object p0, v0

    .line 67
    :goto_1
    return-object p0
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpcm;->b:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lpcm;->a:Z

    .line 6
    .line 7
    return-void
.end method

.method public final c()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpcm;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lpcm;->d:Lpac;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-interface {v0, v1, v1, v1}, Lpac;->gq(III)Lpgo;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Lpgo;->p()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-nez v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lpcm;->b()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {v0}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {v0}, Lpcm;->f(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    iget-object v2, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    iget-object v2, p0, Lpcm;->g:Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-nez v4, :cond_1

    .line 42
    .line 43
    iget-object v3, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 44
    .line 45
    invoke-static {v2}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    check-cast v4, Ljava/lang/Integer;

    .line 50
    .line 51
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    check-cast v1, Ljava/lang/Integer;

    .line 60
    .line 61
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    invoke-interface {v3, v4, v1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-static {v1}, Lpcm;->f(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    :cond_1
    invoke-static {v0, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-nez v0, :cond_2

    .line 78
    .line 79
    invoke-virtual {p0}, Lpcm;->b()V

    .line 80
    .line 81
    .line 82
    :cond_2
    :goto_0
    return-void
.end method

.method public final d(Lbmt;)V
    .locals 6

    .line 1
    iget-object v0, p1, Lbmt;->a:Ljava/lang/Object;

    .line 2
    .line 3
    const-string v1, "startScrub"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/ime/scrub/ScrubDeleteHandler"

    .line 6
    .line 7
    const-string v3, "ScrubDeleteHandler.java"

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object v4, Lpcm;->c:Lxhg;

    .line 12
    .line 13
    sget-object v5, Lood;->a:Lood;

    .line 14
    .line 15
    invoke-virtual {v4, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    const/16 v5, 0xd2

    .line 20
    .line 21
    invoke-interface {v4, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    check-cast v4, Lxhd;

    .line 26
    .line 27
    const-string v5, "composingRange.first is null"

    .line 28
    .line 29
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    iget-object p1, p1, Lbmt;->b:Ljava/lang/Object;

    .line 33
    .line 34
    if-nez p1, :cond_1

    .line 35
    .line 36
    sget-object v4, Lpcm;->c:Lxhg;

    .line 37
    .line 38
    sget-object v5, Lood;->a:Lood;

    .line 39
    .line 40
    invoke-virtual {v4, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    const/16 v5, 0xd5

    .line 45
    .line 46
    invoke-interface {v4, v2, v1, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lxhd;

    .line 51
    .line 52
    const-string v2, "composingRange.second is null"

    .line 53
    .line 54
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    const/4 v1, 0x0

    .line 58
    if-nez v0, :cond_2

    .line 59
    .line 60
    move v0, v1

    .line 61
    goto :goto_0

    .line 62
    :cond_2
    check-cast v0, Ljava/lang/Integer;

    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    :goto_0
    if-nez p1, :cond_3

    .line 69
    .line 70
    move p1, v1

    .line 71
    goto :goto_1

    .line 72
    :cond_3
    check-cast p1, Ljava/lang/Integer;

    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    :goto_1
    iput v1, p0, Lpcm;->h:I

    .line 79
    .line 80
    iput-boolean v1, p0, Lpcm;->b:Z

    .line 81
    .line 82
    const/4 v1, 0x0

    .line 83
    iput-object v1, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 84
    .line 85
    iget-object v1, p0, Lpcm;->g:Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 88
    .line 89
    .line 90
    const/4 v1, 0x1

    .line 91
    iput-boolean v1, p0, Lpcm;->a:Z

    .line 92
    .line 93
    iput v0, p0, Lpcm;->i:I

    .line 94
    .line 95
    iput p1, p0, Lpcm;->j:I

    .line 96
    .line 97
    iget-object p0, p0, Lpcm;->d:Lpac;

    .line 98
    .line 99
    invoke-interface {p0}, Lpac;->I()V

    .line 100
    .line 101
    .line 102
    return-void
.end method

.method public final e(I)V
    .locals 8

    .line 1
    iget-boolean v0, p0, Lpcm;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_a

    .line 4
    .line 5
    iget-object v0, p0, Lpcm;->d:Lpac;

    .line 6
    .line 7
    invoke-interface {v0}, Lpac;->b()V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    iget v2, p0, Lpcm;->h:I

    .line 16
    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    invoke-interface {v0}, Lpac;->j()V

    .line 22
    .line 23
    .line 24
    :cond_0
    iget v2, p0, Lpcm;->h:I

    .line 25
    .line 26
    if-ne p1, v2, :cond_1

    .line 27
    .line 28
    move v2, v1

    .line 29
    goto/16 :goto_3

    .line 30
    .line 31
    :cond_1
    iget-object v2, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 32
    .line 33
    if-nez v2, :cond_3

    .line 34
    .line 35
    const/16 v2, 0x3e8

    .line 36
    .line 37
    invoke-interface {v0, v2, v2, v1}, Lpac;->gq(III)Lpgo;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    iput v1, p0, Lpcm;->f:I

    .line 42
    .line 43
    if-nez v2, :cond_2

    .line 44
    .line 45
    const-string v2, ""

    .line 46
    .line 47
    iput-object v2, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 48
    .line 49
    iget-object v2, p0, Lpcm;->g:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 52
    .line 53
    .line 54
    iget v3, p0, Lpcm;->f:I

    .line 55
    .line 56
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    iget v3, v2, Lpgo;->c:I

    .line 65
    .line 66
    iput v3, p0, Lpcm;->f:I

    .line 67
    .line 68
    iget-object v2, v2, Lpgo;->b:Ljava/lang/CharSequence;

    .line 69
    .line 70
    iput-object v2, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 71
    .line 72
    iget-object v2, p0, Lpcm;->g:Ljava/util/ArrayList;

    .line 73
    .line 74
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 75
    .line 76
    .line 77
    iget v3, p0, Lpcm;->f:I

    .line 78
    .line 79
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    :cond_3
    :goto_0
    neg-int v2, p1

    .line 87
    iget-object v3, p0, Lpcm;->g:Ljava/util/ArrayList;

    .line 88
    .line 89
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    if-lt v2, v4, :cond_6

    .line 94
    .line 95
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 96
    .line 97
    .line 98
    move-result v4

    .line 99
    add-int/lit8 v4, v4, -0x1

    .line 100
    .line 101
    iget-boolean v5, p0, Lpcm;->l:Z

    .line 102
    .line 103
    sub-int v4, v2, v4

    .line 104
    .line 105
    if-eqz v5, :cond_4

    .line 106
    .line 107
    move v6, v1

    .line 108
    goto :goto_2

    .line 109
    :cond_4
    sget-object v5, Lpcl;->a:Ljava/util/regex/Pattern;

    .line 110
    .line 111
    iget-object v6, p0, Lpcm;->e:Ljava/lang/CharSequence;

    .line 112
    .line 113
    invoke-virtual {v5, v6}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    add-int/lit8 v6, v6, -0x1

    .line 122
    .line 123
    invoke-virtual {v3, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v6

    .line 127
    check-cast v6, Ljava/lang/Integer;

    .line 128
    .line 129
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 130
    .line 131
    .line 132
    move-result v6

    .line 133
    :goto_1
    if-lez v4, :cond_5

    .line 134
    .line 135
    if-lez v6, :cond_5

    .line 136
    .line 137
    invoke-virtual {v5, v1, v6}, Ljava/util/regex/Matcher;->region(II)Ljava/util/regex/Matcher;

    .line 138
    .line 139
    .line 140
    invoke-virtual {v5}, Ljava/util/regex/Matcher;->find()Z

    .line 141
    .line 142
    .line 143
    move-result v7

    .line 144
    if-eqz v7, :cond_5

    .line 145
    .line 146
    invoke-virtual {v5}, Ljava/util/regex/Matcher;->start()I

    .line 147
    .line 148
    .line 149
    move-result v6

    .line 150
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 151
    .line 152
    .line 153
    move-result-object v7

    .line 154
    invoke-virtual {v3, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    add-int/lit8 v4, v4, -0x1

    .line 158
    .line 159
    goto :goto_1

    .line 160
    :cond_5
    :goto_2
    add-int/lit8 v5, v4, -0x1

    .line 161
    .line 162
    if-lez v4, :cond_6

    .line 163
    .line 164
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    invoke-virtual {v3, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move v4, v5

    .line 172
    goto :goto_2

    .line 173
    :cond_6
    invoke-virtual {v3, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v2

    .line 177
    check-cast v2, Ljava/lang/Integer;

    .line 178
    .line 179
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 180
    .line 181
    .line 182
    move-result v2

    .line 183
    iget v4, p0, Lpcm;->h:I

    .line 184
    .line 185
    neg-int v4, v4

    .line 186
    invoke-virtual {v3, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    check-cast v3, Ljava/lang/Integer;

    .line 191
    .line 192
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 193
    .line 194
    .line 195
    move-result v3

    .line 196
    sub-int/2addr v2, v3

    .line 197
    :goto_3
    const/4 v3, 0x0

    .line 198
    if-eqz v2, :cond_7

    .line 199
    .line 200
    invoke-interface {v0, v2, v1}, Lpac;->n(II)V

    .line 201
    .line 202
    .line 203
    invoke-static {}, Lskm;->o()Z

    .line 204
    .line 205
    .line 206
    move-result v1

    .line 207
    if-eqz v1, :cond_7

    .line 208
    .line 209
    new-instance v1, Lqey;

    .line 210
    .line 211
    const/16 v4, -0x276b

    .line 212
    .line 213
    const v5, 0x7fffffff

    .line 214
    .line 215
    .line 216
    invoke-direct {v1, v4, v3, v3, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 217
    .line 218
    .line 219
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    invoke-interface {v0, v1}, Lpac;->h(Lojj;)V

    .line 224
    .line 225
    .line 226
    :cond_7
    iget v1, p0, Lpcm;->h:I

    .line 227
    .line 228
    if-eqz v1, :cond_9

    .line 229
    .line 230
    if-nez p1, :cond_9

    .line 231
    .line 232
    iget v1, p0, Lpcm;->i:I

    .line 233
    .line 234
    if-gtz v1, :cond_8

    .line 235
    .line 236
    iget v4, p0, Lpcm;->j:I

    .line 237
    .line 238
    if-lez v4, :cond_9

    .line 239
    .line 240
    :cond_8
    iget v4, p0, Lpcm;->j:I

    .line 241
    .line 242
    invoke-interface {v0, v1, v4, v3}, Lpac;->t(IILjava/lang/CharSequence;)V

    .line 243
    .line 244
    .line 245
    :cond_9
    invoke-interface {v0}, Lpac;->i()V

    .line 246
    .line 247
    .line 248
    iget v0, p0, Lpcm;->f:I

    .line 249
    .line 250
    add-int/2addr v0, v2

    .line 251
    iput v0, p0, Lpcm;->f:I

    .line 252
    .line 253
    iput p1, p0, Lpcm;->h:I

    .line 254
    .line 255
    :cond_a
    return-void
.end method
