.class public final Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;
.super Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;
.source "PG"


# static fields
.field public static final ak:Lxhg;

.field public static final al:Lwsg;


# instance fields
.field public final am:Ljava/util/Set;

.field public final an:Ljava/util/Set;

.field public final ao:Ljava/util/Set;

.field public final ap:Ljava/util/Set;

.field public final aq:Ljava/util/Set;

.field public ar:Z

.field public as:Landroid/view/View;

.field private at:Lcom/google/android/material/appbar/AppBarLayout;

.field private final au:Lvun;

.field private final av:Lndy;

.field private final aw:Lndy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ak:Lxhg;

    .line 8
    .line 9
    const-string v0, "[,\\n]"

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->f(Ljava/lang/String;)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->al:Lwsg;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->am:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->an:Ljava/util/Set;

    .line 17
    .line 18
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 24
    .line 25
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 26
    .line 27
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ap:Ljava/util/Set;

    .line 31
    .line 32
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 33
    .line 34
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aq:Ljava/util/Set;

    .line 38
    .line 39
    new-instance v0, Lvup;

    .line 40
    .line 41
    const/4 v1, 0x1

    .line 42
    invoke-direct {v0, p0, v1}, Lvup;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;I)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->au:Lvun;

    .line 46
    .line 47
    new-instance v0, Lfdj;

    .line 48
    .line 49
    invoke-direct {v0, p0}, Lfdj;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->av:Lndy;

    .line 53
    .line 54
    new-instance v0, Lfdk;

    .line 55
    .line 56
    invoke-direct {v0, p0}, Lfdk;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;)V

    .line 57
    .line 58
    .line 59
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aw:Lndy;

    .line 60
    .line 61
    return-void
.end method

.method public static aF(Ljava/lang/String;J)Lsib;
    .locals 3

    .line 1
    sget-object v0, Lsib;->a:Lsib;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lsib;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget v2, v1, Lsib;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lsib;->b:I

    .line 22
    .line 23
    iput-object p0, v1, Lsib;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast p0, Lsib;

    .line 31
    .line 32
    const-string v1, "PROPER_NOUN"

    .line 33
    .line 34
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iget v2, p0, Lsib;->b:I

    .line 38
    .line 39
    or-int/lit8 v2, v2, 0x8

    .line 40
    .line 41
    iput v2, p0, Lsib;->b:I

    .line 42
    .line 43
    iput-object v1, p0, Lsib;->d:Ljava/lang/String;

    .line 44
    .line 45
    invoke-virtual {v0}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast p0, Lsib;

    .line 51
    .line 52
    iget v1, p0, Lsib;->b:I

    .line 53
    .line 54
    or-int/lit8 v1, v1, 0x20

    .line 55
    .line 56
    iput v1, p0, Lsib;->b:I

    .line 57
    .line 58
    iput-wide p1, p0, Lsib;->e:J

    .line 59
    .line 60
    invoke-virtual {v0}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast p0, Lsib;

    .line 66
    .line 67
    iget p1, p0, Lsib;->b:I

    .line 68
    .line 69
    or-int/lit8 p1, p1, 0x40

    .line 70
    .line 71
    iput p1, p0, Lsib;->b:I

    .line 72
    .line 73
    const-wide/16 p1, 0x1

    .line 74
    .line 75
    iput-wide p1, p0, Lsib;->f:J

    .line 76
    .line 77
    invoke-virtual {v0}, Laawz;->O()V

    .line 78
    .line 79
    .line 80
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast p0, Lsib;

    .line 83
    .line 84
    iget p1, p0, Lsib;->b:I

    .line 85
    .line 86
    or-int/lit16 p1, p1, 0x80

    .line 87
    .line 88
    iput p1, p0, Lsib;->b:I

    .line 89
    .line 90
    const/4 p1, 0x0

    .line 91
    iput-boolean p1, p0, Lsib;->g:Z

    .line 92
    .line 93
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Lsib;

    .line 98
    .line 99
    return-object p0
.end method

.method public static aH(Ljava/util/List;Ljava/util/Set;Ljava/util/Set;)V
    .locals 2

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lsib;

    .line 16
    .line 17
    iget-object v0, v0, Lsib;->c:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    invoke-interface {p2, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    :cond_0
    goto :goto_0

    .line 35
    :cond_1
    return-void
.end method

.method public static aI(Ljava/util/Set;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-interface {p0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 7
    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    invoke-interface {p0, v0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public static aL(Landroid/content/Context;Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, p1, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method private final aN()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aG()Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const v1, 0x7f140c64

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v1}, Lac;->S(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {v0, p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aL(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v1, Landroid/content/Intent;

    .line 27
    .line 28
    const-string v2, "android.intent.action.SEND"

    .line 29
    .line 30
    invoke-direct {v1, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const-string v2, "text/plain"

    .line 34
    .line 35
    invoke-virtual {v1, v2}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    const v2, 0x7f140c68

    .line 40
    .line 41
    .line 42
    invoke-virtual {p0, v2}, Lac;->S(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    const-string v3, "android.intent.extra.SUBJECT"

    .line 47
    .line 48
    invoke-virtual {v1, v3, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v0}, La;->d(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const-string v2, "android.intent.extra.TEXT"

    .line 57
    .line 58
    invoke-virtual {v1, v2, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const v1, 0x7f140c5e

    .line 63
    .line 64
    .line 65
    :try_start_0
    invoke-virtual {p0, v1}, Lac;->S(I)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-static {v0, v1}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-virtual {p0, v0}, Lac;->ax(Landroid/content/Intent;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :catch_0
    move-exception v0

    .line 78
    move-object p0, v0

    .line 79
    move-object v6, p0

    .line 80
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ak:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    const/16 v4, 0x239

    .line 87
    .line 88
    const-string v5, "VoiceCorrectionListFragment.java"

    .line 89
    .line 90
    const-string v1, "No app to export the voice correction list"

    .line 91
    .line 92
    const-string v2, "com/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment"

    .line 93
    .line 94
    const-string v3, "exportWords"

    .line 95
    .line 96
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 97
    .line 98
    .line 99
    :goto_0
    return-void
.end method

.method private final aO()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->as:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 6
    .line 7
    invoke-interface {p0}, Ljava/util/Set;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v1, p0, :cond_0

    .line 13
    .line 14
    const/16 p0, 0x8

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    invoke-virtual {v0, p0}, Landroid/view/View;->setVisibility(I)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method private static aP(Landroid/os/Bundle;Ljava/lang/String;Ljava/util/Set;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-interface {p2, p0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method


# virtual methods
.method public final J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
    .locals 2

    .line 1
    invoke-super {p0, p1, p2, p3}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    const v0, 0x7f0e080b

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {p1, v0, p2, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Landroid/widget/FrameLayout;

    .line 14
    .line 15
    new-instance p2, Landroid/widget/FrameLayout$LayoutParams;

    .line 16
    .line 17
    const/4 v0, -0x1

    .line 18
    invoke-direct {p2, v0, v0}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, p3, v1, p2}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 22
    .line 23
    .line 24
    const p2, 0x7f0b2a38

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1, p2}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    iput-object p2, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->as:Landroid/view/View;

    .line 32
    .line 33
    new-instance p3, Lga;

    .line 34
    .line 35
    const/16 v0, 0xb

    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    invoke-direct {p3, p0, v0, v1}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p2, p3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 42
    .line 43
    .line 44
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aO()V

    .line 45
    .line 46
    .line 47
    return-object p1
.end method

.method public final Y(Landroid/view/Menu;Landroid/view/MenuInflater;)V
    .locals 3

    .line 1
    invoke-interface {p1}, Landroid/view/Menu;->clear()V

    .line 2
    .line 3
    .line 4
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 5
    .line 6
    invoke-interface {p2}, Ljava/util/Set;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result p2

    .line 10
    const/4 v0, 0x2

    .line 11
    const/4 v1, 0x1

    .line 12
    const/4 v2, 0x0

    .line 13
    if-nez p2, :cond_0

    .line 14
    .line 15
    const p2, 0x7f140c58

    .line 16
    .line 17
    .line 18
    invoke-interface {p1, v2, v1, v1, p2}, Landroid/view/Menu;->add(IIII)Landroid/view/MenuItem;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    const v1, 0x7f08043c

    .line 23
    .line 24
    .line 25
    invoke-interface {p2, v1}, Landroid/view/MenuItem;->setIcon(I)Landroid/view/MenuItem;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    invoke-interface {p2, v0}, Landroid/view/MenuItem;->setShowAsAction(I)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    sget-object p2, Lndf;->t:Lomh;

    .line 34
    .line 35
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    check-cast p2, Ljava/lang/Boolean;

    .line 40
    .line 41
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 42
    .line 43
    .line 44
    move-result p2

    .line 45
    if-eqz p2, :cond_1

    .line 46
    .line 47
    const p2, 0x7f140c60

    .line 48
    .line 49
    .line 50
    invoke-interface {p1, v2, v0, v1, p2}, Landroid/view/Menu;->add(IIII)Landroid/view/MenuItem;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    invoke-interface {p2, v2}, Landroid/view/MenuItem;->setShowAsAction(I)V

    .line 55
    .line 56
    .line 57
    const/4 p2, 0x3

    .line 58
    const v1, 0x7f140c5e

    .line 59
    .line 60
    .line 61
    invoke-interface {p1, v2, p2, v0, v1}, Landroid/view/Menu;->add(IIII)Landroid/view/MenuItem;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    invoke-interface {p2, v2}, Landroid/view/MenuItem;->setShowAsAction(I)V

    .line 66
    .line 67
    .line 68
    :cond_1
    :goto_0
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-static {p0, p1}, Lslw;->w(Landroid/content/Context;Landroid/view/Menu;)V

    .line 73
    .line 74
    .line 75
    return-void
.end method

.method public final Z()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->av:Lndy;

    .line 2
    .line 3
    invoke-virtual {v0}, Lndy;->h()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aw:Lndy;

    .line 7
    .line 8
    invoke-virtual {v0}, Lndy;->h()V

    .line 9
    .line 10
    .line 11
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->Z()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final aD()I
    .locals 0

    .line 1
    const p0, 0x7f170eef

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final aE()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aK()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final aG()Ljava/util/List;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->am:Ljava/util/Set;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->an:Ljava/util/Set;

    .line 9
    .line 10
    invoke-interface {v0, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public final aJ()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lac;->D()Laf;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/app/Activity;->invalidateOptionsMenu()V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aO()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final aK()V
    .locals 9

    .line 1
    const-string v0, "voice_correction_list_words"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lcgs;->m(Ljava/lang/CharSequence;)Landroidx/preference/Preference;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroidx/preference/PreferenceCategory;

    .line 8
    .line 9
    const-string v1, "voice_correction_list_empty"

    .line 10
    .line 11
    invoke-virtual {p0, v1}, Lcgs;->m(Ljava/lang/CharSequence;)Landroidx/preference/Preference;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    if-eqz v1, :cond_2

    .line 18
    .line 19
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    if-eqz v2, :cond_2

    .line 24
    .line 25
    invoke-virtual {v0}, Landroidx/preference/PreferenceGroup;->ak()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aG()Ljava/util/List;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    const/4 v5, 0x0

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Ljava/lang/String;

    .line 48
    .line 49
    new-instance v6, Landroidx/preference/CheckBoxPreference;

    .line 50
    .line 51
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    invoke-direct {v6, v7}, Landroidx/preference/CheckBoxPreference;-><init>(Landroid/content/Context;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v7

    .line 62
    const-string v8, "voice_correction_word:"

    .line 63
    .line 64
    invoke-virtual {v8, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    invoke-virtual {v6, v7}, Landroidx/preference/Preference;->P(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    iput-boolean v5, v6, Landroidx/preference/Preference;->w:Z

    .line 72
    .line 73
    invoke-virtual {v6, v5}, Landroidx/preference/Preference;->O(Z)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v6, v4}, Landroidx/preference/Preference;->V(Ljava/lang/CharSequence;)V

    .line 77
    .line 78
    .line 79
    new-instance v5, Lfdh;

    .line 80
    .line 81
    invoke-direct {v5, p0, v4}, Lfdh;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    iput-object v5, v6, Landroidx/preference/Preference;->n:Lcgi;

    .line 85
    .line 86
    invoke-virtual {v0, v6}, Landroidx/preference/PreferenceGroup;->an(Landroidx/preference/Preference;)V

    .line 87
    .line 88
    .line 89
    iget-object v5, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 90
    .line 91
    invoke-interface {v5, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    invoke-virtual {v6, v4}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_0
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    xor-int/lit8 v3, v2, 0x1

    .line 104
    .line 105
    invoke-virtual {v0, v3}, Landroidx/preference/Preference;->W(Z)V

    .line 106
    .line 107
    .line 108
    if-eqz v2, :cond_1

    .line 109
    .line 110
    iget-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ar:Z

    .line 111
    .line 112
    if-eqz v0, :cond_1

    .line 113
    .line 114
    const/4 v5, 0x1

    .line 115
    :cond_1
    invoke-virtual {v1, v5}, Landroidx/preference/Preference;->W(Z)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aJ()V

    .line 119
    .line 120
    .line 121
    :cond_2
    return-void
.end method

.method public final aM(I)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lac;->y()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const/4 v2, 0x1

    .line 14
    new-array v2, v2, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    aput-object v1, v2, v3

    .line 18
    .line 19
    const v1, 0x7f120009

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v1, p1, v2}, Landroid/content/res/Resources;->getQuantityString(II[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {v0, p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aL(Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final ab()V
    .locals 5

    .line 1
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->ab()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 17
    .line 18
    new-instance v2, Leqe;

    .line 19
    .line 20
    const/4 v3, 0x5

    .line 21
    const/4 v4, 0x0

    .line 22
    invoke-direct {v2, p0, v0, v3, v4}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final ac(Landroid/view/View;Landroid/os/Bundle;)V
    .locals 3

    .line 1
    invoke-super {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->ac(Landroid/view/View;Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    :goto_0
    instance-of p2, p1, Landroid/view/ViewGroup;

    .line 9
    .line 10
    if-eqz p2, :cond_2

    .line 11
    .line 12
    move-object p2, p1

    .line 13
    check-cast p2, Landroid/view/ViewGroup;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    :goto_1
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getChildCount()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-ge v0, v1, :cond_1

    .line 21
    .line 22
    invoke-virtual {p2, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    instance-of v2, v1, Lcom/google/android/material/appbar/AppBarLayout;

    .line 27
    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    check-cast v1, Lcom/google/android/material/appbar/AppBarLayout;

    .line 31
    .line 32
    goto :goto_2

    .line 33
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    invoke-interface {p1}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    goto :goto_0

    .line 41
    :cond_2
    const/4 v1, 0x0

    .line 42
    :goto_2
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->at:Lcom/google/android/material/appbar/AppBarLayout;

    .line 43
    .line 44
    if-eqz v1, :cond_3

    .line 45
    .line 46
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->au:Lvun;

    .line 47
    .line 48
    invoke-virtual {v1, p0}, Lcom/google/android/material/appbar/AppBarLayout;->h(Lvuj;)V

    .line 49
    .line 50
    .line 51
    :cond_3
    return-void
.end method

.method public final at(Landroid/view/MenuItem;)Z
    .locals 2

    .line 1
    invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    if-ne p1, v0, :cond_0

    .line 7
    .line 8
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 9
    .line 10
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_3

    .line 15
    .line 16
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ap:Ljava/util/Set;

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Set;->clear()V

    .line 19
    .line 20
    .line 21
    invoke-interface {v1, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 22
    .line 23
    .line 24
    sget-object p1, Lnds;->a:Lndt;

    .line 25
    .line 26
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const-string v1, "DeleteVoiceCorrectionWords"

    .line 31
    .line 32
    invoke-interface {p1, p0, v1}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    const/4 v1, 0x2

    .line 37
    if-ne p1, v1, :cond_1

    .line 38
    .line 39
    sget-object p1, Lnds;->a:Lndt;

    .line 40
    .line 41
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    const-string v1, "ImportVoiceCorrectionWords"

    .line 46
    .line 47
    invoke-interface {p1, p0, v1}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    const/4 v1, 0x3

    .line 52
    if-ne p1, v1, :cond_2

    .line 53
    .line 54
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aN()V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    const/4 v0, 0x0

    .line 59
    :cond_3
    :goto_0
    return v0
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 7
    .line 8
    const-string v1, "voice_correction_list_selected"

    .line 9
    .line 10
    invoke-static {p1, v1, v0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aP(Landroid/os/Bundle;Ljava/lang/String;Ljava/util/Set;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ap:Ljava/util/Set;

    .line 14
    .line 15
    const-string v1, "voice_correction_list_pending_delete"

    .line 16
    .line 17
    invoke-static {p1, v1, v0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aP(Landroid/os/Bundle;Ljava/lang/String;Ljava/util/Set;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->av:Lndy;

    .line 21
    .line 22
    invoke-virtual {p1}, Lndy;->g()V

    .line 23
    .line 24
    .line 25
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aw:Lndy;

    .line 26
    .line 27
    invoke-virtual {p1}, Lndy;->g()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0}, Lac;->F()Laz;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    new-instance v0, Lfdg;

    .line 35
    .line 36
    invoke-direct {v0, p0}, Lfdg;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;)V

    .line 37
    .line 38
    .line 39
    const-string v1, "add_voice_correction_word"

    .line 40
    .line 41
    invoke-virtual {p1, v1, p0, v0}, Laz;->R(Ljava/lang/String;Lcdh;Lbe;)V

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->at:Lcom/google/android/material/appbar/AppBarLayout;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->au:Lvun;

    .line 7
    .line 8
    invoke-virtual {v0, v2}, Lcom/google/android/material/appbar/AppBarLayout;->j(Lvuj;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->at:Lcom/google/android/material/appbar/AppBarLayout;

    .line 12
    .line 13
    :cond_0
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->as:Landroid/view/View;

    .line 14
    .line 15
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->f()V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final h(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->h(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ao:Ljava/util/Set;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 9
    .line 10
    .line 11
    const-string v1, "voice_correction_list_selected"

    .line 12
    .line 13
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putStringArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 14
    .line 15
    .line 16
    new-instance v0, Ljava/util/ArrayList;

    .line 17
    .line 18
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ap:Ljava/util/Set;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 21
    .line 22
    .line 23
    const-string p0, "voice_correction_list_pending_delete"

    .line 24
    .line 25
    invoke-virtual {p1, p0, v0}, Landroid/os/Bundle;->putStringArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method
