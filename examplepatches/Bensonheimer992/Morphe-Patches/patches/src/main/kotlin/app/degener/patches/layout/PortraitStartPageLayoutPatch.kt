package app.degener.patches.layout

import app.degener.patches.shared.Constants.COMPATIBILITY_360_ONLINE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val PAGE = "ClickLearn.Mobile.Forms.ContentPages.HauptmenuXamlPage"

// A string of the assembly, so the page can load the style by it.
private const val STYLE_KEY = "ContentPages/HauptmenuXamlPage.xaml"

// The tile containers have no name, so the patch registers them under the names of four tiles, which the
// app never looks up, for the setters to find them.
private const val SCROLL_VIEW = "LernkarteiButton"
private const val TILE_AREA = "EBooksButton"
private const val FIRST_ROW = "StatistikButton"
private const val SECOND_ROW = "EinstellungenButton"

// The page no longer sets the orientation of its scroll view and tile containers, so in portrait they keep the
// default, vertical, and in landscape the trigger sets what the app set.
private val STYLE = """
        <!-- Degener 360 Patches, portrait start page layout. Names: $SCROLL_VIEW = scroll view, $TILE_AREA = tile area,
             $FIRST_ROW and $SECOND_ROW = tile rows. -->
        <Style x:Key="$STYLE_KEY" TargetType="ContentPage" BasedOn="{StaticResource PageDefault}">
            <Style.Triggers>
                <DataTrigger TargetType="ContentPage" Binding="{Binding CurrentOrientation, Source={x:Static Device.Info}}" Value="Landscape">
                    <Setter TargetName="$SCROLL_VIEW" Property="ScrollView.Orientation" Value="Horizontal" />
                    <Setter TargetName="$TILE_AREA" Property="StackLayout.Orientation" Value="{OnIdiom Phone=Horizontal, Default=Vertical}" />
                    <Setter TargetName="$FIRST_ROW" Property="StackLayout.Orientation" Value="Horizontal" />
                    <Setter TargetName="$SECOND_ROW" Property="StackLayout.Orientation" Value="Horizontal" />
                </DataTrigger>
            </Style.Triggers>
        </Style>
"""

@Suppress("unused")
val portraitStartPageLayoutPatch = patch(
    name = "Portrait start page layout",
    description = "Shows the tiles of the start page below each other in portrait, instead of in one row. " +
        "Landscape stays as it is.",
) {
    compatibleWith(COMPATIBILITY_360_ONLINE)
    dependsOn(clickLearnFormsAssemblyPatch)

    execute {
        val method = ClickLearnForms.image.method(PAGE, "InitializeComponent")
        with(method) {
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

            val edits = mutableListOf(
                loadString(styleKey, STYLE_KEY),
                skipCall(scrollView + 4, 3),
                skipCall(rows[0] + 4, 3),
                skipCall(rows[1] + 4, 3),
                skipCall(tileArea + 3, 2),
            )
            mapOf(SCROLL_VIEW to scrollView, TILE_AREA to tileArea, FIRST_ROW to rows[0], SECOND_ROW to rows[1])
                .forEach { (name, container) ->
                    val register = single(
                        "Name $name",
                        op(LDLOC_S),
                        ldstr(name),
                        op(LDLOC_S),
                        ref(CALLVIRT, "Xamarin.Forms.Internals.INameScope::RegisterName")
                    )
                    edits += loadLocal(register + 2, instructions[container].operand)
                }
            ClickLearnForms.change(edits, STYLE)
        }
    }
}
