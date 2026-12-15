.class public final Labqi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final a:Labqi;

.field private static final b:Labqi;


# instance fields
.field private final c:Ljava/lang/String;

.field private final d:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Labqi;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    const/4 v2, -0x2

    .line 6
    invoke-direct {v0, v1, v2}, Labqi;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Labqi;->b:Labqi;

    .line 10
    .line 11
    sget-object v0, Labqc;->a:Labqi;

    .line 12
    .line 13
    sget-object v0, Labqc;->a:Labqi;

    .line 14
    .line 15
    sput-object v0, Labqi;->a:Labqi;

    .line 16
    .line 17
    sget v0, Labqd;->a:I

    .line 18
    .line 19
    sget v0, Labqe;->a:I

    .line 20
    .line 21
    sget v0, Labqf;->a:I

    .line 22
    .line 23
    sget v0, Labqg;->a:I

    .line 24
    .line 25
    sget v0, Labqh;->a:I

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Labqi;->c:Ljava/lang/String;

    .line 5
    .line 6
    iput p2, p0, Labqi;->d:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Labqi;->b:Labqi;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Labqi;->d:I

    .line 6
    .line 7
    return p0

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final b()Ljava/lang/String;
    .locals 1

    .line 1
    sget-object v0, Labqi;->b:Labqi;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Labqi;->d:I

    .line 6
    .line 7
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Labqi;->c:Ljava/lang/String;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Labqi;->d:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
