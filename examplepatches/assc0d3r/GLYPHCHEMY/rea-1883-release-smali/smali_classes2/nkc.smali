.class public final synthetic Lnkc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnzf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnkc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnkc;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 2

    .line 1
    iget v0, p0, Lnkc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lnkc;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lpsj;

    .line 14
    .line 15
    invoke-virtual {p0}, Lpsj;->X()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-nez v0, :cond_3

    .line 24
    .line 25
    iget-object p0, p0, Lnkc;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lpsd;

    .line 28
    .line 29
    iput-object p1, p0, Lpsd;->q:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    invoke-static {p1, v1}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iget-object p0, p0, Lnkc;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lhnu;

    .line 39
    .line 40
    iput-object p1, p0, Lhnu;->b:Landroid/graphics/Rect;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    iget-object p0, p0, Lnkc;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lnkf;

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Lnkf;->e(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 48
    .line 49
    .line 50
    :cond_3
    :goto_0
    return-void
.end method
