.class public final Lmms;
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
    iput-object p1, p0, Lmms;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lmms;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Lmms;->c:Labug;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lmmr;
    .locals 4

    .line 1
    iget-object v0, p0, Lmms;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lmms;->b:Labug;

    .line 10
    .line 11
    invoke-static {}, Lnqj;->a()Lycf;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v1, Lmna;

    .line 16
    .line 17
    invoke-virtual {v1}, Lmna;->a()Lmmz;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-object p0, p0, Lmms;->c:Labug;

    .line 22
    .line 23
    check-cast p0, Labuc;

    .line 24
    .line 25
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lwrk;

    .line 28
    .line 29
    new-instance v3, Lmmr;

    .line 30
    .line 31
    invoke-direct {v3, v0, v2, v1, p0}, Lmmr;-><init>(Landroid/content/Context;Lyce;Lmmz;Lwrk;)V

    .line 32
    .line 33
    .line 34
    return-object v3
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmms;->a()Lmmr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
