.class public final Lvch;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;

.field private final d:Labug;

.field private final e:Labug;

.field private final f:Labug;

.field private final g:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvch;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lvch;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lvch;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lvch;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lvch;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Lvch;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Lvch;->g:Labug;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Lvcg;
    .locals 9

    .line 1
    iget-object v0, p0, Lvch;->c:Labug;

    .line 2
    .line 3
    check-cast v0, Labuc;

    .line 4
    .line 5
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v1, p0, Lvch;->a:Labug;

    .line 8
    .line 9
    check-cast v1, Luch;

    .line 10
    .line 11
    invoke-virtual {v1}, Luch;->a()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget-object v1, p0, Lvch;->b:Labug;

    .line 16
    .line 17
    check-cast v1, Lvce;

    .line 18
    .line 19
    invoke-virtual {v1}, Lvce;->a()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    move-object v4, v0

    .line 24
    check-cast v4, Lwrk;

    .line 25
    .line 26
    iget-object v0, p0, Lvch;->d:Labug;

    .line 27
    .line 28
    check-cast v0, Labuc;

    .line 29
    .line 30
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 31
    .line 32
    move-object v5, v0

    .line 33
    check-cast v5, Lwrk;

    .line 34
    .line 35
    iget-object v0, p0, Lvch;->e:Labug;

    .line 36
    .line 37
    check-cast v0, Labuc;

    .line 38
    .line 39
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 40
    .line 41
    move-object v6, v0

    .line 42
    check-cast v6, Lwrk;

    .line 43
    .line 44
    iget-object v0, p0, Lvch;->f:Labug;

    .line 45
    .line 46
    check-cast v0, Labuc;

    .line 47
    .line 48
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 49
    .line 50
    move-object v7, v0

    .line 51
    check-cast v7, Lwrk;

    .line 52
    .line 53
    iget-object p0, p0, Lvch;->g:Labug;

    .line 54
    .line 55
    check-cast p0, Labuc;

    .line 56
    .line 57
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 58
    .line 59
    move-object v8, p0

    .line 60
    check-cast v8, Lwrk;

    .line 61
    .line 62
    new-instance v1, Lvcg;

    .line 63
    .line 64
    invoke-direct/range {v1 .. v8}, Lvcg;-><init>(Landroid/content/Context;Ljava/lang/String;Lwrk;Lwrk;Lwrk;Lwrk;Lwrk;)V

    .line 65
    .line 66
    .line 67
    return-object v1
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lvch;->a()Lvcg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
