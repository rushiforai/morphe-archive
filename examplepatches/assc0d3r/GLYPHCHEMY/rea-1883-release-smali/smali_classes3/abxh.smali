.class public final Labxh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# static fields
.field public static final a:Labxh;


# instance fields
.field public final b:Labxi;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Labxh;

    .line 2
    .line 3
    invoke-direct {v0}, Labxh;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labxh;->a:Labxh;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Labxi;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Labxh;->b:Labxi;

    .line 10
    .line 11
    return-void
.end method

.method public static a(Landroid/content/Context;)Z
    .locals 1

    .line 1
    sget-object v0, Labxh;->a:Labxh;

    .line 2
    .line 3
    iget-object v0, v0, Labxh;->b:Labxi;

    .line 4
    .line 5
    sget-object v0, Labxi;->c:Lveg;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lveg;->k(Landroid/content/Context;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Labxh;->b:Labxi;

    .line 2
    .line 3
    return-object p0
.end method
