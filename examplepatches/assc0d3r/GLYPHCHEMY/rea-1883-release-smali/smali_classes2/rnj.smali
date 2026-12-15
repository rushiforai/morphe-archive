.class public final Lrnj;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lrnk;

.field final synthetic b:Landroid/content/Context;


# direct methods
.method public constructor <init>(Lrnk;Landroid/content/Context;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrnj;->a:Lrnk;

    .line 2
    .line 3
    iput-object p2, p0, Lrnj;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lrnj;->a:Lrnk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lrnk;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lrnj;->a:Lrnk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lrnk;->b()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p1, p0, Lrnj;->a:Lrnk;

    .line 2
    .line 3
    iget-object p3, p1, Lrnk;->d:Lrnh;

    .line 4
    .line 5
    if-eqz p3, :cond_0

    .line 6
    .line 7
    if-nez p2, :cond_1

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Lrnj;->b:Landroid/content/Context;

    .line 10
    .line 11
    iget-object p2, p1, Lrnk;->b:Lacwc;

    .line 12
    .line 13
    new-instance p3, Lrnh;

    .line 14
    .line 15
    invoke-direct {p3, p0, p2}, Lrnh;-><init>(Landroid/content/Context;Lacwc;)V

    .line 16
    .line 17
    .line 18
    iput-object p3, p1, Lrnk;->d:Lrnh;

    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p1, p0, Lrnj;->a:Lrnk;

    .line 2
    .line 3
    iget-object p2, p1, Lrnk;->d:Lrnh;

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lrnj;->b:Landroid/content/Context;

    .line 8
    .line 9
    iget-object p2, p1, Lrnk;->b:Lacwc;

    .line 10
    .line 11
    new-instance p3, Lrnh;

    .line 12
    .line 13
    invoke-direct {p3, p0, p2}, Lrnh;-><init>(Landroid/content/Context;Lacwc;)V

    .line 14
    .line 15
    .line 16
    iput-object p3, p1, Lrnk;->d:Lrnh;

    .line 17
    .line 18
    :cond_0
    return-void
.end method
