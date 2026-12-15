.class public final Lmna;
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


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmna;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lmna;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lmna;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lmna;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lmna;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Lmna;->f:Labug;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a()Lmmz;
    .locals 9

    .line 1
    iget-object v0, p0, Lmna;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v0, p0, Lmna;->b:Labug;

    .line 10
    .line 11
    invoke-static {}, Ljfp;->a()Lmmu;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    move-object v3, v0

    .line 20
    check-cast v3, Lmmh;

    .line 21
    .line 22
    iget-object v0, p0, Lmna;->c:Labug;

    .line 23
    .line 24
    check-cast v0, Leue;

    .line 25
    .line 26
    invoke-virtual {v0}, Leue;->a()Lj$/util/Optional;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    iget-object v0, p0, Lmna;->d:Labug;

    .line 31
    .line 32
    check-cast v0, Labuc;

    .line 33
    .line 34
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 35
    .line 36
    move-object v5, v0

    .line 37
    check-cast v5, Lj$/util/Optional;

    .line 38
    .line 39
    iget-object v0, p0, Lmna;->e:Labug;

    .line 40
    .line 41
    invoke-static {}, Lnqj;->b()Lycf;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    check-cast v0, Leue;

    .line 46
    .line 47
    invoke-virtual {v0}, Leue;->a()Lj$/util/Optional;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    iget-object p0, p0, Lmna;->f:Labug;

    .line 52
    .line 53
    check-cast p0, Labuc;

    .line 54
    .line 55
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 56
    .line 57
    move-object v8, p0

    .line 58
    check-cast v8, Lj$/util/Optional;

    .line 59
    .line 60
    new-instance v0, Lmmz;

    .line 61
    .line 62
    invoke-direct/range {v0 .. v8}, Lmmz;-><init>(Landroid/content/Context;Lmmu;Lmmh;Lj$/util/Optional;Lj$/util/Optional;Lyce;Lj$/util/Optional;Lj$/util/Optional;)V

    .line 63
    .line 64
    .line 65
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmna;->a()Lmmz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
