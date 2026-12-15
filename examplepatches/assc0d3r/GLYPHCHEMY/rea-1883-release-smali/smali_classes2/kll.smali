.class public final Lkll;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkkx;


# static fields
.field public static final synthetic n:I

.field private static final o:Lqey;

.field private static final p:Lqey;


# instance fields
.field public a:Lklq;

.field public b:Z

.field public c:Z

.field public d:Landroid/view/View;

.field public e:Landroid/view/View;

.field public f:Lcom/google/android/apps/inputmethod/libs/translate/TranslateLanguageBar;

.field public g:Landroid/view/View;

.field public h:Landroid/view/View;

.field public i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public k:Landroid/widget/EditText;

.field public l:Landroid/view/View;

.field public final m:Lmrd;

.field private final q:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/16 v1, -0x275f

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "source"

    .line 7
    .line 8
    const v4, 0x7fffffff

    .line 9
    .line 10
    .line 11
    invoke-direct {v0, v1, v2, v3, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lkll;->o:Lqey;

    .line 15
    .line 16
    new-instance v0, Lqey;

    .line 17
    .line 18
    const-string v3, "target"

    .line 19
    .line 20
    invoke-direct {v0, v1, v2, v3, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Lkll;->p:Lqey;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lmrd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkll;->q:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lkll;->m:Lmrd;

    .line 7
    .line 8
    invoke-static {}, Lrji;->c()Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput-boolean p1, p0, Lkll;->c:Z

    .line 13
    .line 14
    return-void
.end method

.method private final e(Landroid/view/View;Ljava/lang/String;IZ)V
    .locals 3

    .line 1
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object p0, p0, Lkll;->q:Landroid/content/Context;

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    new-array v1, v0, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p2, v1, v2

    .line 12
    .line 13
    invoke-virtual {p0, p3, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    new-instance p3, Lqgs;

    .line 18
    .line 19
    invoke-direct {p3}, Lqgs;-><init>()V

    .line 20
    .line 21
    .line 22
    const v1, 0x7f0b05e9

    .line 23
    .line 24
    .line 25
    invoke-virtual {p3, v1, p2}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 26
    .line 27
    .line 28
    const p2, 0x7f0e0801

    .line 29
    .line 30
    .line 31
    iput p2, p3, Lqgs;->h:I

    .line 32
    .line 33
    new-instance p2, Lqea;

    .line 34
    .line 35
    invoke-direct {p2}, Lqea;-><init>()V

    .line 36
    .line 37
    .line 38
    sget-object v1, Lqdz;->a:Lqdz;

    .line 39
    .line 40
    iput-object v1, p2, Lqea;->a:Lqdz;

    .line 41
    .line 42
    new-array v1, v0, [Lqey;

    .line 43
    .line 44
    if-eqz p4, :cond_0

    .line 45
    .line 46
    sget-object p4, Lkll;->o:Lqey;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    sget-object p4, Lkll;->p:Lqey;

    .line 50
    .line 51
    :goto_0
    aput-object p4, v1, v2

    .line 52
    .line 53
    invoke-virtual {p2, v1}, Lqea;->q([Lqey;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    invoke-virtual {p3, p2}, Lqgs;->v(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 61
    .line 62
    .line 63
    iput-object p0, p3, Lqgs;->b:Ljava/lang/String;

    .line 64
    .line 65
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 66
    .line 67
    iget-boolean p2, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->d:Z

    .line 68
    .line 69
    if-eq v0, p2, :cond_1

    .line 70
    .line 71
    const/4 p0, 0x0

    .line 72
    :cond_1
    iput-object p0, p3, Lqgs;->t:Ljava/lang/String;

    .line 73
    .line 74
    iput-boolean v0, p3, Lqgs;->r:Z

    .line 75
    .line 76
    invoke-virtual {p3}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 81
    .line 82
    .line 83
    :cond_2
    return-void
.end method

.method private static f(Landroid/view/View;I)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    iget-object v0, p0, Lkll;->a:Lklq;

    .line 2
    .line 3
    iget-object v0, v0, Lklq;->b:Lklo;

    .line 4
    .line 5
    invoke-interface {v0}, Lklm;->c()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lkll;->i:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 10
    .line 11
    const v2, 0x7f141209

    .line 12
    .line 13
    .line 14
    const/4 v3, 0x1

    .line 15
    invoke-direct {p0, v1, v0, v2, v3}, Lkll;->e(Landroid/view/View;Ljava/lang/String;IZ)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lkll;->a:Lklq;

    .line 19
    .line 20
    iget-object v0, v0, Lklq;->c:Lklp;

    .line 21
    .line 22
    invoke-interface {v0}, Lklm;->c()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object v1, p0, Lkll;->j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 27
    .line 28
    const v2, 0x7f14120c

    .line 29
    .line 30
    .line 31
    const/4 v4, 0x0

    .line 32
    invoke-direct {p0, v1, v0, v2, v4}, Lkll;->e(Landroid/view/View;Ljava/lang/String;IZ)V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Lkll;->d:Landroid/view/View;

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    const v1, 0x7f0b05b5

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-object v1, p0, Lkll;->d:Landroid/view/View;

    .line 47
    .line 48
    const v2, 0x7f0b05b6

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    if-nez v1, :cond_0

    .line 56
    .line 57
    move v3, v4

    .line 58
    :cond_0
    if-eqz v0, :cond_1

    .line 59
    .line 60
    iget-object p0, p0, Lkll;->f:Lcom/google/android/apps/inputmethod/libs/translate/TranslateLanguageBar;

    .line 61
    .line 62
    if-eqz p0, :cond_1

    .line 63
    .line 64
    new-instance v1, Lklk;

    .line 65
    .line 66
    invoke-direct {v1, v0, v3}, Lklk;-><init>(Landroid/view/View;Z)V

    .line 67
    .line 68
    .line 69
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateLanguageBar;->a:Lwsj;

    .line 70
    .line 71
    :cond_1
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lkll;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean v0, p0, Lkll;->c:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    move v0, v1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v0, v2

    .line 14
    :goto_0
    iget-object v3, p0, Lkll;->d:Landroid/view/View;

    .line 15
    .line 16
    if-eqz v3, :cond_4

    .line 17
    .line 18
    invoke-virtual {v3, v1}, Landroid/view/View;->setActivated(Z)V

    .line 19
    .line 20
    .line 21
    invoke-static {}, Lriw;->f()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    iget-object v1, p0, Lkll;->e:Landroid/view/View;

    .line 28
    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    invoke-virtual {v1, v2}, Landroid/view/View;->setVisibility(I)V

    .line 32
    .line 33
    .line 34
    :cond_1
    iget-object v1, p0, Lkll;->f:Lcom/google/android/apps/inputmethod/libs/translate/TranslateLanguageBar;

    .line 35
    .line 36
    if-eqz v1, :cond_2

    .line 37
    .line 38
    invoke-virtual {v1, v2}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateLanguageBar;->setVisibility(I)V

    .line 39
    .line 40
    .line 41
    :cond_2
    iget-object v1, p0, Lkll;->k:Landroid/widget/EditText;

    .line 42
    .line 43
    if-eqz v1, :cond_3

    .line 44
    .line 45
    iget-boolean v2, p0, Lkll;->b:Z

    .line 46
    .line 47
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 48
    .line 49
    .line 50
    iget-object v1, p0, Lkll;->k:Landroid/widget/EditText;

    .line 51
    .line 52
    const/4 v2, 0x5

    .line 53
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setTextAlignment(I)V

    .line 54
    .line 55
    .line 56
    :cond_3
    iget-object p0, p0, Lkll;->l:Landroid/view/View;

    .line 57
    .line 58
    if-eqz p0, :cond_4

    .line 59
    .line 60
    invoke-virtual {p0, v0}, Landroid/view/View;->setActivated(Z)V

    .line 61
    .line 62
    .line 63
    :cond_4
    return-void
.end method

.method public final c(I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkll;->d:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-boolean v0, p0, Lkll;->c:Z

    .line 6
    .line 7
    iget-object v1, p0, Lkll;->k:Landroid/widget/EditText;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const/16 v3, 0x8

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-static {v1, v2}, Lkll;->f(Landroid/view/View;I)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lkll;->g:Landroid/view/View;

    .line 18
    .line 19
    invoke-static {p0, v3}, Lkll;->f(Landroid/view/View;I)V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_0
    invoke-static {v1, v3}, Lkll;->f(Landroid/view/View;I)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lkll;->g:Landroid/view/View;

    .line 27
    .line 28
    invoke-static {v0, v2}, Lkll;->f(Landroid/view/View;I)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lkll;->g:Landroid/view/View;

    .line 32
    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    const v1, 0x7f0b29f8

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Landroid/widget/TextView;

    .line 43
    .line 44
    if-eqz v0, :cond_2

    .line 45
    .line 46
    invoke-static {}, Lrji;->c()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    iget-object p0, p0, Lkll;->q:Landroid/content/Context;

    .line 51
    .line 52
    if-eqz v1, :cond_1

    .line 53
    .line 54
    const v1, 0x7f141200

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_0

    .line 62
    :cond_1
    const v1, 0x7f141204

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    :goto_0
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 70
    .line 71
    .line 72
    :cond_2
    :goto_1
    return-void
.end method
