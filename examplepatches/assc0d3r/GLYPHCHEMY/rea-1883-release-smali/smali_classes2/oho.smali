.class final Loho;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lohq;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lohm;Lbxi;I)V
    .locals 0

    .line 1
    iput p3, p0, Loho;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Loho;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lohp;Lchm;I)V
    .locals 0

    .line 12
    iput p3, p0, Loho;->$cid:I

    iput-object p2, p0, Loho;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Landroid/text/method/KeyListener;)Landroid/text/method/KeyListener;
    .locals 0

    .line 1
    iget p0, p0, Loho;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Lbxi;->e(Landroid/text/method/KeyListener;)Landroid/text/method/KeyListener;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p1}, Lchm;->e(Landroid/text/method/KeyListener;)Landroid/text/method/KeyListener;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final b(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/EditorInfo;)Landroid/view/inputmethod/InputConnection;
    .locals 1

    .line 1
    iget v0, p0, Loho;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Loho;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lbxi;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lbxi;->c(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/EditorInfo;)Landroid/view/inputmethod/InputConnection;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    check-cast p0, Lchm;

    .line 15
    .line 16
    invoke-virtual {p0, p1, p2}, Lchm;->d(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/EditorInfo;)Landroid/view/inputmethod/InputConnection;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final c(I)V
    .locals 1

    .line 1
    iget v0, p0, Loho;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Loho;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lbxi;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lbxi;->d(I)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const-string v0, "maxEmojiCount should be greater than 0"

    .line 14
    .line 15
    invoke-static {p1, v0}, Lbou;->l(ILjava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Loho;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lchm;

    .line 21
    .line 22
    iget-object p0, p0, Lchm;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lbyh;

    .line 25
    .line 26
    iput p1, p0, Lbyh;->b:I

    .line 27
    .line 28
    :goto_0
    return-void
.end method
