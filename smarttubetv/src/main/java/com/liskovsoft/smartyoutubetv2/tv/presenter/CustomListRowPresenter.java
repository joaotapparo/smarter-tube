package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.view.ViewGroup;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.RowPresenter;
import com.liskovsoft.smartyoutubetv2.tv.util.GlassTheme;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class CustomListRowPresenter extends ListRowPresenter {
    public CustomListRowPresenter() {
        super(ViewUtil.FOCUS_ZOOM_FACTOR, ViewUtil.FOCUS_DIMMER_ENABLED);
        setSelectEffectEnabled(ViewUtil.ROW_SELECT_EFFECT_ENABLED);
    }

    @Override
    protected RowPresenter.ViewHolder createRowViewHolder(ViewGroup parent) {
        if (GlassTheme.isOn(parent.getContext())) {
            // Glass: the card's image has its own rounded corners and shadow (see GlassTheme)
            setShadowEnabled(false);
            enableChildRoundedCorners(false);
        }
        return super.createRowViewHolder(parent);
    }
}
