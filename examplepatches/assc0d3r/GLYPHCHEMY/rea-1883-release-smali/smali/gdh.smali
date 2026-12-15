.class public final Lgdh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/regex/Pattern;

.field private static final j:Lxhg;


# instance fields
.field final b:Ljava/util/List;

.field final c:Ljava/util/List;

.field public d:Z

.field public e:Lozm;

.field public final f:Lwsj;

.field public final g:Lwsj;

.field public final h:Lwsj;

.field public final i:Lqhw;

.field private k:Lgcy;

.field private l:I

.field private final m:Lozj;

.field private final n:Landroid/content/Context;

.field private o:Z

.field private final p:Lwsj;

.field private final q:Lwsj;

.field private r:Z

.field private s:Z

.field private final t:I

.field private u:I

.field private v:Lyay;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "[a-zA-Z0-9\\+\\.\\_\\%\\-!#$%&\'`\\*/{|}=?^~]{1,256}\\@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgdh;->a:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/SuggestionCandidateSupplier"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lgdh;->j:Lxhg;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;I)V
    .locals 7

    .line 1
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfdr;

    .line 6
    .line 7
    const/16 v2, 0xc

    .line 8
    .line 9
    invoke-direct {v1, v0, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v2, Lfdr;

    .line 17
    .line 18
    const/16 v3, 0x11

    .line 19
    .line 20
    invoke-direct {v2, v0, v3}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    new-instance v0, Lfds;

    .line 24
    .line 25
    const/4 v3, 0x6

    .line 26
    invoke-direct {v0, v3}, Lfds;-><init>(I)V

    .line 27
    .line 28
    .line 29
    new-instance v3, Lfds;

    .line 30
    .line 31
    const/4 v4, 0x7

    .line 32
    invoke-direct {v3, v4}, Lfds;-><init>(I)V

    .line 33
    .line 34
    .line 35
    sget-boolean v4, Lshf;->j:Z

    .line 36
    .line 37
    if-nez v4, :cond_0

    .line 38
    .line 39
    new-instance v4, Lohy;

    .line 40
    .line 41
    const/4 v5, 0x2

    .line 42
    invoke-direct {v4, v5}, Lohy;-><init>(I)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    if-nez v4, :cond_1

    .line 51
    .line 52
    move-object v4, p1

    .line 53
    :cond_1
    new-instance v5, Lnsf;

    .line 54
    .line 55
    const/16 v6, 0x9

    .line 56
    .line 57
    invoke-direct {v5, v4, v6}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    new-instance v4, Lshd;

    .line 61
    .line 62
    invoke-direct {v4, v5}, Lshd;-><init>(Ljava/util/function/Supplier;)V

    .line 63
    .line 64
    .line 65
    :goto_0
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    new-instance v5, Lgde;

    .line 69
    .line 70
    invoke-direct {v5, v4}, Lgde;-><init>(Ljava/util/function/Supplier;)V

    .line 71
    .line 72
    .line 73
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 74
    .line 75
    .line 76
    new-instance v4, Ljava/util/ArrayList;

    .line 77
    .line 78
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 79
    .line 80
    .line 81
    iput-object v4, p0, Lgdh;->b:Ljava/util/List;

    .line 82
    .line 83
    new-instance v4, Ljava/util/ArrayList;

    .line 84
    .line 85
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 86
    .line 87
    .line 88
    iput-object v4, p0, Lgdh;->c:Ljava/util/List;

    .line 89
    .line 90
    const/4 v4, 0x0

    .line 91
    iput v4, p0, Lgdh;->l:I

    .line 92
    .line 93
    new-instance v6, Lozj;

    .line 94
    .line 95
    invoke-direct {v6}, Lozj;-><init>()V

    .line 96
    .line 97
    .line 98
    iput-object v6, p0, Lgdh;->m:Lozj;

    .line 99
    .line 100
    iput-boolean v4, p0, Lgdh;->d:Z

    .line 101
    .line 102
    iput-boolean v4, p0, Lgdh;->o:Z

    .line 103
    .line 104
    const/4 v6, 0x1

    .line 105
    iput v6, p0, Lgdh;->u:I

    .line 106
    .line 107
    iput-boolean v6, p0, Lgdh;->r:Z

    .line 108
    .line 109
    iput-object p1, p0, Lgdh;->n:Landroid/content/Context;

    .line 110
    .line 111
    iput-object p2, p0, Lgdh;->i:Lqhw;

    .line 112
    .line 113
    iput p3, p0, Lgdh;->t:I

    .line 114
    .line 115
    invoke-static {p1, p3, v4}, Lgdh;->p(Landroid/content/Context;IZ)Lgcy;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    iput-object p1, p0, Lgdh;->k:Lgcy;

    .line 120
    .line 121
    iput-object v1, p0, Lgdh;->p:Lwsj;

    .line 122
    .line 123
    iput-object v2, p0, Lgdh;->f:Lwsj;

    .line 124
    .line 125
    iput-object v0, p0, Lgdh;->g:Lwsj;

    .line 126
    .line 127
    iput-object v3, p0, Lgdh;->h:Lwsj;

    .line 128
    .line 129
    iput-object v5, p0, Lgdh;->q:Lwsj;

    .line 130
    .line 131
    return-void
.end method

.method public static a(Lozm;Ljava/lang/CharSequence;)Lozm;
    .locals 5

    .line 1
    if-eqz p0, :cond_2

    .line 2
    .line 3
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Lozm;->a:Ljava/lang/CharSequence;

    .line 10
    .line 11
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const/4 v2, 0x0

    .line 16
    if-nez v1, :cond_1

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    if-le v1, v3, :cond_1

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    :goto_0
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-ge v1, v3, :cond_0

    .line 34
    .line 35
    invoke-interface {v0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    invoke-interface {p1, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    if-ne v3, v4, :cond_1

    .line 44
    .line 45
    add-int/lit8 v1, v1, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    new-instance v1, Lozj;

    .line 49
    .line 50
    invoke-direct {v1}, Lozj;-><init>()V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1, p0}, Lozj;->b(Lozm;)V

    .line 54
    .line 55
    .line 56
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    invoke-interface {v0, p0, p1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    iput-object p0, v1, Lozj;->a:Ljava/lang/CharSequence;

    .line 69
    .line 70
    const/4 p0, -0x1

    .line 71
    iput p0, v1, Lozj;->k:I

    .line 72
    .line 73
    iput p0, v1, Lozj;->l:I

    .line 74
    .line 75
    invoke-virtual {v1}, Lozj;->a()Lozm;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    goto :goto_1

    .line 80
    :cond_1
    move-object p0, v2

    .line 81
    :cond_2
    :goto_1
    return-object p0
.end method

.method static m(Landroid/content/Context;)Z
    .locals 4

    .line 1
    sget-object v0, Lmsa;->g:Lmsa;

    .line 2
    .line 3
    invoke-static {v0}, Lmtq;->r(Lmsa;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_3

    .line 9
    .line 10
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-class v2, Lmtq;

    .line 15
    .line 16
    invoke-virtual {v0, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lmtq;

    .line 21
    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    :goto_0
    invoke-static {v0}, Lmtq;->z(Lmsa;)Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    const/4 v3, 0x1

    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const v0, 0x7f140a87

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v0, v3}, Lcgm;->x(IZ)Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    goto :goto_1

    .line 49
    :cond_1
    sget-object p0, Lmsa;->b:Lmsa;

    .line 50
    .line 51
    if-eq v0, p0, :cond_2

    .line 52
    .line 53
    sget-object p0, Lmsa;->a:Lmsa;

    .line 54
    .line 55
    if-ne v0, p0, :cond_3

    .line 56
    .line 57
    :cond_2
    move v1, v3

    .line 58
    :cond_3
    :goto_1
    return v1
.end method

.method private static p(Landroid/content/Context;IZ)Lgcy;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, v0, :cond_2

    .line 3
    .line 4
    const/4 p0, 0x2

    .line 5
    if-eq p1, p0, :cond_1

    .line 6
    .line 7
    const/4 p0, 0x3

    .line 8
    if-eq p1, p0, :cond_0

    .line 9
    .line 10
    new-instance p0, Lgdg;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    new-instance p0, Lgdf;

    .line 17
    .line 18
    const/4 p1, 0x7

    .line 19
    invoke-direct {p0, p1}, Lgdf;-><init>(I)V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_1
    new-instance p0, Lgdf;

    .line 24
    .line 25
    const/4 p1, 0x5

    .line 26
    invoke-direct {p0, p1}, Lgdf;-><init>(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_2
    if-eqz p2, :cond_3

    .line 31
    .line 32
    new-instance p1, Lgdf;

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const p2, 0x7f0c0008

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0, p2}, Landroid/content/res/Resources;->getInteger(I)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    invoke-direct {p1, p0}, Lgdf;-><init>(I)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_3
    new-instance p1, Lgdf;

    .line 50
    .line 51
    sget p2, Lslw;->a:I

    .line 52
    .line 53
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    const p2, 0x7f040234

    .line 58
    .line 59
    .line 60
    const/4 v0, 0x0

    .line 61
    invoke-static {p0, p2, v0}, Lslw;->E(Landroid/content/res/Resources$Theme;II)I

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
    invoke-direct {p1, p0}, Lgdf;-><init>(I)V

    .line 66
    .line 67
    .line 68
    :goto_0
    move-object p0, p1

    .line 69
    :goto_1
    return-object p0
.end method

.method private final q(Lzeg;)Ljava/lang/String;
    .locals 2

    .line 1
    iget v0, p1, Lzeg;->b:I

    .line 2
    .line 3
    and-int/lit8 v0, v0, 0x4

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p1, Lzeg;->f:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p1, Lzeg;->f:Ljava/lang/String;

    .line 16
    .line 17
    const-string p1, "\u200b"

    .line 18
    .line 19
    const-string v0, ""

    .line 20
    .line 21
    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget v0, p1, Lzeg;->d:I

    .line 27
    .line 28
    invoke-static {v0}, Lzdq;->b(I)Lzdq;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    if-nez v0, :cond_1

    .line 33
    .line 34
    sget-object v0, Lzdq;->a:Lzdq;

    .line 35
    .line 36
    :cond_1
    sget-object v1, Lzdq;->d:Lzdq;

    .line 37
    .line 38
    if-ne v0, v1, :cond_2

    .line 39
    .line 40
    iget-object p0, p0, Lgdh;->n:Landroid/content/Context;

    .line 41
    .line 42
    iget-object p1, p1, Lzeg;->e:Ljava/lang/String;

    .line 43
    .line 44
    invoke-static {p0, p1}, Lnrp;->k(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_0

    .line 49
    :cond_2
    iget-object p0, p1, Lzeg;->e:Ljava/lang/String;

    .line 50
    .line 51
    :goto_0
    return-object p0
.end method

.method private static r(Lzeg;)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lzeg;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lzeg;->h:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x7

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget p0, p0, Lzeg;->d:I

    .line 12
    .line 13
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    if-nez p0, :cond_1

    .line 18
    .line 19
    sget-object p0, Lzdq;->a:Lzdq;

    .line 20
    .line 21
    :cond_1
    sget-object v0, Lzdq;->b:Lzdq;

    .line 22
    .line 23
    if-ne p0, v0, :cond_2

    .line 24
    .line 25
    const/16 p0, 0x8

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    const/4 p0, 0x1

    .line 29
    :goto_0
    return p0
.end method

.method private final s(Lzeg;I)Lozj;
    .locals 6

    .line 1
    iget v0, p1, Lzeg;->b:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    and-int/2addr v0, v1

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p1, Lzeg;->f:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p1, Lzeg;->f:Ljava/lang/String;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v0, p1, Lzeg;->e:Ljava/lang/String;

    .line 19
    .line 20
    :goto_0
    iget-object v2, p1, Lzeg;->q:Lzfg;

    .line 21
    .line 22
    if-nez v2, :cond_1

    .line 23
    .line 24
    sget-object v2, Lzfg;->a:Lzfg;

    .line 25
    .line 26
    :cond_1
    iget-boolean v2, v2, Lzfg;->f:Z

    .line 27
    .line 28
    if-eqz v2, :cond_2

    .line 29
    .line 30
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const-string v2, " "

    .line 35
    .line 36
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    :cond_2
    iget v2, p1, Lzeg;->d:I

    .line 41
    .line 42
    invoke-static {v2}, Lzdq;->b(I)Lzdq;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    if-nez v2, :cond_3

    .line 47
    .line 48
    sget-object v2, Lzdq;->a:Lzdq;

    .line 49
    .line 50
    :cond_3
    sget-object v3, Lzdq;->E:Lzdq;

    .line 51
    .line 52
    invoke-virtual {v2, v3}, Lzdq;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    const/4 v3, 0x0

    .line 57
    if-eqz v2, :cond_4

    .line 58
    .line 59
    new-instance v2, Landroid/text/SpannableString;

    .line 60
    .line 61
    invoke-direct {v2, v0}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 62
    .line 63
    .line 64
    new-instance v4, Ltre;

    .line 65
    .line 66
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    const/16 v5, 0x11

    .line 74
    .line 75
    invoke-virtual {v2, v4, v3, v0, v5}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 76
    .line 77
    .line 78
    move-object v0, v2

    .line 79
    :cond_4
    iget-object v2, p0, Lgdh;->m:Lozj;

    .line 80
    .line 81
    invoke-virtual {v2}, Lozj;->c()V

    .line 82
    .line 83
    .line 84
    iput-object v0, v2, Lozj;->a:Ljava/lang/CharSequence;

    .line 85
    .line 86
    const/4 v0, 0x0

    .line 87
    iput-object v0, v2, Lozj;->b:Ljava/lang/CharSequence;

    .line 88
    .line 89
    iget-boolean v0, p1, Lzeg;->h:Z

    .line 90
    .line 91
    iput-boolean v0, v2, Lozj;->g:Z

    .line 92
    .line 93
    iput-boolean v0, v2, Lozj;->o:Z

    .line 94
    .line 95
    iget-boolean p0, p0, Lgdh;->d:Z

    .line 96
    .line 97
    iput-boolean p0, v2, Lozj;->f:Z

    .line 98
    .line 99
    sget p0, Lgda;->a:I

    .line 100
    .line 101
    new-instance p0, Lgdb;

    .line 102
    .line 103
    invoke-direct {p0, p1, p2, v3}, Lgdb;-><init>(Lzeg;II)V

    .line 104
    .line 105
    .line 106
    iput-object p0, v2, Lozj;->m:Ljava/lang/Object;

    .line 107
    .line 108
    iget-object p0, p1, Lzeg;->k:Ljava/lang/String;

    .line 109
    .line 110
    iput-object p0, v2, Lozj;->d:Ljava/lang/CharSequence;

    .line 111
    .line 112
    const/4 p0, 0x5

    .line 113
    const/4 p1, 0x1

    .line 114
    if-eq p2, p0, :cond_5

    .line 115
    .line 116
    if-ne p2, v1, :cond_6

    .line 117
    .line 118
    :cond_5
    move v3, p1

    .line 119
    :cond_6
    iput-boolean v3, v2, Lozj;->j:Z

    .line 120
    .line 121
    return-object v2
.end method


# virtual methods
.method public final declared-synchronized b(I)Ljava/util/List;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Ljava/util/ArrayList;

    .line 3
    .line 4
    iget v1, p0, Lgdh;->l:I

    .line 5
    .line 6
    add-int/2addr p1, v1

    .line 7
    iget-object v2, p0, Lgdh;->b:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    invoke-static {p1, v3}, Ljava/lang/Math;->min(II)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-interface {v2, v1, p1}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 22
    .line 23
    .line 24
    iget p1, p0, Lgdh;->l:I

    .line 25
    .line 26
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    add-int/2addr p1, v1

    .line 31
    iput p1, p0, Lgdh;->l:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    monitor-exit p0

    .line 34
    return-object v0

    .line 35
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    throw p1

    .line 37
    :catchall_0
    move-exception p1

    .line 38
    goto :goto_0
.end method

.method public final declared-synchronized c()Ljava/util/List;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgdh;->c:Ljava/util/List;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    :cond_0
    return-object v0

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw v0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    goto :goto_0
.end method

.method public final declared-synchronized d()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgdh;->b:Ljava/util/List;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput v0, p0, Lgdh;->l:I

    .line 9
    .line 10
    iput-boolean v0, p0, Lgdh;->s:Z

    .line 11
    .line 12
    iget-object v0, p0, Lgdh;->k:Lgcy;

    .line 13
    .line 14
    invoke-interface {v0}, Lgcy;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    monitor-exit p0

    .line 18
    return-void

    .line 19
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    throw v0

    .line 21
    :catchall_0
    move-exception v0

    .line 22
    goto :goto_0
.end method

.method public final declared-synchronized e()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput v0, p0, Lgdh;->l:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 4
    .line 5
    monitor-exit p0

    .line 6
    return-void

    .line 7
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 8
    throw v0

    .line 9
    :catchall_0
    move-exception v0

    .line 10
    goto :goto_0
.end method

.method public final declared-synchronized f()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgdh;->c:Ljava/util/List;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/List;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw v0

    .line 11
    :catchall_0
    move-exception v0

    .line 12
    goto :goto_0
.end method

.method final declared-synchronized g(Z)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-boolean p1, p0, Lgdh;->r:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw p1

    .line 8
    :catchall_0
    move-exception p1

    .line 9
    goto :goto_0
.end method

.method public final declared-synchronized h(Landroid/view/inputmethod/EditorInfo;Lozl;Lzgu;ZZZ)V
    .locals 37

    move-object/from16 v1, p0

    move-object/from16 v4, p3

    move/from16 v0, p6

    monitor-enter p0

    .line 1
    :try_start_0
    invoke-virtual {v1}, Lgdh;->d()V

    .line 2
    invoke-virtual {v1}, Lgdh;->f()V

    const/4 v8, 0x1

    iput v8, v1, Lgdh;->u:I

    .line 3
    sget-object v2, Lgjf;->a:Lomh;

    .line 4
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Boolean;

    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v6

    iget-object v2, v4, Lzgu;->d:Laaxu;

    .line 5
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v9

    const/4 v11, 0x0

    move v12, v11

    const/4 v2, 0x0

    const/4 v3, 0x0

    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    const/4 v13, 0x3

    if-eqz v5, :cond_27

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    move-object v15, v5

    check-cast v15, Lzeg;

    iget v5, v15, Lzeg;->d:I

    invoke-static {v5}, Lzdq;->b(I)Lzdq;

    move-result-object v7

    if-nez v7, :cond_0

    sget-object v7, Lzdq;->a:Lzdq;

    :cond_0
    sget-object v10, Lzdq;->k:Lzdq;

    if-ne v7, v10, :cond_2

    iget-object v5, v1, Lgdh;->c:Ljava/util/List;

    iget v7, v4, Lzgu;->c:I

    invoke-static {v7}, La;->az(I)I

    move-result v7

    if-nez v7, :cond_1

    move v7, v8

    :cond_1
    iget-object v10, v1, Lgdh;->m:Lozj;

    .line 6
    invoke-virtual {v10}, Lozj;->c()V

    sget-object v13, Lozl;->e:Lozl;

    iput-object v13, v10, Lozj;->e:Lozl;

    iget-object v13, v15, Lzeg;->e:Ljava/lang/String;

    iput-object v13, v10, Lozj;->b:Ljava/lang/CharSequence;

    .line 7
    sget v13, Lgda;->a:I

    new-instance v13, Lgdb;

    invoke-direct {v13, v15, v7, v11}, Lgdb;-><init>(Lzeg;II)V

    iput-object v13, v10, Lozj;->m:Ljava/lang/Object;

    .line 8
    invoke-virtual {v10}, Lozj;->a()Lozm;

    move-result-object v7

    .line 9
    invoke-interface {v5, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    move/from16 v27, v6

    move-object/from16 v30, v9

    goto/16 :goto_11

    :cond_2
    invoke-static {v5}, Lzdq;->b(I)Lzdq;

    move-result-object v5

    if-nez v5, :cond_3

    sget-object v5, Lzdq;->a:Lzdq;

    :cond_3
    sget-object v7, Lzdq;->b:Lzdq;

    if-ne v5, v7, :cond_5

    iget-object v3, v15, Lzeg;->e:Ljava/lang/String;

    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    const-string v5, " "

    invoke-virtual {v3, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    if-eqz p5, :cond_4

    iget-object v5, v4, Lzgu;->d:Laaxu;

    .line 10
    invoke-interface {v5}, Laaxu;->size()I

    move-result v5

    if-le v5, v8, :cond_4

    iget-object v5, v4, Lzgu;->d:Laaxu;

    .line 11
    invoke-interface {v5, v8}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lzeg;

    iget-boolean v5, v5, Lzeg;->s:Z

    if-eqz v5, :cond_4

    move-object v10, v3

    move v5, v8

    goto :goto_1

    :cond_4
    move-object v10, v3

    move v5, v11

    :goto_1
    move/from16 v3, p5

    goto :goto_2

    :cond_5
    move-object v10, v3

    move v3, v11

    move v5, v3

    :goto_2
    iget v7, v15, Lzeg;->d:I

    invoke-static {v7}, Lzdq;->b(I)Lzdq;

    move-result-object v7

    if-nez v7, :cond_6

    sget-object v7, Lzdq;->a:Lzdq;

    :cond_6
    const/16 v16, 0x2

    sget-object v14, Lzdq;->m:Lzdq;

    if-ne v7, v14, :cond_7

    if-eqz v10, :cond_7

    iget-object v7, v15, Lzeg;->e:Ljava/lang/String;

    .line 12
    invoke-virtual {v7, v10}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v7

    if-nez v7, :cond_26

    :cond_7
    iget v7, v1, Lgdh;->u:I

    if-eq v7, v13, :cond_28

    if-eq v7, v8, :cond_a

    .line 13
    iget v7, v15, Lzeg;->d:I

    invoke-static {v7}, Lzdq;->b(I)Lzdq;

    move-result-object v14

    if-nez v14, :cond_8

    sget-object v14, Lzdq;->a:Lzdq;

    :cond_8
    sget-object v11, Lzdq;->x:Lzdq;

    if-eq v14, v11, :cond_26

    invoke-static {v7}, Lzdq;->b(I)Lzdq;

    move-result-object v7

    if-nez v7, :cond_9

    sget-object v7, Lzdq;->a:Lzdq;

    :cond_9
    sget-object v11, Lzdq;->l:Lzdq;

    if-eq v7, v11, :cond_26

    :cond_a
    iget v7, v15, Lzeg;->d:I

    invoke-static {v7}, Lzdq;->b(I)Lzdq;

    move-result-object v7

    if-nez v7, :cond_b

    sget-object v7, Lzdq;->a:Lzdq;

    :cond_b
    sget-object v11, Lzdq;->F:Lzdq;

    if-eq v7, v11, :cond_26

    .line 14
    invoke-static {v15, v6}, Lgqi;->i(Lzeg;Z)Z

    move-result v7

    if-eqz v7, :cond_1c

    if-eqz v2, :cond_c

    invoke-virtual {v2}, Lgjp;->e()Z

    move-result v7

    if-nez v7, :cond_26

    :cond_c
    iget v7, v1, Lgdh;->u:I

    if-ne v7, v8, :cond_26

    iget-object v2, v1, Lgdh;->p:Lwsj;

    .line 15
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    move-result-object v2

    iget-object v7, v1, Lgdh;->k:Lgcy;

    .line 16
    invoke-interface {v7}, Lgcy;->e()Z

    move-result v7

    move v11, v5

    move v5, v7

    iget-object v7, v1, Lgdh;->b:Ljava/util/List;

    move v14, v11

    move v11, v3

    move-object/from16 v3, p1

    .line 17
    invoke-interface/range {v2 .. v7}, Lgjr;->a(Landroid/view/inputmethod/EditorInfo;Lzgu;ZZLjava/util/List;)Lgjp;

    move-result-object v2

    invoke-virtual {v2}, Lgjp;->e()Z

    move-result v3

    if-nez v3, :cond_d

    move-object/from16 v26, v2

    move/from16 v27, v6

    move-object/from16 v30, v9

    move-object/from16 v32, v10

    move/from16 v28, v12

    move/from16 v29, v14

    goto/16 :goto_b

    .line 18
    :cond_d
    invoke-virtual {v2}, Lgjp;->b()I

    move-result v3

    const/4 v5, 0x4

    if-ne v3, v5, :cond_19

    .line 19
    invoke-virtual {v2}, Lgjp;->d()Lgjo;

    move-result-object v3

    .line 20
    invoke-interface {v7}, Ljava/util/List;->clear()V

    iget-object v13, v1, Lgdh;->k:Lgcy;

    .line 21
    invoke-interface {v13}, Lgcy;->d()V

    iget-object v13, v1, Lgdh;->n:Landroid/content/Context;

    iget-object v8, v1, Lgdh;->m:Lozj;

    .line 22
    invoke-virtual {v8}, Lozj;->c()V

    iget-object v5, v1, Lgdh;->k:Lgcy;

    move-object/from16 v26, v2

    iget-boolean v2, v1, Lgdh;->d:Z

    move/from16 v24, v2

    new-instance v2, Lwys;

    move/from16 v27, v6

    const/4 v6, 0x4

    .line 23
    invoke-direct {v2, v6}, Lwym;-><init>(I)V

    iget-boolean v6, v3, Lgjo;->d:Z

    if-eqz v6, :cond_13

    iget-object v6, v3, Lgjo;->a:Lwrk;

    .line 24
    invoke-virtual {v6}, Lwrk;->f()Z

    move-result v19

    if-eqz v19, :cond_13

    .line 25
    invoke-interface {v5}, Lgcy;->b()I

    move-result v22

    move-object/from16 v19, v6

    iget-object v6, v3, Lgjo;->b:Lwrk;

    .line 26
    invoke-virtual {v6}, Lwrk;->f()Z

    move-result v20

    if-eqz v20, :cond_12

    move-object/from16 v20, v6

    invoke-virtual/range {v20 .. v20}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v6

    instance-of v6, v6, Lgkn;

    if-eqz v6, :cond_12

    .line 27
    invoke-virtual/range {v20 .. v20}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lgkn;

    .line 28
    invoke-virtual/range {v19 .. v19}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v19

    move-object/from16 v20, v8

    move-object/from16 v8, v19

    check-cast v8, Lgjl;

    .line 29
    invoke-static {v6, v8}, Lgqi;->Q(Lgkn;Lgjl;)Z

    move-result v28

    move-object/from16 v29, v8

    iget-object v8, v6, Lgkn;->f:Lwyx;

    xor-int/lit8 v19, v28, 0x1

    .line 30
    invoke-virtual {v8}, Lwyx;->size()I

    move-result v21

    move-object/from16 v30, v9

    add-int v9, v21, v19

    new-array v9, v9, [Lozm;

    sget-object v19, Lgjf;->p:Lomh;

    .line 31
    invoke-interface/range {v19 .. v19}, Lomh;->g()Ljava/lang/Object;

    move-result-object v19

    check-cast v19, Ljava/lang/Boolean;

    invoke-virtual/range {v19 .. v19}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v31

    if-eqz v28, :cond_e

    .line 32
    invoke-virtual {v8}, Lwyx;->size()I

    move-result v19

    add-int/lit8 v19, v19, -0x1

    goto :goto_3

    :cond_e
    invoke-virtual {v8}, Lwyx;->size()I

    move-result v19

    :goto_3
    move-object/from16 v32, v10

    move/from16 v10, v19

    move-object/from16 v21, v13

    const/4 v13, 0x0

    const/16 v33, 0x0

    :goto_4
    if-ge v13, v10, :cond_11

    if-eqz v31, :cond_f

    .line 33
    invoke-virtual {v8}, Lwyx;->size()I

    move-result v19

    sub-int v19, v19, v13

    sub-int v19, v19, v28

    add-int/lit8 v19, v19, -0x1

    move/from16 v34, v10

    move/from16 v10, v19

    goto :goto_5

    :cond_f
    move/from16 v34, v10

    move v10, v13

    :goto_5
    if-ltz v10, :cond_10

    move/from16 v35, v13

    .line 34
    invoke-virtual {v8}, Lwyx;->size()I

    move-result v13

    if-ge v10, v13, :cond_10

    add-int v23, v22, v33

    .line 35
    new-instance v13, Lnri;

    invoke-direct {v13, v6}, Lnri;-><init>(Lgkn;)V

    .line 36
    invoke-virtual {v8, v10}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lzeg;

    invoke-virtual {v13, v10}, Lnri;->g(Lzeg;)V

    invoke-virtual {v13}, Lnri;->e()Lgkn;

    move-result-object v10

    move-object/from16 v19, v21

    move-object/from16 v21, v10

    .line 37
    invoke-static/range {v19 .. v24}, Lgqi;->S(Landroid/content/Context;Lozj;Lgkn;IIZ)Lozm;

    move-result-object v10

    move-object/from16 v21, v20

    move-object/from16 v20, v19

    .line 38
    aput-object v10, v9, v33

    add-int/lit8 v33, v33, 0x1

    add-int/lit8 v13, v35, 0x1

    move-object/from16 v10, v21

    move-object/from16 v21, v20

    move-object/from16 v20, v10

    move/from16 v10, v34

    goto :goto_4

    .line 39
    :cond_10
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    const-string v2, "Emoji and image merge failed. Unable to update emoji shortcut candidates."

    .line 40
    invoke-direct {v0, v2}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_11
    move-object/from16 v36, v21

    move-object/from16 v21, v20

    move-object/from16 v20, v36

    add-int v23, v22, v33

    move-object/from16 v19, v29

    .line 41
    invoke-interface/range {v19 .. v24}, Lgjl;->o(Landroid/content/Context;Lozj;IIZ)Lozm;

    move-result-object v8

    move-object/from16 v19, v8

    move/from16 v28, v12

    move-object/from16 v10, v20

    move-object/from16 v13, v21

    move/from16 v12, v22

    move/from16 v8, v24

    aput-object v19, v9, v33

    .line 42
    invoke-virtual {v13}, Lozj;->c()V

    move/from16 v29, v14

    sget-object v14, Lozl;->k:Lozl;

    iput-object v14, v13, Lozj;->e:Lozl;

    const/4 v14, 0x4

    iput v14, v13, Lozj;->w:I

    iput-object v6, v13, Lozj;->m:Ljava/lang/Object;

    iput-object v9, v13, Lozj;->n:Ljava/lang/Object;

    iput-boolean v8, v13, Lozj;->f:Z

    iput v12, v13, Lozj;->k:I

    iput v12, v13, Lozj;->l:I

    iget-object v6, v6, Lgkn;->b:Lzeg;

    iget-object v6, v6, Lzeg;->e:Ljava/lang/String;

    iput-object v6, v13, Lozj;->a:Ljava/lang/CharSequence;

    .line 43
    invoke-static {v10, v6}, Lnrp;->k(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    iput-object v6, v13, Lozj;->c:Ljava/lang/String;

    .line 44
    invoke-virtual {v13}, Lozj;->a()Lozm;

    move-result-object v6

    .line 45
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    goto :goto_6

    :cond_12
    move-object/from16 v30, v9

    move-object/from16 v32, v10

    move/from16 v28, v12

    move-object v10, v13

    move/from16 v29, v14

    move/from16 v12, v22

    move-object v13, v8

    move/from16 v8, v24

    .line 46
    invoke-virtual/range {v19 .. v19}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v6

    move-object/from16 v19, v6

    check-cast v19, Lgjl;

    move/from16 v23, v12

    move/from16 v24, v8

    move-object/from16 v20, v10

    move/from16 v22, v12

    move-object/from16 v21, v13

    .line 47
    invoke-interface/range {v19 .. v24}, Lgjl;->o(Landroid/content/Context;Lozj;IIZ)Lozm;

    move-result-object v6

    .line 48
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    :goto_6
    const/4 v6, 0x1

    goto :goto_8

    :cond_13
    move-object/from16 v21, v8

    move-object/from16 v30, v9

    move-object/from16 v32, v10

    move/from16 v28, v12

    move-object/from16 v20, v13

    move/from16 v29, v14

    iget-object v6, v3, Lgjo;->a:Lwrk;

    .line 49
    invoke-virtual {v6}, Lwrk;->f()Z

    move-result v8

    if-eqz v8, :cond_14

    .line 50
    invoke-virtual {v6}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v6

    move-object/from16 v19, v6

    check-cast v19, Lgjl;

    .line 51
    invoke-interface {v5}, Lgcy;->c()I

    move-result v23

    const/16 v22, 0x0

    .line 52
    invoke-interface/range {v19 .. v24}, Lgjl;->o(Landroid/content/Context;Lozj;IIZ)Lozm;

    move-result-object v6

    .line 53
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    const/4 v6, 0x1

    goto :goto_7

    :cond_14
    const/4 v6, 0x0

    :goto_7
    iget-object v8, v3, Lgjo;->b:Lwrk;

    .line 54
    invoke-virtual {v8}, Lwrk;->f()Z

    move-result v9

    if-eqz v9, :cond_15

    .line 55
    invoke-interface {v5}, Lgcy;->b()I

    move-result v22

    .line 56
    invoke-virtual {v8}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v8

    move-object/from16 v19, v8

    check-cast v19, Lgjl;

    move/from16 v23, v22

    .line 57
    invoke-interface/range {v19 .. v24}, Lgjl;->o(Landroid/content/Context;Lozj;IIZ)Lozm;

    move-result-object v8

    .line 58
    invoke-virtual {v2, v8}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v6, v6, 0x1

    .line 59
    :cond_15
    :goto_8
    iget-object v3, v3, Lgjo;->c:Lwrk;

    .line 60
    invoke-virtual {v3}, Lwrk;->f()Z

    move-result v8

    if-eqz v8, :cond_17

    .line 61
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v8

    .line 62
    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v9

    const/4 v10, 0x0

    :goto_9
    if-ge v10, v9, :cond_17

    invoke-interface {v8, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v12

    .line 63
    check-cast v12, Lozm;

    .line 64
    iget-object v13, v12, Lozm;->m:Ljava/lang/Object;

    instance-of v14, v13, Lgdc;

    if-eqz v14, :cond_16

    .line 65
    check-cast v13, Lgdc;

    .line 66
    invoke-interface {v13}, Lgdc;->c()Lzeg;

    move-result-object v13

    .line 67
    invoke-interface {v5, v13, v6}, Lgcy;->a(Lzeg;I)I

    move-result v13

    new-instance v14, Lozj;

    invoke-direct {v14}, Lozj;-><init>()V

    .line 68
    invoke-virtual {v14, v12}, Lozj;->b(Lozm;)V

    iput v6, v14, Lozj;->k:I

    iput v13, v14, Lozj;->l:I

    .line 69
    invoke-virtual {v14}, Lozj;->a()Lozm;

    move-result-object v12

    invoke-virtual {v2, v12}, Lwys;->h(Ljava/lang/Object;)V

    add-int/lit8 v6, v6, 0x1

    :cond_16
    add-int/lit8 v10, v10, 0x1

    goto :goto_9

    .line 70
    :cond_17
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    move-result-object v2

    .line 71
    invoke-interface {v7, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 72
    invoke-virtual {v3}, Lwrk;->f()Z

    move-result v2

    const/4 v3, 0x1

    if-eq v3, v2, :cond_18

    const/4 v2, 0x3

    goto :goto_a

    :cond_18
    move/from16 v2, v16

    :goto_a
    iput v2, v1, Lgdh;->u:I

    goto :goto_b

    :cond_19
    move-object/from16 v26, v2

    move/from16 v27, v6

    move-object/from16 v30, v9

    move-object/from16 v32, v10

    move/from16 v28, v12

    move/from16 v29, v14

    .line 73
    invoke-virtual/range {v26 .. v26}, Lgjp;->c()Lgjl;

    move-result-object v19

    iget-object v2, v1, Lgdh;->n:Landroid/content/Context;

    iget-object v3, v1, Lgdh;->m:Lozj;

    .line 74
    invoke-virtual {v3}, Lozj;->c()V

    .line 75
    invoke-interface {v7}, Ljava/util/List;->size()I

    move-result v22

    iget-object v5, v1, Lgdh;->k:Lgcy;

    .line 76
    invoke-interface {v5}, Lgcy;->b()I

    move-result v23

    iget-boolean v5, v1, Lgdh;->d:Z

    move-object/from16 v20, v2

    move-object/from16 v21, v3

    move/from16 v24, v5

    .line 77
    invoke-interface/range {v19 .. v24}, Lgjl;->o(Landroid/content/Context;Lozj;IIZ)Lozm;

    move-result-object v2

    .line 78
    invoke-interface {v7, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 79
    :goto_b
    invoke-virtual/range {v26 .. v26}, Lgjp;->b()I

    move-result v2

    const/4 v3, 0x1

    if-ne v2, v3, :cond_1b

    iget v2, v15, Lzeg;->d:I

    invoke-static {v2}, Lzdq;->b(I)Lzdq;

    move-result-object v2

    if-nez v2, :cond_1a

    sget-object v2, Lzdq;->a:Lzdq;

    :cond_1a
    sget-object v3, Lzdq;->d:Lzdq;

    if-ne v2, v3, :cond_1b

    move-object/from16 v2, v26

    goto :goto_c

    :cond_1b
    move-object/from16 v2, v26

    goto/16 :goto_f

    :cond_1c
    move v11, v3

    move/from16 v29, v5

    move/from16 v27, v6

    move-object/from16 v30, v9

    move-object/from16 v32, v10

    move/from16 v28, v12

    :goto_c
    iget-object v3, v1, Lgdh;->b:Ljava/util/List;

    .line 80
    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result v5

    iget-object v6, v1, Lgdh;->k:Lgcy;

    .line 81
    invoke-interface {v6, v15, v5}, Lgcy;->a(Lzeg;I)I

    move-result v6

    iget v7, v4, Lzgu;->c:I

    invoke-static {v7}, La;->az(I)I

    move-result v7

    if-nez v7, :cond_1d

    const/4 v7, 0x1

    :cond_1d
    iget v8, v15, Lzeg;->d:I

    invoke-static {v8}, Lzdq;->b(I)Lzdq;

    move-result-object v8

    if-nez v8, :cond_1e

    sget-object v8, Lzdq;->a:Lzdq;

    .line 82
    :cond_1e
    invoke-virtual {v8}, Lzdq;->ordinal()I

    move-result v8

    const/4 v9, 0x1

    if-eq v8, v9, :cond_20

    const/4 v9, 0x3

    if-eq v8, v9, :cond_1f

    move-object/from16 v8, p2

    goto :goto_d

    .line 83
    :cond_1f
    sget-object v8, Lozl;->h:Lozl;

    goto :goto_d

    :cond_20
    sget-object v8, Lozl;->b:Lozl;

    .line 84
    :goto_d
    invoke-static {v15}, Lgdh;->r(Lzeg;)I

    move-result v9

    .line 85
    invoke-direct {v1, v15}, Lgdh;->q(Lzeg;)Ljava/lang/String;

    move-result-object v10

    iget-object v12, v15, Lzeg;->e:Ljava/lang/String;

    const-string v13, "@"

    .line 86
    invoke-static {v12, v13}, Landroid/text/TextUtils;->indexOf(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)I

    move-result v12

    iget-object v13, v1, Lgdh;->n:Landroid/content/Context;

    .line 87
    invoke-static {v13}, Lvki;->aL(Landroid/content/Context;)Lskw;

    move-result-object v13

    if-eqz v13, :cond_21

    .line 88
    iget-object v13, v13, Lskw;->j:Ljava/lang/String;

    const-string v14, "IN"

    .line 89
    invoke-static {v13, v14}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_23

    .line 90
    :cond_21
    iget v13, v15, Lzeg;->i:I

    const/high16 v14, 0x100000

    and-int/2addr v13, v14

    if-gtz v13, :cond_22

    if-lez v12, :cond_23

    sget-object v13, Lgdh;->a:Ljava/util/regex/Pattern;

    iget-object v14, v15, Lzeg;->e:Ljava/lang/String;

    .line 91
    invoke-virtual {v13, v14}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v13

    invoke-virtual {v13}, Ljava/util/regex/Matcher;->matches()Z

    move-result v13

    if-eqz v13, :cond_23

    :cond_22
    iget-object v13, v15, Lzeg;->e:Ljava/lang/String;

    .line 92
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    move-result v13

    if-nez v13, :cond_23

    if-ltz v12, :cond_23

    iget-object v13, v15, Lzeg;->e:Ljava/lang/String;

    .line 93
    invoke-virtual {v13}, Ljava/lang/String;->length()I

    move-result v13

    if-ge v12, v13, :cond_23

    .line 94
    invoke-virtual {v15}, Laaxe;->q()Laawz;

    move-result-object v9

    iget-object v13, v15, Lzeg;->e:Ljava/lang/String;

    .line 95
    invoke-virtual {v13}, Ljava/lang/String;->length()I

    move-result v14

    .line 96
    invoke-static {v13, v12, v14}, Landroid/text/TextUtils;->substring(Ljava/lang/CharSequence;II)Ljava/lang/String;

    move-result-object v13

    .line 97
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v14, v9, Laawz;->b:Laaxe;

    .line 98
    check-cast v14, Lzeg;

    .line 99
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    move-object/from16 v18, v2

    iget v2, v14, Lzeg;->b:I

    const/high16 v19, -0x80000000

    or-int v2, v2, v19

    iput v2, v14, Lzeg;->b:I

    iput-object v13, v14, Lzeg;->k:Ljava/lang/String;

    iget-object v2, v15, Lzeg;->e:Ljava/lang/String;

    const/4 v13, 0x0

    .line 100
    invoke-static {v2, v13, v12}, Landroid/text/TextUtils;->substring(Ljava/lang/CharSequence;II)Ljava/lang/String;

    move-result-object v2

    .line 101
    invoke-virtual {v9}, Laawz;->O()V

    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 102
    check-cast v12, Lzeg;

    .line 103
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v13, v12, Lzeg;->b:I

    or-int/lit8 v13, v13, 0x2

    iput v13, v12, Lzeg;->b:I

    iput-object v2, v12, Lzeg;->e:Ljava/lang/String;

    .line 104
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lzeg;

    move/from16 v14, v16

    goto :goto_e

    :cond_23
    move-object/from16 v18, v2

    move v14, v9

    move-object v2, v15

    .line 105
    :goto_e
    invoke-direct {v1, v2, v7}, Lgdh;->s(Lzeg;I)Lozj;

    move-result-object v2

    iput-object v8, v2, Lozj;->e:Lozl;

    iput v14, v2, Lozj;->w:I

    iput v5, v2, Lozj;->k:I

    iput v6, v2, Lozj;->l:I

    iput-object v10, v2, Lozj;->c:Ljava/lang/String;

    iput-boolean v11, v2, Lozj;->h:Z

    move/from16 v11, v29

    iput-boolean v11, v2, Lozj;->i:Z

    iput-boolean v0, v2, Lozj;->v:Z

    .line 106
    invoke-virtual {v2}, Lozj;->a()Lozm;

    move-result-object v2

    .line 107
    invoke-interface {v3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    iget v2, v15, Lzeg;->d:I

    invoke-static {v2}, Lzdq;->b(I)Lzdq;

    move-result-object v2

    if-nez v2, :cond_24

    sget-object v2, Lzdq;->a:Lzdq;

    :cond_24
    sget-object v3, Lzdq;->d:Lzdq;

    if-ne v2, v3, :cond_25

    iget-object v2, v1, Lgdh;->k:Lgcy;

    .line 108
    invoke-interface {v2, v6}, Lgcy;->f(I)Z

    move-result v2

    if-eqz v2, :cond_25

    add-int/lit8 v12, v28, 0x1

    move-object/from16 v2, v18

    goto :goto_10

    :cond_25
    move-object/from16 v2, v18

    goto :goto_f

    :cond_26
    move/from16 v27, v6

    move-object/from16 v30, v9

    move-object/from16 v32, v10

    move/from16 v28, v12

    :goto_f
    move/from16 v12, v28

    :goto_10
    move-object/from16 v3, v32

    :goto_11
    move/from16 v6, v27

    move-object/from16 v9, v30

    const/4 v8, 0x1

    const/4 v11, 0x0

    goto/16 :goto_0

    :cond_27
    const/16 v16, 0x2

    :cond_28
    move/from16 v28, v12

    if-eqz v2, :cond_29

    .line 109
    invoke-virtual {v2}, Lgjp;->e()Z

    move-result v2

    if-eqz v2, :cond_29

    const/4 v2, 0x1

    goto :goto_12

    :cond_29
    const/4 v2, 0x0

    :goto_12
    iget-boolean v3, v1, Lgdh;->r:Z

    if-eqz v3, :cond_4c

    if-nez p4, :cond_4c

    if-nez v2, :cond_4c

    iget v2, v1, Lgdh;->u:I

    const/4 v3, 0x1

    if-ne v2, v3, :cond_4c

    if-nez v0, :cond_4c

    if-nez p5, :cond_4c

    iget v0, v4, Lzgu;->b:I

    and-int/lit8 v0, v0, 0x2

    if-nez v0, :cond_4c

    .line 110
    invoke-static/range {p1 .. p1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    move-result v0

    if-nez v0, :cond_4c

    .line 111
    invoke-static/range {p1 .. p1}, Lodi;->K(Landroid/view/inputmethod/EditorInfo;)Z

    move-result v0

    if-nez v0, :cond_4c

    iget-object v0, v4, Lzgu;->g:Ljava/lang/String;

    .line 112
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_4c

    iget-object v0, v1, Lgdh;->n:Landroid/content/Context;

    .line 113
    invoke-static {v0}, Lgdh;->m(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_4c

    iget v0, v4, Lzgu;->c:I

    invoke-static {v0}, La;->az(I)I

    move-result v0

    if-nez v0, :cond_2a

    const/4 v0, 0x1

    :cond_2a
    move/from16 v2, v16

    if-eq v0, v2, :cond_2b

    const/4 v3, 0x1

    if-ne v0, v3, :cond_4c

    const/4 v0, 0x1

    :cond_2b
    iget-object v2, v4, Lzgu;->f:Ljava/lang/String;

    .line 114
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_4c

    .line 115
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v3

    invoke-virtual {v2, v3}, Ljava/lang/String;->codePointBefore(I)I

    move-result v3

    .line 116
    invoke-static {v3}, Ljava/lang/Character;->isWhitespace(I)Z

    move-result v3

    if-nez v3, :cond_4c

    iget-object v3, v1, Lgdh;->q:Lwsj;

    .line 117
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    move-result-object v3

    move-object v5, v3

    check-cast v5, Lwyx;

    .line 118
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    move-result v5

    if-nez v5, :cond_4c

    iget-object v5, v1, Lgdh;->v:Lyay;

    const/16 v6, 0x50

    if-eqz v5, :cond_2c

    iget-object v7, v5, Lyay;->a:Ljava/lang/Object;

    const/4 v13, 0x0

    .line 119
    invoke-interface {v7, v6, v13, v13}, Lpac;->gq(III)Lpgo;

    move-result-object v7

    goto :goto_13

    :cond_2c
    const/4 v7, 0x0

    :goto_13
    if-eqz v5, :cond_2d

    .line 120
    invoke-virtual {v5}, Lyay;->r()Lwyx;

    move-result-object v5

    goto :goto_14

    .line 121
    :cond_2d
    sget-object v5, Lxed;->a:Lwyx;

    .line 122
    :goto_14
    iget-object v8, v1, Lgdh;->b:Ljava/util/List;

    new-instance v9, Lfum;

    const/4 v10, 0x3

    invoke-direct {v9, v8, v10}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 123
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    move-result v10

    if-nez v10, :cond_4b

    .line 124
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v10

    if-nez v10, :cond_4b

    .line 125
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v10

    invoke-virtual {v2, v10}, Ljava/lang/String;->codePointBefore(I)I

    move-result v10

    .line 126
    invoke-static {v10}, Ljava/lang/Character;->isWhitespace(I)Z

    move-result v10

    if-nez v10, :cond_4b

    if-nez v7, :cond_2e

    .line 127
    new-instance v6, Lgbq;

    const/4 v13, 0x0

    invoke-direct {v6, v2, v13}, Lgbq;-><init>(Ljava/lang/String;Z)V

    goto :goto_16

    .line 128
    :cond_2e
    invoke-virtual {v7}, Lpgo;->p()Z

    move-result v10

    if-nez v10, :cond_30

    .line 129
    invoke-virtual {v7}, Lpgo;->o()Ljava/lang/CharSequence;

    move-result-object v10

    invoke-interface {v10}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v10

    .line 130
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    move-result v11

    if-eqz v11, :cond_2f

    new-instance v6, Lgbq;

    const/4 v13, 0x0

    invoke-direct {v6, v2, v13}, Lgbq;-><init>(Ljava/lang/String;Z)V

    goto :goto_16

    .line 131
    :cond_2f
    invoke-virtual {v10, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v11

    if-nez v11, :cond_31

    :cond_30
    const/4 v6, 0x0

    goto :goto_16

    .line 132
    :cond_31
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    move-result v11

    if-le v11, v6, :cond_33

    .line 133
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    move-result v6

    add-int/lit8 v7, v6, -0x50

    .line 134
    invoke-virtual {v10, v7}, Ljava/lang/String;->charAt(I)C

    move-result v11

    invoke-static {v11}, Ljava/lang/Character;->isLowSurrogate(C)Z

    move-result v11

    if-eqz v11, :cond_32

    add-int/lit8 v6, v6, -0x4f

    .line 135
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    move-result v11

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v12

    sub-int/2addr v11, v12

    if-gt v6, v11, :cond_32

    move v7, v6

    :cond_32
    new-instance v6, Lgbq;

    .line 136
    invoke-virtual {v10, v7}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v7

    const/4 v10, 0x1

    invoke-direct {v6, v7, v10}, Lgbq;-><init>(Ljava/lang/String;Z)V

    goto :goto_16

    :cond_33
    iget v7, v7, Lpgo;->e:I

    if-gtz v7, :cond_35

    if-gez v7, :cond_34

    .line 137
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    move-result v7

    if-eq v7, v6, :cond_35

    :cond_34
    const/4 v6, 0x0

    goto :goto_15

    :cond_35
    const/4 v6, 0x1

    :goto_15
    new-instance v7, Lgbq;

    invoke-direct {v7, v10, v6}, Lgbq;-><init>(Ljava/lang/String;Z)V

    move-object v6, v7

    :goto_16
    if-eqz v6, :cond_4b

    .line 138
    iget-object v7, v6, Lgbq;->a:Ljava/lang/String;

    .line 139
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    move-result v10

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v11

    sub-int/2addr v10, v11

    const/4 v11, 0x0

    :goto_17
    if-gt v11, v10, :cond_4b

    .line 140
    invoke-virtual {v7, v11}, Ljava/lang/String;->codePointAt(I)I

    move-result v12

    if-nez v11, :cond_37

    iget-boolean v11, v6, Lgbq;->b:Z

    if-eqz v11, :cond_36

    move-object/from16 v18, v2

    move-object/from16 p1, v3

    move-object/from16 p5, v5

    move-object/from16 p4, v6

    move-object/from16 v19, v7

    const/4 v11, 0x0

    goto/16 :goto_20

    :cond_36
    const/4 v11, 0x0

    .line 141
    :cond_37
    invoke-virtual {v7, v11}, Ljava/lang/String;->codePointAt(I)I

    move-result v13

    .line 142
    invoke-static {v13}, Ljava/lang/Character;->isWhitespace(I)Z

    move-result v13

    if-nez v13, :cond_49

    if-eqz v11, :cond_39

    .line 143
    invoke-virtual {v7, v11}, Ljava/lang/String;->codePointBefore(I)I

    move-result v13

    .line 144
    invoke-static {v13}, Ljava/lang/Character;->isWhitespace(I)Z

    move-result v14

    if-nez v14, :cond_39

    const/16 v14, 0x28

    if-eq v13, v14, :cond_39

    const/16 v14, 0x5b

    if-eq v13, v14, :cond_39

    const/16 v14, 0x7b

    if-eq v13, v14, :cond_39

    const/16 v14, 0xab

    if-eq v13, v14, :cond_39

    const/16 v14, 0x22

    if-eq v13, v14, :cond_38

    const/16 v14, 0x201c

    if-eq v13, v14, :cond_38

    const/16 v14, 0x27

    if-eq v13, v14, :cond_38

    const/16 v14, 0x2018

    if-ne v13, v14, :cond_49

    move v13, v14

    .line 145
    :cond_38
    invoke-static {v13}, Ljava/lang/Character;->charCount(I)I

    move-result v13

    sub-int v13, v11, v13

    if-eqz v13, :cond_39

    .line 146
    invoke-virtual {v7, v13}, Ljava/lang/String;->codePointBefore(I)I

    move-result v13

    invoke-static {v13}, Lgqi;->Y(I)Z

    move-result v13

    if-nez v13, :cond_49

    .line 147
    :cond_39
    invoke-virtual {v7, v11}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v13

    .line 148
    invoke-static {v13}, Lgqi;->X(Ljava/lang/String;)Z

    move-result v14

    .line 149
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v15

    if-nez v15, :cond_42

    if-ge v11, v10, :cond_42

    .line 150
    invoke-virtual {v7, v11, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v15

    move-object/from16 v18, v2

    move-object/from16 p1, v3

    move-object/from16 p4, v6

    move-object/from16 v19, v7

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v6, 0x0

    .line 151
    :goto_18
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    move-result v7

    if-ge v2, v7, :cond_40

    if-eqz v2, :cond_3a

    .line 152
    invoke-virtual {v15, v2}, Ljava/lang/String;->codePointBefore(I)I

    move-result v7

    invoke-static {v7}, Lgqi;->Y(I)Z

    move-result v7

    if-nez v7, :cond_3d

    .line 153
    :cond_3a
    invoke-interface {v5}, Ljava/util/List;->size()I

    move-result v7

    add-int/lit8 v7, v7, -0x1

    :goto_19
    if-ltz v7, :cond_3d

    .line 154
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v20

    move-object/from16 p5, v5

    move-object/from16 v5, v20

    check-cast v5, Lgbp;

    move/from16 p6, v7

    iget-object v7, v5, Lgbp;->a:Ljava/lang/String;

    .line 155
    invoke-virtual {v7}, Ljava/lang/String;->isEmpty()Z

    move-result v20

    if-nez v20, :cond_3c

    invoke-virtual {v15, v7, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;I)Z

    move-result v20

    if-eqz v20, :cond_3c

    .line 156
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    move-result v7

    add-int/2addr v7, v2

    move-object/from16 v20, v5

    .line 157
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    move-result v5

    if-eq v7, v5, :cond_3b

    .line 158
    invoke-virtual {v15, v7}, Ljava/lang/String;->codePointAt(I)I

    move-result v5

    invoke-static {v5}, Lgqi;->Y(I)Z

    move-result v5

    if-nez v5, :cond_3c

    :cond_3b
    move-object/from16 v5, v20

    goto :goto_1a

    :cond_3c
    add-int/lit8 v7, p6, -0x1

    move-object/from16 v5, p5

    goto :goto_19

    :cond_3d
    move-object/from16 p5, v5

    const/4 v5, 0x0

    :goto_1a
    if-eqz v5, :cond_3f

    if-nez v6, :cond_3e

    new-instance v6, Ljava/lang/StringBuilder;

    .line 159
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    move-result v7

    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 160
    :cond_3e
    invoke-virtual {v6, v15, v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    iget-object v3, v5, Lgbp;->b:Ljava/lang/String;

    .line 161
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget-object v3, v5, Lgbp;->a:Ljava/lang/String;

    .line 162
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    move-result v3

    add-int/2addr v2, v3

    move v3, v2

    goto :goto_1b

    .line 163
    :cond_3f
    invoke-virtual {v15, v2}, Ljava/lang/String;->codePointAt(I)I

    move-result v5

    invoke-static {v5}, Ljava/lang/Character;->charCount(I)I

    move-result v5

    add-int/2addr v2, v5

    :goto_1b
    move-object/from16 v5, p5

    goto :goto_18

    :cond_40
    move-object/from16 p5, v5

    if-nez v6, :cond_41

    const/4 v2, 0x0

    goto :goto_1c

    .line 164
    :cond_41
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    move-result v2

    invoke-virtual {v6, v15, v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    :goto_1c
    if-eqz v2, :cond_43

    .line 165
    invoke-static/range {v18 .. v18}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    .line 166
    invoke-static {v2}, Lgqi;->X(Ljava/lang/String;)Z

    move-result v3

    goto :goto_1d

    :cond_42
    move-object/from16 v18, v2

    move-object/from16 p1, v3

    move-object/from16 p5, v5

    move-object/from16 p4, v6

    move-object/from16 v19, v7

    :cond_43
    const/4 v2, 0x0

    const/4 v3, 0x0

    :goto_1d
    if-nez v14, :cond_44

    if-eqz v3, :cond_48

    const/4 v3, 0x1

    .line 167
    :cond_44
    invoke-interface/range {p1 .. p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_1e
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_48

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/String;

    .line 168
    invoke-static {v9, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    move-result v7

    if-nez v7, :cond_47

    if-eqz v14, :cond_45

    .line 169
    invoke-static {v6, v13, v13}, Lgqi;->Z(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z

    move-result v7

    if-nez v7, :cond_46

    :cond_45
    if-eqz v3, :cond_47

    if-eqz v2, :cond_47

    .line 170
    invoke-static {v6, v2, v13}, Lgqi;->Z(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z

    move-result v7

    if-eqz v7, :cond_47

    :cond_46
    new-instance v2, Lgbr;

    .line 171
    invoke-virtual {v13}, Ljava/lang/String;->length()I

    move-result v3

    invoke-direct {v2, v6, v3}, Lgbr;-><init>(Ljava/lang/String;I)V

    goto :goto_1f

    :cond_47
    goto :goto_1e

    :cond_48
    const/4 v2, 0x0

    :goto_1f
    if-eqz v2, :cond_4a

    goto :goto_21

    :cond_49
    move-object/from16 v18, v2

    move-object/from16 p1, v3

    move-object/from16 p5, v5

    move-object/from16 p4, v6

    move-object/from16 v19, v7

    .line 172
    :cond_4a
    :goto_20
    invoke-static {v12}, Ljava/lang/Character;->charCount(I)I

    move-result v2

    add-int/2addr v11, v2

    move-object/from16 v3, p1

    move-object/from16 v6, p4

    move-object/from16 v5, p5

    move-object/from16 v2, v18

    move-object/from16 v7, v19

    goto/16 :goto_17

    :cond_4b
    const/4 v2, 0x0

    :goto_21
    if-eqz v2, :cond_4c

    .line 173
    sget-object v3, Lzeg;->a:Lzeg;

    .line 174
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 175
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 176
    check-cast v5, Lzeg;

    iget-object v6, v2, Lgbr;->a:Ljava/lang/String;

    .line 177
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v7, v5, Lzeg;->b:I

    const/16 v16, 0x2

    or-int/lit8 v7, v7, 0x2

    iput v7, v5, Lzeg;->b:I

    iput-object v6, v5, Lzeg;->e:Ljava/lang/String;

    sget-object v5, Lzdq;->m:Lzdq;

    .line 178
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v7, v3, Laawz;->b:Laaxe;

    .line 179
    check-cast v7, Lzeg;

    iget v5, v5, Lzdq;->J:I

    iput v5, v7, Lzeg;->d:I

    iget v5, v7, Lzeg;->b:I

    const/16 v25, 0x1

    or-int/lit8 v5, v5, 0x1

    iput v5, v7, Lzeg;->b:I

    .line 180
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 181
    check-cast v5, Lzeg;

    iget v7, v5, Lzeg;->c:I

    const/16 v16, 0x2

    or-int/lit8 v7, v7, 0x2

    iput v7, v5, Lzeg;->c:I

    const/4 v9, 0x1

    iput-boolean v9, v5, Lzeg;->m:Z

    .line 182
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    check-cast v3, Lzeg;

    .line 183
    sget v5, Lgda;->a:I

    iget v2, v2, Lgbr;->b:I

    new-instance v5, Lgdb;

    invoke-direct {v5, v3, v0, v2}, Lgdb;-><init>(Lzeg;II)V

    .line 184
    invoke-interface {v8}, Ljava/util/List;->clear()V

    iget-object v0, v1, Lgdh;->m:Lozj;

    .line 185
    invoke-virtual {v0}, Lozj;->c()V

    iput-object v6, v0, Lozj;->a:Ljava/lang/CharSequence;

    const/4 v2, 0x0

    iput-object v2, v0, Lozj;->b:Ljava/lang/CharSequence;

    iput-object v6, v0, Lozj;->c:Ljava/lang/String;

    move-object/from16 v2, p2

    iput-object v2, v0, Lozj;->e:Lozl;

    const/4 v3, 0x1

    iput v3, v0, Lozj;->w:I

    const/4 v13, 0x0

    iput v13, v0, Lozj;->k:I

    iput v13, v0, Lozj;->l:I

    iput-boolean v13, v0, Lozj;->g:Z

    iput-boolean v13, v0, Lozj;->o:Z

    iput-boolean v13, v0, Lozj;->f:Z

    iput-object v5, v0, Lozj;->m:Ljava/lang/Object;

    .line 186
    invoke-virtual {v0}, Lozj;->a()Lozm;

    move-result-object v0

    .line 187
    invoke-interface {v8, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    const/4 v0, 0x1

    goto :goto_22

    :cond_4c
    const/4 v0, 0x0

    .line 188
    :goto_22
    iput-boolean v0, v1, Lgdh;->s:Z

    iget-object v2, v4, Lzgu;->d:Laaxu;

    .line 189
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v2

    new-instance v3, Lgdd;

    const/4 v5, 0x2

    invoke-direct {v3, v5}, Lgdd;-><init>(I)V

    .line 190
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v2

    .line 191
    invoke-interface {v2}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    move-result-object v2

    .line 192
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    move-result v2

    .line 193
    invoke-static {}, Lqpm;->c()Lqpm;

    move-result-object v3

    new-instance v5, Lgjy;

    invoke-direct {v5, v2}, Lgjy;-><init>(Z)V

    const-string v2, "ExpressionMomentEmojifyAvailabilityNotification.notifyAvailability->NotificationCenter.notify"

    .line 194
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 195
    :try_start_1
    invoke-virtual {v3, v5}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 196
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    if-nez v0, :cond_4e

    if-lez v28, :cond_4d

    iget-object v0, v1, Lgdh;->i:Lqhw;

    .line 197
    sget-object v2, Lgyn;->C:Lgyn;

    .line 198
    sget-object v3, Lxqp;->a:Lxqp;

    .line 199
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 200
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    check-cast v5, Lxqp;

    const/4 v6, 0x7

    iput v6, v5, Lxqp;->c:I

    iget v6, v5, Lxqp;->b:I

    const/16 v25, 0x1

    or-int/lit8 v6, v6, 0x1

    iput v6, v5, Lxqp;->b:I

    .line 201
    sget-object v5, Lxrk;->a:Lxrk;

    .line 202
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 203
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    check-cast v6, Lxrk;

    iget v7, v6, Lxrk;->b:I

    const/16 v25, 0x1

    or-int/lit8 v7, v7, 0x1

    iput v7, v6, Lxrk;->b:I

    move/from16 v11, v28

    iput v11, v6, Lxrk;->c:I

    .line 204
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    check-cast v6, Lxrk;

    const/16 v7, 0x9

    iput v7, v6, Lxrk;->d:I

    iget v7, v6, Lxrk;->b:I

    const/16 v16, 0x2

    or-int/lit8 v7, v7, 0x2

    iput v7, v6, Lxrk;->b:I

    .line 205
    invoke-virtual {v3, v5}, Laawz;->cb(Laawz;)V

    .line 206
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v3

    const/4 v9, 0x1

    new-array v5, v9, [Ljava/lang/Object;

    const/16 v17, 0x0

    aput-object v3, v5, v17

    .line 207
    invoke-interface {v0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    :cond_4d
    iget-object v0, v4, Lzgu;->d:Laaxu;

    goto :goto_23

    .line 208
    :cond_4e
    sget-object v0, Lxed;->a:Lwyx;

    .line 209
    :goto_23
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v0

    new-instance v2, Lgdd;

    const/4 v13, 0x0

    invoke-direct {v2, v13}, Lgdd;-><init>(I)V

    .line 210
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    move-result-object v0

    .line 211
    invoke-interface {v0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    move-result-object v0

    .line 212
    invoke-virtual {v0}, Lj$/util/Optional;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_50

    iget-boolean v0, v1, Lgdh;->o:Z

    if-eqz v0, :cond_4f

    sget-object v0, Lkyl;->h:Lkyl;

    .line 213
    invoke-static {v0}, Lqor;->a(Lkyl;)V

    const/4 v13, 0x0

    iput-boolean v13, v1, Lgdh;->o:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    :cond_4f
    monitor-exit p0

    return-void

    :cond_50
    :try_start_3
    new-instance v2, Lwqb;

    const/16 v3, 0x20

    invoke-direct {v2, v3}, Lwqb;-><init>(C)V

    new-instance v3, Lwsg;

    new-instance v4, Lwsa;

    const/4 v9, 0x1

    .line 214
    invoke-direct {v4, v2, v9}, Lwsa;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v3, v4}, Lwsg;-><init>(Lwsf;)V

    .line 215
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lzeg;

    iget-object v0, v0, Lzeg;->e:Ljava/lang/String;

    invoke-virtual {v3, v0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    move-result-object v0

    .line 216
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v2

    const-string v3, "SuggestionCandidateSupplier.java"

    const/4 v5, 0x2

    if-ge v2, v5, :cond_51

    sget-object v0, Lgdh;->j:Lxhg;

    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    move-result-object v0

    .line 217
    check-cast v0, Lxhd;

    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/SuggestionCandidateSupplier"

    const-string v4, "logCandidateImpressionsViaNga"

    const/16 v5, 0x260

    invoke-interface {v0, v2, v4, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v2, "Punctuation correction chip did have unexpected format."

    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    monitor-exit p0

    goto :goto_25

    :cond_51
    const/4 v9, 0x1

    .line 218
    :try_start_4
    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    const/4 v13, 0x0

    invoke-virtual {v0, v13}, Ljava/lang/String;->charAt(I)C

    move-result v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;

    move-result-object v0

    iget-object v2, v1, Lgdh;->n:Landroid/content/Context;

    .line 219
    invoke-static {v2}, Lvki;->aL(Landroid/content/Context;)Lskw;

    move-result-object v2

    if-nez v2, :cond_52

    sget-object v0, Lgdh;->j:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 220
    check-cast v0, Lxhd;

    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/SuggestionCandidateSupplier"

    const-string v4, "logCandidateImpressionsViaNga"

    const/16 v5, 0x266

    invoke-interface {v0, v2, v4, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v2, "Could not retrieve current primary language tag from NGA"

    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    monitor-exit p0

    goto :goto_25

    .line 221
    :cond_52
    :try_start_5
    invoke-virtual {v2}, Lskw;->t()Ljava/util/Locale;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_53

    sget-object v0, Lkyl;->e:Lkyl;

    goto :goto_24

    .line 222
    :cond_53
    sget-object v0, Lkyl;->f:Lkyl;

    :goto_24
    invoke-static {v0}, Lqor;->a(Lkyl;)V

    const/4 v9, 0x1

    iput-boolean v9, v1, Lgdh;->o:Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    monitor-exit p0

    :goto_25
    return-void

    :catchall_0
    move-exception v0

    .line 223
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    throw v0

    :goto_26
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    throw v0

    :catchall_1
    move-exception v0

    goto :goto_26
.end method

.method public final declared-synchronized i(Lzgu;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "SuggestionCandidateSupplier.updateInlineSuggestionCandidate"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :try_start_1
    iput-object v0, p0, Lgdh;->e:Lozm;

    .line 9
    .line 10
    iget v0, p1, Lzgu;->b:I

    .line 11
    .line 12
    and-int/lit8 v0, v0, 0x4

    .line 13
    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    iget-object v0, p1, Lzgu;->e:Lzeg;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object v0, Lzeg;->a:Lzeg;

    .line 21
    .line 22
    :cond_0
    iget p1, p1, Lzgu;->c:I

    .line 23
    .line 24
    invoke-static {p1}, La;->az(I)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    const/4 p1, 0x1

    .line 31
    :cond_1
    invoke-direct {p0, v0, p1}, Lgdh;->s(Lzeg;I)Lozj;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-static {v0}, Lgdh;->r(Lzeg;)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    iput v1, p1, Lozj;->w:I

    .line 40
    .line 41
    invoke-direct {p0, v0}, Lgdh;->q(Lzeg;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iput-object v0, p1, Lozj;->c:Ljava/lang/String;

    .line 46
    .line 47
    const/4 v0, -0x1

    .line 48
    iput v0, p1, Lozj;->l:I

    .line 49
    .line 50
    iput v0, p1, Lozj;->k:I

    .line 51
    .line 52
    invoke-virtual {p1}, Lozj;->a()Lozm;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    iput-object p1, p0, Lgdh;->e:Lozm;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 57
    .line 58
    :cond_2
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 59
    .line 60
    .line 61
    monitor-exit p0

    .line 62
    return-void

    .line 63
    :catchall_0
    move-exception p1

    .line 64
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 65
    .line 66
    .line 67
    throw p1

    .line 68
    :goto_0
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 69
    throw p1

    .line 70
    :catchall_1
    move-exception p1

    .line 71
    goto :goto_0
.end method

.method public final declared-synchronized j()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgdh;->b:Ljava/util/List;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0

    .line 15
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw v0

    .line 17
    :catchall_0
    move-exception v0

    .line 18
    goto :goto_1
.end method

.method public final declared-synchronized k()Z
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgdh;->b:Ljava/util/List;

    .line 3
    .line 4
    iget v1, p0, Lgdh;->l:I

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    monitor-exit p0

    .line 11
    if-ge v1, v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0

    .line 17
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v0

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    goto :goto_1
.end method

.method final declared-synchronized l()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lgdh;->s:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final n(Z)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lgdh;->n:Landroid/content/Context;

    .line 2
    .line 3
    iget v1, p0, Lgdh;->t:I

    .line 4
    .line 5
    invoke-static {v0, v1, p1}, Lgdh;->p(Landroid/content/Context;IZ)Lgcy;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    instance-of v0, p1, Lgdf;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lgdh;->k:Lgcy;

    .line 15
    .line 16
    instance-of v2, v0, Lgdf;

    .line 17
    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    check-cast v0, Lgdf;

    .line 21
    .line 22
    iget v0, v0, Lgdf;->a:I

    .line 23
    .line 24
    move-object v2, p1

    .line 25
    check-cast v2, Lgdf;

    .line 26
    .line 27
    iget v2, v2, Lgdf;->a:I

    .line 28
    .line 29
    iput-object p1, p0, Lgdh;->k:Lgcy;

    .line 30
    .line 31
    if-ne v0, v2, :cond_0

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    :cond_0
    return v1
.end method

.method final declared-synchronized o(Lyay;)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-object p1, p0, Lgdh;->v:Lyay;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw p1

    .line 8
    :catchall_0
    move-exception p1

    .line 9
    goto :goto_0
.end method
