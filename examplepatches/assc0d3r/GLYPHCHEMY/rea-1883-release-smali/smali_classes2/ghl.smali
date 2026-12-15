.class public final Lghl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public final b:Lghk;

.field public final c:Lghk;

.field public final d:Lghk;

.field public final e:Ljava/util/ArrayList;

.field public final f:Ljava/util/HashSet;

.field public g:I

.field public h:I

.field public i:I

.field public final j:Landroid/text/SpannableStringBuilder;

.field public final k:Lmph;


# direct methods
.method public constructor <init>(ILjava/lang/CharSequence;Lghk;Lghk;Lghk;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lghl;->g:I

    .line 6
    .line 7
    iput v0, p0, Lghl;->h:I

    .line 8
    .line 9
    iput v0, p0, Lghl;->i:I

    .line 10
    .line 11
    sget-object v0, Lnhz;->a:Lmph;

    .line 12
    .line 13
    iput-object v0, p0, Lghl;->k:Lmph;

    .line 14
    .line 15
    iput p1, p0, Lghl;->a:I

    .line 16
    .line 17
    new-instance p1, Landroid/text/SpannableStringBuilder;

    .line 18
    .line 19
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    invoke-direct {p1, p2}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 27
    .line 28
    iput-object p3, p0, Lghl;->b:Lghk;

    .line 29
    .line 30
    iput-object p4, p0, Lghl;->c:Lghk;

    .line 31
    .line 32
    iput-object p5, p0, Lghl;->d:Lghk;

    .line 33
    .line 34
    new-instance p1, Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object p1, p0, Lghl;->e:Ljava/util/ArrayList;

    .line 40
    .line 41
    new-instance p1, Ljava/util/HashSet;

    .line 42
    .line 43
    const/16 p2, 0x8

    .line 44
    .line 45
    invoke-direct {p1, p2}, Ljava/util/HashSet;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Lghl;->f:Ljava/util/HashSet;

    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/text/SpannableStringBuilder;->length()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b(Lghk;Ljava/lang/Class;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 2
    .line 3
    iget v0, p1, Lghk;->a:I

    .line 4
    .line 5
    iget p1, p1, Lghk;->b:I

    .line 6
    .line 7
    invoke-virtual {p0, v0, p1, p2}, Landroid/text/SpannableStringBuilder;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-eqz p1, :cond_1

    .line 12
    .line 13
    const/4 p2, 0x0

    .line 14
    :goto_0
    array-length v0, p1

    .line 15
    if-ge p2, v0, :cond_1

    .line 16
    .line 17
    aget-object v0, p1, p2

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Landroid/text/SpannableStringBuilder;->removeSpan(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    add-int/lit8 p2, p2, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    return-void
.end method

.method public final c()Z
    .locals 10

    .line 1
    iget-object v0, p0, Lghl;->f:Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/HashSet;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_2

    .line 9
    .line 10
    iget-object v1, p0, Lghl;->d:Lghk;

    .line 11
    .line 12
    const-class v3, Landroid/text/style/BackgroundColorSpan;

    .line 13
    .line 14
    invoke-virtual {p0, v1, v3}, Lghl;->b(Lghk;Ljava/lang/Class;)V

    .line 15
    .line 16
    .line 17
    const-class v3, Lrhr;

    .line 18
    .line 19
    invoke-virtual {p0, v1, v3}, Lghl;->b(Lghk;Ljava/lang/Class;)V

    .line 20
    .line 21
    .line 22
    new-instance v3, Lwys;

    .line 23
    .line 24
    const/4 v4, 0x4

    .line 25
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 26
    .line 27
    .line 28
    iget-object v4, p0, Lghl;->e:Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    move v6, v2

    .line 35
    :goto_0
    if-ge v6, v5, :cond_1

    .line 36
    .line 37
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    check-cast v7, Lghj;

    .line 42
    .line 43
    iget v8, v7, Lghj;->c:I

    .line 44
    .line 45
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v8

    .line 49
    invoke-virtual {v0, v8}, Ljava/util/HashSet;->contains(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v8

    .line 53
    if-eqz v8, :cond_0

    .line 54
    .line 55
    iget-object v7, v7, Lghj;->a:Lghk;

    .line 56
    .line 57
    iget v8, v7, Lghk;->a:I

    .line 58
    .line 59
    iget v9, v1, Lghk;->a:I

    .line 60
    .line 61
    sub-int/2addr v8, v9

    .line 62
    iget v7, v7, Lghk;->b:I

    .line 63
    .line 64
    sub-int/2addr v7, v9

    .line 65
    new-instance v9, Laczp;

    .line 66
    .line 67
    add-int/lit8 v7, v7, -0x1

    .line 68
    .line 69
    invoke-direct {v9, v8, v7}, Laczp;-><init>(II)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v3, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_1
    iget-object p0, p0, Lghl;->j:Landroid/text/SpannableStringBuilder;

    .line 79
    .line 80
    new-instance v4, Lrhr;

    .line 81
    .line 82
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    invoke-direct {v4, v3, v5}, Lrhr;-><init>(Lwyx;Lj$/time/Instant;)V

    .line 91
    .line 92
    .line 93
    iget v3, v1, Lghk;->a:I

    .line 94
    .line 95
    iget v5, v1, Lghk;->b:I

    .line 96
    .line 97
    const/16 v6, 0x21

    .line 98
    .line 99
    invoke-virtual {p0, v4, v3, v5, v6}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 100
    .line 101
    .line 102
    new-instance v3, Landroid/text/style/BackgroundColorSpan;

    .line 103
    .line 104
    invoke-direct {v3, v2}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 105
    .line 106
    .line 107
    iget v2, v1, Lghk;->a:I

    .line 108
    .line 109
    iget v1, v1, Lghk;->b:I

    .line 110
    .line 111
    invoke-virtual {p0, v3, v2, v1, v6}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v0}, Ljava/util/HashSet;->clear()V

    .line 115
    .line 116
    .line 117
    const/4 v2, 0x1

    .line 118
    :cond_2
    return v2
.end method
