.class public interface abstract Lakp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Larl;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Larl;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Larl;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    sput-object v1, Lakp;->a:Larl;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public abstract a()Larl;
.end method

.method public abstract b(Ljava/util/List;)Ljava/util/List;
.end method
