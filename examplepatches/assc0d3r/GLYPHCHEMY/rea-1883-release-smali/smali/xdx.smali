.class public abstract Lxdx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Comparator;


# direct methods
.method protected constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static b(Ljava/util/Comparator;)Lxdx;
    .locals 1

    .line 1
    instance-of v0, p0, Lxdx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lxdx;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Lwwu;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Lwwu;-><init>(Ljava/util/Comparator;)V

    .line 11
    .line 12
    .line 13
    move-object p0, v0

    .line 14
    :goto_0
    return-object p0
.end method


# virtual methods
.method public a()Lxdx;
    .locals 1

    .line 1
    new-instance v0, Lxem;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lxem;-><init>(Lxdx;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final c()Lxdx;
    .locals 2

    .line 1
    new-instance v0, Lvnj;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lvnj;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v1, Lwvz;

    .line 8
    .line 9
    invoke-direct {v1, v0, p0}, Lwvz;-><init>(Lwqz;Lxdx;)V

    .line 10
    .line 11
    .line 12
    return-object v1
.end method

.method public abstract compare(Ljava/lang/Object;Ljava/lang/Object;)I
.end method
