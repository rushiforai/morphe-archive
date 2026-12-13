.class final Le/e/a/SettingsValueStyle246$Api28;
.super Ljava/lang/Object;
.source "SettingsValueStyle246.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/SettingsValueStyle246;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "Api28"
.end annotation


# direct methods
.method private constructor <init>()V
    .registers 1

    .line 312
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static weight(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;
    .registers 3

    .line 314
    const/4 v0, 0x0

    invoke-static {p0, p1, v0}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;IZ)Landroid/graphics/Typeface;

    move-result-object p0

    return-object p0
.end method
