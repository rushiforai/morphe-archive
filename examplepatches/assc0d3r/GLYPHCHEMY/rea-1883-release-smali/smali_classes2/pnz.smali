.class final Lpnz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lpnr;

.field final synthetic b:Lqge;

.field final synthetic c:Landroid/content/Context;

.field final synthetic d:Lqfw;

.field final synthetic e:Ljava/lang/String;

.field final synthetic f:Lpoa;

.field final synthetic g:Lysr;


# direct methods
.method public constructor <init>(Lpoa;Lpnr;Lqge;Landroid/content/Context;Lqfw;Ljava/lang/String;Lysr;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lpnz;->a:Lpnr;

    .line 2
    .line 3
    iput-object p3, p0, Lpnz;->b:Lqge;

    .line 4
    .line 5
    iput-object p4, p0, Lpnz;->c:Landroid/content/Context;

    .line 6
    .line 7
    iput-object p5, p0, Lpnz;->d:Lqfw;

    .line 8
    .line 9
    iput-object p6, p0, Lpnz;->e:Ljava/lang/String;

    .line 10
    .line 11
    iput-object p7, p0, Lpnz;->g:Lysr;

    .line 12
    .line 13
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lpnz;->f:Lpoa;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lpnz;->f:Lpoa;

    .line 2
    .line 3
    iget v1, v0, Lpoa;->d:I

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    sget-object v2, Lpoa;->a:Lxhg;

    .line 8
    .line 9
    sget-object v3, Lood;->a:Lood;

    .line 10
    .line 11
    invoke-virtual {v2, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-interface {v2, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lxhd;

    .line 20
    .line 21
    const/16 v2, 0xb4

    .line 22
    .line 23
    const-string v3, "KeyboardFactory.java"

    .line 24
    .line 25
    const-string v4, "com/google/android/libraries/inputmethod/keyboard/factory/KeyboardFactory$1"

    .line 26
    .line 27
    const-string v5, "onFailure"

    .line 28
    .line 29
    invoke-interface {p1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lxhd;

    .line 34
    .line 35
    iget-object v0, v0, Lpoa;->b:Landroid/content/Context;

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getResourceEntryName(I)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const-string v2, "failed to parse keyboard group def : %d -> %s. "

    .line 46
    .line 47
    invoke-interface {p1, v2, v1, v0}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    iget-object p1, p0, Lpnz;->a:Lpnr;

    .line 51
    .line 52
    iget-object p0, p0, Lpnz;->b:Lqge;

    .line 53
    .line 54
    const/4 v0, 0x0

    .line 55
    invoke-interface {p1, p0, v0, v0}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 7

    .line 1
    move-object v5, p1

    .line 2
    check-cast v5, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 3
    .line 4
    const-string p1, "onSuccess"

    .line 5
    .line 6
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/factory/KeyboardFactory$1"

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const-string v2, "KeyboardFactory.java"

    .line 10
    .line 11
    if-nez v5, :cond_0

    .line 12
    .line 13
    sget-object v3, Lpoa;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lxhd;

    .line 20
    .line 21
    const/16 v4, 0x9e

    .line 22
    .line 23
    invoke-interface {v3, v0, p1, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lxhd;

    .line 28
    .line 29
    const-string v0, "Keyboard Group def is null"

    .line 30
    .line 31
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p0, Lpnz;->a:Lpnr;

    .line 35
    .line 36
    iget-object p0, p0, Lpnz;->b:Lqge;

    .line 37
    .line 38
    invoke-interface {p1, p0, v1, v1}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object v6, p0, Lpnz;->b:Lqge;

    .line 43
    .line 44
    invoke-virtual {v5, v6}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c(Lqge;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-nez v3, :cond_1

    .line 49
    .line 50
    sget-object v3, Lpoa;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    check-cast v3, Lxhd;

    .line 57
    .line 58
    const/16 v4, 0xa3

    .line 59
    .line 60
    invoke-interface {v3, v0, p1, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Lxhd;

    .line 65
    .line 66
    const-string v0, "keyboardtype %s is not supported by this provider"

    .line 67
    .line 68
    invoke-interface {p1, v0, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    iget-object p0, p0, Lpnz;->a:Lpnr;

    .line 72
    .line 73
    invoke-interface {p0, v6, v1, v1}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    iget-object p1, p0, Lpnz;->f:Lpoa;

    .line 78
    .line 79
    iget-object v1, p0, Lpnz;->c:Landroid/content/Context;

    .line 80
    .line 81
    iget-object v2, p0, Lpnz;->d:Lqfw;

    .line 82
    .line 83
    iget-object v3, p0, Lpnz;->e:Ljava/lang/String;

    .line 84
    .line 85
    iget-object v4, p0, Lpnz;->g:Lysr;

    .line 86
    .line 87
    sget-object p0, Lqfy;->a:Lxhg;

    .line 88
    .line 89
    iget-object p0, p1, Lpoa;->b:Landroid/content/Context;

    .line 90
    .line 91
    invoke-static {p0}, Lqev;->E(Landroid/content/Context;)Lqfy;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    invoke-virtual/range {v0 .. v6}, Lqfy;->b(Landroid/content/Context;Lqfw;Ljava/lang/String;Lysr;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lqge;)V

    .line 96
    .line 97
    .line 98
    :goto_0
    return-void
.end method
