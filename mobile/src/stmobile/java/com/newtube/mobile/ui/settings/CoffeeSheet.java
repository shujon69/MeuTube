package com.newtube.mobile.ui.settings;

import android.content.Context;

import com.liskovsoft.smartyoutubetv2.common.utils.Utils;

public final class CoffeeSheet {
    private CoffeeSheet() { }

    public static void show(Context context) {
        Utils.openLinkExt(context, "https://swadeshit.github.io/SHUJON/");
    }
}
