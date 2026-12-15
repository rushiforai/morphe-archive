.class final Lqbi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltzg;


# instance fields
.field private final a:Lwsj;

.field private final b:Lwsj;


# direct methods
.method public constructor <init>(Lwsj;Lwsj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqbi;->a:Lwsj;

    .line 5
    .line 6
    iput-object p2, p0, Lqbi;->b:Lwsj;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ltzf;)Lycb;
    .locals 1

    .line 1
    sget-object v0, Lqbj;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lqbi;->b:Lwsj;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lqbi;->a:Lwsj;

    .line 19
    .line 20
    :goto_0
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ltzg;

    .line 25
    .line 26
    invoke-interface {p0, p1}, Ltzg;->a(Ltzf;)Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method
