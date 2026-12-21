// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix;

import app.reseam.discord.phoenix.WireWriter;
import app.reseam.discord.phoenix.ui.ViewOp;
import app.reseam.discord.phoenix.ui.ViewOpsKt;
import java.util.List;

/** Encodes a view's child list. It is Java because the runtime keeps its view codec internal to Kotlin. */
final class ViewOrder {
    private ViewOrder() {
    }

    static byte[] children(int parent, List<Integer> children) {
        WireWriter op = new WireWriter();
        ViewOpsKt.op(op, new ViewOp.Children(parent, children));
        return op.bytes();
    }
}
