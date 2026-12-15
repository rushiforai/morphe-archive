.class public final Luio;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field a:Luhx;

.field final b:Luhq;

.field public final c:Luhs;

.field final d:I

.field final synthetic e:Luip;


# direct methods
.method public constructor <init>(Luip;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luio;->e:Luip;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    sget-object p1, Luip;->a:Luhx;

    .line 10
    .line 11
    iput-object p1, p0, Luio;->a:Luhx;

    .line 12
    .line 13
    sget-object p1, Luip;->b:Luhq;

    .line 14
    .line 15
    iput-object p1, p0, Luio;->b:Luhq;

    .line 16
    .line 17
    sget-object p1, Luip;->c:Luhs;

    .line 18
    .line 19
    iput-object p1, p0, Luio;->c:Luhs;

    .line 20
    .line 21
    const/4 p1, 0x1

    .line 22
    iput p1, p0, Luio;->d:I

    .line 23
    .line 24
    return-void
.end method
