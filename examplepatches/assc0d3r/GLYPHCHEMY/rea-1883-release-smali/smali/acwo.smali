.class public abstract Lacwo;
.super Lacwm;
.source "PG"


# instance fields
.field private final a:Lacwc;

.field public transient x:Lacvx;


# direct methods
.method public constructor <init>(Lacvx;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Lacvx;->dm()Lacwc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    :goto_0
    invoke-direct {p0, p1, v0}, Lacwo;-><init>(Lacvx;Lacwc;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lacvx;Lacwc;)V
    .locals 0

    .line 13
    invoke-direct {p0, p1}, Lacwm;-><init>(Lacvx;)V

    iput-object p2, p0, Lacwo;->a:Lacwc;

    return-void
.end method


# virtual methods
.method public dm()Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Lacwo;->a:Lacwc;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lacyo;->g()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-object p0
.end method

.method protected e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lacwo;->x:Lacvx;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    if-eq v0, p0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lacwo;->dm()Lacwc;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    sget-object v2, Lacvy;->b:Lcin;

    .line 12
    .line 13
    invoke-interface {v1, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    invoke-static {}, Lacyo;->g()V

    .line 20
    .line 21
    .line 22
    :cond_0
    check-cast v1, Lacvy;

    .line 23
    .line 24
    invoke-interface {v1, v0}, Lacvy;->dz(Lacvx;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    sget-object v0, Lacwn;->a:Lacwn;

    .line 28
    .line 29
    iput-object v0, p0, Lacwo;->x:Lacvx;

    .line 30
    .line 31
    return-void
.end method
