.class public final Lhon;
.super Ltol;
.source "PG"


# instance fields
.field final a:Lhoo;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lhoo;I)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, p2, v0, p3}, Ltol;-><init>(Landroid/content/Context;Ltom;Ljava/lang/String;I)V

    .line 3
    .line 4
    .line 5
    iput-object p2, p0, Lhon;->a:Lhoo;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method protected final a(Lozm;Z)I
    .locals 1

    .line 1
    iget-object v0, p1, Lozm;->d:Ljava/lang/CharSequence;

    .line 2
    .line 3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lhon;->a:Lhoo;

    .line 10
    .line 11
    iget p0, p0, Lhoo;->a:I

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-super {p0, p1, p2}, Ltol;->a(Lozm;Z)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method

.method protected final c(Lqgs;Lqea;ILozm;ZI)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p6}, Ltol;->c(Lqgs;Lqea;ILozm;ZI)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p4, Lozm;->n:Ljava/lang/Object;

    .line 5
    .line 6
    instance-of p2, p0, Ljava/lang/String;

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    check-cast p0, Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p1}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    iget-object p3, p2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 17
    .line 18
    invoke-virtual {p3}, Lwyx;->isEmpty()Z

    .line 19
    .line 20
    .line 21
    move-result p4

    .line 22
    if-nez p4, :cond_0

    .line 23
    .line 24
    new-instance p4, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {p4, p3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 27
    .line 28
    .line 29
    const/4 p3, 0x0

    .line 30
    invoke-interface {p4, p3, p0}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    iget-object p0, p2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 34
    .line 35
    invoke-virtual {p1, p0, p4}, Lqgs;->y([ILjava/util/List;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method
