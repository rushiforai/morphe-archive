package io.github.zhou13.tradingview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val extension = "io.github.zhou13.tradingview.local"
private const val search = "Lcom/tradingview/tradingviewapp/feature/symbol/search/impl/symbolsearch/"
private const val holder = "${search}view/adapter/holder/SearchSymbolViewHolder;"
private const val symbol = "${search}model/SearchSymbol;"

@Suppress("unused")
val localWatchlist = patch(
    name = "Local watchlist",
    description = "Keep additional symbols on this device. Open Local in Watchlist or hold the + in symbol search.",
) {
    compatibleWith(Compatibility(name = "TradingView", packageName = "com.tradingview.tradingviewapp",
        targets = listOf(AppTarget(version = "1.20.87.2.1002610"))))
    extendWith("extensions/watchlist.mpe")
    execute {
        document("res/layout/app_bar_watchlist.xml").use { doc ->
            val rows = doc.getElementsByTagName("FrameLayout")
            val frame = (0 until rows.length).map { rows.item(it) as Element }.singleOrNull {
                it.parentNode.nodeName == "LinearLayout"
            } ?: throw PatchException("Could not identify the watchlist selector")
            val chip = doc.createElement("$extension.LocalButton")
            chip.setAttribute("android:layout_width", "wrap_content")
            chip.setAttribute("android:layout_height", "wrap_content")
            chip.setAttribute("android:layout_gravity", "center_vertical")
            frame.parentNode.insertBefore(chip, frame)
        }
        val base = "Lcom/tradingview/tradingviewapp/watchlist/"
        val model = "${base}model/Watchlist;"
        val item = "${base}model/Watchlist${'$'}Item${'$'}Symbol;"
        val loaded = mutableClassDefBy("${base}impl/module/symbols/presenter/WatchlistPresenter;").methods.single {
            it.name == "onWatchlistLoaded" && it.parameterTypes == listOf(model) && it.returnType == "V"
        }
        if (loaded.implementation!!.registerCount - 2 < 3) throw PatchException("Watchlist presenter needs three locals")
        // Capture a read-only copy for the optional “Copy current” action.
        loaded.addInstructions(0, """
            move-object/from16 v0, p1
            invoke-virtual {v0}, $model->getItems()Ljava/util/List;
            move-result-object v0
            invoke-static {v0}, ${base}model/extensions/WatchlistItemExtensionsKt;->symbols(Ljava/util/Collection;)Ljava/util/List;
            move-result-object v0
            invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
            move-result-object v0
            new-instance v1, Ljava/util/ArrayList;
            invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
            :next_symbol
            invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :snapshot_done
            invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $item
            invoke-virtual {v2}, $item->getRaw()Ljava/lang/String;
            move-result-object v2
            invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            goto :next_symbol
            :snapshot_done
            invoke-static {v1}, Lio/github/zhou13/tradingview/local/LocalList;->remember(Ljava/util/List;)V
        """.trimIndent())
        val bind = mutableClassDefBy(holder).methods.single {
            it.name == "bindClicks" && it.parameterTypes == listOf(symbol, "Z") && it.returnType == "V"
        }
        // Use two scratch registers before any original local is initialized.
        if (bind.implementation!!.registerCount - 3 < 2) throw PatchException("Search row needs two locals")
        bind.addInstructions(0, """
            move-object/from16 v0, p0
            iget-object v0, v0, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
            move-object/from16 v1, p1
            invoke-virtual {v1}, $symbol->getFullSymbolName()Ljava/lang/String;
            move-result-object v1
            invoke-static {v0, v1}, Lio/github/zhou13/tradingview/local/LocalButton;->bindSearchPlus(Landroid/view/View;Ljava/lang/String;)V
        """.trimIndent())
    }
}
