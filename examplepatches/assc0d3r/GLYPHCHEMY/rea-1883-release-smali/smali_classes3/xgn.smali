.class final Lxgn;
.super Lxgl;
.source "PG"


# instance fields
.field final b:[I


# direct methods
.method public constructor <init>([ILwqz;)V
    .locals 0

    .line 1
    invoke-direct {p0, p2}, Lxgl;-><init>(Lwqz;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxgn;->b:[I

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 1

    .line 1
    iget-object p0, p0, Lxgn;->b:[I

    .line 2
    .line 3
    and-int/lit16 v0, p1, 0xff

    .line 4
    .line 5
    aget p0, p0, v0

    .line 6
    .line 7
    if-eq p1, p0, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x100

    .line 10
    .line 11
    :cond_0
    return v0
.end method

.method public final c()I
    .locals 0

    .line 1
    const/16 p0, 0x101

    .line 2
    .line 3
    return p0
.end method
