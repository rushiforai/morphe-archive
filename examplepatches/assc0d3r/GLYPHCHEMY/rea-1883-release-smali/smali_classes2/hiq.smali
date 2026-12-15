.class final Lhiq;
.super Lrjg;
.source "PG"


# instance fields
.field final synthetic a:Lhit;


# direct methods
.method public constructor <init>(Lhit;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhiq;->a:Lhit;

    .line 5
    .line 6
    invoke-direct {p0}, Lrjg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Lrjh;)V
    .locals 4

    .line 1
    sget-object p1, Lhit;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x46

    .line 10
    .line 11
    const-string v1, "HandwritingOnlineSuperpacks.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingOnlineSuperpacks$1"

    .line 14
    .line 15
    const-string v3, "onNetworkAvailable"

    .line 16
    .line 17
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lxhd;

    .line 22
    .line 23
    invoke-interface {p1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lhiq;->a:Lhit;

    .line 27
    .line 28
    invoke-virtual {p0}, Lhit;->d()V

    .line 29
    .line 30
    .line 31
    return-void
.end method
