.class public final Lzzx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 101
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    new-instance v0, Ljava/util/ArrayList;

    .line 102
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 103
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    move-result-object v0

    iput-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laavh;)V
    .locals 1

    .line 104
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Laavh;->a:Ljava/lang/Object;

    iput-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    iget-object v0, p1, Laavh;->b:Ljava/lang/Object;

    iput-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    iget-object p1, p1, Laavh;->c:Ljava/lang/Object;

    iput-object p1, p0, Lzzx;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laavh;[B)V
    .locals 0

    .line 85
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object p2, p1, Laavh;->c:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->a:Ljava/lang/Object;

    iget-object p2, p1, Laavh;->a:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->b:Ljava/lang/Object;

    iget-object p1, p1, Laavh;->b:Ljava/lang/Object;

    iput-object p1, p0, Lzzx;->c:Ljava/lang/Object;

    return-void
.end method

.method private constructor <init>(Laawg;Ljava/lang/String;Lydv;)V
    .locals 0

    .line 86
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->c:Ljava/lang/Object;

    iput-object p3, p0, Lzzx;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 94
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    invoke-direct {v0, p1}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    new-instance v0, Lrcp;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 95
    invoke-static {p1}, Lhac;->c(Landroid/content/Context;)Lhac;

    move-result-object p1

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 1

    const-string v0, "keyboardView"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 96
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const v0, 0x7f0b0368

    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    const v0, 0x7f0b0366

    .line 97
    invoke-static {p1, v0}, Lswq;->b(Landroid/view/ViewGroup;I)Lacth;

    move-result-object v0

    iput-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    const v0, 0x7f0b0369

    .line 98
    invoke-static {p1, v0}, Lswq;->b(Landroid/view/ViewGroup;I)Lacth;

    move-result-object p1

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Class;Ljava/lang/Class;Ldwd;)V
    .locals 0

    .line 87
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->c:Ljava/lang/Object;

    iput-object p3, p0, Lzzx;->b:Ljava/lang/Object;

    return-void
.end method

.method public varargs constructor <init>(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)V
    .locals 0

    .line 88
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->b:Ljava/lang/Object;

    iput-object p3, p0, Lzzx;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Lacxx;)V
    .locals 0

    .line 89
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->c:Ljava/lang/Object;

    sget-object p1, Ladnl;->a:Lacxx;

    iput-object p1, p0, Lzzx;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 90
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->c:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->b:Ljava/lang/Object;

    iput-object p3, p0, Lzzx;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Lwyn;Ljava/lang/Object;)V
    .locals 0

    .line 91
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->c:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->a:Ljava/lang/Object;

    iput-object p3, p0, Lzzx;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmqo;)V
    .locals 1

    .line 99
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->a:Ljava/lang/Object;

    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v0, 0x0

    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object p1, p0, Lzzx;->b:Ljava/lang/Object;

    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 100
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object p1, p0, Lzzx;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lnyp;Ladci;Lacxs;)V
    .locals 0

    .line 92
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzzx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->c:Ljava/lang/Object;

    iput-object p3, p0, Lzzx;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Louo;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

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
    iput-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object v0, p1, Louo;->f:Laazg;

    .line 19
    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    sget-object v0, Laazg;->a:Laazg;

    .line 23
    .line 24
    :cond_0
    iget-wide v0, v0, Laazg;->b:J

    .line 25
    .line 26
    const-wide/16 v2, 0x0

    .line 27
    .line 28
    cmp-long v0, v0, v2

    .line 29
    .line 30
    if-lez v0, :cond_2

    .line 31
    .line 32
    iget-object v0, p1, Louo;->f:Laazg;

    .line 33
    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    sget-object v0, Laazg;->a:Laazg;

    .line 37
    .line 38
    :cond_1
    invoke-static {v0}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    goto :goto_0

    .line 43
    :cond_2
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    :goto_0
    iput-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 48
    .line 49
    iget-object v0, p1, Louo;->g:Ljava/lang/String;

    .line 50
    .line 51
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_3

    .line 56
    .line 57
    iget-object v0, p1, Louo;->g:Ljava/lang/String;

    .line 58
    .line 59
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    const/4 v3, 0x0

    .line 68
    invoke-virtual {p0, v0, v1, v2, v3}, Lzzx;->l(Ljava/lang/String;Lj$/util/Optional;Lj$/util/Optional;Z)V

    .line 69
    .line 70
    .line 71
    :cond_3
    iget-object v0, p1, Louo;->e:Ljava/lang/String;

    .line 72
    .line 73
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-nez v0, :cond_4

    .line 78
    .line 79
    iget-object p1, p1, Louo;->e:Ljava/lang/String;

    .line 80
    .line 81
    invoke-virtual {p0, p1}, Lzzx;->k(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    :cond_4
    return-void
.end method

.method public constructor <init>(Lwal;Landroid/view/View;)V
    .locals 2

    .line 93
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x22

    if-lt v0, v1, :cond_0

    new-instance v0, Lwao;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    goto :goto_0

    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x21

    if-lt v0, v1, :cond_1

    new-instance v0, Lwam;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    goto :goto_0

    :cond_1
    const/4 v0, 0x0

    :goto_0
    iput-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    iput-object p1, p0, Lzzx;->c:Ljava/lang/Object;

    iput-object p2, p0, Lzzx;->a:Ljava/lang/Object;

    return-void
.end method

.method public static j(Ljava/lang/String;Lydv;Laawg;)Lzzx;
    .locals 4

    .line 1
    sget-object v0, Lyls;->a:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    new-array v0, v0, [B

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-ge v1, v2, :cond_1

    .line 15
    .line 16
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const/16 v3, 0x21

    .line 21
    .line 22
    if-lt v2, v3, :cond_0

    .line 23
    .line 24
    const/16 v3, 0x7e

    .line 25
    .line 26
    if-gt v2, v3, :cond_0

    .line 27
    .line 28
    int-to-byte v2, v2

    .line 29
    aput-byte v2, v0, v1

    .line 30
    .line 31
    add-int/lit8 v1, v1, 0x1

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 35
    .line 36
    new-instance p1, Ljava/lang/StringBuilder;

    .line 37
    .line 38
    const-string p2, "Not a printable ASCII character: "

    .line 39
    .line 40
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_1
    invoke-static {v0}, Lypt;->b([B)Lypt;

    .line 55
    .line 56
    .line 57
    new-instance v0, Lzzx;

    .line 58
    .line 59
    invoke-direct {v0, p2, p0, p1}, Lzzx;-><init>(Laawg;Ljava/lang/String;Lydv;)V

    .line 60
    .line 61
    .line 62
    return-object v0
.end method

.method public static synthetic v(Lzzx;Landroid/content/Context;JLfuw;Lkbf;Landroid/view/ViewGroup;Lfvx;Ljava/lang/String;I)Landroid/view/View;
    .locals 2

    .line 1
    and-int/lit8 v0, p9, 0x20

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p7, Lfvx;->a:Lfvx;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 p9, p9, 0x40

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    if-eqz p9, :cond_1

    .line 11
    .line 12
    move-object p8, v0

    .line 13
    :cond_1
    iget-object p9, p0, Lzzx;->a:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v1, p4

    .line 16
    new-instance p4, Lcsv;

    .line 17
    .line 18
    invoke-direct {p4, p5, p9, p7, p8}, Lcsv;-><init>(Lkbf;Lacxs;Lfvx;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string p5, "context"

    .line 22
    .line 23
    invoke-static {p1, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string p5, "contact"

    .line 27
    .line 28
    invoke-static {v1, p5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 32
    .line 33
    .line 34
    move-result-object p5

    .line 35
    const p7, 0x7f0e007b

    .line 36
    .line 37
    .line 38
    const/4 p8, 0x0

    .line 39
    invoke-virtual {p5, p7, p6, p8}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object p5

    .line 43
    const p6, 0x7f0b01de

    .line 44
    .line 45
    .line 46
    invoke-virtual {p5, p6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 47
    .line 48
    .line 49
    move-result-object p6

    .line 50
    check-cast p6, Landroid/support/v7/widget/RecyclerView;

    .line 51
    .line 52
    new-instance p7, Landroid/support/v7/widget/LinearLayoutManager;

    .line 53
    .line 54
    const/4 p9, 0x1

    .line 55
    invoke-direct {p7, p9}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p6, p7}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 59
    .line 60
    .line 61
    new-instance p7, Lfuz;

    .line 62
    .line 63
    invoke-virtual {p4, p1, v1}, Lcsv;->o(Landroid/content/Context;Lfuw;)Ljava/util/List;

    .line 64
    .line 65
    .line 66
    move-result-object p9

    .line 67
    iget-object v1, p4, Lcsv;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast v1, Ljava/lang/String;

    .line 70
    .line 71
    invoke-direct {p7, p9, v1}, Lfuz;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p6, p7}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 75
    .line 76
    .line 77
    new-instance p7, Lvxt;

    .line 78
    .line 79
    invoke-direct {p7, p1}, Lvxt;-><init>(Landroid/content/Context;)V

    .line 80
    .line 81
    .line 82
    const p9, 0x7f07093e

    .line 83
    .line 84
    .line 85
    invoke-virtual {p7, p1, p9}, Lvxt;->e(Landroid/content/Context;I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p7, p8}, Lvxt;->d(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p7}, Lvxt;->f()V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p6, p7}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 95
    .line 96
    .line 97
    invoke-static {p6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-static {p6}, Lcsv;->p(Landroid/support/v7/widget/RecyclerView;)V

    .line 101
    .line 102
    .line 103
    invoke-static {p5}, Lacyo;->c(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    iget-object p7, p0, Lzzx;->c:Ljava/lang/Object;

    .line 107
    .line 108
    move-object p1, p0

    .line 109
    new-instance p0, Lfvh;

    .line 110
    .line 111
    const/4 p6, 0x0

    .line 112
    invoke-direct/range {p0 .. p6}, Lfvh;-><init>(Lzzx;JLcsv;Landroid/view/View;Lacvx;)V

    .line 113
    .line 114
    .line 115
    const/4 p1, 0x3

    .line 116
    invoke-static {p7, v0, p8, p0, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 117
    .line 118
    .line 119
    return-object p5
.end method

.method public static synthetic w(Lzzx;Lkbf;Lfuw;Ljava/lang/CharSequence;Landroid/net/Uri;)Lkbi;
    .locals 6

    .line 1
    sget-object v5, Lfvx;->a:Lfvx;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v3, p3

    .line 7
    move-object v4, p4

    .line 8
    invoke-virtual/range {v0 .. v5}, Lzzx;->r(Lkbf;Lfuw;Ljava/lang/CharSequence;Landroid/net/Uri;Lfvx;)Lkbi;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method private final x(Ljava/lang/Class;)Ljava/lang/reflect/Method;
    .locals 2

    .line 1
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, [Ljava/lang/Class;

    .line 4
    .line 5
    iget-object v1, p0, Lzzx;->b:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {p1, v1, v0}, Lzzx;->y(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p1}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast p0, Ljava/lang/Class;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_0

    .line 30
    .line 31
    const/4 p1, 0x0

    .line 32
    :cond_0
    return-object p1
.end method

.method private static y(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/Class;->getModifiers()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x1

    .line 9
    and-int/2addr v1, v2

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/Class;->getSuperclass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0, p1, p2}, Lzzx;->y(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0, p1, p2}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 22
    .line 23
    .line 24
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_1

    .line 25
    :try_start_1
    invoke-virtual {p0}, Ljava/lang/reflect/Method;->getModifiers()I

    .line 26
    .line 27
    .line 28
    move-result p1
    :try_end_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_0

    .line 29
    and-int/2addr p1, v2

    .line 30
    if-ne v2, p1, :cond_1

    .line 31
    .line 32
    :catch_0
    move-object v0, p0

    .line 33
    :catch_1
    :cond_1
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final a(Laavd;)Lj$/util/Optional;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, " in base 16 is not in the range of an unsigned integer"

    .line 6
    .line 7
    const-string v3, "Input "

    .line 8
    .line 9
    iget-object v4, v0, Lzzx;->b:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {v4, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v5

    .line 15
    if-eqz v5, :cond_0

    .line 16
    .line 17
    invoke-interface {v4, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Laaqg;

    .line 22
    .line 23
    iget-object v0, v0, Laaqg;->a:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    return-object v0

    .line 30
    :cond_0
    iget-object v4, v0, Lzzx;->c:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-interface {v4, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    if-eqz v5, :cond_b

    .line 37
    .line 38
    invoke-interface {v4, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    check-cast v4, Laave;

    .line 43
    .line 44
    :try_start_0
    iget-object v5, v1, Laavd;->bg:Laavc;

    .line 45
    .line 46
    invoke-virtual {v5}, Laavc;->ordinal()I

    .line 47
    .line 48
    .line 49
    move-result v5
    :try_end_0
    .catch Laavg; {:try_start_0 .. :try_end_0} :catch_4

    .line 50
    iget-object v0, v0, Lzzx;->a:Ljava/lang/Object;

    .line 51
    .line 52
    const-string v6, "A Float option must have an non-empty value."

    .line 53
    .line 54
    const/4 v7, 0x0

    .line 55
    const/4 v8, 0x2

    .line 56
    packed-switch v5, :pswitch_data_0

    .line 57
    .line 58
    .line 59
    :try_start_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    goto/16 :goto_2

    .line 62
    .line 63
    :pswitch_0
    check-cast v0, Ljava/lang/String;

    .line 64
    .line 65
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    const/16 v1, 0x7e

    .line 70
    .line 71
    const/16 v2, 0x2d

    .line 72
    .line 73
    invoke-virtual {v0, v1, v2}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    new-instance v1, Ljava/lang/String;

    .line 78
    .line 79
    sget-object v2, Lxnn;->e:Lxnn;

    .line 80
    .line 81
    invoke-virtual {v2}, Lxnn;->g()Lxnn;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    invoke-virtual {v2, v0}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    sget-object v2, Ljava/nio/charset/StandardCharsets;->ISO_8859_1:Ljava/nio/charset/Charset;

    .line 90
    .line 91
    invoke-direct {v1, v0, v2}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 92
    .line 93
    .line 94
    goto/16 :goto_1

    .line 95
    .line 96
    :pswitch_1
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 97
    .line 98
    .line 99
    move-result v1

    .line 100
    if-le v1, v8, :cond_3

    .line 101
    .line 102
    check-cast v0, Ljava/lang/String;

    .line 103
    .line 104
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    const-string v1, "0x"

    .line 109
    .line 110
    invoke-virtual {v0, v7, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v1
    :try_end_1
    .catch Laavg; {:try_start_1 .. :try_end_1} :catch_4

    .line 118
    if-eqz v1, :cond_2

    .line 119
    .line 120
    :try_start_2
    invoke-virtual {v0, v8}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    const/16 v1, 0x10

    .line 128
    .line 129
    invoke-static {v0, v1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;I)J

    .line 130
    .line 131
    .line 132
    move-result-wide v4
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Laavg; {:try_start_2 .. :try_end_2} :catch_4

    .line 133
    const-wide v6, 0xffffffffL

    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    and-long/2addr v6, v4

    .line 139
    cmp-long v1, v6, v4

    .line 140
    .line 141
    if-nez v1, :cond_1

    .line 142
    .line 143
    long-to-int v0, v4

    .line 144
    :try_start_3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 145
    .line 146
    .line 147
    move-result-object v1
    :try_end_3
    .catch Laavg; {:try_start_3 .. :try_end_3} :catch_4

    .line 148
    goto/16 :goto_1

    .line 149
    .line 150
    :cond_1
    :try_start_4
    new-instance v1, Ljava/lang/NumberFormatException;

    .line 151
    .line 152
    new-instance v4, Ljava/lang/StringBuilder;

    .line 153
    .line 154
    invoke-direct {v4, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    invoke-direct {v1, v0}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    throw v1
    :try_end_4
    .catch Ljava/lang/NumberFormatException; {:try_start_4 .. :try_end_4} :catch_0
    .catch Laavg; {:try_start_4 .. :try_end_4} :catch_4

    .line 171
    :catch_0
    move-exception v0

    .line 172
    :try_start_5
    new-instance v1, Laavg;

    .line 173
    .line 174
    invoke-direct {v1, v0}, Laavg;-><init>(Ljava/lang/Throwable;)V

    .line 175
    .line 176
    .line 177
    throw v1

    .line 178
    :cond_2
    new-instance v0, Laavg;

    .line 179
    .line 180
    const-string v1, "A PrefixHex option must begin with \'0x\'."

    .line 181
    .line 182
    invoke-direct {v0, v1}, Laavg;-><init>(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    throw v0

    .line 186
    :cond_3
    new-instance v0, Laavg;

    .line 187
    .line 188
    const-string v1, "A PrefixHex option must have a value of at least 2 chars."

    .line 189
    .line 190
    invoke-direct {v0, v1}, Laavg;-><init>(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    throw v0

    .line 194
    :pswitch_2
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 195
    .line 196
    .line 197
    move-result v1
    :try_end_5
    .catch Laavg; {:try_start_5 .. :try_end_5} :catch_4

    .line 198
    if-eqz v1, :cond_4

    .line 199
    .line 200
    :try_start_6
    check-cast v0, Ljava/lang/String;

    .line 201
    .line 202
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    invoke-static {v0}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 207
    .line 208
    .line 209
    move-result v0
    :try_end_6
    .catch Ljava/lang/NumberFormatException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Laavg; {:try_start_6 .. :try_end_6} :catch_4

    .line 210
    :try_start_7
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 211
    .line 212
    .line 213
    move-result-object v1

    .line 214
    goto/16 :goto_1

    .line 215
    .line 216
    :catch_1
    move-exception v0

    .line 217
    new-instance v1, Laavg;

    .line 218
    .line 219
    invoke-direct {v1, v0}, Laavg;-><init>(Ljava/lang/Throwable;)V

    .line 220
    .line 221
    .line 222
    throw v1

    .line 223
    :cond_4
    new-instance v0, Laavg;

    .line 224
    .line 225
    invoke-direct {v0, v6}, Laavg;-><init>(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    throw v0

    .line 229
    :pswitch_3
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 230
    .line 231
    .line 232
    move-result v1
    :try_end_7
    .catch Laavg; {:try_start_7 .. :try_end_7} :catch_4

    .line 233
    if-eqz v1, :cond_5

    .line 234
    .line 235
    :try_start_8
    check-cast v0, Ljava/lang/String;

    .line 236
    .line 237
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 242
    .line 243
    .line 244
    move-result-wide v0
    :try_end_8
    .catch Ljava/lang/NumberFormatException; {:try_start_8 .. :try_end_8} :catch_2
    .catch Laavg; {:try_start_8 .. :try_end_8} :catch_4

    .line 245
    :try_start_9
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 246
    .line 247
    .line 248
    move-result-object v1

    .line 249
    goto/16 :goto_1

    .line 250
    .line 251
    :catch_2
    move-exception v0

    .line 252
    new-instance v1, Laavg;

    .line 253
    .line 254
    invoke-direct {v1, v0}, Laavg;-><init>(Ljava/lang/Throwable;)V

    .line 255
    .line 256
    .line 257
    throw v1

    .line 258
    :cond_5
    new-instance v0, Laavg;

    .line 259
    .line 260
    const-string v1, "A Long option must have an non-empty value."

    .line 261
    .line 262
    invoke-direct {v0, v1}, Laavg;-><init>(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    throw v0

    .line 266
    :pswitch_4
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 267
    .line 268
    .line 269
    move-result v1
    :try_end_9
    .catch Laavg; {:try_start_9 .. :try_end_9} :catch_4

    .line 270
    if-eqz v1, :cond_6

    .line 271
    .line 272
    :try_start_a
    check-cast v0, Ljava/lang/String;

    .line 273
    .line 274
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 279
    .line 280
    .line 281
    move-result v0
    :try_end_a
    .catch Ljava/lang/NumberFormatException; {:try_start_a .. :try_end_a} :catch_3
    .catch Laavg; {:try_start_a .. :try_end_a} :catch_4

    .line 282
    :try_start_b
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 283
    .line 284
    .line 285
    move-result-object v1

    .line 286
    goto/16 :goto_1

    .line 287
    .line 288
    :catch_3
    move-exception v0

    .line 289
    new-instance v1, Laavg;

    .line 290
    .line 291
    invoke-direct {v1, v0}, Laavg;-><init>(Ljava/lang/Throwable;)V

    .line 292
    .line 293
    .line 294
    throw v1

    .line 295
    :cond_6
    new-instance v0, Laavg;

    .line 296
    .line 297
    const-string v1, "An Integer option must have an non-empty value."

    .line 298
    .line 299
    invoke-direct {v0, v1}, Laavg;-><init>(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    throw v0

    .line 303
    :pswitch_5
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 304
    .line 305
    .line 306
    move-result v1

    .line 307
    if-eqz v1, :cond_7

    .line 308
    .line 309
    check-cast v0, Ljava/lang/String;

    .line 310
    .line 311
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v1

    .line 315
    goto :goto_1

    .line 316
    :cond_7
    new-instance v0, Laavg;

    .line 317
    .line 318
    invoke-direct {v0, v6}, Laavg;-><init>(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    throw v0

    .line 322
    :pswitch_6
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 323
    .line 324
    .line 325
    move-result v0

    .line 326
    if-gtz v0, :cond_8

    .line 327
    .line 328
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 329
    .line 330
    goto :goto_1

    .line 331
    :cond_8
    new-instance v0, Laavg;

    .line 332
    .line 333
    const-string v1, "A Boolean option must have an empty value."

    .line 334
    .line 335
    invoke-direct {v0, v1}, Laavg;-><init>(Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    throw v0

    .line 339
    :pswitch_7
    invoke-static {v4}, Lzyx;->b(Laave;)I

    .line 340
    .line 341
    .line 342
    move-result v1

    .line 343
    if-eqz v1, :cond_a

    .line 344
    .line 345
    sget-object v1, Lxnn;->e:Lxnn;

    .line 346
    .line 347
    invoke-virtual {v1}, Lxnn;->g()Lxnn;

    .line 348
    .line 349
    .line 350
    move-result-object v1

    .line 351
    check-cast v0, Ljava/lang/String;

    .line 352
    .line 353
    invoke-static {v0, v4}, Lzyx;->c(Ljava/lang/String;Laave;)Ljava/lang/String;

    .line 354
    .line 355
    .line 356
    move-result-object v0

    .line 357
    invoke-virtual {v1, v0}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    array-length v1, v0

    .line 362
    const/4 v2, 0x1

    .line 363
    const/16 v3, 0x8

    .line 364
    .line 365
    if-lt v1, v3, :cond_9

    .line 366
    .line 367
    move v4, v2

    .line 368
    goto :goto_0

    .line 369
    :cond_9
    move v4, v7

    .line 370
    :goto_0
    const-string v5, "array too small: %s < %s"

    .line 371
    .line 372
    invoke-static {v4, v5, v1, v3}, Lwcs;->bn(ZLjava/lang/String;II)V

    .line 373
    .line 374
    .line 375
    aget-byte v9, v0, v7

    .line 376
    .line 377
    aget-byte v10, v0, v2

    .line 378
    .line 379
    aget-byte v11, v0, v8

    .line 380
    .line 381
    const/4 v1, 0x3

    .line 382
    aget-byte v12, v0, v1

    .line 383
    .line 384
    const/4 v1, 0x4

    .line 385
    aget-byte v13, v0, v1

    .line 386
    .line 387
    const/4 v1, 0x5

    .line 388
    aget-byte v14, v0, v1

    .line 389
    .line 390
    const/4 v1, 0x6

    .line 391
    aget-byte v15, v0, v1

    .line 392
    .line 393
    const/4 v1, 0x7

    .line 394
    aget-byte v16, v0, v1

    .line 395
    .line 396
    invoke-static/range {v9 .. v16}, Lxku;->ay(BBBBBBBB)J

    .line 397
    .line 398
    .line 399
    move-result-wide v0

    .line 400
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 401
    .line 402
    .line 403
    move-result-object v1
    :try_end_b
    .catch Laavg; {:try_start_b .. :try_end_b} :catch_4

    .line 404
    :goto_1
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 405
    .line 406
    .line 407
    move-result-object v0

    .line 408
    goto :goto_3

    .line 409
    :cond_a
    :try_start_c
    new-instance v0, Laavg;

    .line 410
    .line 411
    const-string v1, "A FixedLengthBase64 option must have an non-empty value."

    .line 412
    .line 413
    invoke-direct {v0, v1}, Laavg;-><init>(Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    throw v0

    .line 417
    :goto_2
    iget-object v1, v1, Laavd;->bg:Laavc;

    .line 418
    .line 419
    const-string v2, "OptionType "

    .line 420
    .line 421
    const-string v3, " not handled."

    .line 422
    .line 423
    invoke-static {v1, v2, v3}, Ldkc;->c(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object v1

    .line 427
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    throw v0
    :try_end_c
    .catch Laavg; {:try_start_c .. :try_end_c} :catch_4

    .line 431
    :catch_4
    move-exception v0

    .line 432
    new-instance v1, Laavi;

    .line 433
    .line 434
    invoke-direct {v1, v0}, Laavi;-><init>(Ljava/lang/Throwable;)V

    .line 435
    .line 436
    .line 437
    throw v1

    .line 438
    :cond_b
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 439
    .line 440
    .line 441
    move-result-object v0

    .line 442
    :goto_3
    return-object v0

    .line 443
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final varargs b(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    const-string v0, "Method "

    .line 2
    .line 3
    :try_start_0
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {p0, v1}, Lzzx;->x(Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 8
    .line 9
    .line 10
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    :try_start_1
    invoke-virtual {v1, p1, p2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_1

    .line 17
    return-object p0

    .line 18
    :catch_0
    move-exception p0

    .line 19
    :try_start_2
    new-instance p1, Ljava/lang/AssertionError;

    .line 20
    .line 21
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    const-string v0, "Unexpectedly could not call: "

    .line 26
    .line 27
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-direct {p1, p2}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, p0}, Ljava/lang/AssertionError;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 35
    .line 36
    .line 37
    throw p1

    .line 38
    :cond_0
    new-instance p2, Ljava/lang/AssertionError;

    .line 39
    .line 40
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    new-instance v1, Ljava/lang/StringBuilder;

    .line 47
    .line 48
    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    check-cast p0, Ljava/lang/String;

    .line 52
    .line 53
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const-string p0, " not supported for object "

    .line 57
    .line 58
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-direct {p2, p0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    throw p2
    :try_end_2
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_2 .. :try_end_2} :catch_1

    .line 72
    :catch_1
    move-exception p0

    .line 73
    invoke-virtual {p0}, Ljava/lang/reflect/InvocationTargetException;->getTargetException()Ljava/lang/Throwable;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    instance-of p1, p0, Ljava/lang/RuntimeException;

    .line 78
    .line 79
    if-eqz p1, :cond_1

    .line 80
    .line 81
    check-cast p0, Ljava/lang/RuntimeException;

    .line 82
    .line 83
    throw p0

    .line 84
    :cond_1
    new-instance p1, Ljava/lang/AssertionError;

    .line 85
    .line 86
    const-string p2, "Unexpected exception"

    .line 87
    .line 88
    invoke-direct {p1, p2}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p1, p0}, Ljava/lang/AssertionError;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 92
    .line 93
    .line 94
    throw p1
.end method

.method public final c(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-direct {p0, p1}, Lzzx;->x(Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_0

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
.end method

.method public final varargs d(Ljava/lang/Object;[Ljava/lang/Object;)V
    .locals 1

    .line 1
    :try_start_0
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, v0}, Lzzx;->x(Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 6
    .line 7
    .line 8
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_1

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    :try_start_1
    invoke-virtual {p0, p1, p2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_1

    .line 12
    .line 13
    .line 14
    :catch_0
    :cond_0
    return-void

    .line 15
    :catch_1
    move-exception p0

    .line 16
    invoke-virtual {p0}, Ljava/lang/reflect/InvocationTargetException;->getTargetException()Ljava/lang/Throwable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    instance-of p1, p0, Ljava/lang/RuntimeException;

    .line 21
    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    check-cast p0, Ljava/lang/RuntimeException;

    .line 25
    .line 26
    throw p0

    .line 27
    :cond_1
    new-instance p1, Ljava/lang/AssertionError;

    .line 28
    .line 29
    const-string p2, "Unexpected exception"

    .line 30
    .line 31
    invoke-direct {p1, p2}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, p0}, Ljava/lang/AssertionError;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 35
    .line 36
    .line 37
    throw p1
.end method

.method public final e()Ljava/lang/Object;
    .locals 5

    .line 1
    :try_start_0
    iget-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lzzx;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v2, p0, Lzzx;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v1, Ljava/lang/reflect/Field;

    .line 8
    .line 9
    invoke-virtual {v1, v2}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v0, Ljava/lang/Class;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 19
    return-object p0

    .line 20
    :catch_0
    move-exception v0

    .line 21
    iget-object v1, p0, Lzzx;->b:Ljava/lang/Object;

    .line 22
    .line 23
    new-instance v2, Lwhq;

    .line 24
    .line 25
    check-cast v1, Ljava/lang/reflect/Field;

    .line 26
    .line 27
    invoke-virtual {v1}, Ljava/lang/reflect/Field;->getName()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const/4 v3, 0x3

    .line 32
    new-array v3, v3, [Ljava/lang/Object;

    .line 33
    .line 34
    const/4 v4, 0x0

    .line 35
    aput-object v1, v3, v4

    .line 36
    .line 37
    iget-object v1, p0, Lzzx;->c:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    const/4 v4, 0x1

    .line 48
    aput-object v1, v3, v4

    .line 49
    .line 50
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Ljava/lang/Class;

    .line 53
    .line 54
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const/4 v1, 0x2

    .line 59
    aput-object p0, v3, v1

    .line 60
    .line 61
    const-string p0, "Failed to get value of field %s of type %s on object of type %s"

    .line 62
    .line 63
    invoke-static {p0, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-direct {v2, p0, v0}, Lwhq;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 68
    .line 69
    .line 70
    throw v2
.end method

.method public final f(Ljava/lang/Object;)V
    .locals 4

    .line 1
    :try_start_0
    iget-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lzzx;->c:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Ljava/lang/reflect/Field;

    .line 6
    .line 7
    invoke-virtual {v0, v1, p1}, Ljava/lang/reflect/Field;->set(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    .line 10
    return-void

    .line 11
    :catch_0
    move-exception p1

    .line 12
    iget-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v1, Lwhq;

    .line 15
    .line 16
    check-cast v0, Ljava/lang/reflect/Field;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/reflect/Field;->getName()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const/4 v2, 0x3

    .line 23
    new-array v2, v2, [Ljava/lang/Object;

    .line 24
    .line 25
    const/4 v3, 0x0

    .line 26
    aput-object v0, v2, v3

    .line 27
    .line 28
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const/4 v3, 0x1

    .line 39
    aput-object v0, v2, v3

    .line 40
    .line 41
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Ljava/lang/Class;

    .line 44
    .line 45
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    const/4 v0, 0x2

    .line 50
    aput-object p0, v2, v0

    .line 51
    .line 52
    const-string p0, "Failed to set value of field %s of type %s on object of type %s"

    .line 53
    .line 54
    invoke-static {p0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-direct {v1, p0, p1}, Lwhq;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    throw v1
.end method

.method public final g()Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/reflect/Field;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/lang/reflect/Field;->getType()Ljava/lang/Class;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Ljava/lang/Class;->getComponentType()Ljava/lang/Class;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final h(Ljava/util/Collection;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lzzx;->e()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, [Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    move v2, v1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    array-length v2, v0

    .line 13
    :goto_0
    invoke-virtual {p0}, Lzzx;->g()Ljava/lang/Class;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-interface {p1}, Ljava/util/Collection;->size()I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    add-int/2addr v4, v2

    .line 22
    invoke-static {v3, v4}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, [Ljava/lang/Object;

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    array-length v4, v0

    .line 31
    invoke-static {v0, v1, v3, v1, v4}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 32
    .line 33
    .line 34
    :cond_1
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_2

    .line 43
    .line 44
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    aput-object v0, v3, v2

    .line 49
    .line 50
    add-int/lit8 v2, v2, 0x1

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_2
    invoke-virtual {p0, v3}, Lzzx;->f(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    return-void
.end method

.method public final i()V
    .locals 1

    .line 1
    iget-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Landroid/view/View;

    .line 8
    .line 9
    check-cast v0, Lwam;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lwam;->c(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final k(Ljava/lang/String;)V
    .locals 2

    .line 1
    new-instance v0, Louv;

    .line 2
    .line 3
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1, p1}, Louv;-><init>(Lj$/time/Instant;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final l(Ljava/lang/String;Lj$/util/Optional;Lj$/util/Optional;Z)V
    .locals 7

    .line 1
    new-instance v0, Louw;

    .line 2
    .line 3
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v6, 0x0

    .line 8
    move-object v2, p1

    .line 9
    move-object v3, p2

    .line 10
    move-object v4, p3

    .line 11
    move v5, p4

    .line 12
    invoke-direct/range {v0 .. v6}, Louw;-><init>(Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Lj$/util/Optional;ZZ)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final m()Landroid/widget/TextView;
    .locals 0

    .line 1
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/widget/TextView;

    .line 8
    .line 9
    return-object p0
.end method

.method public final n()Landroid/widget/TextView;
    .locals 0

    .line 1
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {p0}, Lswq;->a(Lacth;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/widget/TextView;

    .line 8
    .line 9
    return-object p0
.end method

.method public final o()V
    .locals 2

    .line 1
    iget-object v0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Landroid/util/Property;

    .line 4
    .line 5
    iget-object v1, p0, Lzzx;->c:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object p0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-virtual {v0, v1, p0}, Landroid/util/Property;->set(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final p(Ljava/lang/String;IZZ)Lwyx;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lzzx;->q()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    new-instance v0, Lwys;

    .line 8
    .line 9
    const/4 v1, 0x4

    .line 10
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lzzx;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 16
    .line 17
    invoke-virtual {v1, p1, p2, p3}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionPredictEmojis(Ljava/lang/String;IZ)[Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    array-length p2, p1

    .line 22
    const/4 p3, 0x0

    .line 23
    :goto_0
    if-ge p3, p2, :cond_2

    .line 24
    .line 25
    aget-object v1, p1, p3

    .line 26
    .line 27
    if-eqz p4, :cond_0

    .line 28
    .line 29
    iget-object v2, p0, Lzzx;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v2, Lhac;

    .line 32
    .line 33
    invoke-virtual {v2, v1}, Lhac;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    goto :goto_1

    .line 38
    :cond_0
    const/4 v2, 0x0

    .line 39
    :goto_1
    if-eqz v2, :cond_1

    .line 40
    .line 41
    move-object v1, v2

    .line 42
    :cond_1
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    add-int/lit8 p3, p3, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    goto :goto_2

    .line 53
    :cond_3
    sget-object p0, Lxed;->a:Lwyx;

    .line 54
    .line 55
    :goto_2
    return-object p0
.end method

.method public final q()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionIsReady()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final r(Lkbf;Lfuw;Ljava/lang/CharSequence;Landroid/net/Uri;Lfvx;)Lkbi;
    .locals 9

    .line 1
    const-string v0, "delegate"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "contact"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "label"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "contextWord"

    .line 17
    .line 18
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    new-instance v0, Lkbi;

    .line 22
    .line 23
    new-instance v1, Lfvg;

    .line 24
    .line 25
    const/4 v6, 0x0

    .line 26
    move-object v2, p0

    .line 27
    move-object v4, p1

    .line 28
    move-object v3, p2

    .line 29
    move-object v5, p5

    .line 30
    invoke-direct/range {v1 .. v6}, Lfvg;-><init>(Lzzx;Lfuw;Lkbf;Lfvx;I)V

    .line 31
    .line 32
    .line 33
    new-instance p0, Lkde;

    .line 34
    .line 35
    const v5, 0x7f0803fa

    .line 36
    .line 37
    .line 38
    const/4 v7, 0x0

    .line 39
    const/4 v3, 0x0

    .line 40
    move-object v6, p3

    .line 41
    move-object v2, p3

    .line 42
    move-object v4, p4

    .line 43
    move-object v8, v1

    .line 44
    move-object v1, p0

    .line 45
    invoke-direct/range {v1 .. v8}, Lkde;-><init>(Ljava/lang/CharSequence;Ljava/lang/String;Landroid/net/Uri;ILjava/lang/CharSequence;Landroid/view/View$OnClickListener;Ljava/util/function/Function;)V

    .line 46
    .line 47
    .line 48
    const-string p0, "description"

    .line 49
    .line 50
    invoke-direct {v0, v1, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    return-object v0
.end method

.method public final s(JLacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p3, Lfvi;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lfvi;

    .line 7
    .line 8
    iget v1, v0, Lfvi;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lfvi;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lfvi;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lfvi;-><init>(Lzzx;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lfvi;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lfvi;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-wide p1, v0, Lfvi;->a:J

    .line 37
    .line 38
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    new-instance p3, Ljava/lang/Long;

    .line 54
    .line 55
    invoke-direct {p3, p1, p2}, Ljava/lang/Long;-><init>(J)V

    .line 56
    .line 57
    .line 58
    invoke-static {p3}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    iput-wide p1, v0, Lfvi;->a:J

    .line 63
    .line 64
    iput v3, v0, Lfvi;->c:I

    .line 65
    .line 66
    invoke-virtual {p0, p3, v0}, Lzzx;->t(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p3

    .line 70
    if-eq p3, v1, :cond_3

    .line 71
    .line 72
    :goto_1
    check-cast p3, Ljava/util/Map;

    .line 73
    .line 74
    new-instance p0, Ljava/lang/Long;

    .line 75
    .line 76
    invoke-direct {p0, p1, p2}, Ljava/lang/Long;-><init>(J)V

    .line 77
    .line 78
    .line 79
    invoke-interface {p3, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    :cond_3
    return-object v1
.end method

.method public final t(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;
    .locals 15

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    instance-of v1, v0, Lfvj;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Lfvj;

    .line 9
    .line 10
    iget v2, v1, Lfvj;->b:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Lfvj;->b:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Lfvj;

    .line 23
    .line 24
    invoke-direct {v1, p0, v0}, Lfvj;-><init>(Lzzx;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    move-object v6, v1

    .line 28
    iget-object v0, v6, Lfvj;->a:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object v7, Lacwf;->a:Lacwf;

    .line 31
    .line 32
    iget v1, v6, Lfvj;->b:I

    .line 33
    .line 34
    const/16 v8, 0xa

    .line 35
    .line 36
    const/4 v2, 0x1

    .line 37
    if-eqz v1, :cond_2

    .line 38
    .line 39
    if-ne v1, v2, :cond_1

    .line 40
    .line 41
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto/16 :goto_2

    .line 45
    .line 46
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    const-string v0, "call to \'resume\' before \'invoke\' with coroutine"

    .line 49
    .line 50
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    invoke-interface/range {p1 .. p1}, Ljava/util/Collection;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    sget-object v7, Lacup;->a:Lacup;

    .line 64
    .line 65
    return-object v7

    .line 66
    :cond_3
    invoke-static/range {p1 .. p1}, Lzws;->aU(Ljava/lang/Iterable;)Ljava/util/List;

    .line 67
    .line 68
    .line 69
    move-result-object v9

    .line 70
    new-instance v13, Lext;

    .line 71
    .line 72
    const/4 v0, 0x4

    .line 73
    invoke-direct {v13, v0}, Lext;-><init>(I)V

    .line 74
    .line 75
    .line 76
    const/4 v12, 0x0

    .line 77
    const/16 v14, 0x1e

    .line 78
    .line 79
    const-string v10, ","

    .line 80
    .line 81
    const/4 v11, 0x0

    .line 82
    invoke-static/range {v9 .. v14}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 87
    .line 88
    sget-object v1, Landroid/provider/ContactsContract$Data;->CONTENT_URI:Landroid/net/Uri;

    .line 89
    .line 90
    const-string v3, "CONTENT_URI"

    .line 91
    .line 92
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    sget-object v3, Lfvb;->a:Lfvb;

    .line 96
    .line 97
    sget-object v3, Lfvb;->b:[Ljava/lang/String;

    .line 98
    .line 99
    new-instance v4, Ljava/lang/StringBuilder;

    .line 100
    .line 101
    const-string v5, "contact_id IN ("

    .line 102
    .line 103
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    const/16 v0, 0x29

    .line 110
    .line 111
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    new-instance v4, Ljava/util/ArrayList;

    .line 119
    .line 120
    invoke-static {v9, v8}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 125
    .line 126
    .line 127
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 132
    .line 133
    .line 134
    move-result v9

    .line 135
    if-eqz v9, :cond_4

    .line 136
    .line 137
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v9

    .line 141
    check-cast v9, Ljava/lang/Number;

    .line 142
    .line 143
    invoke-virtual {v9}, Ljava/lang/Number;->longValue()J

    .line 144
    .line 145
    .line 146
    move-result-wide v9

    .line 147
    invoke-static {v9, v10}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v9

    .line 151
    invoke-interface {v4, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_4
    const/4 v5, 0x0

    .line 156
    new-array v5, v5, [Ljava/lang/String;

    .line 157
    .line 158
    invoke-interface {v4, v5}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v4

    .line 162
    check-cast v4, [Ljava/lang/String;

    .line 163
    .line 164
    iput v2, v6, Lfvj;->b:I

    .line 165
    .line 166
    check-cast p0, Lnyp;

    .line 167
    .line 168
    const/4 v5, 0x0

    .line 169
    move-object v2, v3

    .line 170
    move-object v3, v0

    .line 171
    move-object v0, p0

    .line 172
    invoke-virtual/range {v0 .. v6}, Lnyp;->a(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    if-eq v0, v7, :cond_6

    .line 177
    .line 178
    :goto_2
    move-object p0, v0

    .line 179
    check-cast p0, Ljava/io/Closeable;

    .line 180
    .line 181
    :try_start_0
    move-object v0, p0

    .line 182
    check-cast v0, Lrin;

    .line 183
    .line 184
    sget-object v1, Lfvb;->a:Lfvb;

    .line 185
    .line 186
    invoke-static {v0}, Lfvb;->a(Lrin;)Ljava/util/List;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    invoke-static {v0, v8}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 191
    .line 192
    .line 193
    move-result v1

    .line 194
    invoke-static {v1}, Lzws;->Y(I)I

    .line 195
    .line 196
    .line 197
    move-result v1

    .line 198
    const/16 v2, 0x10

    .line 199
    .line 200
    invoke-static {v1, v2}, Lacyo;->r(II)I

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    new-instance v7, Ljava/util/LinkedHashMap;

    .line 205
    .line 206
    invoke-direct {v7, v1}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 207
    .line 208
    .line 209
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v1

    .line 217
    if-eqz v1, :cond_5

    .line 218
    .line 219
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    move-object v2, v1

    .line 224
    check-cast v2, Lfuw;

    .line 225
    .line 226
    iget-wide v2, v2, Lfuw;->a:J

    .line 227
    .line 228
    new-instance v4, Ljava/lang/Long;

    .line 229
    .line 230
    invoke-direct {v4, v2, v3}, Ljava/lang/Long;-><init>(J)V

    .line 231
    .line 232
    .line 233
    invoke-interface {v7, v4, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 234
    .line 235
    .line 236
    goto :goto_3

    .line 237
    :cond_5
    const/4 v0, 0x0

    .line 238
    invoke-static {p0, v0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 239
    .line 240
    .line 241
    goto :goto_4

    .line 242
    :catchall_0
    move-exception v0

    .line 243
    move-object v1, v0

    .line 244
    :try_start_1
    throw v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 245
    :catchall_1
    move-exception v0

    .line 246
    invoke-static {p0, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 247
    .line 248
    .line 249
    throw v0

    .line 250
    :cond_6
    :goto_4
    return-object v7
.end method

.method public final u(Ljava/lang/Class;Ljava/lang/Class;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/Class;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Ljava/lang/Class;

    .line 14
    .line 15
    invoke-virtual {p2, p0}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method
