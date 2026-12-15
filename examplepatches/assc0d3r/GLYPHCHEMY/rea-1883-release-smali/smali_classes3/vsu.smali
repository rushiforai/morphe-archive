.class public final synthetic Lvsu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvsz;


# instance fields
.field public final synthetic a:Lvsv;


# direct methods
.method public synthetic constructor <init>(Lvsv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvsu;->a:Lvsv;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lni;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lvsu;->a:Lvsv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvrp;->m()Lvtf;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const-string p0, "SurveyMultiChoiceFrag"

    .line 10
    .line 11
    const-string p1, "Activity was null, finishing or destroyed while attempting to navigate to the next page. Likely the user rotated the device before the Runnable executed."

    .line 12
    .line 13
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget v1, p1, Lni;->b:I

    .line 18
    .line 19
    iput v1, p0, Lvsv;->al:I

    .line 20
    .line 21
    iget-object v2, p1, Lni;->c:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v2, Ljava/lang/String;

    .line 24
    .line 25
    iput-object v2, p0, Lvsv;->d:Ljava/lang/String;

    .line 26
    .line 27
    iget p1, p1, Lni;->a:I

    .line 28
    .line 29
    iput p1, p0, Lvsv;->e:I

    .line 30
    .line 31
    const/4 p0, 0x4

    .line 32
    if-ne v1, p0, :cond_1

    .line 33
    .line 34
    const/4 p0, 0x1

    .line 35
    invoke-interface {v0, p0}, Lvtf;->aB(Z)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    invoke-interface {v0}, Lvtf;->p()V

    .line 40
    .line 41
    .line 42
    :goto_0
    return-void
.end method
