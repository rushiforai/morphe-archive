.class final Laaza;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Iterator;


# instance fields
.field final synthetic a:Laazc;

.field private b:I


# direct methods
.method public constructor <init>(Laazc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laaza;->a:Laazc;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const/4 p1, -0x1

    .line 10
    iput p1, p0, Laaza;->b:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final hasNext()Z
    .locals 2

    .line 1
    iget-object v0, p0, Laaza;->a:Laazc;

    .line 2
    .line 3
    invoke-virtual {v0}, Laazc;->c()V

    .line 4
    .line 5
    .line 6
    iget p0, p0, Laaza;->b:I

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    add-int/2addr p0, v1

    .line 10
    iget v0, v0, Laazc;->b:I

    .line 11
    .line 12
    if-lt p0, v0, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    :cond_0
    return v1
.end method

.method public final bridge synthetic next()Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p0, Laaza;->a:Laazc;

    .line 2
    .line 3
    invoke-virtual {v0}, Laazc;->c()V

    .line 4
    .line 5
    .line 6
    iget v1, p0, Laaza;->b:I

    .line 7
    .line 8
    add-int/lit8 v1, v1, 0x1

    .line 9
    .line 10
    iget v2, v0, Laazc;->b:I

    .line 11
    .line 12
    if-ge v1, v2, :cond_0

    .line 13
    .line 14
    iput v1, p0, Laaza;->b:I

    .line 15
    .line 16
    iget-object p0, v0, Laazc;->a:[Ljava/lang/Object;

    .line 17
    .line 18
    aget-object p0, p0, v1

    .line 19
    .line 20
    check-cast p0, Laayz;

    .line 21
    .line 22
    return-object p0

    .line 23
    :cond_0
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 24
    .line 25
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 26
    .line 27
    .line 28
    throw p0
.end method
