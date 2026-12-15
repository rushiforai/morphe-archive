.class public final Lviv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacsc;


# instance fields
.field private final a:Lacsc;

.field private final b:Lvin;


# direct methods
.method public constructor <init>(Lacsc;Lvin;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lviv;->a:Lacsc;

    .line 5
    .line 6
    iput-object p2, p0, Lviv;->b:Lvin;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lviv;->a:Lacsc;

    .line 2
    .line 3
    invoke-interface {p0}, Lacsc;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lviv;->a:Lacsc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacsc;->b(Ljava/lang/Throwable;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Labjf;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lviv;->d(Labjf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Labjf;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lviv;->b:Lvin;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lvin;->a(Labjf;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lviv;->a:Lacsc;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Lacsc;->c(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
