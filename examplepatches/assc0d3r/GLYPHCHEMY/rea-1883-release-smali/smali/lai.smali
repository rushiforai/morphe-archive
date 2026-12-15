.class public final synthetic Llai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llai;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 2

    .line 1
    iget p0, p0, Llai;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    if-eq p0, v0, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-eq p0, v0, :cond_2

    .line 9
    .line 10
    const/4 v0, 0x3

    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const/16 v0, 0xb

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    const/16 v0, 0xc

    .line 18
    .line 19
    if-ne p0, v0, :cond_4

    .line 20
    .line 21
    sget-boolean p0, Lubk;->a:Z

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-boolean p0, Lubk;->a:Z

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    sget p0, Llbi;->j:I

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    sget-object p0, Llba;->a:Ljava/util/regex/Pattern;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_3
    sget-object p0, Lgaf;->a:Lxhg;

    .line 34
    .line 35
    :cond_4
    :goto_0
    return-object v1
.end method
