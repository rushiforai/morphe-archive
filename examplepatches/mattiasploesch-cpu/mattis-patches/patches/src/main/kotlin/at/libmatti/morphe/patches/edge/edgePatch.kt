package at.libmatti.morphe.patches.edge

import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_EDGECANARY
import at.libmatti.morphe.patches.shared.setTextsAll

val edgeImprovements = patch(name = "Edge Improvements", description = "Simply... improve edge", default = true) {
    compatibleWith(COMPATIBILITY_EDGECANARY)
    execute {
        setTextsAll("Microsoft", "Microschrott")
        setTextsAll("microsoft", "microschrott")
        setTextsAll("edge", "niklas")
        setTextsAll("Edge", "Niklas")
        //setTextsAll("Microsoft-Konto hinzufügen", "Microschrott hat diese app nicht für Tablets entwickelt")
        //setTextsAll("Microsoft-Konto", "Microschrott hat diese app nicht für Tablets entwickelt")
        setTextsAll("account", "Microschrott hat diese app nicht für Tablets entwickelt")
        //setTextsAll("accounts", "Microschrott hat diese app nicht für Tablets entwickelt")
        setTextsAll("Accounts", "Microschrott hat diese app nicht für Tablets entwickelt")
        setTextsAll("Account", "Microschrott hat diese app nicht für Tablets entwickelt")
        //setTextsAll("Microsoft account", "Microschrott hat diese app nicht für Tablets entwickelt")
    }
}