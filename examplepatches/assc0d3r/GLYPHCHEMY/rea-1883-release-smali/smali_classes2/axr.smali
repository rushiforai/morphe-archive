.class public final synthetic Laxr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lasp;


# instance fields
.field public final synthetic a:Laxs;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Latk;

.field public final synthetic e:Lasz;

.field public final synthetic f:Lasz;


# direct methods
.method public synthetic constructor <init>(Laxs;Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laxr;->a:Laxs;

    .line 5
    .line 6
    iput-object p2, p0, Laxr;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Laxr;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Laxr;->d:Latk;

    .line 11
    .line 12
    iput-object p5, p0, Laxr;->e:Lasz;

    .line 13
    .line 14
    iput-object p6, p0, Laxr;->f:Lasz;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Lasu;)V
    .locals 6

    .line 1
    iget-object v0, p0, Laxr;->a:Laxs;

    .line 2
    .line 3
    invoke-virtual {v0}, Lans;->C()Laqf;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object v5, p0, Laxr;->f:Lasz;

    .line 10
    .line 11
    iget-object v4, p0, Laxr;->e:Lasz;

    .line 12
    .line 13
    iget-object v3, p0, Laxr;->d:Latk;

    .line 14
    .line 15
    iget-object v2, p0, Laxr;->c:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v1, p0, Laxr;->b:Ljava/lang/String;

    .line 18
    .line 19
    const-string p0, "SESSION_ERROR_SURFACE_NEEDS_RESET"

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    const-string p0, "StreamSharing"

    .line 25
    .line 26
    const-string p1, "SessionConfig onError: error = SESSION_ERROR_SURFACE_NEEDS_RESET"

    .line 27
    .line 28
    invoke-static {p0, p1}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual/range {v0 .. v5}, Laxs;->m(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Lans;->K()V

    .line 35
    .line 36
    .line 37
    iget-object p0, v0, Laxs;->a:Laxx;

    .line 38
    .line 39
    invoke-virtual {p0}, Laxx;->f()V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method
