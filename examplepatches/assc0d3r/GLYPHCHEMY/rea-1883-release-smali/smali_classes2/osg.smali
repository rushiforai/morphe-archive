.class public final synthetic Losg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Losk;

.field public final synthetic b:Landroid/content/Context;

.field public final synthetic c:Lwyx;

.field public final synthetic d:Landroid/view/inputmethod/EditorInfo;

.field public final synthetic e:Lotd;


# direct methods
.method public synthetic constructor <init>(Losk;Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;I)V
    .locals 0

    .line 1
    iput p6, p0, Losg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Losg;->a:Losk;

    .line 7
    .line 8
    iput-object p2, p0, Losg;->b:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p3, p0, Losg;->c:Lwyx;

    .line 11
    .line 12
    iput-object p4, p0, Losg;->d:Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    iput-object p5, p0, Losg;->e:Lotd;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Losg;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Losg;->a:Losk;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v6, p0, Losg;->e:Lotd;

    .line 8
    .line 9
    iget-object v5, p0, Losg;->d:Landroid/view/inputmethod/EditorInfo;

    .line 10
    .line 11
    iget-object v4, p0, Losg;->c:Lwyx;

    .line 12
    .line 13
    iget-object v3, p0, Losg;->b:Landroid/content/Context;

    .line 14
    .line 15
    iget-object p0, v1, Losk;->b:Lotg;

    .line 16
    .line 17
    move-object v2, p0

    .line 18
    check-cast v2, Losz;

    .line 19
    .line 20
    const/4 v7, 0x0

    .line 21
    invoke-virtual/range {v2 .. v7}, Losz;->d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v6, p0, Losg;->e:Lotd;

    .line 27
    .line 28
    iget-object v5, p0, Losg;->d:Landroid/view/inputmethod/EditorInfo;

    .line 29
    .line 30
    iget-object v4, p0, Losg;->c:Lwyx;

    .line 31
    .line 32
    iget-object v3, p0, Losg;->b:Landroid/content/Context;

    .line 33
    .line 34
    iget-object p0, v1, Losk;->c:Lotg;

    .line 35
    .line 36
    move-object v2, p0

    .line 37
    check-cast v2, Losv;

    .line 38
    .line 39
    const/4 v7, 0x0

    .line 40
    invoke-virtual/range {v2 .. v7}, Losv;->d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    :goto_0
    return-object p0
.end method
