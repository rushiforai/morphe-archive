.class public interface abstract Lcwd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lcwc;

.field public static final b:Lcwb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lcwc;

    .line 2
    .line 3
    invoke-direct {v0}, Lcwc;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcwd;->a:Lcwc;

    .line 7
    .line 8
    new-instance v0, Lcwb;

    .line 9
    .line 10
    invoke-direct {v0}, Lcwb;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lcwd;->b:Lcwb;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public abstract a()Lycb;
.end method
