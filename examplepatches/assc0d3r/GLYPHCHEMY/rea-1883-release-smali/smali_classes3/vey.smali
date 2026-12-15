.class public final synthetic Lvey;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvew;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lvey;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lvfa;)V
    .locals 0

    .line 1
    iget p0, p0, Lvey;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lvfa;->b()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-boolean p0, p1, Lvfa;->e:Z

    .line 10
    .line 11
    if-eqz p0, :cond_1

    .line 12
    .line 13
    invoke-virtual {p1}, Lvfa;->d()V

    .line 14
    .line 15
    .line 16
    :cond_1
    :goto_0
    return-void
.end method
