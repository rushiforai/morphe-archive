.class final Lcok;
.super Lcof;
.source "PG"


# instance fields
.field final a:Lcol;


# direct methods
.method public constructor <init>(Lcol;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcof;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcok;->a:Lcol;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final ai(Lcoe;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcok;->a:Lcol;

    .line 2
    .line 3
    iget v1, v0, Lcol;->v:I

    .line 4
    .line 5
    add-int/lit8 v1, v1, -0x1

    .line 6
    .line 7
    iput v1, v0, Lcol;->v:I

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput-boolean v1, v0, Lcol;->w:Z

    .line 13
    .line 14
    invoke-virtual {v0}, Lcoe;->q()V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-virtual {p1, p0}, Lcoe;->z(Lcob;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcok;->a:Lcol;

    .line 2
    .line 3
    iget-boolean v0, p0, Lcol;->w:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcoe;->v()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput-boolean v0, p0, Lcol;->w:Z

    .line 12
    .line 13
    :cond_0
    return-void
.end method
