.class final Lacjo;
.super Lacir;
.source "PG"


# instance fields
.field public final a:Lacgr;

.field private final b:Lacho;


# direct methods
.method public constructor <init>(Lacho;Lacgr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lacir;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacjo;->b:Lacho;

    .line 5
    .line 6
    iput-object p2, p0, Lacjo;->a:Lacgr;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method protected final a()Lacho;
    .locals 0

    .line 1
    iget-object p0, p0, Lacjo;->b:Lacho;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lacce;Lacca;Labyz;[Labzf;)Lachb;
    .locals 1

    .line 1
    iget-object v0, p0, Lacjo;->b:Lacho;

    .line 2
    .line 3
    invoke-interface {v0, p1, p2, p3, p4}, Lacho;->b(Lacce;Lacca;Labyz;[Labzf;)Lachb;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance p2, Lacjn;

    .line 8
    .line 9
    invoke-direct {p2, p0, p1}, Lacjn;-><init>(Lacjo;Lachb;)V

    .line 10
    .line 11
    .line 12
    return-object p2
.end method
