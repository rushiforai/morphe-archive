.class final Ladha;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field final synthetic a:Ladhb;

.field final synthetic b:Lacyx;

.field final synthetic c:Ladhe;


# direct methods
.method public constructor <init>(Ladhb;Lacyx;Ladhe;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladha;->a:Ladhb;

    .line 2
    .line 3
    iput-object p2, p0, Ladha;->b:Lacyx;

    .line 4
    .line 5
    iput-object p3, p0, Ladha;->c:Ladhe;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p0, Ladha;->b:Lacyx;

    .line 2
    .line 3
    iget-object v1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v2, Ladke;->a:Ladme;

    .line 6
    .line 7
    if-eq v1, v2, :cond_0

    .line 8
    .line 9
    iget-object v2, p0, Ladha;->a:Ladhb;

    .line 10
    .line 11
    iget-object v2, v2, Ladhb;->b:Lacxw;

    .line 12
    .line 13
    invoke-interface {v2, v1, p1}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_1

    .line 24
    .line 25
    :cond_0
    iput-object p1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object p0, p0, Ladha;->c:Ladhe;

    .line 28
    .line 29
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    sget-object p1, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    if-eq p0, p1, :cond_2

    .line 36
    .line 37
    :cond_1
    sget-object p0, Lactx;->a:Lactx;

    .line 38
    .line 39
    :cond_2
    return-object p0
.end method
