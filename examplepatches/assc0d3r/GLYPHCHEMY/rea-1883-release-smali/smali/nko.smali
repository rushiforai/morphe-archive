.class public Lnko;
.super Lmuf;
.source "PG"

# interfaces
.implements Lnkm;


# instance fields
.field private i:Lmsa;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lmvg;IZ)V
    .locals 8

    .line 1
    sget-object v2, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    const/4 v5, 0x0

    .line 4
    const/4 v6, 0x0

    .line 5
    move-object v0, p0

    .line 6
    move-object v1, p1

    .line 7
    move-object v3, p2

    .line 8
    move v4, p3

    .line 9
    move v7, p4

    .line 10
    invoke-direct/range {v0 .. v7}, Lmuf;-><init>(Landroid/content/Context;Lqgi;Lmvg;IZZZ)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected C(Lmvd;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnko;->i:Lmsa;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p1, p0}, Lpjh;->an(Lmvd;Lmsa;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method protected H(Lmsa;Z)Z
    .locals 1

    .line 1
    iget-object p2, p0, Lnko;->i:Lmsa;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eq p2, p1, :cond_0

    .line 5
    .line 6
    iput-object p1, p0, Lnko;->i:Lmsa;

    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    :cond_0
    return v0
.end method

.method public final a(Lmsa;Z)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Lnko;->H(Lmsa;Z)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    invoke-virtual {p0, p1}, Lmuf;->A(Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method protected final t(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)I
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getTag()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p1, p0, Ljava/lang/String;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    check-cast p0, Ljava/lang/String;

    .line 10
    .line 11
    const-string p1, "for-al-rambler"

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const p0, 0x7f0e06f9

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const p0, 0x7f0e06f8

    .line 24
    .line 25
    .line 26
    :goto_0
    return p0
.end method
