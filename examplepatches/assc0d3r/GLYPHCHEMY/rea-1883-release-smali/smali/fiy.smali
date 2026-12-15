.class public final Lfiy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;

.field private final c:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfiy;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lfiy;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lfiy;->c:Labug;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lfiu;
    .locals 6

    .line 1
    iget-object v0, p0, Lfiy;->a:Labug;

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
    invoke-static {}, Lppx;->a()Lqhw;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    iget-object v0, p0, Lfiy;->b:Labug;

    .line 14
    .line 15
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    move-object v3, v0

    .line 20
    check-cast v3, Lqhs;

    .line 21
    .line 22
    new-instance v4, Lfhf;

    .line 23
    .line 24
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lfiy;->c:Labug;

    .line 28
    .line 29
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    move-object v5, p0

    .line 34
    check-cast v5, Lfin;

    .line 35
    .line 36
    new-instance v0, Lfiu;

    .line 37
    .line 38
    invoke-direct/range {v0 .. v5}, Lfiu;-><init>(Landroid/content/Context;Lqhw;Lqhs;Lfhf;Lfin;)V

    .line 39
    .line 40
    .line 41
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lfiy;->a()Lfiu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
