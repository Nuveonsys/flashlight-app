package com.nuveonsys.flashlight;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;

public class IntensitySlider extends View {
    public static final float OFF_ZONE = 0.05f;
    private static final float START_ANGLE = 135f;
    private static final float SWEEP_ANGLE = 270f;

    public interface OnPositionChangedListener {
        void onPositionChanged(float position);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint torchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint darkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint indicatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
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
        trackPaint.setStrokeWidth(8 * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        activePaint.setStyle(Paint.Style.STROKE);
        activePaint.setStrokeCap(Paint.Cap.ROUND);
        torchPaint.setStyle(Paint.Style.FILL);
        darkPaint.setStyle(Paint.Style.FILL);
        indicatorPaint.setStyle(Paint.Style.FILL);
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

    private float centerX() {
        return (getPaddingLeft() + getWidth() - getPaddingRight()) / 2f;
    }

    private float centerY() {
        return (getPaddingTop() + getHeight() - getPaddingBottom()) / 2f;
    }

    private float radius() {
        float availableWidth = getWidth() - getPaddingLeft() - getPaddingRight();
        float availableHeight = getHeight() - getPaddingTop() - getPaddingBottom();
        return Math.min(availableWidth, availableHeight) * 0.30f;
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
        float cx = centerX();
        float cy = centerY();
        float r = radius();
        if (r <= 0f) {
            return;
        }
        float brightness = getBrightness();
        boolean illuminated = active && position > OFF_ZONE;
        float activation = illuminated ? activeAmount : 0f;
        float haloIntensity = brightness * activation;
        int secondary = getResources().getColor(R.color.text_secondary, getContext().getTheme());
        int fireLow = getResources().getColor(R.color.fire_low, getContext().getTheme());
        int fireHigh = getResources().getColor(R.color.fire_high, getContext().getTheme());
        if (haloIntensity > 0f) {
            float haloCenterY = cy - 8 * density;
            float haloRadius = (36f + 64f * haloIntensity) * density;
            int centerColor = Color.argb((int) (200 * haloIntensity), 255, 224, 130);
            int middleColor = Color.argb((int) (90 * haloIntensity), 255, 170, 0);
            int edgeColor = Color.argb(0, 255, 170, 0);
            haloPaint.setShader(new RadialGradient(
                    cx, haloCenterY, haloRadius,
                    new int[]{centerColor, middleColor, edgeColor},
                    new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, haloCenterY, haloRadius, haloPaint);
        }
        RectF arcBounds = new RectF(cx - r, cy - r, cx + r, cy + r);
        canvas.drawArc(arcBounds, START_ANGLE, SWEEP_ANGLE, false, trackPaint);
        if (illuminated && position > OFF_ZONE) {
            float activeStart = START_ANGLE + OFF_ZONE * SWEEP_ANGLE;
            float activeSweep = (position - OFF_ZONE) * SWEEP_ANGLE;
            if (activeSweep > 0f) {
                activePaint.setColor(blendColors(fireLow, fireHigh, brightness));
                activePaint.setStrokeWidth(20 * density);
                activePaint.setAlpha((int) (36 * activation));
                canvas.drawArc(arcBounds, activeStart, activeSweep, false, activePaint);
                activePaint.setStrokeWidth(10 * density);
                activePaint.setAlpha((int) (255 * activation));
                canvas.drawArc(arcBounds, activeStart, activeSweep, false, activePaint);
            }
        }
        double indicatorRadians = Math.toRadians(START_ANGLE + position * SWEEP_ANGLE);
        float indicatorX = cx + r * (float) Math.cos(indicatorRadians);
        float indicatorY = cy + r * (float) Math.sin(indicatorRadians);
        indicatorPaint.setStyle(Paint.Style.FILL);
        indicatorPaint.setColor(blendColors(getResources().getColor(R.color.thumb_off, getContext().getTheme()), fireHigh, haloIntensity));
        canvas.drawCircle(indicatorX, indicatorY, 12 * density, indicatorPaint);
        if (!illuminated) {
            indicatorPaint.setStyle(Paint.Style.STROKE);
            indicatorPaint.setStrokeWidth(2 * density);
            indicatorPaint.setColor(secondary);
            canvas.drawCircle(indicatorX, indicatorY, 12 * density, indicatorPaint);
        }
        drawFlashlight(canvas, cx, cy + 12 * density, haloIntensity);
        float levelBaseline = cy + r + 44 * density;
        levelPaint.setColor(blendColors(secondary, fireHigh, haloIntensity));
        canvas.drawText(getCurrentLevel(), cx, levelBaseline, levelPaint);
        canvas.drawText(Math.round(brightness * 100) + "%", cx, levelBaseline + 28 * density, textPaint);
    }

    private void drawFlashlight(Canvas canvas, float cx, float top, float intensity) {
        int secondary = getResources().getColor(R.color.text_secondary, getContext().getTheme());
        int fireLow = getResources().getColor(R.color.fire_low, getContext().getTheme());
        int fireHigh = getResources().getColor(R.color.fire_high, getContext().getTheme());
        int metal = getResources().getColor(R.color.metal, getContext().getTheme());
        int metalLight = getResources().getColor(R.color.metal_light, getContext().getTheme());
        int metalDark = getResources().getColor(R.color.metal_dark, getContext().getTheme());
        int metalDeep = getResources().getColor(R.color.metal_deep, getContext().getTheme());
        torchPaint.setStyle(Paint.Style.FILL);
        torchPaint.setColor(metalDark);
        canvas.drawRoundRect(
                new RectF(cx - 8 * density, top + 24 * density, cx + 8 * density, top + 56 * density),
                4 * density, 4 * density, torchPaint);
        torchPaint.setColor(metal);
        canvas.drawRect(new RectF(cx - 4 * density, top + 26 * density, cx - 1 * density, top + 54 * density), torchPaint);
        darkPaint.setStyle(Paint.Style.STROKE);
        darkPaint.setStrokeWidth(2 * density);
        darkPaint.setColor(metalDeep);
        for (int i = 0; i < 3; i++) {
            float y = top + (32 + i * 8) * density;
            canvas.drawLine(cx - 8 * density, y, cx + 8 * density, y, darkPaint);
        }
        torchPaint.setColor(metalDeep);
        canvas.drawRect(new RectF(cx - 8 * density, top + 52 * density, cx + 8 * density, top + 56 * density), torchPaint);
        torchPaint.setColor(metal);
        Path head = new Path();
        head.moveTo(cx - 14 * density, top + 8 * density);
        head.lineTo(cx + 14 * density, top + 8 * density);
        head.lineTo(cx + 9 * density, top + 24 * density);
        head.lineTo(cx - 9 * density, top + 24 * density);
        head.close();
        canvas.drawPath(head, torchPaint);
        torchPaint.setColor(metalLight);
        Path headHighlight = new Path();
        headHighlight.moveTo(cx - 10 * density, top + 10 * density);
        headHighlight.lineTo(cx + 10 * density, top + 10 * density);
        headHighlight.lineTo(cx + 7 * density, top + 20 * density);
        headHighlight.lineTo(cx - 7 * density, top + 20 * density);
        headHighlight.close();
        canvas.drawPath(headHighlight, torchPaint);
        canvas.drawRect(new RectF(cx - 14 * density, top, cx + 14 * density, top + 8 * density), torchPaint);
        torchPaint.setColor(blendColors(secondary, fireHigh, intensity));
        canvas.drawRect(new RectF(cx - 10 * density, top + 2 * density, cx + 10 * density, top + 6 * density), torchPaint);
        torchPaint.setColor(blendColors(metalLight, fireLow, intensity));
        canvas.drawRect(new RectF(cx + 8 * density, top + 28 * density, cx + 12 * density, top + 36 * density), torchPaint);
    }

    private void updateFromTouch(float x, float y) {
        float dx = x - centerX();
        float dy = y - centerY();
        if ((float) Math.hypot(dx, dy) < radius() * 0.25f) {
            return;
        }
        float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
        float normalized = (angle + 360f) % 360f;
        float relative = (normalized - START_ANGLE + 360f) % 360f;
        float newPosition;
        if (relative <= SWEEP_ANGLE) {
            newPosition = relative / SWEEP_ANGLE;
        } else {
            newPosition = relative > 315f ? 0f : 1f;
        }
        setPosition(newPosition);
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
