package app.degener.patches.layout

import app.degener.patches.shared.Constants.COMPATIBILITY_360_ONLINE
import app.degener.patches.xamarin.ClrImage
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch

private const val VIEW = "ClickLearn.Mobile.Forms.ContentViews.FrageView"

// A string of the assembly, so the view can load the style by it.
private const val STYLE_KEY = "ContentViews/FrageView.xaml"

// The view of a question has the question text above MainGrid, which holds the picture or video (MediaGrid with
// FrageBild) in column 0 and the answers (AntwortenLayout) or the video hint (VideoHinweis) in column 1.
// The view no longer sets what the triggers set, so starting in portrait does not overwrite the portrait setters,
// and in landscape the trigger sets what the app set. The first row of MainGrid is Auto instead of *, which only
// matters in portrait, as MainGrid is sized to its content in landscape.
private fun style(pictureHeight: Int) = """
        <!-- Degener 360 Patches, portrait question layout. -->
        <Style x:Key="$STYLE_KEY" TargetType="ContentView">
            <Setter Property="BackgroundColor" Value="{AppThemeBinding Light={StaticResource WindowBackgroundColor}, Dark={StaticResource WindowBackgroundColorDark}}" />
            <Style.Triggers>
                <DataTrigger TargetType="ContentView" Binding="{Binding CurrentOrientation, Source={x:Static Device.Info}}" Value="Landscape">
                    <Setter TargetName="MainGrid" Property="View.VerticalOptions" Value="CenterAndExpand" />
                    <Setter TargetName="FrageBild" Property="View.HorizontalOptions" Value="Center" />
                    <Setter TargetName="FrageBild" Property="VisualElement.HeightRequest" Value="{OnIdiom Phone=150, Tablet=300, Desktop=300, Default=150}" />
                </DataTrigger>
                <DataTrigger TargetType="ContentView" Binding="{Binding CurrentOrientation, Source={x:Static Device.Info}}" Value="Portrait">
                    <Setter TargetName="MainGrid" Property="View.VerticalOptions" Value="FillAndExpand" />
                    <Setter TargetName="MediaGrid" Property="Grid.ColumnSpan" Value="2" />
                    <Setter TargetName="FrageBild" Property="View.HorizontalOptions" Value="FillAndExpand" />
                    <Setter TargetName="FrageBild" Property="VisualElement.HeightRequest" Value="{OnIdiom Phone=$pictureHeight, Default=${pictureHeight * 8 / 5}}" />
                    <Setter TargetName="AntwortenLayout" Property="Grid.Row" Value="1" />
                    <Setter TargetName="VideoHinweis" Property="Grid.Row" Value="1" />
                </DataTrigger>
            </Style.Triggers>
        </Style>
"""

@Suppress("unused")
val portraitQuestionLayoutPatch = patch(
    name = "Portrait question layout",
    description = "Shows the picture or video of a question above the answers in portrait, in full width, " +
        "instead of beside them. Landscape stays as it is.",
) {
    compatibleWith(COMPATIBILITY_360_ONLINE)
    dependsOn(clickLearnFormsAssemblyPatch)

    val pictureHeight by intOption(
        key = "pictureHeight",
        default = 250,
        title = "Picture height in portrait",
        description = "Height of the picture or video in portrait, in dp. The picture is as wide as the screen " +
            "up to this height. Tablets get 1.6 times this value.",
        required = true,
    ) { it != null && it in 100..800 }

    execute {
        with(ClickLearnForms.image.method(VIEW, "InitializeComponent")) {
            // The instruction at which a pattern starts that uses the local InitializeComponent stores in [field].
            fun ofField(field: String, vararg pattern: (ClrImage.Instruction) -> Boolean): Int {
                val local = instructions[single(field, op(LDARG_0), op(LDLOC_S), ref(STFLD, "$VIEW::$field")) + 1].operand
                return find(*pattern).singleOrNull { instructions[it].operand == local }
                    ?: throw PatchException("$field: expected one match in $name")
            }

            requireNames("MainGrid", "MediaGrid", "FrageBild", "AntwortenLayout", "VideoHinweis")
            val styleKey = single(
                "View style",
                ldstr("PageDefault"),
                ref(CALLVIRT, "Xamarin.Forms.Xaml.StaticResourceExtension::set_Key")
            )
            val firstRowHeight = ofField(
                "MainGrid",
                op(LDLOC_S),
                ref(LDSFLD, "Xamarin.Forms.Grid::RowDefinitionsProperty")
            ) - 3
            if (instructions[firstRowHeight].opcode != LDSTR || stringOf(instructions[firstRowHeight]) != "*") {
                throw PatchException("The first row of MainGrid is not *")
            }
            val mainGridAlignment = ofField(
                "MainGrid",
                *setValue("Xamarin.Forms.View::VerticalOptionsProperty", ref(LDSFLD, "Xamarin.Forms.LayoutOptions::CenterAndExpand"))
            )
            val pictureAlignment = ofField(
                "FrageBild",
                *setValue("Xamarin.Forms.View::HorizontalOptionsProperty", ref(LDSFLD, "Xamarin.Forms.LayoutOptions::Center"))
            )
            val pictureHeightSet = ofField(
                "FrageBild",
                op(LDLOC_S),
                op(LDLOC_S),
                op(UNBOX_ANY),
                ref(CALLVIRT, "Xamarin.Forms.VisualElement::set_HeightRequest")
            )
            val answersRow = ofField("AntwortenLayout", *setValue("Xamarin.Forms.Grid::RowProperty", op(LDC_I4_0)))
            val videoHintRow = ofField("VideoHinweis", *setValue("Xamarin.Forms.Grid::RowProperty", op(LDC_I4_0)))

            ClickLearnForms.change(
                listOf(
                    loadString(styleKey, STYLE_KEY),
                    loadString(firstRowHeight, "Auto"),
                    skipCall(mainGridAlignment + 4, 3),
                    skipCall(pictureAlignment + 4, 3),
                    skipCall(pictureHeightSet + 3, 2),
                    skipCall(answersRow + 4, 3),
                    skipCall(videoHintRow + 4, 3),
                ),
                style(pictureHeight!!)
            )
        }
    }
}
