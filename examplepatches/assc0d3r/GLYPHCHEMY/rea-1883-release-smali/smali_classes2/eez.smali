.class final Leez;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Leey;


# instance fields
.field final synthetic a:Lcdc;

.field final synthetic b:Ljcv;


# direct methods
.method public constructor <init>(Ljcv;Lcdc;)V
    .locals 0

    .line 1
    iput-object p2, p0, Leez;->a:Lcdc;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Leez;->b:Ljcv;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final m()V
    .locals 1

    .line 1
    iget-object v0, p0, Leez;->b:Ljcv;

    .line 2
    .line 3
    iget-object v0, v0, Ljcv;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Leez;->a:Lcdc;

    .line 6
    .line 7
    invoke-interface {v0, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final n()V
    .locals 0

    .line 1
    return-void
.end method

.method public final o()V
    .locals 0

    .line 1
    return-void
.end method
