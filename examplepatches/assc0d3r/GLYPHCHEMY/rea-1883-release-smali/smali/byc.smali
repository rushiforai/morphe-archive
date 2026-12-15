.class final Lbyc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/text/InputFilter;


# instance fields
.field private final a:Landroid/widget/TextView;

.field private b:Lbor;


# direct methods
.method public constructor <init>(Landroid/widget/TextView;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbyc;->a:Landroid/widget/TextView;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final filter(Ljava/lang/CharSequence;IILandroid/text/Spanned;II)Ljava/lang/CharSequence;
    .locals 3

    .line 1
    iget-object v0, p0, Lbyc;->a:Landroid/widget/TextView;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/widget/TextView;->isInEditMode()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_6

    .line 8
    .line 9
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1}, Lbxj;->a()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_4

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    if-eq v1, v2, :cond_0

    .line 21
    .line 22
    const/4 p2, 0x3

    .line 23
    if-eq v1, p2, :cond_4

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    if-nez p6, :cond_1

    .line 27
    .line 28
    if-nez p5, :cond_1

    .line 29
    .line 30
    invoke-interface {p4}, Landroid/text/Spanned;->length()I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    if-nez p0, :cond_1

    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    if-eq p1, p0, :cond_6

    .line 41
    .line 42
    :cond_1
    if-eqz p1, :cond_6

    .line 43
    .line 44
    if-nez p2, :cond_2

    .line 45
    .line 46
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-eq p3, p0, :cond_3

    .line 51
    .line 52
    const/4 p2, 0x0

    .line 53
    :cond_2
    invoke-interface {p1, p2, p3}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    :cond_3
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 62
    .line 63
    .line 64
    move-result p3

    .line 65
    const p4, 0x7fffffff

    .line 66
    .line 67
    .line 68
    const/4 p5, 0x0

    .line 69
    const/4 p2, 0x0

    .line 70
    invoke-virtual/range {p0 .. p5}, Lbxj;->d(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    goto :goto_0

    .line 75
    :cond_4
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 76
    .line 77
    .line 78
    move-result-object p2

    .line 79
    iget-object p3, p0, Lbyc;->b:Lbor;

    .line 80
    .line 81
    if-nez p3, :cond_5

    .line 82
    .line 83
    new-instance p3, Lbyb;

    .line 84
    .line 85
    invoke-direct {p3, v0, p0}, Lbyb;-><init>(Landroid/widget/TextView;Lbyc;)V

    .line 86
    .line 87
    .line 88
    iput-object p3, p0, Lbyc;->b:Lbor;

    .line 89
    .line 90
    :cond_5
    iget-object p0, p0, Lbyc;->b:Lbor;

    .line 91
    .line 92
    invoke-virtual {p2, p0}, Lbxj;->j(Lbor;)V

    .line 93
    .line 94
    .line 95
    :cond_6
    :goto_0
    return-object p1
.end method
