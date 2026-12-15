.class public final Lilh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lpac;

.field public final b:Ljava/util/ArrayDeque;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayDeque;

    .line 5
    .line 6
    const/4 v1, 0x3

    .line 7
    invoke-direct {v0, v1}, Ljava/util/ArrayDeque;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lilh;->b:Ljava/util/ArrayDeque;

    .line 11
    .line 12
    return-void
.end method

.method public static a(Lojj;)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, -0xea62

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lojj;->g()Lqey;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 18
    .line 19
    instance-of v0, p0, Ljava/lang/CharSequence;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    check-cast p0, Ljava/lang/CharSequence;

    .line 24
    .line 25
    const-string v0, "\n"

    .line 26
    .line 27
    invoke-static {v0, p0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-nez p0, :cond_0

    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    :cond_0
    return v2
.end method
