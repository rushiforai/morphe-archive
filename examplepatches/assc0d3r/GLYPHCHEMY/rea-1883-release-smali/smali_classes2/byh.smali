.class public final Lbyh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/text/TextWatcher;


# instance fields
.field public final a:Landroid/widget/EditText;

.field public b:I

.field public c:Z

.field public d:Lbor;

.field private e:I

.field private f:I


# direct methods
.method public constructor <init>(Landroid/widget/EditText;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7fffffff

    .line 5
    .line 6
    .line 7
    iput v0, p0, Lbyh;->b:I

    .line 8
    .line 9
    iput-object p1, p0, Lbyh;->a:Landroid/widget/EditText;

    .line 10
    .line 11
    const/4 p1, 0x1

    .line 12
    iput-boolean p1, p0, Lbyh;->c:Z

    .line 13
    .line 14
    return-void
.end method

.method public static a(Landroid/widget/EditText;I)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/widget/EditText;->isAttachedToWindow()Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/widget/EditText;->getEditableText()Landroid/text/Editable;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Landroid/text/Selection;->getSelectionStart(Ljava/lang/CharSequence;)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    invoke-static {p0}, Landroid/text/Selection;->getSelectionEnd(Ljava/lang/CharSequence;)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v1, p0}, Lbxj;->c(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 29
    .line 30
    .line 31
    invoke-static {p0, p1, v0}, Lrfl;->X(Landroid/text/Spannable;II)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method


# virtual methods
.method public final afterTextChanged(Landroid/text/Editable;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lbyh;->a:Landroid/widget/EditText;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/widget/EditText;->isInEditMode()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_3

    .line 8
    .line 9
    iget-boolean v1, p0, Lbyh;->c:Z

    .line 10
    .line 11
    if-eqz v1, :cond_3

    .line 12
    .line 13
    invoke-static {}, Lbxj;->g()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_3

    .line 18
    .line 19
    iget v3, p0, Lbyh;->e:I

    .line 20
    .line 21
    iget v1, p0, Lbyh;->f:I

    .line 22
    .line 23
    if-lez v1, :cond_3

    .line 24
    .line 25
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v2}, Lbxj;->a()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    const/4 v4, 0x1

    .line 36
    if-eq v2, v4, :cond_0

    .line 37
    .line 38
    const/4 p1, 0x3

    .line 39
    if-eq v2, p1, :cond_1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    add-int v4, v3, v1

    .line 43
    .line 44
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    iget v5, p0, Lbyh;->b:I

    .line 49
    .line 50
    const/4 v6, 0x0

    .line 51
    move-object v2, p1

    .line 52
    invoke-virtual/range {v1 .. v6}, Lbxj;->d(Ljava/lang/CharSequence;IIII)Ljava/lang/CharSequence;

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    iget-object v1, p0, Lbyh;->d:Lbor;

    .line 61
    .line 62
    if-nez v1, :cond_2

    .line 63
    .line 64
    new-instance v1, Lbyg;

    .line 65
    .line 66
    invoke-direct {v1, v0}, Lbyg;-><init>(Landroid/widget/EditText;)V

    .line 67
    .line 68
    .line 69
    iput-object v1, p0, Lbyh;->d:Lbor;

    .line 70
    .line 71
    :cond_2
    iget-object p0, p0, Lbyh;->d:Lbor;

    .line 72
    .line 73
    invoke-virtual {p1, p0}, Lbxj;->j(Lbor;)V

    .line 74
    .line 75
    .line 76
    :cond_3
    :goto_0
    return-void
.end method

.method public final beforeTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    .line 1
    iput p2, p0, Lbyh;->e:I

    .line 2
    .line 3
    iput p4, p0, Lbyh;->f:I

    .line 4
    .line 5
    return-void
.end method
