.class public final Ludw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labzc;


# instance fields
.field public final a:Ljava/io/Closeable;

.field public final b:Ljava/io/Closeable;


# direct methods
.method public constructor <init>(Ljava/io/Closeable;Ljava/io/Closeable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ludw;->a:Ljava/io/Closeable;

    .line 5
    .line 6
    iput-object p2, p0, Ludw;->b:Ljava/io/Closeable;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lacce;Labyz;Labza;)Lzwz;
    .locals 1

    .line 1
    new-instance v0, Ludv;

    .line 2
    .line 3
    invoke-virtual {p3, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {v0, p0, p1}, Ludv;-><init>(Ludw;Lzwz;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
