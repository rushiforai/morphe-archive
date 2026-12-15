.class public final Lfeo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/widget/TextView;

.field public b:Landroid/widget/TextView;

.field public c:I

.field public d:Z

.field public e:I

.field public final f:Ljava/lang/Runnable;


# direct methods
.method public constructor <init>(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfeo;->f:Ljava/lang/Runnable;

    .line 5
    .line 6
    return-void
.end method

.method static d()Z
    .locals 1

    .line 1
    invoke-static {}, Lpmj;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lmtq;->y()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    return v0
.end method


# virtual methods
.method public final a()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfeo;->d:Z

    .line 3
    .line 4
    iget v1, p0, Lfeo;->e:I

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    add-int/2addr v1, v2

    .line 8
    iput v1, p0, Lfeo;->e:I

    .line 9
    .line 10
    const-string p0, "signboard_download"

    .line 11
    .line 12
    invoke-static {p0, v0, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 13
    .line 14
    .line 15
    const-string p0, "signboard_download_toast"

    .line 16
    .line 17
    invoke-static {p0, v0, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final b(Landroid/content/Context;)V
    .locals 10

    .line 1
    iget v0, p0, Lfeo;->c:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v2, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    aput-object v0, v2, v3

    .line 12
    .line 13
    const v0, 0x7f140d2e

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0, v2}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    const v0, 0x7f1404eb

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v7

    .line 27
    new-instance v8, Lga;

    .line 28
    .line 29
    const/16 p1, 0xe

    .line 30
    .line 31
    const/4 v0, 0x0

    .line 32
    invoke-direct {v8, p0, p1, v0}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 33
    .line 34
    .line 35
    const-string v4, "signboard_download_toast"

    .line 36
    .line 37
    const/4 v9, 0x0

    .line 38
    move-object v6, v5

    .line 39
    invoke-static/range {v4 .. v9}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 44
    .line 45
    invoke-virtual {p1, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v3}, Loyq;->l(Z)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, v3}, Loyq;->m(Z)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, v1}, Loyq;->w(Z)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p1, v1}, Loyq;->f(Z)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    iget-object v0, v0, Loyz;->e:Loyy;

    .line 65
    .line 66
    new-instance v2, Ljsi;

    .line 67
    .line 68
    invoke-direct {v2, p0, v0, v1}, Ljsi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    iput-object v2, p1, Loyq;->b:Loyy;

    .line 72
    .line 73
    new-instance v0, Lfcw;

    .line 74
    .line 75
    const/16 v1, 0xb

    .line 76
    .line 77
    invoke-direct {v0, p0, v1}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    iput-object v0, p1, Loyq;->k:Ljava/lang/Runnable;

    .line 81
    .line 82
    new-instance v0, Lfbg;

    .line 83
    .line 84
    const/4 v1, 0x3

    .line 85
    invoke-direct {v0, p0, v1}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    iput-object v0, p1, Loyq;->j:Ljava/util/function/Consumer;

    .line 89
    .line 90
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 95
    .line 96
    .line 97
    return-void
.end method

.method public final c()V
    .locals 7

    .line 1
    iget-object v0, p0, Lfeo;->a:Landroid/widget/TextView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const v3, 0x7f140d2e

    .line 6
    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object v4

    .line 14
    iget v5, p0, Lfeo;->c:I

    .line 15
    .line 16
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    new-array v6, v2, [Ljava/lang/Object;

    .line 21
    .line 22
    aput-object v5, v6, v1

    .line 23
    .line 24
    invoke-virtual {v4, v3, v6}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    invoke-virtual {v0, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    iget-object v0, p0, Lfeo;->b:Landroid/widget/TextView;

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    iget p0, p0, Lfeo;->c:I

    .line 40
    .line 41
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    new-array v2, v2, [Ljava/lang/Object;

    .line 46
    .line 47
    aput-object p0, v2, v1

    .line 48
    .line 49
    invoke-virtual {v4, v3, v2}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 54
    .line 55
    .line 56
    :cond_1
    return-void
.end method
