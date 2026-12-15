.class public final Ladf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ladbe;

.field public static final b:Ladbf;

.field public static final c:Ladbf;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Ladbh;->a:Ladbh;

    .line 2
    .line 3
    new-instance v1, Ladbe;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, v2, v0}, Ladbe;-><init>(ILacyz;)V

    .line 7
    .line 8
    .line 9
    sput-object v1, Ladf;->a:Ladbe;

    .line 10
    .line 11
    sget-object v0, Ladbh;->a:Ladbh;

    .line 12
    .line 13
    new-instance v1, Ladbf;

    .line 14
    .line 15
    const-wide/16 v2, 0x0

    .line 16
    .line 17
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 18
    .line 19
    .line 20
    sput-object v1, Ladf;->b:Ladbf;

    .line 21
    .line 22
    sget-object v0, Ladbh;->a:Ladbh;

    .line 23
    .line 24
    new-instance v1, Ladbf;

    .line 25
    .line 26
    invoke-direct {v1, v2, v3, v0}, Ladbf;-><init>(JLacyz;)V

    .line 27
    .line 28
    .line 29
    sput-object v1, Ladf;->c:Ladbf;

    .line 30
    .line 31
    return-void
.end method
