.class public final Lchm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Intent;Ljava/util/ArrayList;)V
    .locals 0

    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lchm;->b:Ljava/lang/Object;

    iput-object p2, p0, Lchm;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/widget/EditText;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lchm;->b:Ljava/lang/Object;

    .line 5
    .line 6
    new-instance v0, Lbyh;

    .line 7
    .line 8
    move-object v1, p1

    .line 9
    check-cast v1, Landroid/widget/EditText;

    .line 10
    .line 11
    invoke-direct {v0, p1}, Lbyh;-><init>(Landroid/widget/EditText;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lchm;->a:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 17
    .line 18
    .line 19
    invoke-static {}, Lbxz;->a()Landroid/text/Editable$Factory;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    move-object v0, p1

    .line 24
    check-cast v0, Landroid/widget/EditText;

    .line 25
    .line 26
    invoke-virtual {p1, p0}, Landroid/widget/EditText;->setEditableFactory(Landroid/text/Editable$Factory;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lchm;->a:Ljava/lang/Object;

    iput-object p2, p0, Lchm;->b:Ljava/lang/Object;

    return-void
.end method

.method public static final e(Landroid/text/method/KeyListener;)Landroid/text/method/KeyListener;
    .locals 1

    .line 1
    instance-of v0, p0, Lbyd;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    instance-of v0, p0, Landroid/text/method/NumberKeyListener;

    .line 10
    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    new-instance v0, Lbyd;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lbyd;-><init>(Landroid/text/method/KeyListener;)V

    .line 16
    .line 17
    .line 18
    move-object p0, v0

    .line 19
    :cond_1
    :goto_0
    return-object p0
.end method

.method private static final f(Landroid/database/SQLException;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/database/SQLException;->getMessage()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    const-string v1, "unique"

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-static {v0, v1, v2}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    const-string v1, "2067"

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-static {v0, v1, v2}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    const-string v1, "1555"

    .line 26
    .line 27
    invoke-static {v0, v1, v2}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    throw p0

    .line 34
    :cond_0
    return-void

    .line 35
    :cond_1
    throw p0
.end method


# virtual methods
.method public final a(Lclq;Ljava/util/Collection;)Ljava/util/List;
    .locals 8

    .line 1
    const-string v0, "connection"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lacvd;

    .line 7
    .line 8
    const/16 v2, 0xa

    .line 9
    .line 10
    invoke-direct {v1, v2}, Lacvd;-><init>(I)V

    .line 11
    .line 12
    .line 13
    check-cast p2, Lwyx;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-virtual {p2, v2}, Lwyx;->E(I)Lxfp;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    const-wide/16 v3, -0x1

    .line 31
    .line 32
    :try_start_0
    iget-object v5, p0, Lchm;->a:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    if-nez v2, :cond_0

    .line 38
    .line 39
    move-wide v5, v3

    .line 40
    goto :goto_1

    .line 41
    :cond_0
    move-object v6, v5

    .line 42
    check-cast v6, Lchl;

    .line 43
    .line 44
    invoke-virtual {v6}, Lchl;->a()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    invoke-virtual {p1, v6}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 49
    .line 50
    .line 51
    move-result-object v6
    :try_end_0
    .catch Landroid/database/SQLException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    :try_start_1
    check-cast v5, Lchl;

    .line 53
    .line 54
    invoke-virtual {v5, v6, v2}, Lchl;->b(Lckx;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    invoke-interface {v6}, Lckx;->m()Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    .line 59
    .line 60
    const/4 v5, 0x0

    .line 61
    :try_start_2
    invoke-static {v6, v5}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    invoke-static {p1}, Lccz;->s(Lclq;)J

    .line 65
    .line 66
    .line 67
    move-result-wide v5

    .line 68
    :goto_1
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Landroid/database/SQLException; {:try_start_2 .. :try_end_2} :catch_0

    .line 73
    .line 74
    .line 75
    goto :goto_2

    .line 76
    :catchall_0
    move-exception v5

    .line 77
    :try_start_3
    throw v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 78
    :catchall_1
    move-exception v7

    .line 79
    :try_start_4
    invoke-static {v6, v5}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 80
    .line 81
    .line 82
    throw v7
    :try_end_4
    .catch Landroid/database/SQLException; {:try_start_4 .. :try_end_4} :catch_0

    .line 83
    :catch_0
    move-exception v5

    .line 84
    invoke-static {v5}, Lchm;->f(Landroid/database/SQLException;)V

    .line 85
    .line 86
    .line 87
    iget-object v5, p0, Lchm;->b:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v5, Lchk;

    .line 90
    .line 91
    invoke-virtual {v5, p1, v2}, Lchk;->c(Lclq;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    :goto_2
    goto :goto_0

    .line 102
    :cond_1
    invoke-virtual {v1}, Lacvd;->f()Ljava/util/List;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0
.end method

.method public final b(Lclq;Ljava/lang/Iterable;)V
    .locals 2

    .line 1
    const-string v0, "connection"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p2

    .line 10
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :try_start_0
    iget-object v1, p0, Lchm;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Lchl;

    .line 23
    .line 24
    invoke-virtual {v1, p1, v0}, Lchl;->d(Lclq;Ljava/lang/Object;)V
    :try_end_0
    .catch Landroid/database/SQLException; {:try_start_0 .. :try_end_0} :catch_0

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :catch_0
    move-exception v1

    .line 29
    invoke-static {v1}, Lchm;->f(Landroid/database/SQLException;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lchm;->b:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v1, Lchk;

    .line 35
    .line 36
    invoke-virtual {v1, p1, v0}, Lchk;->c(Lclq;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    :goto_1
    goto :goto_0

    .line 40
    :cond_0
    return-void
.end method

.method public final c(Lclq;Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "connection"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lchm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lchl;

    .line 9
    .line 10
    invoke-virtual {v0, p1, p2}, Lchl;->d(Lclq;Ljava/lang/Object;)V
    :try_end_0
    .catch Landroid/database/SQLException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception v0

    .line 15
    invoke-static {v0}, Lchm;->f(Landroid/database/SQLException;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lchm;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lchk;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p2}, Lchk;->c(Lclq;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-void
.end method

.method public final d(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/EditorInfo;)Landroid/view/inputmethod/InputConnection;
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p1, Lbya;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Lchm;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Lbya;

    .line 12
    .line 13
    check-cast p0, Landroid/widget/TextView;

    .line 14
    .line 15
    invoke-direct {v0, p0, p1, p2}, Lbya;-><init>(Landroid/widget/TextView;Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/EditorInfo;)V

    .line 16
    .line 17
    .line 18
    move-object p1, v0

    .line 19
    :cond_1
    :goto_0
    return-object p1
.end method
