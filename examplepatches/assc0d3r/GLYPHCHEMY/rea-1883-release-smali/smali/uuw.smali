.class public final Luuw;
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


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luuw;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Luuw;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Luuw;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Luuw;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Luuw;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Luuw;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Luuw;->g:Labug;

    .line 17
    .line 18
    iput-object p8, p0, Luuw;->h:Labug;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Luuv;
    .locals 8

    .line 1
    iget-object v0, p0, Luuw;->a:Labug;

    .line 2
    .line 3
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Lust;

    .line 9
    .line 10
    iget-object v0, p0, Luuw;->b:Labug;

    .line 11
    .line 12
    check-cast v0, Leud;

    .line 13
    .line 14
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iget-object v0, p0, Luuw;->c:Labug;

    .line 19
    .line 20
    check-cast v0, Leud;

    .line 21
    .line 22
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Luuw;->d:Labug;

    .line 26
    .line 27
    check-cast v0, Labuc;

    .line 28
    .line 29
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 30
    .line 31
    move-object v3, v0

    .line 32
    check-cast v3, Lwrk;

    .line 33
    .line 34
    iget-object v0, p0, Luuw;->g:Labug;

    .line 35
    .line 36
    check-cast v0, Labuc;

    .line 37
    .line 38
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v4, p0, Luuw;->e:Labug;

    .line 41
    .line 42
    check-cast v4, Leud;

    .line 43
    .line 44
    invoke-virtual {v4}, Leud;->a()Lwrk;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    move-object v6, v0

    .line 49
    check-cast v6, Lwrk;

    .line 50
    .line 51
    iget-object v0, p0, Luuw;->h:Labug;

    .line 52
    .line 53
    check-cast v0, Luch;

    .line 54
    .line 55
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 56
    .line 57
    .line 58
    move-result-object v7

    .line 59
    iget-object v5, p0, Luuw;->f:Labug;

    .line 60
    .line 61
    new-instance v0, Luuv;

    .line 62
    .line 63
    invoke-direct/range {v0 .. v7}, Luuv;-><init>(Lust;Lwrk;Lwrk;Lwrk;Lactd;Lwrk;Landroid/content/Context;)V

    .line 64
    .line 65
    .line 66
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Luuw;->a()Luuv;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
