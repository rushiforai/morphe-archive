.class public final Lnwj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final d:Lxhg;


# instance fields
.field public a:Lnwn;

.field public b:Z

.field public final c:Lmrd;

.field private final e:Landroid/content/Context;

.field private final f:Lnvw;

.field private final g:Lnvy;

.field private final h:Lntb;

.field private final i:Lnwl;

.field private final j:Lcdh;

.field private final k:Lnvl;

.field private final l:Lnvk;

.field private m:Ljava/lang/Object;

.field private final n:Ljat;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnwj;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lmrd;Lcdh;Ljat;Lnvw;Lnvy;Lnyp;Loen;Lntb;Lnwl;)V
    .locals 9

    .line 1
    move-object/from16 v7, p10

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v8, Landroid/view/ContextThemeWrapper;

    .line 7
    .line 8
    const v0, 0x7f150286

    .line 9
    .line 10
    .line 11
    invoke-direct {v8, p1, v0}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 12
    .line 13
    .line 14
    iput-object v8, p0, Lnwj;->e:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p2, p0, Lnwj;->c:Lmrd;

    .line 17
    .line 18
    new-instance v0, Lnvk;

    .line 19
    .line 20
    iget-object v1, v7, Lnwl;->i:Lnoi;

    .line 21
    .line 22
    iget-boolean v4, v7, Lnwl;->c:Z

    .line 23
    .line 24
    iget-boolean v5, v7, Lnwl;->d:Z

    .line 25
    .line 26
    iget v6, v7, Lnwl;->f:I

    .line 27
    .line 28
    move-object v2, p0

    .line 29
    move-object/from16 v3, p9

    .line 30
    .line 31
    invoke-direct/range {v0 .. v6}, Lnvk;-><init>(Lnoi;Lnwj;Lntb;ZZI)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lnwj;->l:Lnvk;

    .line 35
    .line 36
    sget-object v0, Lnwn;->a:Lnwn;

    .line 37
    .line 38
    iput-object v0, p0, Lnwj;->a:Lnwn;

    .line 39
    .line 40
    new-instance v0, Lnvl;

    .line 41
    .line 42
    iget-boolean v5, v7, Lnwl;->c:Z

    .line 43
    .line 44
    move-object/from16 v3, p7

    .line 45
    .line 46
    move-object/from16 v4, p8

    .line 47
    .line 48
    move-object v1, v8

    .line 49
    invoke-direct/range {v0 .. v5}, Lnvl;-><init>(Landroid/content/Context;Lnwj;Lnyp;Loen;Z)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lnwj;->k:Lnvl;

    .line 53
    .line 54
    iput-object p5, p0, Lnwj;->f:Lnvw;

    .line 55
    .line 56
    iput-object p3, p0, Lnwj;->j:Lcdh;

    .line 57
    .line 58
    iput-object p4, p0, Lnwj;->n:Ljat;

    .line 59
    .line 60
    iput-object p6, p0, Lnwj;->g:Lnvy;

    .line 61
    .line 62
    move-object/from16 v3, p9

    .line 63
    .line 64
    iput-object v3, p0, Lnwj;->h:Lntb;

    .line 65
    .line 66
    iput-object v7, p0, Lnwj;->i:Lnwl;

    .line 67
    .line 68
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    iget-object v0, p0, Lnwj;->k:Lnvl;

    .line 2
    .line 3
    iget-object v1, v0, Lnvl;->e:Lnyp;

    .line 4
    .line 5
    iget-object v1, v1, Lnyp;->a:Ljava/lang/Object;

    .line 6
    .line 7
    move-object v2, v1

    .line 8
    check-cast v2, Ljav;

    .line 9
    .line 10
    iget-object v2, v2, Ljav;->a:Ljava/util/Set;

    .line 11
    .line 12
    invoke-interface {v2, v0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    invoke-interface {v2}, Ljava/util/Set;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    check-cast v1, Lpgl;

    .line 22
    .line 23
    invoke-virtual {v1}, Lpgl;->j()V

    .line 24
    .line 25
    .line 26
    :cond_0
    const/4 v1, 0x0

    .line 27
    iput-object v1, v0, Lnvl;->b:Ljava/lang/String;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    iput-boolean v1, v0, Lnvl;->c:Z

    .line 31
    .line 32
    iget-object v0, p0, Lnwj;->a:Lnwn;

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    invoke-interface {v0}, Lnwn;->c()V

    .line 37
    .line 38
    .line 39
    :cond_1
    iget-object v0, p0, Lnwj;->l:Lnvk;

    .line 40
    .line 41
    sget-object v2, Lnsu;->a:Lnsu;

    .line 42
    .line 43
    iput-object v2, v0, Lnvk;->b:Lnsu;

    .line 44
    .line 45
    iget-object v0, v0, Lnvk;->c:Lnvj;

    .line 46
    .line 47
    invoke-virtual {v0}, Lnvj;->c()V

    .line 48
    .line 49
    .line 50
    iput-boolean v1, p0, Lnwj;->b:Z

    .line 51
    .line 52
    return-void
.end method

.method public final b(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lnwj;->g:Lnvy;

    .line 2
    .line 3
    new-instance v1, Ljao;

    .line 4
    .line 5
    check-cast v0, Ljba;

    .line 6
    .line 7
    iget-object v2, v0, Ljba;->n:Landroid/content/Context;

    .line 8
    .line 9
    iget-object v3, v0, Ljba;->p:Lqhw;

    .line 10
    .line 11
    iget-object v4, v0, Ljba;->h:Lizp;

    .line 12
    .line 13
    invoke-direct {v1, v2, v3, v4}, Ljao;-><init>(Landroid/content/Context;Lqhw;Lntb;)V

    .line 14
    .line 15
    .line 16
    invoke-static {}, Ljaj;->a()Ljag;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    invoke-static {v2, v3, v5, v1, v4}, Ljai;->c(Landroid/content/Context;Lqhw;Ljag;Ljao;Lntb;)Lnvt;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    iput-object v1, v0, Ljba;->q:Lnvt;

    .line 25
    .line 26
    iget-object v1, v0, Ljba;->q:Lnvt;

    .line 27
    .line 28
    invoke-interface {v1}, Lnvt;->d()V

    .line 29
    .line 30
    .line 31
    iget-object v0, v0, Ljba;->j:Lizz;

    .line 32
    .line 33
    invoke-virtual {v0}, Lizz;->d()V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Lnwj;->m:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-virtual {p0}, Lnwj;->g()V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lnwj;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lnwj;->g:Lnvy;

    .line 6
    .line 7
    check-cast v0, Ljba;

    .line 8
    .line 9
    iget-object v1, v0, Ljba;->q:Lnvt;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v1}, Lnvt;->e()V

    .line 14
    .line 15
    .line 16
    :cond_0
    const/4 v1, 0x0

    .line 17
    iput-object v1, v0, Ljba;->q:Lnvt;

    .line 18
    .line 19
    iget-object v0, v0, Ljba;->j:Lizz;

    .line 20
    .line 21
    invoke-virtual {v0}, Lizz;->e()V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lnwj;->m:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-virtual {p0}, Lnwj;->a()V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lnwj;->m:Ljava/lang/Object;

    .line 3
    .line 4
    return-void
.end method

.method public final d(Lqhw;Landroid/view/ViewGroup;Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;)V
    .locals 12

    .line 1
    iget-object v8, p0, Lnwj;->f:Lnvw;

    .line 2
    .line 3
    iget-object v9, p0, Lnwj;->g:Lnvy;

    .line 4
    .line 5
    iget-object v4, p0, Lnwj;->n:Ljat;

    .line 6
    .line 7
    iget-object v10, p0, Lnwj;->h:Lntb;

    .line 8
    .line 9
    new-instance v0, Lnwo;

    .line 10
    .line 11
    iget-object v1, p0, Lnwj;->e:Landroid/content/Context;

    .line 12
    .line 13
    iget-object v5, p0, Lnwj;->j:Lcdh;

    .line 14
    .line 15
    iget-object v11, p0, Lnwj;->i:Lnwl;

    .line 16
    .line 17
    move-object v3, p0

    .line 18
    move-object v2, p1

    .line 19
    move-object v6, p2

    .line 20
    move-object v7, p3

    .line 21
    invoke-direct/range {v0 .. v11}, Lnwo;-><init>(Landroid/content/Context;Lqhw;Lnwj;Ljat;Lcdh;Landroid/view/ViewGroup;Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;Lnvw;Lnvy;Lntb;Lnwl;)V

    .line 22
    .line 23
    .line 24
    iget-object p0, v0, Lnwo;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 25
    .line 26
    iget-object p1, v0, Lnwo;->o:Lreh;

    .line 27
    .line 28
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, v0, Lnwo;->m:Lnvu;

    .line 32
    .line 33
    invoke-virtual {p1}, Lnvu;->d()Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    iget-object p2, v0, Lnwo;->j:Landroid/widget/ImageView;

    .line 38
    .line 39
    const/4 p3, 0x2

    .line 40
    const/16 v1, 0x8

    .line 41
    .line 42
    if-nez p1, :cond_0

    .line 43
    .line 44
    invoke-virtual {p2, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 45
    .line 46
    .line 47
    iget-object p1, v0, Lnwo;->g:Landroid/view/View;

    .line 48
    .line 49
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    const p1, 0x7f0804d4

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2, p1}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 57
    .line 58
    .line 59
    iget-object p1, v0, Lnwo;->g:Landroid/view/View;

    .line 60
    .line 61
    iget-object p2, v0, Lnwo;->d:Landroid/content/Context;

    .line 62
    .line 63
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    const v2, 0x7f140857

    .line 68
    .line 69
    .line 70
    invoke-virtual {p2, v2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    invoke-virtual {p1, p2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 75
    .line 76
    .line 77
    new-instance p2, Lokr;

    .line 78
    .line 79
    new-instance v2, Lkhb;

    .line 80
    .line 81
    const/16 v4, 0x13

    .line 82
    .line 83
    invoke-direct {v2, v0, v4}, Lkhb;-><init>(Ljava/lang/Object;I)V

    .line 84
    .line 85
    .line 86
    invoke-direct {p2, v2, p3}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 90
    .line 91
    .line 92
    :goto_0
    iget-object p1, v0, Lnwo;->i:Landroid/view/ViewGroup;

    .line 93
    .line 94
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 95
    .line 96
    .line 97
    iget-object p1, v0, Lnwo;->k:Landroid/widget/ViewSwitcher;

    .line 98
    .line 99
    const/4 p2, 0x0

    .line 100
    invoke-virtual {p1, p2}, Landroid/widget/ViewSwitcher;->setVisibility(I)V

    .line 101
    .line 102
    .line 103
    const/4 p1, 0x4

    .line 104
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 105
    .line 106
    .line 107
    iget-object p0, v0, Lnwo;->h:Landroid/widget/TextView;

    .line 108
    .line 109
    new-instance p1, Lokr;

    .line 110
    .line 111
    new-instance p2, Lkhb;

    .line 112
    .line 113
    const/16 v1, 0x14

    .line 114
    .line 115
    invoke-direct {p2, v0, v1}, Lkhb;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-direct {p1, p2, p3}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 122
    .line 123
    .line 124
    iget-object p1, v0, Lnwo;->d:Landroid/content/Context;

    .line 125
    .line 126
    const p2, 0x7f140509

    .line 127
    .line 128
    .line 129
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 134
    .line 135
    .line 136
    iget-object p0, v0, Lnwo;->l:Landroid/widget/ImageView;

    .line 137
    .line 138
    const/high16 p1, -0x3d380000    # -100.0f

    .line 139
    .line 140
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setZ(F)V

    .line 141
    .line 142
    .line 143
    iput-object v0, v3, Lnwj;->a:Lnwn;

    .line 144
    .line 145
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnwj;->a:Lnwn;

    .line 2
    .line 3
    invoke-interface {v0}, Lnwn;->close()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lnwn;->a:Lnwn;

    .line 7
    .line 8
    iput-object v0, p0, Lnwj;->a:Lnwn;

    .line 9
    .line 10
    return-void
.end method

.method public final f(Lnsu;Z)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lnwj;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lnwj;->d:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0xcf

    .line 14
    .line 15
    const-string p2, "ContentSuggestionController.java"

    .line 16
    .line 17
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionController"

    .line 18
    .line 19
    const-string v1, "onQueriesDispatched"

    .line 20
    .line 21
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "Received onQueriesDispatched callback when not active."

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v0, p0, Lnwj;->n:Ljat;

    .line 34
    .line 35
    iget-object v1, v0, Ljat;->a:Lqhw;

    .line 36
    .line 37
    sget-object v2, Lgyr;->E:Lgyr;

    .line 38
    .line 39
    invoke-interface {v1, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    iput-object v1, v0, Ljat;->c:Lqib;

    .line 44
    .line 45
    iget v1, v0, Ljat;->e:I

    .line 46
    .line 47
    const/4 v2, 0x1

    .line 48
    add-int/2addr v1, v2

    .line 49
    iput v1, v0, Ljat;->e:I

    .line 50
    .line 51
    iget-object v0, p0, Lnwj;->a:Lnwn;

    .line 52
    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    invoke-interface {v0, p1}, Lnwn;->d(Lnsu;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    iget-object v0, p0, Lnwj;->l:Lnvk;

    .line 59
    .line 60
    iget-object p0, p0, Lnwj;->j:Lcdh;

    .line 61
    .line 62
    iget-object v1, v0, Lnvk;->b:Lnsu;

    .line 63
    .line 64
    invoke-virtual {p1, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_2

    .line 69
    .line 70
    if-eqz p2, :cond_3

    .line 71
    .line 72
    :cond_2
    iput-object p1, v0, Lnvk;->b:Lnsu;

    .line 73
    .line 74
    iget-object p2, v0, Lnvk;->c:Lnvj;

    .line 75
    .line 76
    invoke-virtual {p2}, Lnvj;->c()V

    .line 77
    .line 78
    .line 79
    iget-object v1, v0, Lnvk;->d:Lnwj;

    .line 80
    .line 81
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    new-instance v3, Lnme;

    .line 85
    .line 86
    const/16 v4, 0x8

    .line 87
    .line 88
    invoke-direct {v3, v1, v4}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p2, p1, v3}, Lnvj;->a(Lnsu;Ljava/lang/Runnable;)Lorm;

    .line 92
    .line 93
    .line 94
    move-result-object p2

    .line 95
    new-instance v3, Lorv;

    .line 96
    .line 97
    invoke-direct {v3}, Lorv;-><init>()V

    .line 98
    .line 99
    .line 100
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    new-instance v4, Lmap;

    .line 104
    .line 105
    const/16 v5, 0xa

    .line 106
    .line 107
    invoke-direct {v4, v1, v5}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v3, v4}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 111
    .line 112
    .line 113
    new-instance v1, Lnwe;

    .line 114
    .line 115
    invoke-direct {v1, v0, p1, v2}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v3, v1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 119
    .line 120
    .line 121
    iput-object p0, v3, Lorv;->b:Lcdh;

    .line 122
    .line 123
    sget-object p0, Lcdb;->c:Lcdb;

    .line 124
    .line 125
    iput-object p0, v3, Lorv;->c:Lcdb;

    .line 126
    .line 127
    sget-object p0, Lnqi;->b:Lnqi;

    .line 128
    .line 129
    iput-object p0, v3, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 130
    .line 131
    invoke-virtual {v3}, Lorv;->a()Lorh;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-virtual {p2, p0}, Lorm;->E(Lorh;)V

    .line 136
    .line 137
    .line 138
    :cond_3
    :goto_0
    return-void
.end method

.method public final g()V
    .locals 6

    .line 1
    iget-object v0, p0, Lnwj;->a:Lnwn;

    .line 2
    .line 3
    iget-object v1, p0, Lnwj;->m:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Lnwn;->b(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lnwj;->k:Lnvl;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    iput-boolean v1, v0, Lnvl;->c:Z

    .line 12
    .line 13
    iget-object v2, v0, Lnvl;->e:Lnyp;

    .line 14
    .line 15
    iget-object v3, v2, Lnyp;->a:Ljava/lang/Object;

    .line 16
    .line 17
    move-object v4, v3

    .line 18
    check-cast v4, Ljav;

    .line 19
    .line 20
    iget-object v4, v4, Ljav;->a:Ljava/util/Set;

    .line 21
    .line 22
    invoke-interface {v4}, Ljava/util/Set;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    invoke-interface {v4, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    if-eqz v5, :cond_0

    .line 30
    .line 31
    iget-object v4, v2, Lnyp;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v3, Lpgl;

    .line 34
    .line 35
    invoke-virtual {v3, v4}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-object v2, v2, Lnyp;->b:Ljava/lang/Object;

    .line 39
    .line 40
    new-instance v3, Liup;

    .line 41
    .line 42
    const/16 v4, 0x8

    .line 43
    .line 44
    invoke-direct {v3, v0, v4}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 48
    .line 49
    .line 50
    iput-boolean v1, p0, Lnwj;->b:Z

    .line 51
    .line 52
    return-void
.end method
