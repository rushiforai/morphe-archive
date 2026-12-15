.class public final Lkhk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkgh;
.implements Lkgj;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lkgi;

.field public final d:Lqhw;

.field public final e:Z

.field public f:Landroid/support/v7/widget/RecyclerView;

.field public final g:Lkht;

.field public h:I

.field public final i:Ljava/util/Set;

.field public j:I

.field public k:Z

.field public l:Z

.field public m:Z

.field public n:Ljava/io/File;

.field public o:Lycb;

.field public p:Ljava/lang/String;

.field public q:Z

.field public r:Lkhj;

.field public final s:Lkgk;

.field public final t:Lnyp;

.field private final u:Lkgx;

.field private final v:Ljava/util/Set;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragmentPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkhk;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/app/Activity;Lkgk;Lkgi;Lnyp;Lqhw;Lkgx;Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lkhk;->h:I

    .line 6
    .line 7
    new-instance v1, Ljava/util/HashSet;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lkhk;->v:Ljava/util/Set;

    .line 13
    .line 14
    new-instance v1, Ljava/util/HashSet;

    .line 15
    .line 16
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lkhk;->i:Ljava/util/Set;

    .line 20
    .line 21
    iput v0, p0, Lkhk;->j:I

    .line 22
    .line 23
    iput-object p1, p0, Lkhk;->b:Landroid/content/Context;

    .line 24
    .line 25
    iput-object p2, p0, Lkhk;->s:Lkgk;

    .line 26
    .line 27
    iput-object p3, p0, Lkhk;->c:Lkgi;

    .line 28
    .line 29
    iput-object p4, p0, Lkhk;->t:Lnyp;

    .line 30
    .line 31
    iput-object p5, p0, Lkhk;->d:Lqhw;

    .line 32
    .line 33
    iput-object p6, p0, Lkhk;->u:Lkgx;

    .line 34
    .line 35
    invoke-virtual {p1}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    const/4 p3, 0x0

    .line 40
    if-eqz p2, :cond_1

    .line 41
    .line 42
    const-string p4, "ARGUMENT_EXIT_ON_APPLY"

    .line 43
    .line 44
    invoke-virtual {p2, p4, p3}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 45
    .line 46
    .line 47
    move-result p4

    .line 48
    iput-boolean p4, p0, Lkhk;->e:Z

    .line 49
    .line 50
    const-string p4, "arg_show_theme_details"

    .line 51
    .line 52
    invoke-virtual {p2, p4, p3}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    if-eqz p2, :cond_0

    .line 57
    .line 58
    if-nez p7, :cond_0

    .line 59
    .line 60
    const/4 p3, 0x1

    .line 61
    :cond_0
    iput-boolean p3, p0, Lkhk;->q:Z

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iput-boolean p3, p0, Lkhk;->e:Z

    .line 65
    .line 66
    iput-boolean p3, p0, Lkhk;->q:Z

    .line 67
    .line 68
    :goto_0
    new-instance p2, Lkgw;

    .line 69
    .line 70
    invoke-direct {p2, p1}, Lkgw;-><init>(Landroid/content/Context;)V

    .line 71
    .line 72
    .line 73
    iput-object p2, p0, Lkhk;->g:Lkht;

    .line 74
    .line 75
    if-eqz p7, :cond_2

    .line 76
    .line 77
    const-string p2, "SAVED_LAST_CLICKED_SECTION_POSITION"

    .line 78
    .line 79
    invoke-virtual {p7, p2, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 80
    .line 81
    .line 82
    move-result p2

    .line 83
    iput p2, p0, Lkhk;->j:I

    .line 84
    .line 85
    const-string p2, "SAVED_NEWLY_BUILT_USER_THEME_FILE_NAME"

    .line 86
    .line 87
    invoke-virtual {p7, p2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    if-eqz p2, :cond_2

    .line 92
    .line 93
    new-instance p3, Ljava/io/File;

    .line 94
    .line 95
    invoke-virtual {p1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-direct {p3, p1, p2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    iput-object p3, p0, Lkhk;->n:Ljava/io/File;

    .line 103
    .line 104
    :cond_2
    return-void
.end method

.method public static e([Ljava/io/File;Ljava/util/Comparator;)Ljava/util/List;
    .locals 1

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 8
    .line 9
    .line 10
    invoke-static {v0, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public static i(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-static {p0}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lrrp;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {p0, v0}, Lrsp;->i(Landroid/content/Context;Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const v0, 0x7f1409ff

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lcgm;->v(I)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public static bridge synthetic p(Lkhk;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lkhk;->r:Lkhj;

    .line 3
    .line 4
    return-void
.end method

.method private final q(Ljava/lang/String;I)Ljava/lang/String;
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    add-int/2addr p2, v0

    .line 3
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    const/4 v1, 0x2

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    aput-object p2, v1, v0

    .line 14
    .line 15
    iget-object p0, p0, Lkhk;->b:Landroid/content/Context;

    .line 16
    .line 17
    const p1, 0x7f1411c7

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method private final r(Ljava/lang/String;ILkih;Ljava/lang/Runnable;)V
    .locals 8

    .line 1
    invoke-virtual {p3}, Lkih;->q()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Lkhh;->a(Z)F

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Lkhk;->b:Landroid/content/Context;

    .line 10
    .line 11
    invoke-virtual {p3}, Lkih;->j()Lrrp;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {p3, v1}, Lkih;->a(Landroid/content/Context;)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    invoke-static {v1, v2, v3, v0}, Lkhh;->b(Landroid/content/Context;Lrrp;IF)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    new-instance v3, Lkhj;

    .line 24
    .line 25
    invoke-direct {v3, v0, p4}, Lkhj;-><init>(Lycb;Ljava/lang/Runnable;)V

    .line 26
    .line 27
    .line 28
    iput-object v3, p0, Lkhk;->r:Lkhj;

    .line 29
    .line 30
    new-instance v1, Liuq;

    .line 31
    .line 32
    const/4 v7, 0x3

    .line 33
    move-object v2, p0

    .line 34
    move-object v4, p1

    .line 35
    move v5, p2

    .line 36
    move-object v6, p3

    .line 37
    invoke-direct/range {v1 .. v7}, Liuq;-><init>(Lkhk;Lkhj;Ljava/lang/String;ILkih;I)V

    .line 38
    .line 39
    .line 40
    sget-object p0, Lnqi;->a:Lnqi;

    .line 41
    .line 42
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method


# virtual methods
.method public final a(Lrwy;)V
    .locals 8

    .line 1
    iget-object p1, p1, Lrwy;->b:Laaxu;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lrww;

    .line 18
    .line 19
    iget-object v1, p0, Lkhk;->v:Ljava/util/Set;

    .line 20
    .line 21
    iget-object v2, v0, Lrww;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    new-instance v1, Ljava/util/ArrayList;

    .line 30
    .line 31
    iget-object v2, v0, Lrww;->d:Laaxu;

    .line 32
    .line 33
    invoke-interface {v2}, Laaxu;->size()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 38
    .line 39
    .line 40
    iget-object v2, v0, Lrww;->d:Laaxu;

    .line 41
    .line 42
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    if-eqz v3, :cond_0

    .line 51
    .line 52
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    check-cast v3, Lrwx;

    .line 57
    .line 58
    iget-object v4, v0, Lrww;->c:Ljava/lang/String;

    .line 59
    .line 60
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    invoke-direct {p0, v4, v5}, Lkhk;->q(Ljava/lang/String;I)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    new-instance v5, Lkhq;

    .line 69
    .line 70
    iget-object v6, v3, Lrwx;->c:Ljava/lang/String;

    .line 71
    .line 72
    iget-object v7, v3, Lrwx;->d:Ljava/lang/String;

    .line 73
    .line 74
    iget-object v3, v3, Lrwx;->b:Ljava/lang/String;

    .line 75
    .line 76
    invoke-direct {v5, v4, v6, v7, v3}, Lkhq;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_0
    new-instance v2, Lkhs;

    .line 84
    .line 85
    const/4 v3, 0x5

    .line 86
    invoke-direct {v2, v3, v1, p0}, Lkhs;-><init>(ILjava/util/List;Lkhk;)V

    .line 87
    .line 88
    .line 89
    iget-object v1, p0, Lkhk;->b:Landroid/content/Context;

    .line 90
    .line 91
    invoke-virtual {v2, v1}, Lkhs;->G(Landroid/content/Context;)V

    .line 92
    .line 93
    .line 94
    iget-object v1, p0, Lkhk;->g:Lkht;

    .line 95
    .line 96
    iget-object v0, v0, Lrww;->c:Ljava/lang/String;

    .line 97
    .line 98
    invoke-virtual {v1, v0, v2, p0}, Lkht;->B(Ljava/lang/String;Lkhs;Lkhk;)V

    .line 99
    .line 100
    .line 101
    :cond_1
    goto :goto_0

    .line 102
    :cond_2
    return-void
.end method

.method public final b(Ljava/lang/String;)V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lkhk;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lkhk;->d:Lqhw;

    .line 6
    .line 7
    sget-object v1, Lrvs;->l:Lrvs;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    new-array v3, v2, [Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 13
    .line 14
    const/4 v5, 0x0

    .line 15
    aput-object v4, v3, v5

    .line 16
    .line 17
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lkhk;->i:Ljava/util/Set;

    .line 21
    .line 22
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lkhk;->b:Landroid/content/Context;

    .line 26
    .line 27
    invoke-static {p1}, Lkgk;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-static {v0, p1}, Lkih;->d(Landroid/content/Context;Ljava/lang/String;)Lkih;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    iget-object v1, p0, Lkhk;->g:Lkht;

    .line 36
    .line 37
    invoke-virtual {v1}, Lkht;->A()Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-eqz v3, :cond_2

    .line 50
    .line 51
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    check-cast v3, Lkhs;

    .line 56
    .line 57
    move v4, v5

    .line 58
    :goto_1
    invoke-virtual {v3}, Lkhs;->z()I

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-ge v4, v6, :cond_1

    .line 63
    .line 64
    invoke-virtual {v3, v4}, Lkhs;->B(I)Lkhm;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    invoke-interface {v6, p1}, Lkhm;->e(Lkih;)Z

    .line 69
    .line 70
    .line 71
    move-result v6

    .line 72
    if-eqz v6, :cond_0

    .line 73
    .line 74
    sget-object v6, Lkhn;->c:Lkhn;

    .line 75
    .line 76
    invoke-virtual {v3, v4, v6}, Lkhs;->E(ILkhn;)V

    .line 77
    .line 78
    .line 79
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_1
    goto :goto_0

    .line 83
    :cond_2
    iget-object p0, p0, Lkhk;->t:Lnyp;

    .line 84
    .line 85
    const p1, 0x7f14115b

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p0, Landroid/content/Context;

    .line 95
    .line 96
    invoke-static {p0, v5, p1, v2}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 97
    .line 98
    .line 99
    :cond_3
    return-void
.end method

.method public final c(Ljava/lang/String;Ljava/io/File;)V
    .locals 11

    .line 1
    iget-boolean v0, p0, Lkhk;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    iget-object v0, p0, Lkhk;->d:Lqhw;

    .line 6
    .line 7
    sget-object v1, Lrvs;->l:Lrvs;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    new-array v2, v2, [Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 13
    .line 14
    const/4 v4, 0x0

    .line 15
    aput-object v3, v2, v4

    .line 16
    .line 17
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lkhk;->i:Ljava/util/Set;

    .line 21
    .line 22
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    iget-object p1, p0, Lkhk;->b:Landroid/content/Context;

    .line 26
    .line 27
    invoke-virtual {p2}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-static {p1, p2}, Lkih;->d(Landroid/content/Context;Ljava/lang/String;)Lkih;

    .line 32
    .line 33
    .line 34
    move-result-object v8

    .line 35
    iget-object p1, p0, Lkhk;->g:Lkht;

    .line 36
    .line 37
    invoke-virtual {p1}, Lkht;->A()Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const/4 p2, 0x0

    .line 46
    const/4 v0, -0x1

    .line 47
    move-object v6, p2

    .line 48
    move-object v9, v6

    .line 49
    move v10, v0

    .line 50
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 51
    .line 52
    .line 53
    move-result p2

    .line 54
    if-eqz p2, :cond_2

    .line 55
    .line 56
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    check-cast p2, Lkhs;

    .line 61
    .line 62
    move v0, v4

    .line 63
    :goto_1
    invoke-virtual {p2}, Lkhs;->z()I

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-ge v0, v1, :cond_1

    .line 68
    .line 69
    invoke-virtual {p2, v0}, Lkhs;->B(I)Lkhm;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    invoke-interface {v1, v8}, Lkhm;->e(Lkih;)Z

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-eqz v1, :cond_0

    .line 78
    .line 79
    invoke-virtual {p2, v0}, Lkhs;->B(I)Lkhm;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    invoke-interface {v1}, Lkhm;->b()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    sget-object v1, Lkhn;->a:Lkhn;

    .line 88
    .line 89
    invoke-virtual {p2, v0, v1}, Lkhs;->E(ILkhn;)V

    .line 90
    .line 91
    .line 92
    move-object v9, p2

    .line 93
    move v10, v0

    .line 94
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_1
    goto :goto_0

    .line 98
    :cond_2
    if-eqz v6, :cond_3

    .line 99
    .line 100
    if-eqz v9, :cond_3

    .line 101
    .line 102
    const/4 v7, 0x5

    .line 103
    move-object v5, p0

    .line 104
    invoke-virtual/range {v5 .. v10}, Lkhk;->f(Ljava/lang/String;ILkih;Lkhs;I)V

    .line 105
    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_3
    sget-object p0, Lkhk;->a:Lxhg;

    .line 109
    .line 110
    sget-object p1, Lood;->a:Lood;

    .line 111
    .line 112
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    const/16 p1, 0x191

    .line 117
    .line 118
    const-string p2, "ThemeListingFragmentPeer.java"

    .line 119
    .line 120
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragmentPeer"

    .line 121
    .line 122
    const-string v1, "onThemePackageDownloaded"

    .line 123
    .line 124
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Lxhd;

    .line 129
    .line 130
    const-string p1, "Title or target adapter is null."

    .line 131
    .line 132
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    :cond_4
    :goto_2
    return-void
.end method

.method public final d()Lkhs;
    .locals 11

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lkhk;->b:Landroid/content/Context;

    .line 7
    .line 8
    new-instance v2, Lkhp;

    .line 9
    .line 10
    const v3, 0x7f1411d9

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-direct {v2, v3}, Lkhp;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    new-instance v2, Lazo;

    .line 24
    .line 25
    invoke-direct {v2}, Lazo;-><init>()V

    .line 26
    .line 27
    .line 28
    const/4 v3, 0x1

    .line 29
    invoke-static {v1, v3}, Lkib;->a(Landroid/content/Context;Z)Ljava/util/List;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v4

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
    check-cast v4, Lkih;

    .line 48
    .line 49
    const v5, 0x7f1411ca

    .line 50
    .line 51
    .line 52
    invoke-virtual {v1, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    add-int/lit8 v6, v6, -0x1

    .line 61
    .line 62
    invoke-direct {p0, v5, v6}, Lkhk;->q(Ljava/lang/String;I)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v6

    .line 70
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v6

    .line 74
    invoke-interface {v2, v4, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    new-instance v6, Lkho;

    .line 78
    .line 79
    invoke-direct {v6, v5, v4}, Lkho;-><init>(Ljava/lang/String;Lkih;)V

    .line 80
    .line 81
    .line 82
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_0
    new-instance v3, Ljava/util/ArrayList;

    .line 87
    .line 88
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 89
    .line 90
    .line 91
    invoke-static {v1}, Lrvo;->a(Landroid/content/Context;)[Ljava/io/File;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    invoke-static {}, Ljava/util/Collections;->reverseOrder()Ljava/util/Comparator;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    invoke-static {v4, v5}, Lkhk;->e([Ljava/io/File;Ljava/util/Comparator;)Ljava/util/List;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 108
    .line 109
    .line 110
    move-result v5

    .line 111
    if-eqz v5, :cond_4

    .line 112
    .line 113
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    check-cast v5, Ljava/io/File;

    .line 118
    .line 119
    iget-object v6, p0, Lkhk;->n:Ljava/io/File;

    .line 120
    .line 121
    if-eqz v6, :cond_1

    .line 122
    .line 123
    invoke-virtual {v6}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v6

    .line 127
    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v7

    .line 131
    invoke-static {v6, v7}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v6

    .line 135
    if-nez v6, :cond_3

    .line 136
    .line 137
    :cond_1
    invoke-static {v1, v5}, Lrsu;->e(Landroid/content/Context;Ljava/io/File;)Lrsu;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    if-nez v6, :cond_2

    .line 142
    .line 143
    sget-object v6, Lkhk;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v6

    .line 149
    check-cast v6, Lxhd;

    .line 150
    .line 151
    const/16 v7, 0x352

    .line 152
    .line 153
    const-string v8, "ThemeListingFragmentPeer.java"

    .line 154
    .line 155
    const-string v9, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragmentPeer"

    .line 156
    .line 157
    const-string v10, "getUserThemeItems"

    .line 158
    .line 159
    invoke-interface {v6, v9, v10, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v6

    .line 163
    check-cast v6, Lxhd;

    .line 164
    .line 165
    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v5

    .line 169
    const-string v7, "Failed to load zip theme package: %s"

    .line 170
    .line 171
    invoke-interface {v6, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    goto :goto_2

    .line 175
    :cond_2
    iget-object v6, v6, Lrsu;->a:Lrxd;

    .line 176
    .line 177
    invoke-static {v1, v6}, Lpjh;->by(Landroid/content/Context;Lrxd;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    invoke-static {v1, v5}, Lkih;->d(Landroid/content/Context;Ljava/lang/String;)Lkih;

    .line 186
    .line 187
    .line 188
    move-result-object v5

    .line 189
    new-instance v7, Lkho;

    .line 190
    .line 191
    invoke-direct {v7, v6, v5}, Lkho;-><init>(Ljava/lang/String;Lkih;)V

    .line 192
    .line 193
    .line 194
    invoke-interface {v3, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 195
    .line 196
    .line 197
    :cond_3
    :goto_2
    goto :goto_1

    .line 198
    :cond_4
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 203
    .line 204
    .line 205
    move-result v3

    .line 206
    if-eqz v3, :cond_6

    .line 207
    .line 208
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v3

    .line 212
    check-cast v3, Lkho;

    .line 213
    .line 214
    iget-object v4, v3, Lkho;->b:Lkih;

    .line 215
    .line 216
    invoke-interface {v2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v4

    .line 220
    check-cast v4, Ljava/lang/Integer;

    .line 221
    .line 222
    if-eqz v4, :cond_5

    .line 223
    .line 224
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 225
    .line 226
    .line 227
    move-result v4

    .line 228
    invoke-interface {v0, v4, v3}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    goto :goto_4

    .line 232
    :cond_5
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    :goto_4
    goto :goto_3

    .line 236
    :cond_6
    new-instance v1, Lkhs;

    .line 237
    .line 238
    const/4 v2, 0x6

    .line 239
    invoke-direct {v1, v2, v0, p0}, Lkhs;-><init>(ILjava/util/List;Lkhk;)V

    .line 240
    .line 241
    .line 242
    return-object v1
.end method

.method public final f(Ljava/lang/String;ILkih;Lkhs;I)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lkhk;->l:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-virtual {p0, v0}, Lkhk;->h(Z)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p4, p5}, Lkhs;->C(I)Lkhn;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sget-object v1, Lkhn;->d:Lkhn;

    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p4, p5}, Lkhs;->C(I)Lkhn;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {p4, p5, v1}, Lkhs;->E(ILkhn;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    sget-object v0, Lkhn;->a:Lkhn;

    .line 26
    .line 27
    :goto_0
    new-instance v1, Lmp;

    .line 28
    .line 29
    const/16 v2, 0x10

    .line 30
    .line 31
    invoke-direct {v1, p4, p5, v0, v2}, Lmp;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-direct {p0, p1, p2, p3, v1}, Lkhk;->r(Ljava/lang/String;ILkih;Ljava/lang/Runnable;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method public final g(Ljava/lang/String;ILkih;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lkhk;->l:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-virtual {p0, v0}, Lkhk;->h(Z)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-direct {p0, p1, p2, p3, v0}, Lkhk;->r(Ljava/lang/String;ILkih;Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final h(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkhk;->r:Lkhj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-object v1, p0, Lkhk;->r:Lkhj;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object p0, v0, Lkhj;->a:Lycb;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-interface {p0, v1}, Lycb;->cancel(Z)Z

    .line 12
    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lkhj;->a()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final j(Landroid/content/Intent;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lkhk;->d:Lqhw;

    .line 2
    .line 3
    sget-object v1, Lrvs;->f:Lrvs;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    new-array v2, v2, [Ljava/lang/Object;

    .line 7
    .line 8
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "intent_extra_key_new_theme_file_name"

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const-string v2, "handleThemeBuilderResult"

    .line 22
    .line 23
    const-string v3, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragmentPeer"

    .line 24
    .line 25
    const-string v4, "ThemeListingFragmentPeer.java"

    .line 26
    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    sget-object p0, Lkhk;->a:Lxhg;

    .line 30
    .line 31
    sget-object p1, Lood;->a:Lood;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const/16 p1, 0x109

    .line 38
    .line 39
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const-string p1, "ThemeBuilderActivity should set result data for key: %s"

    .line 46
    .line 47
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v0, p0, Lkhk;->b:Landroid/content/Context;

    .line 52
    .line 53
    new-instance v1, Ljava/io/File;

    .line 54
    .line 55
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    invoke-direct {v1, v5, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-static {v0, v1}, Lrsu;->e(Landroid/content/Context;Ljava/io/File;)Lrsu;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    if-nez v5, :cond_1

    .line 67
    .line 68
    sget-object p0, Lkhk;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lxhd;

    .line 75
    .line 76
    const/16 v0, 0x111

    .line 77
    .line 78
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const-string v0, "Failed to load newly created zip theme package: %s"

    .line 85
    .line 86
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_1
    iget-object v2, v5, Lrsu;->a:Lrxd;

    .line 91
    .line 92
    invoke-static {v0, v2}, Lpjh;->by(Landroid/content/Context;Lrxd;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    invoke-static {v0, p1}, Lkih;->d(Landroid/content/Context;Ljava/lang/String;)Lkih;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    iput-object v1, p0, Lkhk;->n:Ljava/io/File;

    .line 101
    .line 102
    const/4 v0, 0x6

    .line 103
    invoke-virtual {p0, v2, v0, p1}, Lkhk;->g(Ljava/lang/String;ILkih;)V

    .line 104
    .line 105
    .line 106
    :goto_0
    return-void
.end method

.method public final k()V
    .locals 3

    .line 1
    invoke-static {}, Lttq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lkhk;->o:Lycb;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lkhk;->p:Ljava/lang/String;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v2, p0, Lkhk;->b:Landroid/content/Context;

    .line 23
    .line 24
    invoke-static {v2, v0}, Lttq;->b(Landroid/content/Context;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    const/4 v0, 0x0

    .line 28
    iput-object v0, p0, Lkhk;->p:Ljava/lang/String;

    .line 29
    .line 30
    iput-object v0, p0, Lkhk;->o:Lycb;

    .line 31
    .line 32
    :cond_1
    invoke-virtual {p0, v1}, Lkhk;->o(Z)V

    .line 33
    .line 34
    .line 35
    :cond_2
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-static {}, Lttq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lkhk;->b:Landroid/content/Context;

    .line 10
    .line 11
    invoke-static {p0, p1}, Lttq;->b(Landroid/content/Context;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final m(ILkih;)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lkhk;->g:Lkht;

    .line 3
    .line 4
    invoke-virtual {v1}, Lkht;->gJ()I

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-ge v0, v2, :cond_3

    .line 9
    .line 10
    invoke-virtual {v1}, Lkht;->A()Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    check-cast v1, Lkhs;

    .line 19
    .line 20
    const/4 v2, -0x1

    .line 21
    if-ne v0, p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {v1, p2}, Lkhs;->y(Lkih;)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    goto :goto_1

    .line 28
    :cond_0
    move v3, v2

    .line 29
    :goto_1
    if-eq v3, v2, :cond_1

    .line 30
    .line 31
    iget-object v2, v1, Lkhs;->f:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    sget-object v4, Lkhn;->b:Lkhn;

    .line 38
    .line 39
    if-eq v2, v4, :cond_2

    .line 40
    .line 41
    invoke-virtual {v1}, Lkhs;->D()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v1, v3, v4}, Lkhs;->E(ILkhn;)V

    .line 45
    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_1
    invoke-virtual {v1}, Lkhs;->D()V

    .line 49
    .line 50
    .line 51
    :cond_2
    :goto_2
    add-int/lit8 v0, v0, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_3
    return-void
.end method

.method public final n()V
    .locals 7

    .line 1
    iget-object v0, p0, Lkhk;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lkhk;->i(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    iget v1, p0, Lkhk;->h:I

    .line 7
    .line 8
    const/4 v2, -0x1

    .line 9
    if-ne v1, v2, :cond_0

    .line 10
    .line 11
    sget-object v1, Lkhk;->a:Lxhg;

    .line 12
    .line 13
    sget-object v3, Lood;->a:Lood;

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    const/16 v3, 0x2d0

    .line 20
    .line 21
    const-string v4, "ThemeListingFragmentPeer.java"

    .line 22
    .line 23
    const-string v5, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragmentPeer"

    .line 24
    .line 25
    const-string v6, "updateAdapters"

    .line 26
    .line 27
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lxhd;

    .line 32
    .line 33
    const-string v3, "No position."

    .line 34
    .line 35
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-object v1, p0, Lkhk;->g:Lkht;

    .line 39
    .line 40
    iget v3, p0, Lkhk;->h:I

    .line 41
    .line 42
    invoke-virtual {p0}, Lkhk;->d()Lkhs;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    iget-object v5, v1, Lkht;->f:Ljava/util/List;

    .line 47
    .line 48
    invoke-interface {v5, v3, v4}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1, v3}, Ljx;->gP(I)V

    .line 52
    .line 53
    .line 54
    iget-object v3, p0, Lkhk;->o:Lycb;

    .line 55
    .line 56
    const/4 v4, 0x0

    .line 57
    if-eqz v3, :cond_1

    .line 58
    .line 59
    const/4 v3, 0x1

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    move v3, v4

    .line 62
    :goto_0
    invoke-virtual {p0, v3}, Lkhk;->o(Z)V

    .line 63
    .line 64
    .line 65
    invoke-static {v0}, Lkih;->c(Landroid/content/Context;)Lkih;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    :goto_1
    invoke-virtual {v1}, Lkht;->gJ()I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    if-ge v4, v5, :cond_3

    .line 74
    .line 75
    invoke-virtual {v1}, Lkht;->A()Ljava/util/List;

    .line 76
    .line 77
    .line 78
    move-result-object v5

    .line 79
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    check-cast v5, Lkhs;

    .line 84
    .line 85
    invoke-virtual {v5, v3}, Lkhs;->y(Lkih;)I

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    if-eq v5, v2, :cond_2

    .line 90
    .line 91
    move v2, v4

    .line 92
    goto :goto_2

    .line 93
    :cond_2
    add-int/lit8 v4, v4, 0x1

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    :goto_2
    invoke-virtual {p0, v2, v3}, Lkhk;->m(ILkih;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v1}, Lkht;->A()Ljava/util/List;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    if-eqz v1, :cond_4

    .line 112
    .line 113
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    check-cast v1, Lkhs;

    .line 118
    .line 119
    invoke-virtual {v1, v0}, Lkhs;->G(Landroid/content/Context;)V

    .line 120
    .line 121
    .line 122
    goto :goto_3

    .line 123
    :cond_4
    return-void
.end method

.method public final o(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lkhk;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    invoke-static {}, Lttq;->e()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lkhk;->g:Lkht;

    .line 12
    .line 13
    iget p0, p0, Lkhk;->h:I

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lkht;->y(I)Lkhs;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    sget-object p1, Lkhn;->d:Lkhn;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object p1, Lkhn;->a:Lkhn;

    .line 25
    .line 26
    :goto_0
    const/4 v0, 0x0

    .line 27
    invoke-virtual {p0, v0, p1}, Lkhs;->E(ILkhn;)V

    .line 28
    .line 29
    .line 30
    :cond_1
    return-void
.end method
