.class public final synthetic Lrry;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrrz;


# instance fields
.field public final synthetic a:Lrrd;


# direct methods
.method public synthetic constructor <init>(Lrrd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrry;->a:Lrrd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lrrw;
    .locals 1

    .line 1
    iget-object p0, p0, Lrry;->a:Lrrd;

    .line 2
    .line 3
    iget-object p0, p0, Lrrd;->b:Lrrc;

    .line 4
    .line 5
    instance-of v0, p0, Lrrz;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0}, Lrrz;->a()Lrrw;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method
