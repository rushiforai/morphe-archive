.class final Le/e/a/SettingsValueStyle246$Slider;
.super Ljava/lang/Object;
.source "SettingsValueStyle246.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/SettingsValueStyle246;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x1a
    name = "Slider"
.end annotation


# instance fields
.field final initial:I

.field final maximum:I

.field final minimum:I

.field final suffix:Ljava/lang/String;


# direct methods
.method constructor <init>(IIILjava/lang/String;)V
    .registers 5

    .line 92
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 93
    iput p1, p0, Le/e/a/SettingsValueStyle246$Slider;->minimum:I

    .line 94
    iput p2, p0, Le/e/a/SettingsValueStyle246$Slider;->maximum:I

    .line 95
    iput p3, p0, Le/e/a/SettingsValueStyle246$Slider;->initial:I

    .line 96
    iput-object p4, p0, Le/e/a/SettingsValueStyle246$Slider;->suffix:Ljava/lang/String;

    .line 97
    return-void
.end method
