.class public final synthetic Lnft;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyy;


# instance fields
.field public final synthetic a:Lngn;


# direct methods
.method public synthetic constructor <init>(Lngn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnft;->a:Lngn;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 3

    .line 1
    new-instance v0, Lnfv;

    .line 2
    .line 3
    iget-object p0, p0, Lnft;->a:Lngn;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lnfv;-><init>(Lngn;)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lnfw;

    .line 9
    .line 10
    invoke-direct {v1, p0}, Lnfw;-><init>(Lngn;)V

    .line 11
    .line 12
    .line 13
    new-instance p0, Loza;

    .line 14
    .line 15
    invoke-direct {p0}, Loza;-><init>()V

    .line 16
    .line 17
    .line 18
    const v2, 0x7f080235

    .line 19
    .line 20
    .line 21
    iput v2, p0, Loza;->a:I

    .line 22
    .line 23
    const v2, 0x7f140124

    .line 24
    .line 25
    .line 26
    iput v2, p0, Loza;->b:I

    .line 27
    .line 28
    const v2, 0x7f140125

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, v2, v1}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Loza;->a(Landroid/view/View;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method
