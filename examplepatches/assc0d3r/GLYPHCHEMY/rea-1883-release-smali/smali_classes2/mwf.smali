.class public final synthetic Lmwf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field public final synthetic a:Lmwq;


# direct methods
.method public synthetic constructor <init>(Lmwq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmwf;->a:Lmwq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final m(Lojj;)Z
    .locals 4

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const v0, -0x9c48

    .line 6
    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    const v0, -0x9c43

    .line 11
    .line 12
    .line 13
    if-ne p1, v0, :cond_1

    .line 14
    .line 15
    :cond_0
    iget-object p0, p0, Lmwf;->a:Lmwq;

    .line 16
    .line 17
    sget-object p1, Lmwq;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxhd;

    .line 24
    .line 25
    const/16 v0, 0x1eb

    .line 26
    .line 27
    const-string v1, "AccessPointsCustomizationHintHandlerModule.java"

    .line 28
    .line 29
    const-string v2, "com/google/android/libraries/inputmethod/accesspoint/hint/AccessPointsCustomizationHintHandlerModule"

    .line 30
    .line 31
    const-string v3, "consumeEventInternal"

    .line 32
    .line 33
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxhd;

    .line 38
    .line 39
    const-string v0, "Receive starting customize state event, don\'t show banner forever"

    .line 40
    .line 41
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lmwq;->z()V

    .line 45
    .line 46
    .line 47
    const/4 p1, 0x1

    .line 48
    invoke-virtual {p0, p1}, Lmwq;->w(Z)V

    .line 49
    .line 50
    .line 51
    :cond_1
    const/4 p0, 0x0

    .line 52
    return p0
.end method
