package app.morphe.patches.hellokittyworld

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

// Hello Kitty World 8.7 — free shopping.
//
// Toda a economia e client-side (verificado decompilando libil2cpp.so 8.7 com Kuna):
//
// Moeda (CurrencyManager):
//   GetCurrencyAmount(id)    le o campo +0x18 de GameCurrencyData  -> passa a retornar 999999
//   SubstractCurrency(id,n)  tail-call para AddCurrency(-n)        -> passa a ser no-op (ret)
//   HasCurrency(id)          retorna amount > 0                    -> passa a retornar true
// Com os tres, a moeda do jogo e infinita: a shop ve saldo enorme e gastar nunca diminui.
// Recompensas continuam somando no valor real, mas o getter publico o ignora.
//
// Packs IAP (IAPService):
//   IsOwned(productId)       ownedProductIds.Contains(...)         -> passa a retornar true
//   TryPurchase: IsOwned -> callback onAlreadyPurchased (sem billing); a shop passa a
//   exibir o pack como possuido. TitleScreenControl.OnIAPReady e a segmentacao de analytics
//   leem o mesmo metodo. A entrega real (ShopProductDataSO.Deliver -> PurchasesData.MarkOwned
//   + InventoryData.AddItem) segue o fluxo proprio do jogo para produtos possuidos; o
//   comportamento exato da entrega precisa de confirmacao em device.
//
// Assinaturas: inicio exato de cada funcao no libil2cpp.so 8.7 (arm64-v8a), unicas no
// binario inteiro (findUnique recusa aplicar caso nao bata byte a byte).
val helloKittyWorldFreeShoppingPatch = rawResourcePatch(
    name = "Free shopping",
    description = "In-game currency never runs out and IAP packs show as owned, so the shop is free.",
    default = true,
) {
    dependsOn(helloKittyWorldDisableLicenseCheckPatch)
    compatibleWith(HELLO_KITTY_WORLD_COMPATIBILITY)

    execute {
        val lib = get(HK_LIB) ?: throw PatchException("HelloKitty: $HK_LIB not found.")
        val bytes = lib.readBytes()

        // IAPService.IsOwned(string): return true
        bytes.patchFunction(SIG_IS_OWNED, "IAPService.IsOwned", intArrayOf(A64.MOV_W0_1, A64.RET))
        // CurrencyManager.HasCurrency(string): return true
        bytes.patchFunction(SIG_HAS_CURRENCY, "CurrencyManager.HasCurrency", intArrayOf(A64.MOV_W0_1, A64.RET))
        // CurrencyManager.GetCurrencyAmount(string): return HK_FREE_CURRENCY_AMOUNT
        val amount = A64.loadW(0, HK_FREE_CURRENCY_AMOUNT)
        bytes.patchFunction(
            SIG_GET_CURRENCY_AMOUNT,
            "CurrencyManager.GetCurrencyAmount",
            intArrayOf(amount[0], amount[1], A64.RET),
        )
        // CurrencyManager.SubstractCurrency(string, int): no-op
        bytes.patchFunction(SIG_SUBSTRACT_CURRENCY, "CurrencyManager.SubstractCurrency", intArrayOf(A64.RET))

        lib.writeBytes(bytes)
    }
}