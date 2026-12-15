.class public final Ldhr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldho;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ldhc;

.field public final c:Ldhd;

.field public final d:Ldhf;

.field public final e:Ldhf;

.field public final f:Ldhb;

.field public final g:F

.field public final h:Ljava/util/List;

.field public final i:Ldhb;

.field public final j:Z

.field public final k:I

.field public final l:I

.field public final m:I


# direct methods
.method public constructor <init>(Ljava/lang/String;ILdhc;Ldhd;Ldhf;Ldhf;Ldhb;IIFLjava/util/List;Ldhb;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldhr;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput p2, p0, Ldhr;->k:I

    .line 7
    .line 8
    iput-object p3, p0, Ldhr;->b:Ldhc;

    .line 9
    .line 10
    iput-object p4, p0, Ldhr;->c:Ldhd;

    .line 11
    .line 12
    iput-object p5, p0, Ldhr;->d:Ldhf;

    .line 13
    .line 14
    iput-object p6, p0, Ldhr;->e:Ldhf;

    .line 15
    .line 16
    iput-object p7, p0, Ldhr;->f:Ldhb;

    .line 17
    .line 18
    iput p8, p0, Ldhr;->l:I

    .line 19
    .line 20
    iput p9, p0, Ldhr;->m:I

    .line 21
    .line 22
    iput p10, p0, Ldhr;->g:F

    .line 23
    .line 24
    iput-object p11, p0, Ldhr;->h:Ljava/util/List;

    .line 25
    .line 26
    iput-object p12, p0, Ldhr;->i:Ldhb;

    .line 27
    .line 28
    iput-boolean p13, p0, Ldhr;->j:Z

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a(Lden;Ldec;Ldif;)Ldfb;
    .locals 0

    .line 1
    new-instance p2, Ldfh;

    .line 2
    .line 3
    invoke-direct {p2, p1, p3, p0}, Ldfh;-><init>(Lden;Ldif;Ldhr;)V

    .line 4
    .line 5
    .line 6
    return-object p2
.end method
