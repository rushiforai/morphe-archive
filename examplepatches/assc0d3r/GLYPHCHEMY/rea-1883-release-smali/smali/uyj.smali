.class public final Luyj;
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

.field private final l:Labug;

.field private final m:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luyj;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Luyj;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Luyj;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Luyj;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Luyj;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Luyj;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Luyj;->g:Labug;

    .line 17
    .line 18
    iput-object p8, p0, Luyj;->h:Labug;

    .line 19
    .line 20
    iput-object p9, p0, Luyj;->i:Labug;

    .line 21
    .line 22
    iput-object p10, p0, Luyj;->j:Labug;

    .line 23
    .line 24
    iput-object p11, p0, Luyj;->k:Labug;

    .line 25
    .line 26
    iput-object p12, p0, Luyj;->l:Labug;

    .line 27
    .line 28
    iput-object p13, p0, Luyj;->m:Labug;

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 14

    .line 1
    iget-object v0, p0, Luyj;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luwh;

    .line 4
    .line 5
    invoke-virtual {v0}, Luwh;->a()Lvet;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v0, p0, Luyj;->b:Labug;

    .line 10
    .line 11
    check-cast v0, Luch;

    .line 12
    .line 13
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iget-object v0, p0, Luyj;->c:Labug;

    .line 18
    .line 19
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    move-object v3, v0

    .line 24
    check-cast v3, Lucg;

    .line 25
    .line 26
    iget-object v0, p0, Luyj;->d:Labug;

    .line 27
    .line 28
    invoke-static {v0}, Labua;->a(Labug;)Labso;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    iget-object v0, p0, Luyj;->e:Labug;

    .line 33
    .line 34
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iget-object v5, p0, Luyj;->h:Labug;

    .line 39
    .line 40
    invoke-interface {v5}, Labug;->get()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    move-object v8, v5

    .line 45
    check-cast v8, Ljava/util/concurrent/Executor;

    .line 46
    .line 47
    iget-object v5, p0, Luyj;->m:Labug;

    .line 48
    .line 49
    check-cast v5, Labuc;

    .line 50
    .line 51
    iget-object v5, v5, Labuc;->a:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v6, p0, Luyj;->i:Labug;

    .line 54
    .line 55
    check-cast v6, Luzd;

    .line 56
    .line 57
    invoke-virtual {v6}, Luzd;->a()Luci;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    iget-object v6, p0, Luyj;->k:Labug;

    .line 62
    .line 63
    check-cast v6, Luys;

    .line 64
    .line 65
    invoke-virtual {v6}, Luys;->a()Lucn;

    .line 66
    .line 67
    .line 68
    move-result-object v11

    .line 69
    iget-object v6, p0, Luyj;->l:Labug;

    .line 70
    .line 71
    check-cast v6, Luyu;

    .line 72
    .line 73
    invoke-virtual {v6}, Luyu;->a()Luyt;

    .line 74
    .line 75
    .line 76
    move-result-object v12

    .line 77
    move-object v13, v5

    .line 78
    check-cast v13, Lwrk;

    .line 79
    .line 80
    move-object v5, v0

    .line 81
    new-instance v0, Luyi;

    .line 82
    .line 83
    check-cast v5, Luyf;

    .line 84
    .line 85
    iget-object v6, p0, Luyj;->f:Labug;

    .line 86
    .line 87
    iget-object v7, p0, Luyj;->g:Labug;

    .line 88
    .line 89
    iget-object v10, p0, Luyj;->j:Labug;

    .line 90
    .line 91
    invoke-direct/range {v0 .. v13}, Luyi;-><init>(Lvet;Landroid/content/Context;Lucg;Labso;Luyf;Lactd;Lactd;Ljava/util/concurrent/Executor;Luci;Lactd;Lucn;Luyt;Lwrk;)V

    .line 92
    .line 93
    .line 94
    return-object v0
.end method
