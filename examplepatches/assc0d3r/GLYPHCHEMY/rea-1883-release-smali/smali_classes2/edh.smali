.class final Ledh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lecn;


# instance fields
.field private final a:Ledg;

.field private final b:Leha;


# direct methods
.method public constructor <init>(Ledg;Leha;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ledh;->a:Ledg;

    .line 5
    .line 6
    iput-object p2, p0, Ledh;->b:Leha;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ldys;Landroid/graphics/Bitmap;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ledh;->b:Leha;

    .line 2
    .line 3
    iget-object p0, p0, Leha;->c:Ljava/io/IOException;

    .line 4
    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    if-eqz p2, :cond_0

    .line 8
    .line 9
    invoke-interface {p1, p2}, Ldys;->d(Landroid/graphics/Bitmap;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    throw p0

    .line 13
    :cond_1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Ledh;->a:Ledg;

    .line 2
    .line 3
    invoke-virtual {p0}, Ledg;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
