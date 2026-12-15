.class public final synthetic Luzr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lactd;


# instance fields
.field public final synthetic a:Lactd;

.field public final synthetic b:Lwsj;

.field public final synthetic c:Lactd;


# direct methods
.method public synthetic constructor <init>(Lactd;Lwsj;Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luzr;->a:Lactd;

    .line 5
    .line 6
    iput-object p2, p0, Luzr;->b:Lwsj;

    .line 7
    .line 8
    iput-object p3, p0, Luzr;->c:Lactd;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 1

    .line 1
    sget v0, Luzu;->f:I

    .line 2
    .line 3
    iget-object v0, p0, Luzr;->a:Lactd;

    .line 4
    .line 5
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Luzr;->b:Lwsj;

    .line 18
    .line 19
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Luzf;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object p0, p0, Luzr;->c:Lactd;

    .line 27
    .line 28
    check-cast p0, Luss;

    .line 29
    .line 30
    invoke-virtual {p0}, Luss;->a()Luzf;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    return-object p0
.end method
