package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*

internal const val INVOICE = "com.vodafone.selfservis.core.model.squad.payment.invoice.Invoice"

/**
 * Shows a bill on the card of the home screen of postpaid lines. The setInvoiceData of the component around the
 * card is not used by the app.
 */
internal val showBill =
    method("showBill") {
        inClass(klass("com.vodafone.selfservis.core.ui.growth.postpaid.lastinvoicescardcomponent.LastInvoiceCardComponent"))
        hasParam(INVOICE)
    }

/** The bill that the page of a bill was opened with. */
internal val billPage =
    classTarget("billPage") {
        method("billPageToString") { stringsStartingWith("BillDetailPage(") }.method.classDef
    }

/** Converts it back to a bill, whose class is not obfuscated. */
internal val toInvoice =
    method("toInvoice") {
        params(billPage.descriptor)
    }

/** Loads what the bill of the page is made up of. Runs again if the page first had to find out the last bill. */
internal val loadBillItems =
    method("loadBillItems") {
        inClass(klass("billViewModel") { strings("getInvoiceDetailCorexConfigUseCase") })
        params()
        returns(Type.Void)
    }

/** Read once, when the page has received them. */
internal val billItems =
    methodOf("com.vodafone.selfservis.core.model.squad.payment.invoices.invoicepayment.GetInvoiceItems", "getInvoiceItemList")
