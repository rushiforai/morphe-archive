.class public final Ladvk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Laday;


# instance fields
.field public final b:Ljava/lang/String;

.field public final c:Ladzj;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Laday;

    .line 2
    .line 3
    const-string v1, "(\\..*)|(.*\\.)|((.*\\.)?[0-9]+)|((.*\\.)?0[xX][0-9a-fA-F]*)"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Laday;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Ladvk;->a:Laday;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ladzj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladvk;->b:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Ladvk;->c:Ladzj;

    .line 7
    .line 8
    return-void
.end method
