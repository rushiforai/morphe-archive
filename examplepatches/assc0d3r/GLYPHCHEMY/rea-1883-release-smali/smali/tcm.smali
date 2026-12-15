.class public final Ltcm;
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
    iput-object p1, p0, Ltcm;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Ltcm;->b:Labug;

    .line 7
    .line 8
    iput-object p3, p0, Ltcm;->c:Labug;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Laalr;
    .locals 6

    .line 1
    iget-object v0, p0, Ltcm;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Ltaw;

    .line 4
    .line 5
    invoke-virtual {v0}, Ltaw;->a()Limy;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v0, p0, Ltcm;->b:Labug;

    .line 10
    .line 11
    check-cast v0, Ltcu;

    .line 12
    .line 13
    invoke-virtual {v0}, Ltcu;->a()Ltct;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    iget-object p0, p0, Ltcm;->c:Labug;

    .line 18
    .line 19
    check-cast p0, Ltcb;

    .line 20
    .line 21
    invoke-virtual {p0}, Ltcb;->a()Ltca;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    new-instance v4, Lsza;

    .line 26
    .line 27
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lnqj;->c()Lycf;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    new-instance v0, Laalr;

    .line 35
    .line 36
    invoke-direct/range {v0 .. v5}, Laalr;-><init>(Limy;Ltct;Ltby;Lsza;Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ltcm;->a()Laalr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
