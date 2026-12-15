.class public final Lusl;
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
    iput-object p1, p0, Lusl;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lusl;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lusl;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Lusl;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Lusl;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Lusl;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Lusl;->g:Labug;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Lusk;
    .locals 8

    .line 1
    iget-object v0, p0, Lusl;->a:Labug;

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
    iget-object v0, p0, Lusl;->e:Labug;

    .line 11
    .line 12
    check-cast v0, Labuc;

    .line 13
    .line 14
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 15
    .line 16
    move-object v5, v0

    .line 17
    check-cast v5, Lwrk;

    .line 18
    .line 19
    iget-object v0, p0, Lusl;->f:Labug;

    .line 20
    .line 21
    check-cast v0, Labuc;

    .line 22
    .line 23
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 24
    .line 25
    move-object v6, v0

    .line 26
    check-cast v6, Lwrk;

    .line 27
    .line 28
    iget-object v0, p0, Lusl;->g:Labug;

    .line 29
    .line 30
    check-cast v0, Luuw;

    .line 31
    .line 32
    invoke-virtual {v0}, Luuw;->a()Luuv;

    .line 33
    .line 34
    .line 35
    move-result-object v7

    .line 36
    iget-object v2, p0, Lusl;->b:Labug;

    .line 37
    .line 38
    iget-object v3, p0, Lusl;->c:Labug;

    .line 39
    .line 40
    iget-object v4, p0, Lusl;->d:Labug;

    .line 41
    .line 42
    new-instance v0, Lusk;

    .line 43
    .line 44
    invoke-direct/range {v0 .. v7}, Lusk;-><init>(Lust;Lactd;Lactd;Lactd;Lwrk;Lwrk;Luuv;)V

    .line 45
    .line 46
    .line 47
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lusl;->a()Lusk;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
