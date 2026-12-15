.class public final Lghm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:I

.field public c:I

.field public d:Lgho;

.field public e:Lghq;

.field public f:Lghp;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lghq;->a:Lghq;

    .line 5
    .line 6
    iput-object v0, p0, Lghm;->e:Lghq;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 1

    .line 1
    iget v0, p0, Lghm;->a:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lghm;->a:I

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget p1, p0, Lghm;->c:I

    .line 10
    .line 11
    add-int/lit8 p1, p1, 0x1

    .line 12
    .line 13
    iput p1, p0, Lghm;->c:I

    .line 14
    .line 15
    :cond_0
    iget-object p1, p0, Lghm;->e:Lghq;

    .line 16
    .line 17
    iget p1, p1, Lghq;->c:I

    .line 18
    .line 19
    if-lez p1, :cond_1

    .line 20
    .line 21
    if-lt v0, p1, :cond_1

    .line 22
    .line 23
    sget-object p1, Lghp;->c:Lghp;

    .line 24
    .line 25
    iput-object p1, p0, Lghm;->f:Lghp;

    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final b(I)V
    .locals 1

    .line 1
    iget v0, p0, Lghm;->b:I

    .line 2
    .line 3
    add-int/2addr v0, p1

    .line 4
    iput v0, p0, Lghm;->b:I

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput p1, p0, Lghm;->c:I

    .line 8
    .line 9
    iget-object p1, p0, Lghm;->e:Lghq;

    .line 10
    .line 11
    iget p1, p1, Lghq;->d:I

    .line 12
    .line 13
    if-lez p1, :cond_0

    .line 14
    .line 15
    if-lt v0, p1, :cond_0

    .line 16
    .line 17
    sget-object p1, Lghp;->b:Lghp;

    .line 18
    .line 19
    iput-object p1, p0, Lghm;->f:Lghp;

    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lghm;->f:Lghp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final d(Lghl;Lpgo;Lghk;)Z
    .locals 5

    .line 1
    iget v0, p1, Lghl;->a:I

    .line 2
    .line 3
    iget v1, p3, Lghk;->a:I

    .line 4
    .line 5
    add-int/2addr v0, v1

    .line 6
    iget v1, p2, Lpgo;->e:I

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-ne v1, v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p2}, Lpgo;->e()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-virtual {p3}, Lghk;->a()I

    .line 16
    .line 17
    .line 18
    move-result p3

    .line 19
    if-ne v0, p3, :cond_1

    .line 20
    .line 21
    iget p3, p1, Lghl;->a:I

    .line 22
    .line 23
    if-gt v1, p3, :cond_0

    .line 24
    .line 25
    invoke-virtual {p2}, Lpgo;->e()I

    .line 26
    .line 27
    .line 28
    move-result p3

    .line 29
    add-int/2addr p3, v1

    .line 30
    iget v0, p1, Lghl;->a:I

    .line 31
    .line 32
    iget-object v3, p1, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 33
    .line 34
    invoke-virtual {v3}, Landroid/text/SpannableStringBuilder;->length()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    add-int/2addr v0, v4

    .line 39
    if-lt p3, v0, :cond_0

    .line 40
    .line 41
    iget-object p2, p2, Lpgo;->b:Ljava/lang/CharSequence;

    .line 42
    .line 43
    iget p1, p1, Lghl;->a:I

    .line 44
    .line 45
    sub-int p3, p1, v1

    .line 46
    .line 47
    invoke-virtual {v3}, Landroid/text/SpannableStringBuilder;->length()I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    add-int/2addr p1, v0

    .line 52
    sub-int/2addr p1, v1

    .line 53
    invoke-interface {p2, p3, p1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-static {v3, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-eqz p1, :cond_0

    .line 62
    .line 63
    const/4 v2, 0x1

    .line 64
    goto :goto_1

    .line 65
    :cond_0
    sget-object p1, Lghp;->e:Lghp;

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    sget-object p1, Lghp;->d:Lghp;

    .line 69
    .line 70
    :goto_0
    iput-object p1, p0, Lghm;->f:Lghp;

    .line 71
    .line 72
    :goto_1
    return v2
.end method
