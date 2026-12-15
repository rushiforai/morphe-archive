.class public final Lkoh;
.super Lpgl;
.source "PG"


# instance fields
.field final synthetic a:Lrrg;


# direct methods
.method public constructor <init>(Lrrg;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkoh;->a:Lrrg;

    .line 5
    .line 6
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lpfx;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lkoh;->a:Lrrg;

    .line 2
    .line 3
    const-wide/16 v0, 0x7d0

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Lrrg;->t(J)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
