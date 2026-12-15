.class public final Labvj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# static fields
.field public static final a:Labvj;


# instance fields
.field public final b:Labvm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Labvj;

    .line 2
    .line 3
    invoke-direct {v0}, Labvj;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labvj;->a:Labvj;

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
    new-instance v0, Labvm;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Labvj;->b:Labvm;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 2
    .line 3
    return-object p0
.end method
