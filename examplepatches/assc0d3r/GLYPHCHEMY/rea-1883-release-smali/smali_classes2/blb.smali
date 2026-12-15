.class public final Lblb;
.super Lbon;
.source "PG"


# instance fields
.field private final a:Lbku;


# direct methods
.method public constructor <init>(Lbku;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lbon;-><init>([B)V

    .line 3
    .line 4
    .line 5
    iput-object p1, p0, Lblb;->a:Lbku;

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final h(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lblb;->a:Lbku;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lbku;->a(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final i(Landroid/graphics/Typeface;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lblb;->a:Lbku;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lbku;->b(Landroid/graphics/Typeface;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
