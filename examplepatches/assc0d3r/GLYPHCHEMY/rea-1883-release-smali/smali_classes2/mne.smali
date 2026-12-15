.class public final synthetic Lmne;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmnd;


# instance fields
.field public final synthetic a:Lmnd;

.field public final synthetic b:Lmnd;

.field public final synthetic c:Lmnd;


# direct methods
.method public synthetic constructor <init>(Lmnd;Lmnd;Lmnd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmne;->a:Lmnd;

    .line 5
    .line 6
    iput-object p2, p0, Lmne;->b:Lmnd;

    .line 7
    .line 8
    iput-object p3, p0, Lmne;->c:Lmnd;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmne;->a:Lmnd;

    .line 2
    .line 3
    check-cast p1, Ljava/lang/Float;

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lmnd;->a(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lmne;->b:Lmnd;

    .line 9
    .line 10
    invoke-interface {v0, p1}, Lmnd;->a(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lmne;->c:Lmnd;

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lmnd;->a(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method
