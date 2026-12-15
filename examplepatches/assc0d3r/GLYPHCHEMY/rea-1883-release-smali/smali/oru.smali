.class final Loru;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Loru;


# instance fields
.field public final b:Lcdh;

.field public final c:Lwyx;

.field public final d:Lwyx;

.field public final e:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Loru;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    sget-object v2, Lxed;->a:Lwyx;

    .line 5
    .line 6
    invoke-direct {v0, v1, v2, v2, v2}, Loru;-><init>(Lcdh;Lwyx;Lwyx;Lwyx;)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Loru;->a:Loru;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lcdh;Lwyx;Lwyx;Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loru;->b:Lcdh;

    .line 5
    .line 6
    iput-object p2, p0, Loru;->c:Lwyx;

    .line 7
    .line 8
    iput-object p3, p0, Loru;->d:Lwyx;

    .line 9
    .line 10
    iput-object p4, p0, Loru;->e:Lwyx;

    .line 11
    .line 12
    return-void
.end method
