package com.dobroedelo.charity.ui.common;

import androidx.annotation.DrawableRes;

import com.dobroedelo.charity.R;

public final class BannerStyleHelper {

    private BannerStyleHelper() {
    }

    @DrawableRes
    public static int getBannerDrawable(String bannerKey) {
        if (bannerKey == null) return R.drawable.bg_banner_children;
        switch (bannerKey) {
            case "animals":
                return R.drawable.bg_banner_animals;
            case "medicine":
                return R.drawable.bg_banner_medicine;
            case "ecology":
                return R.drawable.bg_banner_ecology;
            case "elderly":
                return R.drawable.bg_banner_elderly;
            default:
                return R.drawable.bg_banner_children;
        }
    }
}
