.class final Lbvm;
.super Lbwb;
.source "PG"


# instance fields
.field final synthetic a:Lbwc;


# direct methods
.method public constructor <init>(Lbwc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbvm;->a:Lbwc;

    .line 2
    .line 3
    invoke-direct {p0}, Lbwb;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)F
    .locals 0

    .line 1
    iget-object p0, p0, Lbvm;->a:Lbwc;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbwc;->a()F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b(Ljava/lang/Object;F)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbvm;->a:Lbwc;

    .line 2
    .line 3
    invoke-virtual {p0, p2}, Lbwc;->b(F)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
