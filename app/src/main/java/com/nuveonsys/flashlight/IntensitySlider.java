package com.nuveonsys.flashlight;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;

public class IntensitySlider extends View {
    public static final float OFF_ZONE = 0.05f;

    public interface OnPositionChangedListener {
        void onPositionChanged(float position);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint conePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint levelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float density;
    private float position;
    private float activeAmount;
    private boolean active;
    private ValueAnimator activeAnimator;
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
        activePaint.setStyle(Paint.Style.STROKE);
        activePaint.setStrokeCap(Paint.Cap.ROUND);
        conePaint.setStyle(Paint.Style.FILL);
        thumbPaint.setStyle(Paint.Style.FILL);
        levelPaint.setColor(getResources().getColor(R.color.text_secondary, getContext().getTheme()));
        levelPaint.setTextAlign(Paint.Align.CENTER);
        levelPaint.setTextSize(28 * getResources().getDisplayMetrics().scaledDensity);
        textPaint.setColor(getResources().getColor(R.color.text_secondary, getContext().getTheme()));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(16 * getResources().getDisplayMetrics().scaledDensity);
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
        updateActiveState(clamped > OFF_ZONE);
        if (changed || !wasActive) {
            invalidate();
            if (listener != null) {
                listener.onPositionChanged(clamped);
            }
        }
    }

    public void restorePosition(float position) {
        if (activeAnimator != null) {
            activeAnimator.cancel();
        }
        this.position = Math.max(0f, Math.min(1f, position));
        active = false;
        activeAmount = 0f;
        invalidate();
    }

    public void setActive(boolean active) {
        updateActiveState(active);
    }

    private void updateActiveState(boolean newActive) {
        if (active == newActive) {
            return;
        }
        active = newActive;
        if (activeAnimator != null) {
            activeAnimator.cancel();
        }
        activeAnimator = ValueAnimator.ofFloat(activeAmount, newActive ? 1f : 0f);
        activeAnimator.setDuration(180L);
        activeAnimator.setInterpolator(new DecelerateInterpolator());
        activeAnimator.addUpdateListener(animation -> {
            activeAmount = (Float) animation.getAnimatedValue();
            invalidate();
        });
        activeAnimator.start();
    }

    private float trackX() {
        return (getPaddingLeft() + getWidth() - getPaddingRight()) / 2f;
    }

    private float trackTop() {
        return getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom()) * 0.22f;
    }

    private float trackBottom() {
        return getPaddingTop() + (getHeight() - getPaddingTop() - getPaddingBottom()) * 0.88f;
    }

    private float thumbY() {
        return trackBottom() - position * (trackBottom() - trackTop());
    }

    private float getBrightness() {
        if (position <= OFF_ZONE) {
            return 0f;
        }
        return (position - OFF_ZONE) / (1f - OFF_ZONE);
    }

    private String getCurrentLevel() {
        float brightness = getBrightness();
        if (brightness <= 0f) {
            return getResources().getString(R.string.off);
        }
        if (brightness < 0.34f) {
            return getResources().getString(R.string.low);
        }
        if (brightness < 0.67f) {
            return getResources().getString(R.string.medium);
        }
        return getResources().getString(R.string.high);
    }

    private int blendColors(int from, int to, float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        return Color.argb(
                Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * clamped),
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * clamped),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * clamped),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * clamped));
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
        float brightness = getBrightness();
        float visualIntensity = illuminated ? brightness * activeAmount : 0f;
        int secondary = getResources().getColor(R.color.text_secondary, getContext().getTheme());
        int fireLow = getResources().getColor(R.color.fire_low, getContext().getTheme());
        int fireHigh = getResources().getColor(R.color.fire_high, getContext().getTheme());
        canvas.drawLine(x, top, x, bottom, trackPaint);
        if (illuminated && thumbY < offY) {
            float coneHeight = offY - thumbY;
            float halfWidth = coneHeight * 0.22f;
            int lowColor = Color.argb((int) (60 * visualIntensity), 255, 122, 0);
            int highColor = Color.argb((int) (100 * visualIntensity), 255, 224, 130);
            conePaint.setShader(new LinearGradient(x, offY, x, thumbY, lowColor, highColor, Shader.TileMode.CLAMP));
            Path cone = new Path();
            cone.moveTo(x, offY);
            cone.lineTo(x - halfWidth, thumbY);
            cone.lineTo(x + halfWidth, thumbY);
            cone.close();
            canvas.drawPath(cone, conePaint);
            activePaint.setShader(new LinearGradient(x, offY, x, thumbY, fireLow, fireHigh, Shader.TileMode.CLAMP));
            activePaint.setStrokeWidth(18 * density);
            activePaint.setAlpha((int) (36 * visualIntensity));
            canvas.drawLine(x, offY, x, thumbY, activePaint);
            activePaint.setStrokeWidth(8 * density);
            activePaint.setAlpha((int) (255 * visualIntensity));
            canvas.drawLine(x, offY, x, thumbY, activePaint);
        }
        float centerX = getWidth() / 2f;
        levelPaint.setColor(blendColors(secondary, fireHigh, visualIntensity));
        canvas.drawText(getCurrentLevel(), centerX, top - 56 * density, levelPaint);
        canvas.drawText(Math.round(brightness * 100) + "%", centerX, top - 24 * density, textPaint);
        thumbPaint.setStyle(Paint.Style.FILL);
        thumbPaint.setColor(blendColors(getResources().getColor(R.color.thumb_off, getContext().getTheme()), fireHigh, visualIntensity));
        canvas.drawCircle(x, thumbY, 20 * density, thumbPaint);
        if (!illuminated) {
            thumbPaint.setStyle(Paint.Style.STROKE);
            thumbPaint.setStrokeWidth(2 * density);
            thumbPaint.setColor(secondary);
            canvas.drawCircle(x, thumbY, 20 * density, thumbPaint);
        }
    }

    private void updateFromTouch(float x, float y) {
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
                updateFromTouch(event.getX(), event.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                updateFromTouch(event.getX(), event.getY());
                return true;
            case MotionEvent.ACTION_UP:
                updateFromTouch(event.getX(), event.getY());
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
    protected void onDetachedFromWindow() {
        if (activeAnimator != null) {
            activeAnimator.cancel();
        }
        super.onDetachedFromWindow();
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
