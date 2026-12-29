package com.xx.blbl.ui.view;

import android.content.Context;
import android.graphics.Rect;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.xx.blbl.R;

import java.util.ArrayList;
import java.util.List;

/** Six recovered navigation tabs, with explicit navigation/account responsibilities. */
public final class TabBarView extends FrameLayout implements View.OnClickListener {
    private static final int[] NAVIGATION_ORDER = {
        R.id.button_search, R.id.button_home, R.id.button_category, R.id.button_dynamic,
        R.id.button_live, R.id.button_me, R.id.image_avatar, R.id.button_setting
    };
    private static final int ICON_WIDTH = 78;
    private static final int ICON_HEIGHT = 68;
    private static final int ICON_PADDING = 18;
    private static final int LABEL_HEIGHT = 26;
    private static final int LABEL_TEXT_SIZE = 21;
    private static final int ROW_GAP = 10;
    private static final int TOP_INSET = 22;
    private static final int BOTTOM_INSET = 8;
    private static final int FULL_LAYOUT_HEIGHT = TOP_INSET + BOTTOM_INSET
            + NAVIGATION_ORDER.length * (ICON_HEIGHT + LABEL_HEIGHT)
            + (NAVIGATION_ORDER.length - 1) * ROW_GAP;
    private static final float MINIMUM_SCALE = 0.75f;

    public interface OnTabClick {
        void onTabSelected(int position);
    }

    public interface ActionListener {
        void onSettings();

        /** Signed-in hosts show account actions; signed-out hosts show login. */
        void onAccount(boolean signedIn);
    }

    private final List<AppCompatImageView> tabs = new ArrayList<>();
    private final LinearLayout rows;
    private final AppCompatImageView settings, avatar;
    private final TypedValue selectedColor = new TypedValue(), normalColor = new TypedValue();
    private OnTabClick onTabClick;
    private ActionListener actionListener;
    private boolean signedIn;
    private float layoutScale;
    private String avatarUrl = "", userAgent = "Mozilla/5.0";

    public TabBarView(Context context) {
        this(context, null);
    }

    public TabBarView(Context context, AttributeSet attributes) {
        super(context, attributes);
        View.inflate(context, R.layout.view_tab_bar, this);
        rows = findViewById(R.id.tv_nav_rows);
        ((ScrollView) rows.getParent()).setSmoothScrollingEnabled(false);
        connectVerticalFocus();
        context.getTheme().resolveAttribute(R.attr.tabBarSelected, selectedColor, true);
        context.getTheme().resolveAttribute(R.attr.tabBarNormal, normalColor, true);
        for (int id :
                new int[] {
                    R.id.button_home,
                    R.id.button_category,
                    R.id.button_dynamic,
                    R.id.button_live,
                    R.id.button_me,
                    R.id.button_search
                }) {
            AppCompatImageView button = findViewById(id);
            tabs.add(button);
            button.setOnClickListener(this);
        }
        settings = findViewById(R.id.button_setting);
        settings.setOnClickListener(this);
        avatar = findViewById(R.id.image_avatar);
        avatar.setOnClickListener(this);
        a(0);
        c();
    }

    private void connectVerticalFocus() {
        View previous = null;
        for (int id : NAVIGATION_ORDER) {
            View button = findViewById(id);
            if (previous != null) {
                previous.setNextFocusDownId(id);
                button.setNextFocusUpId(previous.getId());
            }
            View row = (View) button.getParent();
            button.setOnFocusChangeListener((view, focused) -> {
                if (!focused) return;
                // ScrollView first brings the icon into view for D-pad navigation.
                row.post(() -> {
                    if (view.hasFocus() && row.isLaidOut()) {
                        Rect bounds = new Rect(0, 0, row.getWidth(), row.getHeight());
                        row.requestRectangleOnScreen(bounds, true);
                    }
                });
            });
            previous = button;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float scale = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED
                ? 1f
                : Math.max(MINIMUM_SCALE,
                        Math.min(1f, MeasureSpec.getSize(heightMeasureSpec) / (float) FULL_LAYOUT_HEIGHT));
        if (scale != layoutScale) {
            layoutScale = scale;
            sizeRows(scale);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private void sizeRows(float scale) {
        // Below the minimum size, the ScrollView keeps every row reachable.
        rows.setPadding(0, (int) (TOP_INSET * scale), 0, (int) (BOTTOM_INSET * scale));
        int iconPadding = (int) (ICON_PADDING * scale);
        for (int index = 0; index < NAVIGATION_ORDER.length; index++) {
            View button = findViewById(NAVIGATION_ORDER[index]);
            LinearLayout row = (LinearLayout) button.getParent();
            TextView label = (TextView) row.getChildAt(1);
            LinearLayout.LayoutParams rowParams = (LinearLayout.LayoutParams) row.getLayoutParams();
            rowParams.bottomMargin =
                    index == NAVIGATION_ORDER.length - 1 ? 0 : (int) (ROW_GAP * scale);
            button.getLayoutParams().width = (int) (ICON_WIDTH * scale);
            button.getLayoutParams().height = (int) (ICON_HEIGHT * scale);
            button.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);
            label.getLayoutParams().height = (int) (LABEL_HEIGHT * scale);
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, LABEL_TEXT_SIZE * scale);
        }
    }

    /**
     * Original selection entry point; positions 0..5 correspond to
     * home/category/dynamic/live/me/search.
     */
    public void a(int position) {
        for (int index = 0; index < tabs.size(); index++) b(tabs.get(index), index == position);
    }

    public void b(View view, boolean selected) {
        if (view instanceof AppCompatImageView) {
            ((AppCompatImageView) view)
                    .setColorFilter((selected ? selectedColor : normalColor).data);
            view.setSelected(selected);
        }
    }

    /** Refresh the latest host-supplied account/avatar snapshot. */
    public void c() {
        if (!signedIn) {
            com.xx.blbl.platform.ImageLoader.loadDefaultAvatar(avatar);
        } else if (!TextUtils.isEmpty(avatarUrl)) {
            String url = avatarUrl.startsWith("http") ? avatarUrl : "https:" + avatarUrl;
            if (!url.startsWith("https")) url = url.replace("http", "https");
            url += "@96w_96h_1c_1s.webp";
            GlideUrl image =
                    new GlideUrl(
                            url,
                            new LazyHeaders.Builder()
                                    .addHeader("Referer", "https://www.bilibili.com/")
                                    .addHeader("User-Agent", userAgent)
                                    .build());
            Glide.with(this)
                    .load(image)
                    .placeholder(R.mipmap.default_avatar)
                    .circleCrop()
                    .into(avatar);
        }
    }

    public void setAccount(boolean signedIn, String avatarUrl, String userAgent) {
        this.signedIn = signedIn;
        this.avatarUrl = avatarUrl == null ? "" : avatarUrl;
        if (userAgent != null) this.userAgent = userAgent;
        c();
    }

    @Override
    public void onClick(View view) {
        int position = tabs.indexOf(view);
        if (position >= 0) {
            a(position);
            if (onTabClick != null) onTabClick.onTabSelected(position);
        } else if (view == settings && actionListener != null) actionListener.onSettings();
        else if (view == avatar && actionListener != null) actionListener.onAccount(signedIn);
    }

    public OnTabClick getOnTabClick() {
        return onTabClick;
    }

    public void setOnTabClick(OnTabClick listener) {
        onTabClick = listener;
    }

    public void setActionListener(ActionListener listener) {
        actionListener = listener;
    }
}
