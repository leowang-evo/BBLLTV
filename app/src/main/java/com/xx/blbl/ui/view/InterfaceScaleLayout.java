package com.xx.blbl.ui.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import com.xx.blbl.state.InterfaceScale;

/** Measures the interface in its scaled viewport before enlarging it to fill the window. */
public final class InterfaceScaleLayout extends FrameLayout {
    private InterfaceScale scale = InterfaceScale.STANDARD;

    public InterfaceScaleLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClipChildren(false);
    }

    public void setInterfaceScale(InterfaceScale scale) {
        if (this.scale == scale) return;
        this.scale = scale;
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        View content = getChildAt(0);
        if (content != null) {
            float factor = scale.factor();
            content.measure(
                    MeasureSpec.makeMeasureSpec((int) Math.ceil(width / factor), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec((int) Math.ceil(height / factor), MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        View content = getChildAt(0);
        if (content == null) return;
        content.layout(0, 0, content.getMeasuredWidth(), content.getMeasuredHeight());
        content.setPivotX(0f);
        content.setPivotY(0f);
        content.setScaleX(scale.factor());
        content.setScaleY(scale.factor());
    }
}
