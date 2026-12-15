.class public final Laahc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyti;


# static fields
.field public static final a:Laahc;

.field private static final b:Lyth;

.field private static final c:Lyth;

.field private static final d:Lyth;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Laahc;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Laahc;->a:Laahc;

    .line 7
    .line 8
    new-instance v0, Labtg;

    .line 9
    .line 10
    const-string v1, "inferenceCommonLogEvent"

    .line 11
    .line 12
    invoke-direct {v0, v1}, Labtg;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Laejl;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-direct {v1, v2, v2}, Laejl;-><init>([B[B)V

    .line 19
    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    iput v3, v1, Laejl;->a:I

    .line 23
    .line 24
    invoke-virtual {v1}, Laejl;->g()Lytw;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v0, v1}, Labtg;->f(Ljava/lang/annotation/Annotation;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0}, Labtg;->e()Lyth;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Laahc;->b:Lyth;

    .line 36
    .line 37
    new-instance v0, Labtg;

    .line 38
    .line 39
    const-string v1, "imageInfo"

    .line 40
    .line 41
    invoke-direct {v0, v1}, Labtg;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    new-instance v1, Laejl;

    .line 45
    .line 46
    invoke-direct {v1, v2, v2}, Laejl;-><init>([B[B)V

    .line 47
    .line 48
    .line 49
    const/4 v3, 0x2

    .line 50
    iput v3, v1, Laejl;->a:I

    .line 51
    .line 52
    invoke-virtual {v1}, Laejl;->g()Lytw;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-virtual {v0, v1}, Labtg;->f(Ljava/lang/annotation/Annotation;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0}, Labtg;->e()Lyth;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Laahc;->c:Lyth;

    .line 64
    .line 65
    new-instance v0, Labtg;

    .line 66
    .line 67
    const-string v1, "recognizerOptions"

    .line 68
    .line 69
    invoke-direct {v0, v1}, Labtg;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    new-instance v1, Laejl;

    .line 73
    .line 74
    invoke-direct {v1, v2, v2}, Laejl;-><init>([B[B)V

    .line 75
    .line 76
    .line 77
    const/4 v2, 0x3

    .line 78
    iput v2, v1, Laejl;->a:I

    .line 79
    .line 80
    invoke-virtual {v1}, Laejl;->g()Lytw;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    invoke-virtual {v0, v1}, Labtg;->f(Ljava/lang/annotation/Annotation;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Labtg;->e()Lyth;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    sput-object v0, Laahc;->d:Lyth;

    .line 92
    .line 93
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 1

    .line 1
    check-cast p1, Laape;

    .line 2
    .line 3
    check-cast p2, Lytj;

    .line 4
    .line 5
    sget-object p0, Laahc;->b:Lyth;

    .line 6
    .line 7
    iget-object v0, p1, Laape;->a:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-interface {p2, p0, v0}, Lytj;->a(Lyth;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    sget-object p0, Laahc;->c:Lyth;

    .line 13
    .line 14
    iget-object v0, p1, Laape;->b:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {p2, p0, v0}, Lytj;->a(Lyth;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    sget-object p0, Laahc;->d:Lyth;

    .line 20
    .line 21
    iget-object p1, p1, Laape;->c:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-interface {p2, p0, p1}, Lytj;->a(Lyth;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method
