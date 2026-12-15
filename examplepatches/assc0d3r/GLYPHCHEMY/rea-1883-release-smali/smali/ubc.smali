.class public final Lubc;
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

.field private final h:Labug;

.field private final i:Labug;

.field private final j:Labug;

.field private final k:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubc;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lubc;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lubc;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lubc;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lubc;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Lubc;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Lubc;->g:Labug;

    .line 17
    .line 18
    iput-object p8, p0, Lubc;->h:Labug;

    .line 19
    .line 20
    iput-object p9, p0, Lubc;->i:Labug;

    .line 21
    .line 22
    iput-object p10, p0, Lubc;->j:Labug;

    .line 23
    .line 24
    iput-object p11, p0, Lubc;->k:Labug;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()Lubb;
    .locals 10

    .line 1
    iget-object v0, p0, Lubc;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lubc;->b:Labug;

    .line 9
    .line 10
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lvki;

    .line 15
    .line 16
    iget-object v0, p0, Lubc;->c:Labug;

    .line 17
    .line 18
    check-cast v0, Lucc;

    .line 19
    .line 20
    invoke-virtual {v0}, Lucc;->a()Lucb;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    iget-object v0, p0, Lubc;->d:Labug;

    .line 25
    .line 26
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    move-object v2, v0

    .line 31
    check-cast v2, Lubo;

    .line 32
    .line 33
    iget-object v0, p0, Lubc;->e:Labug;

    .line 34
    .line 35
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    move-object v3, v0

    .line 40
    check-cast v3, Lubo;

    .line 41
    .line 42
    iget-object v0, p0, Lubc;->f:Labug;

    .line 43
    .line 44
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    move-object v4, v0

    .line 49
    check-cast v4, Landroid/net/Uri;

    .line 50
    .line 51
    iget-object v0, p0, Lubc;->g:Labug;

    .line 52
    .line 53
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    move-object v5, v0

    .line 58
    check-cast v5, Landroid/net/Uri;

    .line 59
    .line 60
    iget-object v0, p0, Lubc;->h:Labug;

    .line 61
    .line 62
    check-cast v0, Lubn;

    .line 63
    .line 64
    invoke-virtual {v0}, Lubn;->a()Lucg;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    iget-object v0, p0, Lubc;->i:Labug;

    .line 69
    .line 70
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    move-object v7, v0

    .line 75
    check-cast v7, Lysr;

    .line 76
    .line 77
    iget-object v0, p0, Lubc;->j:Labug;

    .line 78
    .line 79
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    move-object v8, v0

    .line 84
    check-cast v8, Ljava/util/concurrent/Executor;

    .line 85
    .line 86
    iget-object p0, p0, Lubc;->k:Labug;

    .line 87
    .line 88
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    move-object v9, p0

    .line 93
    check-cast v9, Ltxg;

    .line 94
    .line 95
    new-instance v0, Lubb;

    .line 96
    .line 97
    invoke-direct/range {v0 .. v9}, Lubb;-><init>(Lucb;Lubo;Lubo;Landroid/net/Uri;Landroid/net/Uri;Lucg;Lysr;Ljava/util/concurrent/Executor;Ltxg;)V

    .line 98
    .line 99
    .line 100
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lubc;->a()Lubb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
