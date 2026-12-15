.class public final Lrhx;
.super Lojv;
.source "PG"

# interfaces
.implements Lrhu;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lrbl;


# instance fields
.field public final c:Ljava/util/Map;

.field public d:Lrbk;

.field public e:Lria;

.field public f:Lria;

.field public g:Z

.field public h:Landroid/view/View;

.field public i:Z

.field public j:Landroid/view/View$OnLayoutChangeListener;

.field private k:Landroid/widget/FrameLayout;

.field private l:Z

.field private final m:Lqhw;

.field private n:Lrhw;

.field private final o:Lrbe;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/spellchecker/SpellCheckerExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrhx;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lrbl;->b:Lrbl;

    .line 10
    .line 11
    sput-object v0, Lrhx;->b:Lrbl;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/EnumMap;

    .line 5
    .line 6
    const-class v1, Lqgi;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lrhx;->c:Ljava/util/Map;

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    iput-boolean v0, p0, Lrhx;->l:Z

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-boolean v0, p0, Lrhx;->i:Z

    .line 18
    .line 19
    new-instance v0, Liyy;

    .line 20
    .line 21
    const/4 v1, 0x3

    .line 22
    invoke-direct {v0, p0, v1}, Liyy;-><init>(Lrhx;I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lrhx;->o:Lrbe;

    .line 26
    .line 27
    iput-object p1, p0, Lrhx;->m:Lqhw;

    .line 28
    .line 29
    return-void
.end method

.method private final A(Landroid/content/Context;Ljava/lang/String;IZLqgi;ZI)Landroid/view/View;
    .locals 1

    .line 1
    add-int/lit8 p7, p7, -0x1

    .line 2
    .line 3
    if-eqz p7, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    if-eq p7, v0, :cond_0

    .line 7
    .line 8
    const p7, 0x7f0e078e

    .line 9
    .line 10
    .line 11
    if-nez p3, :cond_2

    .line 12
    .line 13
    sget-object p3, Lrhy;->g:Lomh;

    .line 14
    .line 15
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p3

    .line 19
    check-cast p3, Ljava/lang/Boolean;

    .line 20
    .line 21
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 22
    .line 23
    .line 24
    move-result p3

    .line 25
    if-nez p3, :cond_2

    .line 26
    .line 27
    const p7, 0x7f0e0790

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const p7, 0x7f0e0835

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const p7, 0x7f0e0143

    .line 36
    .line 37
    .line 38
    :cond_2
    :goto_0
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iget-object p3, p0, Lrhx;->k:Landroid/widget/FrameLayout;

    .line 43
    .line 44
    const/4 v0, 0x0

    .line 45
    invoke-virtual {p1, p7, p3, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    if-eqz p6, :cond_3

    .line 50
    .line 51
    const p3, 0x7f0b0159

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, p3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 55
    .line 56
    .line 57
    move-result-object p3

    .line 58
    if-eqz p3, :cond_3

    .line 59
    .line 60
    const/16 p6, 0x8

    .line 61
    .line 62
    invoke-virtual {p3, p6}, Landroid/view/View;->setVisibility(I)V

    .line 63
    .line 64
    .line 65
    :cond_3
    const p3, 0x7f0b28df

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1, p3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 69
    .line 70
    .line 71
    move-result-object p3

    .line 72
    check-cast p3, Landroid/widget/TextView;

    .line 73
    .line 74
    invoke-virtual {p3, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 75
    .line 76
    .line 77
    move-object p6, p5

    .line 78
    move p5, p4

    .line 79
    move-object p4, p2

    .line 80
    new-instance p2, Lnla;

    .line 81
    .line 82
    const/4 p7, 0x2

    .line 83
    move-object p3, p0

    .line 84
    invoke-direct/range {p2 .. p7}, Lnla;-><init>(Lrhx;Ljava/lang/String;ZLqgi;I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 88
    .line 89
    .line 90
    return-object p1
.end method

.method public static e(Lqgi;)Lrbh;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lqgi;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x2

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x3

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lrbh;->a:Lrbh;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Lrbh;->b:Lrbh;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Lrbh;->c:Lrbh;

    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method private final y()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lrhx;->w()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lrhx;->d:Lrbk;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    iput-boolean v1, p0, Lrhx;->g:Z

    .line 10
    .line 11
    iget-object v0, v0, Lrbk;->d:Lrbl;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lrbf;->c(Lrbl;Z)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-boolean v0, p0, Lrhx;->g:Z

    .line 18
    .line 19
    iget-object v0, p0, Lrhx;->c:Ljava/util/Map;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lrhx;->d:Lrbk;

    .line 26
    .line 27
    iput-object v0, p0, Lrhx;->e:Lria;

    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method private static z(Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const/4 p0, 0x0

    .line 7
    :goto_0
    if-eqz p0, :cond_1

    .line 8
    .line 9
    invoke-static {p0}, Lpjh;->bW(Ljava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-nez p0, :cond_1

    .line 14
    .line 15
    invoke-static {p1}, Lrmb;->b(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_1

    .line 23
    :cond_1
    const/4 p0, 0x0

    .line 24
    :goto_1
    return p0
.end method


# virtual methods
.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrhx;->o:Lrbe;

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->cf(Lrbe;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lrhx;->y()V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    iput-boolean v0, p0, Lrhx;->i:Z

    .line 11
    .line 12
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lrhx;->d:Lrbk;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string p2, "currentProactiveSuggestions: "

    .line 12
    .line 13
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 2

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    invoke-virtual {p2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    invoke-static {p2}, Lrme;->d(Landroid/content/Context;)Z

    .line 13
    .line 14
    .line 15
    move-result p3

    .line 16
    if-eqz p3, :cond_0

    .line 17
    .line 18
    sget-object p3, Lrme;->n:Lomh;

    .line 19
    .line 20
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p3

    .line 24
    check-cast p3, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result p3

    .line 30
    if-eqz p3, :cond_0

    .line 31
    .line 32
    const-string p3, "com.google.android.as.oss"

    .line 33
    .line 34
    invoke-static {p2, p3}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 35
    .line 36
    .line 37
    move-result-wide p3

    .line 38
    sget-object p5, Lrme;->e:Lomh;

    .line 39
    .line 40
    invoke-interface {p5}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p5

    .line 44
    check-cast p5, Ljava/lang/Long;

    .line 45
    .line 46
    invoke-virtual {p5}, Ljava/lang/Long;->longValue()J

    .line 47
    .line 48
    .line 49
    move-result-wide v0

    .line 50
    cmp-long p3, p3, v0

    .line 51
    .line 52
    if-ltz p3, :cond_0

    .line 53
    .line 54
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 55
    .line 56
    .line 57
    move-result-object p3

    .line 58
    invoke-virtual {p3}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    invoke-static {p3, p2}, Lrhx;->z(Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;)Z

    .line 63
    .line 64
    .line 65
    move-result p2

    .line 66
    if-nez p2, :cond_0

    .line 67
    .line 68
    iget-object p2, p0, Lrhx;->j:Landroid/view/View$OnLayoutChangeListener;

    .line 69
    .line 70
    if-nez p2, :cond_0

    .line 71
    .line 72
    new-instance p2, Lprt;

    .line 73
    .line 74
    const/4 p3, 0x3

    .line 75
    invoke-direct {p2, p0, p3}, Lprt;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    iput-object p2, p0, Lrhx;->j:Landroid/view/View$OnLayoutChangeListener;

    .line 79
    .line 80
    :cond_0
    new-instance p2, Landroid/widget/FrameLayout;

    .line 81
    .line 82
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 83
    .line 84
    .line 85
    move-result-object p3

    .line 86
    invoke-direct {p2, p3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 87
    .line 88
    .line 89
    iput-object p2, p0, Lrhx;->k:Landroid/widget/FrameLayout;

    .line 90
    .line 91
    invoke-static {p1}, Lpjh;->cb(Lpho;)Z

    .line 92
    .line 93
    .line 94
    move-result p1

    .line 95
    if-nez p1, :cond_2

    .line 96
    .line 97
    iget-boolean p1, p0, Lrhx;->l:Z

    .line 98
    .line 99
    if-eqz p1, :cond_1

    .line 100
    .line 101
    invoke-virtual {p0}, Lrhx;->v()V

    .line 102
    .line 103
    .line 104
    :cond_1
    const/4 p1, 0x0

    .line 105
    goto :goto_0

    .line 106
    :cond_2
    const/4 p1, 0x1

    .line 107
    :goto_0
    iput-boolean p1, p0, Lrhx;->l:Z

    .line 108
    .line 109
    return p1
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SpellCheckerExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hp()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lrhx;->k:Landroid/widget/FrameLayout;

    .line 3
    .line 4
    sget-object v0, Lrht;->a:Lj$/time/Duration;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    const/4 v1, 0x1

    .line 8
    const-string v2, "spell_check_add_to_dictionary"

    .line 9
    .line 10
    invoke-static {v2, v0, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 11
    .line 12
    .line 13
    invoke-direct {p0}, Lrhx;->y()V

    .line 14
    .line 15
    .line 16
    invoke-super {p0}, Lojv;->hp()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method protected final if()V
    .locals 4

    .line 1
    sget-object v0, Lyav;->a:Lyav;

    .line 2
    .line 3
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object v2, p0, Lrhx;->o:Lrbe;

    .line 8
    .line 9
    const-class v3, Lrbf;

    .line 10
    .line 11
    invoke-virtual {v1, v2, v3, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-static {p0}, Lrme;->d(Landroid/content/Context;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    sget-object v0, Lrme;->n:Lomh;

    .line 25
    .line 26
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 43
    .line 44
    new-instance v1, Lqsb;

    .line 45
    .line 46
    const/16 v2, 0xc

    .line 47
    .line 48
    invoke-direct {v1, p0, v2}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 52
    .line 53
    .line 54
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p1}, Lojj;->g()Lqey;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v8, 0x0

    .line 8
    if-eqz v1, :cond_20

    .line 9
    .line 10
    invoke-virtual {v0}, Lojv;->ag()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-string v9, "SpellCheckerExtension.java"

    .line 15
    .line 16
    const-string v10, "com/google/android/libraries/inputmethod/spellchecker/SpellCheckerExtension"

    .line 17
    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    sget-object v0, Lrhx;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "consumeEvent"

    .line 29
    .line 30
    const/16 v2, 0x151

    .line 31
    .line 32
    invoke-interface {v0, v10, v1, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lxhd;

    .line 37
    .line 38
    const-string v1, "Doesn\'t consume event for null keyboard context."

    .line 39
    .line 40
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    return v8

    .line 44
    :cond_0
    iget v3, v1, Lqey;->c:I

    .line 45
    .line 46
    const v4, -0x61a85

    .line 47
    .line 48
    .line 49
    const/4 v11, 0x1

    .line 50
    if-eq v3, v4, :cond_1c

    .line 51
    .line 52
    const v4, -0x61a80

    .line 53
    .line 54
    .line 55
    if-ne v3, v4, :cond_20

    .line 56
    .line 57
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 58
    .line 59
    instance-of v3, v1, Lria;

    .line 60
    .line 61
    const-string v4, "spell_check_add_to_dictionary"

    .line 62
    .line 63
    const-string v5, "displaySpellCheckerSuggestions"

    .line 64
    .line 65
    const/4 v12, 0x0

    .line 66
    if-nez v3, :cond_3

    .line 67
    .line 68
    if-nez v1, :cond_1

    .line 69
    .line 70
    iput-object v12, v0, Lrhx;->f:Lria;

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    sget-object v2, Lria;->a:Ljava/lang/Object;

    .line 74
    .line 75
    if-eq v1, v2, :cond_2

    .line 76
    .line 77
    sget-object v1, Lrhx;->a:Lxhg;

    .line 78
    .line 79
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    check-cast v1, Lxhd;

    .line 84
    .line 85
    const/16 v2, 0x168

    .line 86
    .line 87
    invoke-interface {v1, v10, v5, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    check-cast v1, Lxhd;

    .line 92
    .line 93
    const-string v2, "SPELL_CHECK_SUGGESTIONS received with bad key data."

    .line 94
    .line 95
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    iput-object v12, v0, Lrhx;->f:Lria;

    .line 99
    .line 100
    :cond_2
    :goto_0
    sget-object v1, Lrht;->a:Lj$/time/Duration;

    .line 101
    .line 102
    invoke-static {v4, v8, v11}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 103
    .line 104
    .line 105
    invoke-direct {v0}, Lrhx;->y()V

    .line 106
    .line 107
    .line 108
    goto/16 :goto_b

    .line 109
    .line 110
    :cond_3
    check-cast v1, Lria;

    .line 111
    .line 112
    iget-object v3, v0, Lrhx;->f:Lria;

    .line 113
    .line 114
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v3

    .line 118
    if-nez v3, :cond_1b

    .line 119
    .line 120
    iput-object v12, v0, Lrhx;->f:Lria;

    .line 121
    .line 122
    iput-object v1, v0, Lrhx;->e:Lria;

    .line 123
    .line 124
    iget-boolean v3, v1, Lria;->b:Z

    .line 125
    .line 126
    iget-object v13, v1, Lria;->c:Lwyx;

    .line 127
    .line 128
    iget v6, v1, Lria;->d:I

    .line 129
    .line 130
    if-nez v13, :cond_4

    .line 131
    .line 132
    sget-object v1, Lrhx;->a:Lxhg;

    .line 133
    .line 134
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    check-cast v1, Lxhd;

    .line 139
    .line 140
    const/16 v2, 0x17b

    .line 141
    .line 142
    invoke-interface {v1, v10, v5, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    check-cast v1, Lxhd;

    .line 147
    .line 148
    const-string v2, "SPELL_CHECK_SUGGESTIONS received with unexpected NULL suggestions list."

    .line 149
    .line 150
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    sget-object v1, Lrht;->a:Lj$/time/Duration;

    .line 154
    .line 155
    invoke-static {v4, v8, v11}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 156
    .line 157
    .line 158
    invoke-direct {v0}, Lrhx;->y()V

    .line 159
    .line 160
    .line 161
    goto/16 :goto_b

    .line 162
    .line 163
    :cond_4
    iget-boolean v14, v1, Lria;->e:Z

    .line 164
    .line 165
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 166
    .line 167
    .line 168
    move-result-object v15

    .line 169
    array-length v1, v15

    .line 170
    move v4, v8

    .line 171
    :goto_1
    if-ge v4, v1, :cond_1a

    .line 172
    .line 173
    aget-object v5, v15, v4

    .line 174
    .line 175
    sget-object v6, Lqgi;->b:Lqgi;

    .line 176
    .line 177
    if-ne v5, v6, :cond_5

    .line 178
    .line 179
    move/from16 v17, v1

    .line 180
    .line 181
    move/from16 v16, v4

    .line 182
    .line 183
    move/from16 v19, v11

    .line 184
    .line 185
    move-object/from16 v18, v13

    .line 186
    .line 187
    move v4, v3

    .line 188
    move-object v3, v2

    .line 189
    goto/16 :goto_a

    .line 190
    .line 191
    :cond_5
    iget-object v6, v0, Lrhx;->c:Ljava/util/Map;

    .line 192
    .line 193
    new-instance v7, Lwys;

    .line 194
    .line 195
    const/4 v11, 0x4

    .line 196
    invoke-direct {v7, v11}, Lwym;-><init>(I)V

    .line 197
    .line 198
    .line 199
    sget-object v11, Lqgi;->a:Lqgi;

    .line 200
    .line 201
    if-ne v5, v11, :cond_6

    .line 202
    .line 203
    iget-object v12, v0, Lrhx;->h:Landroid/view/View;

    .line 204
    .line 205
    if-eqz v12, :cond_6

    .line 206
    .line 207
    invoke-virtual {v0}, Lrhx;->w()V

    .line 208
    .line 209
    .line 210
    :cond_6
    move-object/from16 v16, v6

    .line 211
    .line 212
    const/4 v6, 0x3

    .line 213
    if-eqz v14, :cond_f

    .line 214
    .line 215
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 216
    .line 217
    .line 218
    move-result-object v12

    .line 219
    iget-object v8, v0, Lrhx;->k:Landroid/widget/FrameLayout;

    .line 220
    .line 221
    invoke-static {}, Lrbv;->a()Z

    .line 222
    .line 223
    .line 224
    move-result v17

    .line 225
    if-eqz v17, :cond_b

    .line 226
    .line 227
    sget-object v17, Lrcj;->i:Lqpc;

    .line 228
    .line 229
    invoke-static/range {v17 .. v17}, Lqpg;->f(Lqpc;)Z

    .line 230
    .line 231
    .line 232
    move-result v17

    .line 233
    if-eqz v17, :cond_b

    .line 234
    .line 235
    sget-object v17, Lrhy;->g:Lomh;

    .line 236
    .line 237
    invoke-interface/range {v17 .. v17}, Lomh;->g()Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v17

    .line 241
    check-cast v17, Ljava/lang/Boolean;

    .line 242
    .line 243
    invoke-virtual/range {v17 .. v17}, Ljava/lang/Boolean;->booleanValue()Z

    .line 244
    .line 245
    .line 246
    move-result v17

    .line 247
    if-eqz v17, :cond_b

    .line 248
    .line 249
    invoke-static {}, Lmtq;->y()Z

    .line 250
    .line 251
    .line 252
    move-result v17

    .line 253
    if-nez v17, :cond_7

    .line 254
    .line 255
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 256
    .line 257
    .line 258
    move-result-object v17

    .line 259
    if-nez v17, :cond_b

    .line 260
    .line 261
    :cond_7
    move/from16 v17, v1

    .line 262
    .line 263
    invoke-virtual {v5}, Lqgi;->ordinal()I

    .line 264
    .line 265
    .line 266
    move-result v1

    .line 267
    if-eqz v1, :cond_9

    .line 268
    .line 269
    if-eq v1, v6, :cond_8

    .line 270
    .line 271
    const/4 v1, 0x0

    .line 272
    goto :goto_2

    .line 273
    :cond_8
    const v1, 0x7f0e0834

    .line 274
    .line 275
    .line 276
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 277
    .line 278
    .line 279
    move-result-object v1

    .line 280
    goto :goto_2

    .line 281
    :cond_9
    const v1, 0x7f0e078d

    .line 282
    .line 283
    .line 284
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    :goto_2
    if-eqz v1, :cond_c

    .line 289
    .line 290
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 291
    .line 292
    .line 293
    move-result-object v6

    .line 294
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 295
    .line 296
    .line 297
    move-result v1

    .line 298
    move-object/from16 v19, v2

    .line 299
    .line 300
    const/4 v2, 0x0

    .line 301
    invoke-virtual {v6, v1, v8, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 302
    .line 303
    .line 304
    move-result-object v1

    .line 305
    const v2, 0x7f0b038e

    .line 306
    .line 307
    .line 308
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    check-cast v2, Landroid/widget/TextView;

    .line 313
    .line 314
    const v6, 0x7f14066b

    .line 315
    .line 316
    .line 317
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setText(I)V

    .line 318
    .line 319
    .line 320
    const v2, 0x7f0b038c

    .line 321
    .line 322
    .line 323
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 324
    .line 325
    .line 326
    move-result-object v2

    .line 327
    check-cast v2, Landroid/widget/ImageView;

    .line 328
    .line 329
    if-eqz v2, :cond_a

    .line 330
    .line 331
    const v6, 0x7f0806ec

    .line 332
    .line 333
    .line 334
    invoke-virtual {v2, v6}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 335
    .line 336
    .line 337
    :cond_a
    new-instance v2, Lrao;

    .line 338
    .line 339
    const/4 v6, 0x2

    .line 340
    invoke-direct {v2, v12, v6}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 341
    .line 342
    .line 343
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 344
    .line 345
    .line 346
    new-instance v2, Lqey;

    .line 347
    .line 348
    sget-object v6, Lqhh;->a:Lqhh;

    .line 349
    .line 350
    const v8, 0x7fffffff

    .line 351
    .line 352
    .line 353
    move-object/from16 v20, v1

    .line 354
    .line 355
    const/16 v1, -0x27f9

    .line 356
    .line 357
    move/from16 v21, v3

    .line 358
    .line 359
    const/4 v3, 0x0

    .line 360
    invoke-direct {v2, v1, v3, v6, v8}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 361
    .line 362
    .line 363
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    invoke-virtual {v12, v1}, Loki;->O(Lojj;)V

    .line 368
    .line 369
    .line 370
    move-object/from16 v1, v20

    .line 371
    .line 372
    goto :goto_3

    .line 373
    :cond_b
    move/from16 v17, v1

    .line 374
    .line 375
    :cond_c
    move-object/from16 v19, v2

    .line 376
    .line 377
    move/from16 v21, v3

    .line 378
    .line 379
    const/4 v1, 0x0

    .line 380
    :goto_3
    if-ne v5, v11, :cond_d

    .line 381
    .line 382
    iput-object v1, v0, Lrhx;->h:Landroid/view/View;

    .line 383
    .line 384
    move-object v3, v1

    .line 385
    goto :goto_4

    .line 386
    :cond_d
    const/4 v3, 0x0

    .line 387
    :goto_4
    if-eqz v1, :cond_e

    .line 388
    .line 389
    invoke-virtual {v7, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 390
    .line 391
    .line 392
    :cond_e
    move-object v8, v3

    .line 393
    goto :goto_5

    .line 394
    :cond_f
    move/from16 v17, v1

    .line 395
    .line 396
    move-object/from16 v19, v2

    .line 397
    .line 398
    move/from16 v21, v3

    .line 399
    .line 400
    const/4 v8, 0x0

    .line 401
    :goto_5
    const/4 v3, 0x0

    .line 402
    :goto_6
    move-object v1, v13

    .line 403
    check-cast v1, Lxed;

    .line 404
    .line 405
    iget v1, v1, Lxed;->d:I

    .line 406
    .line 407
    if-ge v3, v1, :cond_15

    .line 408
    .line 409
    invoke-interface {v13, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v2

    .line 413
    check-cast v2, Ljava/lang/String;

    .line 414
    .line 415
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 416
    .line 417
    .line 418
    move-result v6

    .line 419
    if-eqz v6, :cond_10

    .line 420
    .line 421
    sget-object v1, Lrhx;->a:Lxhg;

    .line 422
    .line 423
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 424
    .line 425
    .line 426
    move-result-object v1

    .line 427
    check-cast v1, Lxhd;

    .line 428
    .line 429
    const-string v2, "generateSuggestions"

    .line 430
    .line 431
    const/16 v6, 0x1dd

    .line 432
    .line 433
    invoke-interface {v1, v10, v2, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 434
    .line 435
    .line 436
    move-result-object v1

    .line 437
    check-cast v1, Lxhd;

    .line 438
    .line 439
    const-string v2, "Ignore empty suggestion on index %d."

    .line 440
    .line 441
    invoke-interface {v1, v2, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 442
    .line 443
    .line 444
    move v1, v3

    .line 445
    move-object v12, v7

    .line 446
    move-object/from16 v18, v13

    .line 447
    .line 448
    move-object/from16 v11, v16

    .line 449
    .line 450
    move-object/from16 v3, v19

    .line 451
    .line 452
    move/from16 v16, v4

    .line 453
    .line 454
    move/from16 v4, v21

    .line 455
    .line 456
    goto/16 :goto_8

    .line 457
    .line 458
    :cond_10
    invoke-virtual {v5}, Lqgi;->ordinal()I

    .line 459
    .line 460
    .line 461
    move-result v6

    .line 462
    const/4 v11, 0x2

    .line 463
    if-eq v6, v11, :cond_12

    .line 464
    .line 465
    const/4 v12, 0x3

    .line 466
    if-eq v6, v12, :cond_11

    .line 467
    .line 468
    const/4 v6, 0x0

    .line 469
    move-object v1, v7

    .line 470
    const/4 v7, 0x2

    .line 471
    move-object/from16 v18, v13

    .line 472
    .line 473
    move-object/from16 v11, v16

    .line 474
    .line 475
    move/from16 v16, v4

    .line 476
    .line 477
    move/from16 v4, v21

    .line 478
    .line 479
    move-object v12, v1

    .line 480
    move-object/from16 v1, v19

    .line 481
    .line 482
    invoke-direct/range {v0 .. v7}, Lrhx;->A(Landroid/content/Context;Ljava/lang/String;IZLqgi;ZI)Landroid/view/View;

    .line 483
    .line 484
    .line 485
    move-result-object v2

    .line 486
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 487
    .line 488
    .line 489
    move v0, v3

    .line 490
    move-object v3, v1

    .line 491
    move v1, v0

    .line 492
    move-object/from16 v0, p0

    .line 493
    .line 494
    goto :goto_8

    .line 495
    :cond_11
    move-object/from16 v18, v13

    .line 496
    .line 497
    move-object/from16 v11, v16

    .line 498
    .line 499
    move-object/from16 v1, v19

    .line 500
    .line 501
    move/from16 v16, v4

    .line 502
    .line 503
    move/from16 v4, v21

    .line 504
    .line 505
    move-object v12, v7

    .line 506
    const/4 v6, 0x0

    .line 507
    const/4 v7, 0x3

    .line 508
    move-object/from16 v0, p0

    .line 509
    .line 510
    invoke-direct/range {v0 .. v7}, Lrhx;->A(Landroid/content/Context;Ljava/lang/String;IZLqgi;ZI)Landroid/view/View;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 515
    .line 516
    .line 517
    move v1, v3

    .line 518
    move-object/from16 v3, v19

    .line 519
    .line 520
    goto :goto_8

    .line 521
    :cond_12
    move-object v12, v7

    .line 522
    move-object/from16 v18, v13

    .line 523
    .line 524
    move-object/from16 v11, v16

    .line 525
    .line 526
    move/from16 v16, v4

    .line 527
    .line 528
    move/from16 v4, v21

    .line 529
    .line 530
    if-nez v4, :cond_14

    .line 531
    .line 532
    const/4 v0, 0x1

    .line 533
    if-eq v1, v0, :cond_13

    .line 534
    .line 535
    add-int/lit8 v1, v1, -0x1

    .line 536
    .line 537
    if-ne v3, v1, :cond_14

    .line 538
    .line 539
    :cond_13
    move v6, v0

    .line 540
    goto :goto_7

    .line 541
    :cond_14
    const/4 v6, 0x0

    .line 542
    :goto_7
    const/4 v7, 0x1

    .line 543
    move-object/from16 v1, v19

    .line 544
    .line 545
    move-object/from16 v0, p0

    .line 546
    .line 547
    invoke-direct/range {v0 .. v7}, Lrhx;->A(Landroid/content/Context;Ljava/lang/String;IZLqgi;ZI)Landroid/view/View;

    .line 548
    .line 549
    .line 550
    move-result-object v2

    .line 551
    move/from16 v22, v3

    .line 552
    .line 553
    move-object v3, v1

    .line 554
    move/from16 v1, v22

    .line 555
    .line 556
    invoke-virtual {v12, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    :goto_8
    add-int/lit8 v1, v1, 0x1

    .line 560
    .line 561
    move-object/from16 v19, v3

    .line 562
    .line 563
    move/from16 v21, v4

    .line 564
    .line 565
    move-object v7, v12

    .line 566
    move/from16 v4, v16

    .line 567
    .line 568
    move-object/from16 v13, v18

    .line 569
    .line 570
    move v3, v1

    .line 571
    move-object/from16 v16, v11

    .line 572
    .line 573
    goto/16 :goto_6

    .line 574
    .line 575
    :cond_15
    move-object v12, v7

    .line 576
    move-object/from16 v18, v13

    .line 577
    .line 578
    move-object/from16 v11, v16

    .line 579
    .line 580
    move-object/from16 v3, v19

    .line 581
    .line 582
    const/16 v19, 0x1

    .line 583
    .line 584
    move/from16 v16, v4

    .line 585
    .line 586
    move/from16 v4, v21

    .line 587
    .line 588
    if-eqz v4, :cond_19

    .line 589
    .line 590
    sget-object v2, Lrjb;->a:Lqpc;

    .line 591
    .line 592
    invoke-static {v2}, Lqpg;->f(Lqpc;)Z

    .line 593
    .line 594
    .line 595
    move-result v2

    .line 596
    if-eqz v2, :cond_19

    .line 597
    .line 598
    invoke-interface/range {v18 .. v18}, Ljava/util/List;->isEmpty()Z

    .line 599
    .line 600
    .line 601
    move-result v2

    .line 602
    sget-object v6, Lqgi;->d:Lqgi;

    .line 603
    .line 604
    if-ne v5, v6, :cond_16

    .line 605
    .line 606
    const v6, 0x7f0e0836

    .line 607
    .line 608
    .line 609
    goto :goto_9

    .line 610
    :cond_16
    sget-object v6, Lqgi;->c:Lqgi;

    .line 611
    .line 612
    if-ne v5, v6, :cond_17

    .line 613
    .line 614
    const v6, 0x7f0e0144

    .line 615
    .line 616
    .line 617
    goto :goto_9

    .line 618
    :cond_17
    const v6, 0x7f0e078f

    .line 619
    .line 620
    .line 621
    :goto_9
    invoke-static {v3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 622
    .line 623
    .line 624
    move-result-object v7

    .line 625
    iget-object v13, v0, Lrhx;->k:Landroid/widget/FrameLayout;

    .line 626
    .line 627
    const/4 v1, 0x0

    .line 628
    invoke-virtual {v7, v6, v13, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 629
    .line 630
    .line 631
    move-result-object v6

    .line 632
    sget-object v7, Lqgi;->c:Lqgi;

    .line 633
    .line 634
    if-ne v5, v7, :cond_18

    .line 635
    .line 636
    if-nez v2, :cond_18

    .line 637
    .line 638
    const v2, 0x7f0b28df

    .line 639
    .line 640
    .line 641
    invoke-virtual {v6, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 642
    .line 643
    .line 644
    move-result-object v2

    .line 645
    const/16 v7, 0x8

    .line 646
    .line 647
    invoke-virtual {v2, v7}, Landroid/view/View;->setVisibility(I)V

    .line 648
    .line 649
    .line 650
    :cond_18
    new-instance v2, Lnkz;

    .line 651
    .line 652
    const/4 v13, 0x3

    .line 653
    invoke-direct {v2, v0, v3, v5, v13}, Lnkz;-><init>(Lrhx;Landroid/content/Context;Lqgi;I)V

    .line 654
    .line 655
    .line 656
    invoke-virtual {v6, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 657
    .line 658
    .line 659
    invoke-virtual {v12, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 660
    .line 661
    .line 662
    :cond_19
    invoke-virtual {v12}, Lwys;->g()Lwyx;

    .line 663
    .line 664
    .line 665
    move-result-object v2

    .line 666
    sget-object v6, Lrbk;->a:Ljava/util/Set;

    .line 667
    .line 668
    new-instance v6, Lrbj;

    .line 669
    .line 670
    invoke-direct {v6}, Lrbj;-><init>()V

    .line 671
    .line 672
    .line 673
    sget-object v7, Lrhx;->b:Lrbl;

    .line 674
    .line 675
    invoke-virtual {v6, v7}, Lrbj;->b(Lrbl;)V

    .line 676
    .line 677
    .line 678
    const-string v7, "spell_checker"

    .line 679
    .line 680
    invoke-virtual {v6, v7}, Lrbj;->d(Ljava/lang/String;)V

    .line 681
    .line 682
    .line 683
    invoke-virtual {v6}, Lrbj;->c()V

    .line 684
    .line 685
    .line 686
    invoke-virtual {v6, v2}, Lrbj;->e(Ljava/util/List;)V

    .line 687
    .line 688
    .line 689
    new-instance v2, Lqm;

    .line 690
    .line 691
    const/16 v7, 0xf

    .line 692
    .line 693
    const/4 v12, 0x0

    .line 694
    invoke-direct {v2, v0, v8, v7, v12}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 695
    .line 696
    .line 697
    iput-object v2, v6, Lrbj;->b:Lacxh;

    .line 698
    .line 699
    new-instance v2, Lqm;

    .line 700
    .line 701
    const/16 v7, 0x10

    .line 702
    .line 703
    invoke-direct {v2, v0, v8, v7, v12}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 704
    .line 705
    .line 706
    iput-object v2, v6, Lrbj;->d:Lacxh;

    .line 707
    .line 708
    new-instance v2, Lrbi;

    .line 709
    .line 710
    const/4 v7, 0x7

    .line 711
    invoke-direct {v2, v7}, Lrbi;-><init>(I)V

    .line 712
    .line 713
    .line 714
    iput-object v2, v6, Lrbj;->f:Lacxh;

    .line 715
    .line 716
    new-instance v2, Lrbi;

    .line 717
    .line 718
    const/16 v7, 0x8

    .line 719
    .line 720
    invoke-direct {v2, v7}, Lrbi;-><init>(I)V

    .line 721
    .line 722
    .line 723
    iput-object v2, v6, Lrbj;->e:Lacxh;

    .line 724
    .line 725
    invoke-virtual {v6}, Lrbj;->a()Lrbk;

    .line 726
    .line 727
    .line 728
    move-result-object v2

    .line 729
    invoke-interface {v11, v5, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 730
    .line 731
    .line 732
    :goto_a
    add-int/lit8 v2, v16, 0x1

    .line 733
    .line 734
    move v8, v4

    .line 735
    move v4, v2

    .line 736
    move-object v2, v3

    .line 737
    move v3, v8

    .line 738
    move/from16 v1, v17

    .line 739
    .line 740
    move-object/from16 v13, v18

    .line 741
    .line 742
    move/from16 v11, v19

    .line 743
    .line 744
    goto/16 :goto_1

    .line 745
    .line 746
    :cond_1a
    move/from16 v19, v11

    .line 747
    .line 748
    iget-object v1, v0, Lrhx;->c:Ljava/util/Map;

    .line 749
    .line 750
    sget-object v2, Lqgi;->a:Lqgi;

    .line 751
    .line 752
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 753
    .line 754
    .line 755
    move-result-object v2

    .line 756
    check-cast v2, Lrbk;

    .line 757
    .line 758
    iput-object v2, v0, Lrhx;->d:Lrbk;

    .line 759
    .line 760
    sget-object v0, Lpvy;->c:Lpvy;

    .line 761
    .line 762
    invoke-static {v1, v0}, Lrbg;->c(Ljava/util/Map;Lpvy;)V

    .line 763
    .line 764
    .line 765
    goto :goto_c

    .line 766
    :cond_1b
    :goto_b
    move/from16 v19, v11

    .line 767
    .line 768
    goto :goto_c

    .line 769
    :cond_1c
    move-object v3, v2

    .line 770
    move/from16 v19, v11

    .line 771
    .line 772
    iget-object v1, v1, Lqey;->e:Ljava/lang/Object;

    .line 773
    .line 774
    instance-of v2, v1, Ljava/lang/Integer;

    .line 775
    .line 776
    if-nez v2, :cond_1d

    .line 777
    .line 778
    sget-object v0, Lrhx;->a:Lxhg;

    .line 779
    .line 780
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 781
    .line 782
    .line 783
    move-result-object v0

    .line 784
    check-cast v0, Lxhd;

    .line 785
    .line 786
    const-string v1, "selectSuggestionViewByIndex"

    .line 787
    .line 788
    const/16 v2, 0x1ab

    .line 789
    .line 790
    invoke-interface {v0, v10, v1, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 791
    .line 792
    .line 793
    move-result-object v0

    .line 794
    check-cast v0, Lxhd;

    .line 795
    .line 796
    const-string v1, "SPELL/GRAMMAR_CHECK_SELECT_VIEW_BY_PK_ENTER received with bad key data."

    .line 797
    .line 798
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 799
    .line 800
    .line 801
    goto :goto_c

    .line 802
    :cond_1d
    iget-object v2, v0, Lrhx;->e:Lria;

    .line 803
    .line 804
    if-eqz v2, :cond_1f

    .line 805
    .line 806
    check-cast v1, Ljava/lang/Integer;

    .line 807
    .line 808
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 809
    .line 810
    .line 811
    move-result v1

    .line 812
    iget-object v2, v0, Lrhx;->e:Lria;

    .line 813
    .line 814
    iget-object v4, v2, Lria;->c:Lwyx;

    .line 815
    .line 816
    move-object v5, v4

    .line 817
    check-cast v5, Lxed;

    .line 818
    .line 819
    iget v5, v5, Lxed;->d:I

    .line 820
    .line 821
    if-ge v1, v5, :cond_1e

    .line 822
    .line 823
    iget-boolean v2, v2, Lria;->b:Z

    .line 824
    .line 825
    invoke-virtual {v4, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 826
    .line 827
    .line 828
    move-result-object v1

    .line 829
    check-cast v1, Ljava/lang/String;

    .line 830
    .line 831
    sget-object v3, Lrbh;->d:Lrbh;

    .line 832
    .line 833
    invoke-virtual {v0, v2, v1, v3}, Lrhx;->x(ZLjava/lang/String;Lrbh;)V

    .line 834
    .line 835
    .line 836
    goto :goto_c

    .line 837
    :cond_1e
    sget-object v1, Lrbh;->d:Lrbh;

    .line 838
    .line 839
    invoke-virtual {v0, v3, v1}, Lrhx;->u(Landroid/content/Context;Lrbh;)V

    .line 840
    .line 841
    .line 842
    :cond_1f
    :goto_c
    move/from16 v8, v19

    .line 843
    .line 844
    :cond_20
    return v8
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t(Landroid/view/View;)V
    .locals 32

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    invoke-virtual {v0}, Lojv;->af()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-boolean v2, v0, Lrhx;->i:Z

    .line 10
    .line 11
    if-nez v2, :cond_11

    .line 12
    .line 13
    invoke-static {v1}, Lrme;->d(Landroid/content/Context;)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-eqz v2, :cond_11

    .line 18
    .line 19
    sget-object v2, Lrme;->n:Lomh;

    .line 20
    .line 21
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-eqz v2, :cond_11

    .line 32
    .line 33
    invoke-virtual {v7}, Landroid/view/View;->isShown()Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_11

    .line 38
    .line 39
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-virtual {v2}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-static {v2, v1}, Lrhx;->z(Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-nez v1, :cond_11

    .line 52
    .line 53
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-lez v1, :cond_11

    .line 58
    .line 59
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    if-lez v1, :cond_11

    .line 64
    .line 65
    iget-object v1, v0, Lrhx;->n:Lrhw;

    .line 66
    .line 67
    if-nez v1, :cond_0

    .line 68
    .line 69
    new-instance v1, Lrhw;

    .line 70
    .line 71
    new-instance v2, Lacjv;

    .line 72
    .line 73
    invoke-direct {v2, v0}, Lacjv;-><init>(Lrhx;)V

    .line 74
    .line 75
    .line 76
    iget-object v3, v0, Lrhx;->m:Lqhw;

    .line 77
    .line 78
    invoke-direct {v1, v2, v3}, Lrhw;-><init>(Lacjv;Lqhw;)V

    .line 79
    .line 80
    .line 81
    iput-object v1, v0, Lrhx;->n:Lrhw;

    .line 82
    .line 83
    :cond_0
    const-string v0, "localChip"

    .line 84
    .line 85
    invoke-static {v7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 89
    .line 90
    const/16 v2, 0x23

    .line 91
    .line 92
    if-lt v0, v2, :cond_11

    .line 93
    .line 94
    iput-object v7, v1, Lrhw;->f:Landroid/view/View;

    .line 95
    .line 96
    invoke-virtual {v7}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    const-string v0, "context"

    .line 104
    .line 105
    invoke-static {v2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    invoke-static {v2}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    const-string v3, ".chip-item-suggestion-text"

    .line 113
    .line 114
    const/high16 v4, -0x1000000

    .line 115
    .line 116
    invoke-interface {v0, v3, v4}, Lnin;->e(Ljava/lang/String;I)Landroid/content/res/ColorStateList;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    const-string v3, "inflateColorFromTag(...)"

    .line 121
    .line 122
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    const v3, 0x7f0806ec

    .line 126
    .line 127
    .line 128
    invoke-static {v2, v3}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    invoke-virtual {v3, v0}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    const-string v3, "setTintList(...)"

    .line 137
    .line 138
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    iget-object v3, v1, Lrhw;->c:Lrnr;

    .line 142
    .line 143
    if-nez v3, :cond_1

    .line 144
    .line 145
    new-instance v3, Lrnr;

    .line 146
    .line 147
    iget-object v5, v1, Lrhw;->g:Lacjv;

    .line 148
    .line 149
    iget-object v5, v5, Lacjv;->a:Ljava/lang/Object;

    .line 150
    .line 151
    check-cast v5, Lojv;

    .line 152
    .line 153
    invoke-virtual {v5}, Lojv;->aj()Loki;

    .line 154
    .line 155
    .line 156
    move-result-object v5

    .line 157
    invoke-virtual {v5}, Loki;->E()Lqxf;

    .line 158
    .line 159
    .line 160
    move-result-object v5

    .line 161
    new-instance v6, Lqda;

    .line 162
    .line 163
    const/4 v8, 0x3

    .line 164
    invoke-direct {v6, v1, v8}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 165
    .line 166
    .line 167
    invoke-direct {v3, v5, v6}, Lrnr;-><init>(Lqxf;Lacxs;)V

    .line 168
    .line 169
    .line 170
    iput-object v3, v1, Lrhw;->c:Lrnr;

    .line 171
    .line 172
    :cond_1
    move-object v3, v0

    .line 173
    iget-object v0, v1, Lrhw;->c:Lrnr;

    .line 174
    .line 175
    if-eqz v0, :cond_11

    .line 176
    .line 177
    const v5, 0x7f0b038c

    .line 178
    .line 179
    .line 180
    invoke-virtual {v7, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v5

    .line 184
    if-eqz v5, :cond_2

    .line 185
    .line 186
    invoke-virtual {v5}, Landroid/view/View;->getScaleX()F

    .line 187
    .line 188
    .line 189
    move-result v6

    .line 190
    iput v6, v1, Lrhw;->d:F

    .line 191
    .line 192
    invoke-virtual {v5}, Landroid/view/View;->getScaleY()F

    .line 193
    .line 194
    .line 195
    move-result v6

    .line 196
    iput v6, v1, Lrhw;->e:F

    .line 197
    .line 198
    :cond_2
    new-instance v6, Lqda;

    .line 199
    .line 200
    const/4 v8, 0x4

    .line 201
    invoke-direct {v6, v1, v8}, Lqda;-><init>(Ljava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    sget-object v8, Loum;->c:Lomh;

    .line 205
    .line 206
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v8

    .line 210
    check-cast v8, Ljava/lang/Number;

    .line 211
    .line 212
    invoke-virtual {v8}, Ljava/lang/Number;->longValue()J

    .line 213
    .line 214
    .line 215
    move-result-wide v8

    .line 216
    long-to-int v8, v8

    .line 217
    new-instance v9, Lrmk;

    .line 218
    .line 219
    const/4 v10, 0x1

    .line 220
    invoke-direct {v9, v8, v10}, Lrmk;-><init>(II)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 224
    .line 225
    .line 226
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 227
    .line 228
    .line 229
    invoke-virtual {v7}, Landroid/view/View;->getPaddingTop()I

    .line 230
    .line 231
    .line 232
    invoke-virtual {v7}, Landroid/view/View;->getPaddingBottom()I

    .line 233
    .line 234
    .line 235
    invoke-virtual {v7}, Landroid/view/View;->getPaddingStart()I

    .line 236
    .line 237
    .line 238
    invoke-virtual {v7}, Landroid/view/View;->getPaddingEnd()I

    .line 239
    .line 240
    .line 241
    const v11, 0x7f080252

    .line 242
    .line 243
    .line 244
    invoke-static {v2, v11}, Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;

    .line 245
    .line 246
    .line 247
    move-result-object v11

    .line 248
    const-string v12, ".item-ripple.on-surface.bg-chip-item-suggestion"

    .line 249
    .line 250
    invoke-static {v2, v12}, Lpjh;->bS(Landroid/content/Context;Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 251
    .line 252
    .line 253
    move-result-object v13

    .line 254
    invoke-virtual {v13, v10}, Landroid/content/res/ColorStateList;->withAlpha(I)Landroid/content/res/ColorStateList;

    .line 255
    .line 256
    .line 257
    move-result-object v13

    .line 258
    invoke-virtual {v11, v13}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 259
    .line 260
    .line 261
    move-result-object v11

    .line 262
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m$1()Landroid/graphics/BlendMode;

    .line 263
    .line 264
    .line 265
    move-result-object v13

    .line 266
    invoke-static {v11, v13}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/Icon;Landroid/graphics/BlendMode;)Landroid/graphics/drawable/Icon;

    .line 267
    .line 268
    .line 269
    move-result-object v11

    .line 270
    const-string v13, "setTintBlendMode(...)"

    .line 271
    .line 272
    invoke-static {v11, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    invoke-static {v2, v12}, Lpjh;->bR(Landroid/content/Context;Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 276
    .line 277
    .line 278
    move-result-object v12

    .line 279
    invoke-virtual {v12}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 280
    .line 281
    .line 282
    move-result v12

    .line 283
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 284
    .line 285
    .line 286
    move-result-object v13

    .line 287
    const v14, 0x7f070933

    .line 288
    .line 289
    .line 290
    invoke-virtual {v13, v14}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 291
    .line 292
    .line 293
    move-result v13

    .line 294
    if-eqz v5, :cond_4

    .line 295
    .line 296
    invoke-virtual {v5}, Landroid/view/View;->getWidth()I

    .line 297
    .line 298
    .line 299
    move-result v15

    .line 300
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 301
    .line 302
    .line 303
    move-result-object v15

    .line 304
    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    .line 305
    .line 306
    .line 307
    move-result v16

    .line 308
    if-gtz v16, :cond_3

    .line 309
    .line 310
    const/4 v15, 0x0

    .line 311
    :cond_3
    if-nez v15, :cond_7

    .line 312
    .line 313
    :cond_4
    if-eqz v5, :cond_5

    .line 314
    .line 315
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 316
    .line 317
    .line 318
    move-result-object v15

    .line 319
    if-eqz v15, :cond_5

    .line 320
    .line 321
    iget v15, v15, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 322
    .line 323
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 324
    .line 325
    .line 326
    move-result-object v15

    .line 327
    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    .line 328
    .line 329
    .line 330
    move-result v16

    .line 331
    if-gtz v16, :cond_6

    .line 332
    .line 333
    :cond_5
    const/4 v15, 0x0

    .line 334
    :cond_6
    if-eqz v15, :cond_8

    .line 335
    .line 336
    :cond_7
    invoke-virtual {v15}, Ljava/lang/Integer;->intValue()I

    .line 337
    .line 338
    .line 339
    move-result v15

    .line 340
    goto :goto_0

    .line 341
    :cond_8
    move v15, v13

    .line 342
    :goto_0
    if-eqz v5, :cond_a

    .line 343
    .line 344
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 345
    .line 346
    .line 347
    move-result v16

    .line 348
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 349
    .line 350
    .line 351
    move-result-object v16

    .line 352
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Number;->intValue()I

    .line 353
    .line 354
    .line 355
    move-result v17

    .line 356
    if-gtz v17, :cond_9

    .line 357
    .line 358
    const/16 v16, 0x0

    .line 359
    .line 360
    :cond_9
    if-eqz v16, :cond_a

    .line 361
    .line 362
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Integer;->intValue()I

    .line 363
    .line 364
    .line 365
    move-result v13

    .line 366
    goto :goto_1

    .line 367
    :cond_a
    if-eqz v5, :cond_b

    .line 368
    .line 369
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 370
    .line 371
    .line 372
    move-result-object v5

    .line 373
    if-eqz v5, :cond_b

    .line 374
    .line 375
    iget v5, v5, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 376
    .line 377
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 378
    .line 379
    .line 380
    move-result-object v5

    .line 381
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 382
    .line 383
    .line 384
    move-result v16

    .line 385
    if-gtz v16, :cond_c

    .line 386
    .line 387
    :cond_b
    const/4 v5, 0x0

    .line 388
    :cond_c
    if-eqz v5, :cond_d

    .line 389
    .line 390
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 391
    .line 392
    .line 393
    move-result v13

    .line 394
    :cond_d
    :goto_1
    const v5, 0x7f14066b

    .line 395
    .line 396
    .line 397
    invoke-virtual {v2, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v5

    .line 401
    const-string v14, "getString(...)"

    .line 402
    .line 403
    invoke-static {v5, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    sget-object v14, Lrhw;->a:Lxhg;

    .line 407
    .line 408
    invoke-virtual {v14}, Lxgw;->b()Lxhu;

    .line 409
    .line 410
    .line 411
    move-result-object v14

    .line 412
    const-string v10, "RemoteProofreadChipHelper.kt"

    .line 413
    .line 414
    move-object/from16 v18, v0

    .line 415
    .line 416
    const-string v0, "com/google/android/libraries/inputmethod/spellchecker/RemoteProofreadChipHelper"

    .line 417
    .line 418
    move-object/from16 v19, v2

    .line 419
    .line 420
    const-string v2, "requestProofreadChip"

    .line 421
    .line 422
    move-object/from16 v20, v3

    .line 423
    .line 424
    const/16 v3, 0xf4

    .line 425
    .line 426
    invoke-interface {v14, v0, v2, v3, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 427
    .line 428
    .line 429
    move-result-object v0

    .line 430
    check-cast v0, Lxhd;

    .line 431
    .line 432
    const-string v2, "label: %s"

    .line 433
    .line 434
    invoke-interface {v0, v2, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 435
    .line 436
    .line 437
    const v0, 0x7f0b038e

    .line 438
    .line 439
    .line 440
    invoke-virtual {v7, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    check-cast v0, Landroid/widget/TextView;

    .line 445
    .line 446
    invoke-virtual/range {v20 .. v20}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 447
    .line 448
    .line 449
    move-result v2

    .line 450
    const-string v3, "google-sans-text-medium"

    .line 451
    .line 452
    if-eqz v0, :cond_e

    .line 453
    .line 454
    invoke-virtual {v0}, Landroid/widget/TextView;->getTextSize()F

    .line 455
    .line 456
    .line 457
    move-result v10

    .line 458
    invoke-virtual {v0}, Landroid/widget/TextView;->getTextScaleX()F

    .line 459
    .line 460
    .line 461
    move-result v14

    .line 462
    invoke-virtual {v0}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    .line 463
    .line 464
    .line 465
    move-result-object v17

    .line 466
    if-eqz v17, :cond_f

    .line 467
    .line 468
    invoke-static/range {v17 .. v17}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface;)Ljava/lang/String;

    .line 469
    .line 470
    .line 471
    move-result-object v17

    .line 472
    if-eqz v17, :cond_f

    .line 473
    .line 474
    move-object/from16 v3, v17

    .line 475
    .line 476
    goto :goto_2

    .line 477
    :cond_e
    const/high16 v14, 0x3f800000    # 1.0f

    .line 478
    .line 479
    const/4 v10, 0x0

    .line 480
    :cond_f
    :goto_2
    move/from16 v17, v14

    .line 481
    .line 482
    move v14, v10

    .line 483
    move/from16 v10, v17

    .line 484
    .line 485
    move/from16 v17, v2

    .line 486
    .line 487
    iget-object v2, v1, Lrhw;->b:Lqhw;

    .line 488
    .line 489
    move-object/from16 v20, v18

    .line 490
    .line 491
    move-object/from16 v18, v6

    .line 492
    .line 493
    new-instance v6, Landroid/graphics/PointF;

    .line 494
    .line 495
    move-object/from16 v21, v2

    .line 496
    .line 497
    iget v2, v1, Lrhw;->d:F

    .line 498
    .line 499
    move-object/from16 v22, v3

    .line 500
    .line 501
    iget v3, v1, Lrhw;->e:F

    .line 502
    .line 503
    invoke-direct {v6, v2, v3}, Landroid/graphics/PointF;-><init>(FF)V

    .line 504
    .line 505
    .line 506
    move v2, v10

    .line 507
    move-object v10, v5

    .line 508
    new-instance v5, Landroid/util/Size;

    .line 509
    .line 510
    invoke-direct {v5, v15, v13}, Landroid/util/Size;-><init>(II)V

    .line 511
    .line 512
    .line 513
    move/from16 v27, v8

    .line 514
    .line 515
    new-instance v8, Landroid/util/Size;

    .line 516
    .line 517
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 518
    .line 519
    .line 520
    move-result v3

    .line 521
    invoke-virtual {v7}, Landroid/view/View;->getPaddingStart()I

    .line 522
    .line 523
    .line 524
    move-result v13

    .line 525
    sub-int/2addr v3, v13

    .line 526
    invoke-virtual {v7}, Landroid/view/View;->getPaddingEnd()I

    .line 527
    .line 528
    .line 529
    move-result v13

    .line 530
    sub-int/2addr v3, v13

    .line 531
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 532
    .line 533
    .line 534
    move-result v13

    .line 535
    invoke-virtual {v7}, Landroid/view/View;->getPaddingTop()I

    .line 536
    .line 537
    .line 538
    move-result v15

    .line 539
    sub-int/2addr v13, v15

    .line 540
    invoke-virtual {v7}, Landroid/view/View;->getPaddingBottom()I

    .line 541
    .line 542
    .line 543
    move-result v15

    .line 544
    sub-int/2addr v13, v15

    .line 545
    invoke-direct {v8, v3, v13}, Landroid/util/Size;-><init>(II)V

    .line 546
    .line 547
    .line 548
    iget-object v3, v1, Lrhw;->g:Lacjv;

    .line 549
    .line 550
    invoke-virtual {v3}, Lacjv;->M()Landroid/view/inputmethod/EditorInfo;

    .line 551
    .line 552
    .line 553
    move-result-object v3

    .line 554
    if-eqz v3, :cond_10

    .line 555
    .line 556
    iget-object v3, v3, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 557
    .line 558
    move-object/from16 v30, v3

    .line 559
    .line 560
    goto :goto_3

    .line 561
    :cond_10
    const/16 v30, 0x0

    .line 562
    .line 563
    :goto_3
    new-instance v3, Lrmm;

    .line 564
    .line 565
    const/4 v13, 0x1

    .line 566
    invoke-direct {v3, v1, v7, v0, v13}, Lrmm;-><init>(Lrhw;Landroid/view/View;Landroid/widget/TextView;I)V

    .line 567
    .line 568
    .line 569
    new-instance v15, Ldnh;

    .line 570
    .line 571
    const/16 v13, 0x14

    .line 572
    .line 573
    move/from16 v23, v2

    .line 574
    .line 575
    const/4 v2, 0x0

    .line 576
    invoke-direct {v15, v1, v7, v13, v2}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 577
    .line 578
    .line 579
    new-instance v2, Lrmh;

    .line 580
    .line 581
    const/4 v13, 0x1

    .line 582
    invoke-direct {v2, v7, v13}, Lrmh;-><init>(Ljava/lang/Object;I)V

    .line 583
    .line 584
    .line 585
    new-instance v13, Lrhv;

    .line 586
    .line 587
    move-object/from16 p0, v2

    .line 588
    .line 589
    const/4 v2, 0x0

    .line 590
    invoke-direct {v13, v1, v7, v0, v2}, Lrhv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 591
    .line 592
    .line 593
    const/16 v29, 0x0

    .line 594
    .line 595
    const/high16 v31, 0x37090000

    .line 596
    .line 597
    const/4 v1, 0x4

    .line 598
    move-object/from16 v2, v19

    .line 599
    .line 600
    const/16 v19, 0x0

    .line 601
    .line 602
    const/16 v24, 0x0

    .line 603
    .line 604
    const/16 v25, 0x0

    .line 605
    .line 606
    const/16 v26, 0x0

    .line 607
    .line 608
    const/16 v28, 0x0

    .line 609
    .line 610
    move-object/from16 v16, v10

    .line 611
    .line 612
    move-object/from16 v0, v20

    .line 613
    .line 614
    move-object/from16 v20, v9

    .line 615
    .line 616
    move-object v9, v11

    .line 617
    move/from16 v11, v17

    .line 618
    .line 619
    move-object/from16 v17, v3

    .line 620
    .line 621
    move-object/from16 v3, v21

    .line 622
    .line 623
    move-object/from16 v21, v15

    .line 624
    .line 625
    move/from16 v15, v23

    .line 626
    .line 627
    move-object/from16 v23, v13

    .line 628
    .line 629
    move-object/from16 v13, v22

    .line 630
    .line 631
    move-object/from16 v22, p0

    .line 632
    .line 633
    invoke-static/range {v0 .. v31}, Lrnr;->c(Lrnr;ILandroid/content/Context;Lqhw;Landroid/graphics/drawable/Icon;Landroid/util/Size;Landroid/graphics/PointF;Landroid/view/View;Landroid/util/Size;Landroid/graphics/drawable/Icon;Ljava/lang/String;IILjava/lang/String;FFLjava/lang/String;Lacxw;Lacxs;Lacxs;Lacxs;Lacxs;Lacxx;Lacxh;Landroid/graphics/drawable/Icon;Landroid/util/Size;Landroid/graphics/PointF;IIILjava/lang/String;I)V

    .line 634
    .line 635
    .line 636
    :cond_11
    return-void
.end method

.method public final u(Landroid/content/Context;Lrbh;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lqey;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const v3, 0x7fffffff

    .line 9
    .line 10
    .line 11
    const v4, -0x61a82

    .line 12
    .line 13
    .line 14
    invoke-direct {v1, v4, v2, v2, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0}, Lrhx;->y()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Loki;->dB()Lmrd;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    new-instance v1, Lrao;

    .line 36
    .line 37
    const/4 v2, 0x3

    .line 38
    invoke-direct {v1, p0, v2}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    sget-object v2, Lrht;->a:Lj$/time/Duration;

    .line 42
    .line 43
    invoke-static {}, Lmtq;->y()Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    const/4 v3, 0x1

    .line 48
    if-eqz v2, :cond_0

    .line 49
    .line 50
    invoke-static {}, Lppj;->j()Loyq;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    const-string v4, "spell_check_add_to_dictionary"

    .line 55
    .line 56
    invoke-virtual {v2, v4}, Loyq;->s(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    sget-object v4, Lrht;->a:Lj$/time/Duration;

    .line 60
    .line 61
    invoke-interface {v0, v4}, Lmrd;->C(Lj$/time/Duration;)Lj$/time/Duration;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    invoke-virtual {v2, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2, v3}, Loyq;->n(Z)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v3}, Loyq;->l(Z)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v2, v3}, Loyq;->m(Z)V

    .line 75
    .line 76
    .line 77
    const v0, 0x7f140d06

    .line 78
    .line 79
    .line 80
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-virtual {v2, p1}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 85
    .line 86
    .line 87
    new-instance p1, Lkrb;

    .line 88
    .line 89
    const/16 v0, 0xb

    .line 90
    .line 91
    invoke-direct {p1, v1, v0}, Lkrb;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iput-object p1, v2, Loyq;->b:Loyy;

    .line 95
    .line 96
    invoke-virtual {v2}, Loyq;->a()Loyz;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-static {p1}, Loyi;->a(Loyz;)V

    .line 101
    .line 102
    .line 103
    :cond_0
    invoke-virtual {p0}, Lrhx;->v()V

    .line 104
    .line 105
    .line 106
    iget-object p0, p0, Lrhx;->m:Lqhw;

    .line 107
    .line 108
    sget-object p1, Lrhz;->g:Lrhz;

    .line 109
    .line 110
    new-array v0, v3, [Ljava/lang/Object;

    .line 111
    .line 112
    const/4 v1, 0x0

    .line 113
    aput-object p2, v0, v1

    .line 114
    .line 115
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    return-void
.end method

.method public final v()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lpjh;->H(Loki;)Lpfg;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Lpfg;->B()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final w()V
    .locals 2

    .line 1
    iget-object v0, p0, Lrhx;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lrhx;->j:Landroid/view/View$OnLayoutChangeListener;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lrhx;->h:Landroid/view/View;

    .line 14
    .line 15
    iget-object p0, p0, Lrhx;->n:Lrhw;

    .line 16
    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0}, Lrhw;->a()V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final x(ZLjava/lang/String;Lrbh;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lqey;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v2, p1, :cond_0

    .line 9
    .line 10
    const p1, -0x61a84

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const p1, -0x61a81

    .line 15
    .line 16
    .line 17
    :goto_0
    const/4 v3, 0x0

    .line 18
    const v4, 0x7fffffff

    .line 19
    .line 20
    .line 21
    invoke-direct {v1, p1, v3, p2, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    invoke-virtual {v0, p1}, Loki;->O(Lojj;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Lrhx;->y()V

    .line 32
    .line 33
    .line 34
    sget-object p1, Lrhz;->f:Lrhz;

    .line 35
    .line 36
    new-array p2, v2, [Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    aput-object p3, p2, v0

    .line 40
    .line 41
    iget-object p0, p0, Lrhx;->m:Lqhw;

    .line 42
    .line 43
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method
