.class public final Lgrm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgrx;


# static fields
.field private static final c:Lxhg;

.field private static final d:Lgrn;

.field private static final e:Lgru;


# instance fields
.field public a:Lgrl;

.field public b:Lgru;

.field private final f:Lgrw;

.field private final g:Lwsj;

.field private h:Lgrn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/header/ElementController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgrm;->c:Lxhg;

    .line 8
    .line 9
    invoke-static {}, Lgrn;->a()Lrqd;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Lrqd;->g()Lgrn;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lgrm;->d:Lgrn;

    .line 18
    .line 19
    invoke-static {}, Lgru;->a()Lgrt;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sget-object v1, Lgrv;->a:Lgrv;

    .line 24
    .line 25
    iput-object v1, v0, Lgrt;->a:Lgrv;

    .line 26
    .line 27
    invoke-virtual {v0}, Lgrt;->a()Lgru;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lgrm;->e:Lgru;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;ILgrl;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lgrm;->e:Lgru;

    .line 5
    .line 6
    iput-object v0, p0, Lgrm;->b:Lgru;

    .line 7
    .line 8
    sget-object v0, Lgrm;->d:Lgrn;

    .line 9
    .line 10
    iput-object v0, p0, Lgrm;->h:Lgrn;

    .line 11
    .line 12
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    iput-object p3, p0, Lgrm;->a:Lgrl;

    .line 17
    .line 18
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->H:Lwsj;

    .line 19
    .line 20
    iput-object p1, p0, Lgrm;->g:Lwsj;

    .line 21
    .line 22
    instance-of p1, p2, Lgrw;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    check-cast p2, Lgrw;

    .line 27
    .line 28
    iput-object p2, p0, Lgrm;->f:Lgrw;

    .line 29
    .line 30
    invoke-interface {p2, p0}, Lgrw;->l(Lgrx;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    sget-object p1, Lgrm;->c:Lxhg;

    .line 35
    .line 36
    sget-object p2, Lood;->a:Lood;

    .line 37
    .line 38
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    const/16 p2, 0x40

    .line 43
    .line 44
    const-string p3, "ElementController.java"

    .line 45
    .line 46
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/header/ElementController"

    .line 47
    .line 48
    const-string v1, "<init>"

    .line 49
    .line 50
    invoke-interface {p1, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    check-cast p1, Lxhd;

    .line 55
    .line 56
    const-string p2, "Provided keyboard view does not contain valid header container"

    .line 57
    .line 58
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    new-instance p1, Lgqz;

    .line 62
    .line 63
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 64
    .line 65
    .line 66
    iput-object p1, p0, Lgrm;->f:Lgrw;

    .line 67
    .line 68
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Lgrp;)Lgrj;
    .locals 4

    .line 1
    iget-object v0, p1, Lgrp;->b:Lgro;

    .line 2
    .line 3
    invoke-virtual {v0}, Lgro;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-ne v0, v1, :cond_1

    .line 12
    .line 13
    iget v0, p1, Lgrp;->c:I

    .line 14
    .line 15
    if-ltz v0, :cond_1

    .line 16
    .line 17
    iget-object p0, p0, Lgrm;->h:Lgrn;

    .line 18
    .line 19
    iget-object p0, p0, Lgrn;->d:Lwyx;

    .line 20
    .line 21
    move-object v1, p0

    .line 22
    check-cast v1, Lxed;

    .line 23
    .line 24
    iget v1, v1, Lxed;->d:I

    .line 25
    .line 26
    if-ge v0, v1, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lgrj;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget v0, p1, Lgrp;->c:I

    .line 36
    .line 37
    if-ltz v0, :cond_1

    .line 38
    .line 39
    iget-object p0, p0, Lgrm;->h:Lgrn;

    .line 40
    .line 41
    iget-object p0, p0, Lgrn;->b:Lwyx;

    .line 42
    .line 43
    move-object v1, p0

    .line 44
    check-cast v1, Lxed;

    .line 45
    .line 46
    iget v1, v1, Lxed;->d:I

    .line 47
    .line 48
    if-ge v0, v1, :cond_1

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lgrj;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    sget-object p0, Lgrm;->c:Lxhg;

    .line 58
    .line 59
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Lxhd;

    .line 64
    .line 65
    const/16 v0, 0xa1

    .line 66
    .line 67
    const-string v1, "ElementController.java"

    .line 68
    .line 69
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/header/ElementController"

    .line 70
    .line 71
    const-string v3, "getElementAt"

    .line 72
    .line 73
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const-string v0, "Invalid position %s"

    .line 80
    .line 81
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    const/4 p0, 0x0

    .line 85
    :goto_0
    return-object p0
.end method

.method public final b()Lgrn;
    .locals 0

    .line 1
    iget-object p0, p0, Lgrm;->h:Lgrn;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lgru;
    .locals 0

    .line 1
    iget-object p0, p0, Lgrm;->b:Lgru;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lgrm;->g:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e(Lgrj;Z)V
    .locals 3

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    new-instance v1, Lfjf;

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    invoke-direct {v1, p0, p1, p2, v2}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 7
    .line 8
    .line 9
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final f(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lgrm;->f:Lgrw;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lgrw;->m(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g()Lgrp;
    .locals 0

    .line 1
    iget-object p0, p0, Lgrm;->f:Lgrw;

    .line 2
    .line 3
    invoke-interface {p0}, Lgrw;->d()Lgrp;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final h(Lgru;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lgrm;->b:Lgru;

    .line 2
    .line 3
    iget-object p0, p0, Lgrm;->f:Lgrw;

    .line 4
    .line 5
    invoke-interface {p0}, Lgrw;->f()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final i()V
    .locals 1

    .line 1
    sget-object v0, Lgrm;->e:Lgru;

    .line 2
    .line 3
    iput-object v0, p0, Lgrm;->b:Lgru;

    .line 4
    .line 5
    sget-object v0, Lgrm;->d:Lgrn;

    .line 6
    .line 7
    iput-object v0, p0, Lgrm;->h:Lgrn;

    .line 8
    .line 9
    iget-object p0, p0, Lgrm;->f:Lgrw;

    .line 10
    .line 11
    invoke-interface {p0}, Lgrw;->i()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final j(Lgrp;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lgrm;->f:Lgrw;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lgrw;->r(Lgrp;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k(Lgrn;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lgrm;->b:Lgru;

    .line 2
    .line 3
    sget-object v1, Lgrm;->e:Lgru;

    .line 4
    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    iput-object p1, p0, Lgrm;->h:Lgrn;

    .line 8
    .line 9
    iget-object p0, p0, Lgrm;->f:Lgrw;

    .line 10
    .line 11
    invoke-interface {p0}, Lgrw;->h()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
