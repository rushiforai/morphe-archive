.class public final synthetic Lujg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwut;


# instance fields
.field public final synthetic a:Luen;


# direct methods
.method public synthetic constructor <init>(Luen;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lujg;->a:Luen;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lwuu;)V
    .locals 2

    .line 1
    iget v0, p1, Lwuu;->a:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x3

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lujg;->a:Luen;

    .line 13
    .line 14
    invoke-virtual {p1}, Lwuu;->getKey()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {p0, p1}, Luen;->a(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method
