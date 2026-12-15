.class public final synthetic Lqfn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lslg;


# virtual methods
.method public final a(Landroid/os/Parcel;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    check-cast p2, Lqey;

    .line 2
    .line 3
    sget-object p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a:Lxhg;

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const-string p0, "parcel"

    .line 8
    .line 9
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    if-nez p2, :cond_1

    .line 13
    .line 14
    const-string p0, "data"

    .line 15
    .line 16
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    :cond_1
    invoke-virtual {p2, p1, p3}, Lqey;->writeToParcel(Landroid/os/Parcel;I)V

    .line 20
    .line 21
    .line 22
    return-void
.end method
