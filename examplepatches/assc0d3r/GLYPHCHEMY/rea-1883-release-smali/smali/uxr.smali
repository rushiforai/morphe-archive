.class public final Luxr;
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
    iput-object p1, p0, Luxr;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Luxr;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Luxr;->c:Labug;

    .line 9
    .line 10
    iput-object p4, p0, Luxr;->d:Labug;

    .line 11
    .line 12
    iput-object p5, p0, Luxr;->e:Labug;

    .line 13
    .line 14
    iput-object p6, p0, Luxr;->f:Labug;

    .line 15
    .line 16
    iput-object p7, p0, Luxr;->g:Labug;

    .line 17
    .line 18
    iput-object p8, p0, Luxr;->h:Labug;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Luxq;
    .locals 9

    .line 1
    iget-object v0, p0, Luxr;->a:Labug;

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
    iget-object v0, p0, Luxr;->b:Labug;

    .line 10
    .line 11
    check-cast v0, Lutf;

    .line 12
    .line 13
    invoke-virtual {v0}, Lutf;->a()Lvbf;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iget-object v0, p0, Luxr;->c:Labug;

    .line 18
    .line 19
    check-cast v0, Labui;

    .line 20
    .line 21
    invoke-virtual {v0}, Labui;->a()Ljava/util/Set;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    iget-object v4, p0, Luxr;->d:Labug;

    .line 26
    .line 27
    iget-object v5, p0, Luxr;->e:Labug;

    .line 28
    .line 29
    iget-object v6, p0, Luxr;->f:Labug;

    .line 30
    .line 31
    iget-object v7, p0, Luxr;->g:Labug;

    .line 32
    .line 33
    iget-object v8, p0, Luxr;->h:Labug;

    .line 34
    .line 35
    new-instance v0, Luxq;

    .line 36
    .line 37
    invoke-direct/range {v0 .. v8}, Luxq;-><init>(Landroid/content/Context;Lvbf;Ljava/util/Set;Lactd;Lactd;Lactd;Lactd;Lactd;)V

    .line 38
    .line 39
    .line 40
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Luxr;->a()Luxq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
