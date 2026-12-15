.class public final synthetic Lgml;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lgmu;

.field public final synthetic b:Ljava/lang/String;

.field public final synthetic c:I

.field public final synthetic d:I


# direct methods
.method public synthetic constructor <init>(Lgmu;Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgml;->a:Lgmu;

    .line 5
    .line 6
    iput-object p2, p0, Lgml;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput p3, p0, Lgml;->c:I

    .line 9
    .line 10
    iput p4, p0, Lgml;->d:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 2

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lgml;->a:Lgmu;

    .line 4
    .line 5
    iget-object v0, p0, Lgml;->b:Ljava/lang/String;

    .line 6
    .line 7
    iget v1, p0, Lgml;->c:I

    .line 8
    .line 9
    iget p0, p0, Lgml;->d:I

    .line 10
    .line 11
    invoke-virtual {p1, v0, v1, p0}, Lgmu;->c(Ljava/lang/String;II)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method
