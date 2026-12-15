.class public final Lbye;
.super Lccz;
.source "PG"


# instance fields
.field public final a:Landroid/widget/TextView;

.field public b:Z

.field private final c:Lbyc;


# direct methods
.method public constructor <init>(Landroid/widget/TextView;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lccz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    iput-object p1, p0, Lbye;->a:Landroid/widget/TextView;

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, p0, Lbye;->b:Z

    .line 9
    .line 10
    new-instance v0, Lbyc;

    .line 11
    .line 12
    invoke-direct {v0, p1}, Lbyc;-><init>(Landroid/widget/TextView;)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lbye;->c:Lbyc;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final b(Landroid/text/method/TransformationMethod;)Landroid/text/method/TransformationMethod;
    .locals 0

    .line 1
    iget-boolean p0, p0, Lbye;->b:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    instance-of p0, p1, Lbyi;

    .line 6
    .line 7
    if-nez p0, :cond_1

    .line 8
    .line 9
    instance-of p0, p1, Landroid/text/method/PasswordTransformationMethod;

    .line 10
    .line 11
    if-nez p0, :cond_1

    .line 12
    .line 13
    new-instance p0, Lbyi;

    .line 14
    .line 15
    invoke-direct {p0, p1}, Lbyi;-><init>(Landroid/text/method/TransformationMethod;)V

    .line 16
    .line 17
    .line 18
    move-object p1, p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    instance-of p0, p1, Lbyi;

    .line 21
    .line 22
    if-eqz p0, :cond_1

    .line 23
    .line 24
    check-cast p1, Lbyi;

    .line 25
    .line 26
    iget-object p1, p1, Lbyi;->a:Landroid/text/method/TransformationMethod;

    .line 27
    .line 28
    :cond_1
    :goto_0
    return-object p1
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lbye;->a:Landroid/widget/TextView;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/widget/TextView;->getTransformationMethod()Landroid/text/method/TransformationMethod;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0, v1}, Lbye;->b(Landroid/text/method/TransformationMethod;)Landroid/text/method/TransformationMethod;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {v0, p0}, Landroid/widget/TextView;->setTransformationMethod(Landroid/text/method/TransformationMethod;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final d([Landroid/text/InputFilter;)[Landroid/text/InputFilter;
    .locals 5

    .line 1
    iget-boolean v0, p0, Lbye;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_4

    .line 5
    .line 6
    new-instance p0, Landroid/util/SparseArray;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-direct {p0, v0}, Landroid/util/SparseArray;-><init>(I)V

    .line 10
    .line 11
    .line 12
    move v0, v1

    .line 13
    :goto_0
    array-length v2, p1

    .line 14
    if-ge v0, v2, :cond_1

    .line 15
    .line 16
    aget-object v2, p1, v0

    .line 17
    .line 18
    instance-of v3, v2, Lbyc;

    .line 19
    .line 20
    if-eqz v3, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0, v0, v2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_5

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    sub-int v0, v2, v0

    .line 39
    .line 40
    new-array v0, v0, [Landroid/text/InputFilter;

    .line 41
    .line 42
    move v3, v1

    .line 43
    :goto_1
    if-ge v1, v2, :cond_3

    .line 44
    .line 45
    invoke-virtual {p0, v1}, Landroid/util/SparseArray;->indexOfKey(I)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    if-gez v4, :cond_2

    .line 50
    .line 51
    aget-object v4, p1, v1

    .line 52
    .line 53
    aput-object v4, v0, v3

    .line 54
    .line 55
    add-int/lit8 v3, v3, 0x1

    .line 56
    .line 57
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_3
    return-object v0

    .line 61
    :cond_4
    array-length v0, p1

    .line 62
    move v2, v1

    .line 63
    :goto_2
    if-ge v2, v0, :cond_6

    .line 64
    .line 65
    aget-object v3, p1, v2

    .line 66
    .line 67
    iget-object v4, p0, Lbye;->c:Lbyc;

    .line 68
    .line 69
    if-eq v3, v4, :cond_5

    .line 70
    .line 71
    add-int/lit8 v2, v2, 0x1

    .line 72
    .line 73
    goto :goto_2

    .line 74
    :cond_5
    return-object p1

    .line 75
    :cond_6
    add-int/lit8 v2, v0, 0x1

    .line 76
    .line 77
    new-array v2, v2, [Landroid/text/InputFilter;

    .line 78
    .line 79
    invoke-static {p1, v1, v2, v1, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lbye;->c:Lbyc;

    .line 83
    .line 84
    aput-object p0, v2, v0

    .line 85
    .line 86
    return-object v2
.end method
