.class public final Lsrk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsrq;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lsrk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Lsrc;)Lvgg;
    .locals 1

    .line 1
    iget p0, p0, Lsrk;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    new-instance p0, Lsry;

    .line 9
    .line 10
    iget-object p1, p1, Lsrc;->c:Ltad;

    .line 11
    .line 12
    invoke-direct {p0, p1}, Lsry;-><init>(Ltad;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance p0, Lsri;

    .line 17
    .line 18
    iget-object v0, p1, Lsrc;->h:Lacjv;

    .line 19
    .line 20
    iget-object p1, p1, Lsrc;->g:Lacjv;

    .line 21
    .line 22
    invoke-direct {p0, v0, p1}, Lsri;-><init>(Lacjv;Lacjv;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    new-instance p0, Lsrl;

    .line 27
    .line 28
    iget-object p1, p1, Lsrc;->h:Lacjv;

    .line 29
    .line 30
    invoke-direct {p0, p1}, Lsrl;-><init>(Lacjv;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    return-object p0
.end method
