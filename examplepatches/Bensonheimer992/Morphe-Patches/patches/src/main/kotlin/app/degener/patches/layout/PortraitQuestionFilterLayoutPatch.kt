package app.degener.patches.layout

import app.degener.patches.shared.Constants.COMPATIBILITY_360_ONLINE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val PAGE = "ClickLearn.Mobile.Forms.ContentPages.FragenFilterXamlPage"

// A string of the assembly, so the page can load the style by it.
private const val STYLE_KEY = "ContentPages/FragenFilterXamlPage.xaml"

// The tile containers have no name. Where the page set their orientation, it registers them instead, under strings
// of the assembly that name nothing on this page, for the setters to find them.
private const val SCROLL_VIEW = "Fragenfilter"
private const val TILE_AREA = "Filter"
private const val FIRST_ROW = "Layout1"
private const val SECOND_ROW = "Layout2"

// In portrait the containers keep the default orientation, vertical, and in landscape the trigger sets what the app
// set. The page registers the names only after it sets its style, so the trigger also waits for the content of the
// page, which the page sets last. Before, the setters would not find the containers.
private val STYLE = """
        <!-- Degener 360 Patches, portrait question filter layout. Names: $SCROLL_VIEW = scroll view, $TILE_AREA = tile area,
             $FIRST_ROW and $SECOND_ROW = tile rows. -->
        <Style x:Key="$STYLE_KEY" TargetType="ContentPage" BasedOn="{StaticResource PageDefault}">
            <Style.Triggers>
                <MultiTrigger TargetType="ContentPage">
                    <MultiTrigger.Conditions>
                        <BindingCondition Binding="{Binding CurrentOrientation, Source={x:Static Device.Info}}" Value="Landscape" />
                        <BindingCondition Binding="{Binding Content.IsVisible, Source={RelativeSource Self}}" Value="True" />
                    </MultiTrigger.Conditions>
                    <Setter TargetName="$SCROLL_VIEW" Property="ScrollView.Orientation" Value="Horizontal" />
                    <Setter TargetName="$TILE_AREA" Property="StackLayout.Orientation" Value="{OnIdiom Phone=Horizontal, Default=Vertical}" />
                    <Setter TargetName="$FIRST_ROW" Property="StackLayout.Orientation" Value="Horizontal" />
                    <Setter TargetName="$SECOND_ROW" Property="StackLayout.Orientation" Value="Horizontal" />
                </MultiTrigger>
            </Style.Triggers>
        </Style>
"""

@Suppress("unused")
val portraitQuestionFilterLayoutPatch = patch(
    name = "Portrait question filter layout",
    description = "Shows the tiles of the question filter page below each other in portrait, instead of in one row. " +
        "Landscape stays as it is.",
) {
    compatibleWith(COMPATIBILITY_360_ONLINE)
    dependsOn(clickLearnFormsAssemblyPatch)

    execute {
        with(ClickLearnForms.image.method(PAGE, "InitializeComponent")) {
            val registration = find(
                op(LDLOC_S),
                op(LDSTR),
                op(LDLOC_S),
                ref(CALLVIRT, "Xamarin.Forms.Internals.INameScope::RegisterName")
            ).firstOrNull() ?: throw PatchException("No name registration in $name")
            val styleKey = single(
                "Page style",
                ldstr("PageDefault"),
                ref(CALLVIRT, "Xamarin.Forms.Xaml.StaticResourceExtension::set_Key")
            )
            val scrollView = single(
                "Scroll view orientation",
                *setValue("Xamarin.Forms.ScrollView::OrientationProperty", op(LDC_I4_1))
            )
            val rows = find(*setValue("Xamarin.Forms.StackLayout::OrientationProperty", op(LDC_I4_1)))
            if (rows.size != 2) throw PatchException("Tile rows: expected two in $name, found ${rows.size}")
            val tileArea = single(
                "Tile area orientation",
                op(LDLOC_S),
                op(LDLOC_S),
                op(UNBOX_ANY),
                ref(CALLVIRT, "Xamarin.Forms.StackLayout::set_Orientation")
            )

            ClickLearnForms.change(
                listOf(
                    loadString(styleKey, STYLE_KEY),
                    registerName(scrollView, 5, registration, SCROLL_VIEW),
                    registerName(tileArea, 4, registration, TILE_AREA),
                    registerName(rows[0], 5, registration, FIRST_ROW),
                    registerName(rows[1], 5, registration, SECOND_ROW),
                ),
                STYLE
            )
        }
    }
}
