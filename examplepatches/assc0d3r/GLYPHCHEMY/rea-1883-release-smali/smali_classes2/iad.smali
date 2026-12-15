.class public final synthetic Liad;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/IntFunction;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z


# direct methods
.method public synthetic constructor <init>(ZI)V
    .locals 0

    .line 1
    iput p2, p0, Liad;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-boolean p1, p0, Liad;->a:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(I)Ljava/lang/Object;
    .locals 0

    .line 1
    iget p1, p0, Liad;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    sget-object p1, Liaq;->a:Lxhg;

    .line 6
    .line 7
    new-instance p1, Lovg;

    .line 8
    .line 9
    iget-boolean p0, p0, Liad;->a:Z

    .line 10
    .line 11
    invoke-direct {p1, p0}, Lovg;-><init>(Z)V

    .line 12
    .line 13
    .line 14
    new-instance p0, Libn;

    .line 15
    .line 16
    invoke-direct {p0, p1}, Libn;-><init>(Lovg;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    sget-object p1, Liaq;->a:Lxhg;

    .line 21
    .line 22
    new-instance p1, Lovg;

    .line 23
    .line 24
    iget-boolean p0, p0, Liad;->a:Z

    .line 25
    .line 26
    invoke-direct {p1, p0}, Lovg;-><init>(Z)V

    .line 27
    .line 28
    .line 29
    move-object p0, p1

    .line 30
    :goto_0
    return-object p0
.end method
