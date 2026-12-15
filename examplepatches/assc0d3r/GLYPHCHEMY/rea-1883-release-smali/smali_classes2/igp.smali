.class public final Ligp;
.super Landroid/support/v7/widget/LinearLayoutManager;
.source "PG"


# instance fields
.field private final a:Ligk;

.field private final b:Lbqq;

.field private final c:Lbqq;

.field private final d:Lbqq;

.field private final e:Lbqq;

.field private final f:Lbqq;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ligk;)V
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, v0}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 3
    .line 4
    .line 5
    iput-object p2, p0, Ligp;->a:Ligk;

    .line 6
    .line 7
    new-instance v0, Lbqq;

    .line 8
    .line 9
    const p2, 0x7f14002c

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    const/4 v4, 0x0

    .line 17
    const/4 v5, 0x0

    .line 18
    const/4 v1, 0x0

    .line 19
    const v2, 0x7f0b0095

    .line 20
    .line 21
    .line 22
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Ligp;->b:Lbqq;

    .line 26
    .line 27
    new-instance v0, Lbqq;

    .line 28
    .line 29
    const p2, 0x7f140028

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    const v2, 0x7f0b0093

    .line 37
    .line 38
    .line 39
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Ligp;->c:Lbqq;

    .line 43
    .line 44
    new-instance v0, Lbqq;

    .line 45
    .line 46
    const p2, 0x7f14002a

    .line 47
    .line 48
    .line 49
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    const v2, 0x7f0b0094

    .line 54
    .line 55
    .line 56
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 57
    .line 58
    .line 59
    iput-object v0, p0, Ligp;->d:Lbqq;

    .line 60
    .line 61
    new-instance v0, Lbqq;

    .line 62
    .line 63
    const p2, 0x7f140039

    .line 64
    .line 65
    .line 66
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    const v2, 0x7f0b0092

    .line 71
    .line 72
    .line 73
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 74
    .line 75
    .line 76
    iput-object v0, p0, Ligp;->e:Lbqq;

    .line 77
    .line 78
    new-instance v0, Lbqq;

    .line 79
    .line 80
    const p2, 0x7f140c05

    .line 81
    .line 82
    .line 83
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    const v2, 0x7f0b0096

    .line 88
    .line 89
    .line 90
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 91
    .line 92
    .line 93
    iput-object v0, p0, Ligp;->f:Lbqq;

    .line 94
    .line 95
    return-void
.end method


# virtual methods
.method public final bH(Landroid/view/View;I)Z
    .locals 2

    .line 1
    invoke-static {p1}, Ligp;->bz(Landroid/view/View;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const v0, 0x7f0b0095

    .line 6
    .line 7
    .line 8
    if-ne p2, v0, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Ligp;->a:Ligk;

    .line 11
    .line 12
    add-int/lit8 p2, p1, -0x1

    .line 13
    .line 14
    invoke-virtual {p0, p1, p2}, Ligi;->y(II)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const v0, 0x7f0b0093

    .line 20
    .line 21
    .line 22
    if-ne p2, v0, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Ligp;->a:Ligk;

    .line 25
    .line 26
    add-int/lit8 p2, p1, 0x1

    .line 27
    .line 28
    invoke-virtual {p0, p1, p2}, Ligi;->y(II)Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    const v0, 0x7f0b0094

    .line 34
    .line 35
    .line 36
    const/4 v1, 0x0

    .line 37
    if-ne p2, v0, :cond_2

    .line 38
    .line 39
    iget-object p0, p0, Ligp;->a:Ligk;

    .line 40
    .line 41
    invoke-virtual {p0, p1, v1}, Ligi;->y(II)Z

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    goto :goto_0

    .line 46
    :cond_2
    const v0, 0x7f0b0092

    .line 47
    .line 48
    .line 49
    if-ne p2, v0, :cond_3

    .line 50
    .line 51
    iget-object p2, p0, Ligp;->a:Ligk;

    .line 52
    .line 53
    invoke-virtual {p0}, Lkd;->aD()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    add-int/lit8 p0, p0, -0x1

    .line 58
    .line 59
    invoke-virtual {p2, p1, p0}, Ligi;->y(II)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    goto :goto_0

    .line 64
    :cond_3
    const v0, 0x7f0b0096

    .line 65
    .line 66
    .line 67
    if-ne p2, v0, :cond_4

    .line 68
    .line 69
    iget-object p0, p0, Ligp;->a:Ligk;

    .line 70
    .line 71
    invoke-virtual {p0, p1}, Ligi;->z(I)Z

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    goto :goto_0

    .line 76
    :cond_4
    move p0, v1

    .line 77
    :goto_0
    return p0
.end method

.method public final ck(Lkj;Lkr;Landroid/view/View;Lbqr;)V
    .locals 3

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Landroid/support/v7/widget/LinearLayoutManager;->ck(Lkj;Lkr;Landroid/view/View;Lbqr;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lkd;->aD()I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    invoke-static {p3}, Ligp;->bz(Landroid/view/View;)I

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    add-int/lit8 v0, p2, 0x1

    .line 13
    .line 14
    check-cast p3, Lcom/google/android/apps/inputmethod/libs/languageselection/LanguageDraggableView;

    .line 15
    .line 16
    invoke-virtual {p3}, Lcom/google/android/apps/inputmethod/libs/languageselection/LanguageDraggableView;->getContentDescription()Ljava/lang/CharSequence;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    invoke-static {p3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p3

    .line 24
    new-instance v1, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const-string v2, ", "

    .line 33
    .line 34
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p3

    .line 44
    invoke-virtual {p4, p3}, Lbqr;->u(Ljava/lang/CharSequence;)V

    .line 45
    .line 46
    .line 47
    iget-object p3, p0, Ligp;->a:Ligk;

    .line 48
    .line 49
    iget-boolean p3, p3, Ligk;->k:Z

    .line 50
    .line 51
    if-nez p3, :cond_2

    .line 52
    .line 53
    if-lez p2, :cond_0

    .line 54
    .line 55
    iget-object p2, p0, Ligp;->b:Lbqq;

    .line 56
    .line 57
    invoke-virtual {p4, p2}, Lbqr;->h(Lbqq;)V

    .line 58
    .line 59
    .line 60
    iget-object p2, p0, Ligp;->d:Lbqq;

    .line 61
    .line 62
    invoke-virtual {p4, p2}, Lbqr;->h(Lbqq;)V

    .line 63
    .line 64
    .line 65
    :cond_0
    if-ge v0, p1, :cond_1

    .line 66
    .line 67
    iget-object p2, p0, Ligp;->c:Lbqq;

    .line 68
    .line 69
    invoke-virtual {p4, p2}, Lbqr;->h(Lbqq;)V

    .line 70
    .line 71
    .line 72
    iget-object p2, p0, Ligp;->e:Lbqq;

    .line 73
    .line 74
    invoke-virtual {p4, p2}, Lbqr;->h(Lbqq;)V

    .line 75
    .line 76
    .line 77
    :cond_1
    const/4 p2, 0x1

    .line 78
    if-le p1, p2, :cond_2

    .line 79
    .line 80
    iget-object p0, p0, Ligp;->f:Lbqq;

    .line 81
    .line 82
    invoke-virtual {p4, p0}, Lbqr;->h(Lbqq;)V

    .line 83
    .line 84
    .line 85
    :cond_2
    return-void
.end method
