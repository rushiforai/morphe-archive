/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Upstream notices reproduced verbatim from licenses/ as documented in docs/MORPHE_NOTICES.md.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Button;
import android.widget.LinearLayout;

public final class AuroraLicenseNotices {
    private AuroraLicenseNotices() {}

    public static void addTo(Activity activity, LinearLayout parent, boolean vi) {
        String title = vi ? "Giấy phép và ghi công" : "Licenses and credits";
        Button button = new Button(activity);
        button.setText(title);
        button.setAllCaps(false);
        button.setOnClickListener(view -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            StringBuilder text = new StringBuilder();
            text.append(vi
                    ? "KazeXor đã sửa đổi ngày 20/12/2026. Không bảo hành. Phân phối lại theo GPLv3. Chỉ áp dụng bản mới hơn khi giấy phép thành phần cho phép."
                    : "Modified by KazeXor on 2026-12-20. No warranty. Redistribution permitted under GPLv3. Later versions apply where the component license permits.");
            text.append("\nhttps://github.com/k4z3x0r/kazexor-patches\nhttps://www.gnu.org/licenses/gpl-3.0.html\n");
            text.append("\nGoogle Photos · Loki Patches by Lokesh Sparrow\n")
                    .append("https://github.com/lokesh-sparrow/loki-patches\n")
                    .append("Netflix · Mobile Morphe Patches by semicoloncolonel\n")
                    .append("https://github.com/semicoloncolonel/mobile-morphe-patches\n");
            for (String notice : NOTICES) text.append('\n').append(notice);
            new AlertDialog.Builder(activity).setTitle(title).setMessage(text)
                    .setPositiveButton(android.R.string.ok, null).show();
        });
        parent.addView(button);
    }

    private static final String[] NOTICES = {
        "Morphe NOTICE\n\nhttps://github.com/MorpheApp/morphe-patches\n\n=============\n\nGPLv3 Section 7b: Preservation of User Notices\n\nAll derivative works (source code and binaries) must include this\nNOTICE text and provide it to the software user.\n\nPortions of this software are provided \"AS IS\" by the Morphe software project.\nAny express or implied warranties, including the implied warranties of\nmerchantability and fitness for a particular purpose, are disclaimed.\n\n\nGPLv3 Section 7c: Prohibiting Misrepresentation of Origin\n\nYou are prohibited from misrepresenting the origin of the Program,\nand modified versions of the Program must be identified and marked in\nreasonable ways as different from the original version so as not to cause\nconfusion regarding their origin.\n\n\nGPLv3 Section 7e: Declining Grant of Trademark Rights\n\nThis License does not grant any rights or permission under trademark law\nto use the name \"Morphe\" or any of the Program's trade names, trademarks,\nservice marks, or logos.\n",
        "Morphe NOTICE\n\nhttps://github.com/MorpheApp/morphe-patcher\n\n=============\n\nPortions of this software are provided \"AS IS\" by the Morphe software project.\nAny express or implied warranties, including the implied warranties of\nmerchantability and fitness for a particular purpose, are disclaimed.\n\n\nGPLv3 Section 7c: Prohibiting Misrepresentation of Origin\n\nYou are prohibited from misrepresenting the origin of the Program,\nand modified versions of the Program must be identified and marked in\nreasonable ways as different from the original version so as not to cause\nconfusion regarding their origin.\n\n\nGPLv3 Section 7e: Declining Grant of Trademark Rights\n\nThis License does not grant any rights or permission under trademark law\nto use the name \"Morphe\" or any of the Program's trade names, trademarks,\nservice marks, or logos.\n",
        "Morphe NOTICE\n=============\n\n7c. Project Name Restriction\n----------------------------\n\nThis license does not grant permission to use the name \"Morphe\", or any\nname, logo, or branding that is confusingly similar, as the name or\nprimary identifying mark of any modified version, fork, or derivative work.\n\nAny redistribution or derivative work must adopt a distinct name and\nbranding that clearly differentiates it from the Morphe project and does\nnot cause confusion as to source or origin.\n\nReferences to Morphe are permitted solely for descriptive compatibility\npurposes (e.g., \"compatible with Morphe\" or \"XYZ patches for use with Morphe\"),\nprovided that such references:\n\n- Are accurate, factual, and non-misleading;\n- Do not suggest authorship by the Morphe project; and\n- Appear only in a secondary or descriptive context, not as part of the product or project name.\n",
        "Morphe License\n==============\n\nThis project is licensed under the GNU General Public License version 3 (GPLv3).\nYou may obtain a copy of the full license text at:\nhttps://www.gnu.org/licenses/gpl-3.0.html\n\n\nAdditional Terms under Section 7\n--------------------------------\n\n\n7c. Project Name Restriction\n----------------------------\nThis license does *not* permit the usage of the project name \"Morphe\".\nDerivative works must use their own completely different identity that is not related\nto or similar to the name \"Morphe\".\n",
        "MIT License\n\nCopyright (c) 2025-2026 pandadog\n\nPermission is hereby granted, free of charge, to any person obtaining a copy\nof this software and associated documentation files (the \"Software\"), to deal\nin the Software without restriction, including without limitation the rights\nto use, copy, modify, merge, publish, distribute, sublicense, and/or sell\ncopies of the Software, and to permit persons to whom the Software is\nfurnished to do so, subject to the following conditions:\n\nThe above copyright notice and this permission notice shall be included in all\ncopies or substantial portions of the Software.\n\nTHE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR\nIMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,\nFITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE\nAUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER\nLIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,\nOUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE\nSOFTWARE.\n",
    };
}
