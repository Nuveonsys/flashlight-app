package com.nuveonsys.flashlight;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

public class IntensitySlider extends View {
    public static final float OFF_ZONE = 0.05f;

    public interface OnPositionChangedListener {
        void onPositionChanged(float position);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float density;
    private float position;
    private boolean active;
    private OnPositionChangedListener listener;

    public IntensitySlider(Context context) {
        super(context);
        init();
    }

    public IntensitySlider(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public IntensitySlider(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        trackPaint.setColor(getResources().getColor(R.color.track, getContext().getTheme()));
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(6 * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        activePaint.setColor(getResources().getColor(R.color.fire_low, getContext().getTheme()));
        activePaint.setStyle(Paint.Style.STROKE);
        activePaint.setStrokeWidth(10 * density);
        activePaint.setStrokeCap(Paint.Cap.ROUND);
        thumbPaint.setStyle(Paint.Style.FILL);
        textPaint.setColor(getResources().getColor(R.color.text_secondary, getContext().getTheme()));
        textPaint.setTextSize(18 * getResources().getDisplayMetrics().scaledDensity);
        textPaint.setTextAlign(Paint.Align.LEFT);
        setFocusable(true);
        setClickable(true);
    }

    public void setOnPositionChangedListener(OnPositionChangedListener listener) {
        this.listener = listener;
    }

    public float getPosition() {
        return position;
    }

    public void setPosition(float position) {
        float clamped = Math.max(0f, Math.min(1f, position));
        boolean changed = this.position != clamped;
        boolean wasActive = active;
        this.position = clamped;
        active = clamped > OFF_ZONE;
        if (changed || !wasActive) {
            invalidate();
            if (listener != null) {
                listener.onPositionChanged(clamped);
            }
        }
    }

    public void restorePosition(float position) {
        this.position = Math.max(0f, Math.min(1f, position));
        active = false;
        invalidate();
    }

    public void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            invalidate();
        }
    }

    private float trackX() {
        return (getPaddingLeft() + getWidth() - getPaddingRight()) / 2f;
    }

    private float trackTop() {
        return getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom()) * 0.15f;
    }

    private float trackBottom() {
        return getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom()) * 0.85f;
    }

    private float thumbY() {
        return trackBottom() - position * (trackBottom() - trackTop());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float top = trackTop();
        float bottom = trackBottom();
        if (bottom <= top) {
            return;
        }
        float x = trackX();
        float thumbY = thumbY();
        float offY = bottom - OFF_ZONE * (bottom - top);
        boolean illuminated = active && position > OFF_ZONE;
        canvas.drawLine(x, top, x, bottom, trackPaint);
        if (illuminated && thumbY < offY) {
            int lowColor = getResources().getColor(R.color.fire_low, getContext().getTheme());
            int highColor = getResources().getColor(R.color.fire_high, getContext().getTheme());
            activePaint.setShader(new LinearGradient(x, offY, x, thumbY, lowColor, highColor, Shader.TileMode.CLAMP));
            canvas.drawLine(x, offY, x, thumbY, activePaint);
        }
        drawLabel(canvas, getResources().getString(R.string.off), OFF_ZONE / 2f, x, top, bottom);
        drawLabel(canvas, getResources().getString(R.string.high), 5f / 6f, x, top, bottom);
        drawLabel(canvas, getResources().getString(R.string.medium), 0.5f, x, top, bottom);
        drawLabel(canvas, getResources().getString(R.string.low), 1f / 6f, x, top, bottom);
        thumbPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(getResources().getColor(illuminated ? R.color.fire_high : R.color.thumb_off, getContext().getTheme()));
        canvas.drawCircle(x, thumbY, 22 * density, thumbPaint);
        if (!illuminated) {
            thumbPaint.setStyle(Paint.Style.STROKE);
            thumbPaint.setStrokeWidth(2 * density);
            thumbPaint.setColor(getResources().getColor(R.color.text_secondary, getContext().getTheme()));
            canvas.drawCircle(x, thumbY, 22 * density, thumbPaint);
        }
    }

    private void drawLabel(Canvas canvas, String label, float labelPosition, float x, float top, float bottom) {
        float labelX = x + 36 * density;
        float centerY = bottom - labelPosition * (bottom - top);
        Paint.FontMetrics metrics = textPaint.getFontMetrics();
        float baseline = centerY - (metrics.ascent + metrics.descent) / 2;
        canvas.drawText(label, labelX, baseline, textPaint);
    }

    private void updateFromY(float y) {
        float top = trackTop();
        float bottom = trackBottom();
        if (bottom <= top) {
            return;
        }
        setPosition((bottom - y) / (bottom - top));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                updateFromY(event.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromY(event.getY());
                return true;
            case MotionEvent.ACTION_UP:
                updateFromY(event.getY());
                performClick();
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.setContentDescription(getResources().getString(R.string.slider_content_description));
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT, 0f, 1f, position));
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.getId()) {
            setPosition(position + 0.05f);
            return true;
        }
        if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD.getId()) {
            setPosition(position - 0.05f);
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }
}
