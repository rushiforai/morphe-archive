.class public abstract Lnpl;
.super Lpaf;
.source "PG"


# static fields
.field private static final f:Lxhg;


# instance fields
.field protected final a:Landroid/content/Context;

.field protected b:I

.field protected c:I

.field protected d:Ljava/lang/CharSequence;

.field public e:Landroid/view/inputmethod/TextAttribute;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/composingtextrecomposer/ComposingTextRecomposer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnpl;->f:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpac;)V
    .locals 0

    .line 1
    invoke-direct {p0, p2}, Lpaf;-><init>(Lpac;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnpl;->a:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method private final S(Ljava/lang/CharSequence;II)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lnpl;->s()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lnpl;->A()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    if-ltz p2, :cond_1

    .line 15
    .line 16
    if-ltz p3, :cond_1

    .line 17
    .line 18
    add-int v0, p2, p3

    .line 19
    .line 20
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-ne v0, v1, :cond_1

    .line 25
    .line 26
    iput-object p1, p0, Lnpl;->d:Ljava/lang/CharSequence;

    .line 27
    .line 28
    iput p2, p0, Lnpl;->b:I

    .line 29
    .line 30
    iput p3, p0, Lnpl;->c:I

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    sget-object v0, Lnpl;->f:Lxhg;

    .line 34
    .line 35
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lxhd;

    .line 40
    .line 41
    const/16 v1, 0xc7

    .line 42
    .line 43
    const-string v2, "ComposingTextRecomposer.java"

    .line 44
    .line 45
    const-string v3, "com/google/android/libraries/inputmethod/composingtextrecomposer/ComposingTextRecomposer"

    .line 46
    .line 47
    const-string v4, "updateLastComposingText"

    .line 48
    .line 49
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lxhd;

    .line 54
    .line 55
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object p3

    .line 63
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 64
    .line 65
    .line 66
    move-result p1

    .line 67
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    const-string v1, "Invalid beforeLength (%d) or afterLength (%d) with textLength (%d)"

    .line 72
    .line 73
    invoke-interface {v0, v1, p2, p3, p1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0}, Lnpl;->A()V

    .line 77
    .line 78
    .line 79
    :goto_0
    return-void
.end method


# virtual methods
.method protected A()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lnpl;->d:Ljava/lang/CharSequence;

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lnpl;->b:I

    .line 6
    .line 7
    iput v0, p0, Lnpl;->c:I

    .line 8
    .line 9
    return-void
.end method

.method public final B()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnpl;->A()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lnpl;->s()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public abstract C()V
.end method

.method protected D(Ljava/lang/CharSequence;I)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lnpl;->o(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v0, p0, Lnpl;->e:Landroid/view/inputmethod/TextAttribute;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    const/16 v1, 0x21

    .line 12
    .line 13
    if-lt v0, v1, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lnpl;->e:Landroid/view/inputmethod/TextAttribute;

    .line 16
    .line 17
    invoke-super {p0, p1, p2, v0}, Lpaf;->v(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-super {p0, p1, p2}, Lpaf;->u(Ljava/lang/CharSequence;I)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-void
.end method

.method protected abstract E()Z
.end method

.method protected final F()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lnpl;->E()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {p0}, Lnpl;->p()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lnpl;->d:Ljava/lang/CharSequence;

    .line 11
    .line 12
    iget v1, p0, Lnpl;->b:I

    .line 13
    .line 14
    iget v2, p0, Lnpl;->c:I

    .line 15
    .line 16
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-nez v3, :cond_2

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Lpaf;->b()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0, v3}, Lnpl;->D(Ljava/lang/CharSequence;I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v1, v1}, Lpaf;->n(II)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lpaf;->i()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    if-lez v1, :cond_1

    .line 41
    .line 42
    const/4 v3, 0x1

    .line 43
    :cond_1
    invoke-virtual {p0, v0, v3}, Lnpl;->D(Ljava/lang/CharSequence;I)V

    .line 44
    .line 45
    .line 46
    :cond_2
    :goto_0
    return-void
.end method

.method public final a(Ljava/util/List;Lozm;Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lpaf;->a(Ljava/util/List;Lozm;Z)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1, p2}, Lnpl;->y(Ljava/util/List;Lozm;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final d(Ljava/lang/CharSequence;I)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnpl;->A()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1, p2}, Lpaf;->d(Ljava/lang/CharSequence;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final e(Ljava/lang/CharSequence;I)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnpl;->A()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1, p2}, Lpaf;->e(Ljava/lang/CharSequence;I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final gs(Landroid/view/inputmethod/CompletionInfo;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnpl;->A()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1}, Lpaf;->gs(Landroid/view/inputmethod/CompletionInfo;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lnpl;->e:Landroid/view/inputmethod/TextAttribute;

    .line 3
    .line 4
    invoke-virtual {p0}, Lnpl;->A()V

    .line 5
    .line 6
    .line 7
    invoke-super {p0}, Lpaf;->j()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method protected abstract o(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
.end method

.method protected abstract p()V
.end method

.method protected abstract s()V
.end method

.method public final t(IILjava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-direct {p0, p3, p1, p2}, Lnpl;->S(Ljava/lang/CharSequence;II)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p3}, Lnpl;->o(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 5
    .line 6
    .line 7
    move-result-object p3

    .line 8
    invoke-super {p0, p1, p2, p3}, Lpaf;->t(IILjava/lang/CharSequence;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public u(Ljava/lang/CharSequence;I)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p1, :cond_0

    .line 3
    .line 4
    move v1, v0

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    :goto_0
    if-lez p2, :cond_1

    .line 11
    .line 12
    move v2, v1

    .line 13
    move v1, v0

    .line 14
    move v0, v2

    .line 15
    :cond_1
    invoke-direct {p0, p1, v0, v1}, Lnpl;->S(Ljava/lang/CharSequence;II)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, p1, p2}, Lnpl;->D(Ljava/lang/CharSequence;I)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method protected w()V
    .locals 0

    .line 1
    return-void
.end method

.method public final x(Z)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lnpl;->w()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1}, Lpaf;->x(Z)V

    .line 5
    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    invoke-virtual {p0, p1, p1}, Lnpl;->y(Ljava/util/List;Lozm;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method protected abstract y(Ljava/util/List;Lozm;)V
.end method

.method public final z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    new-array v0, v0, [Ljava/lang/CharSequence;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    aput-object p6, v0, v1

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    aput-object p7, v0, v1

    .line 9
    .line 10
    invoke-static {v0}, Landroid/text/TextUtils;->concat([Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-direct {p0, v0, p1, p2}, Lnpl;->S(Ljava/lang/CharSequence;II)V

    .line 15
    .line 16
    .line 17
    invoke-super/range {p0 .. p7}, Lpaf;->z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method
