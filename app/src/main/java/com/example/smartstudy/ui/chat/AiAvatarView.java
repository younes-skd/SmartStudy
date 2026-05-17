package com.example.smartstudy.ui.chat;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.Nullable;

public class AiAvatarView extends View {
    private enum State {
        IDLE,
        THINKING,
        SPEAKING
    }

    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint facePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint detailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mouthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF shellRect = new RectF();
    private final RectF faceRect = new RectF();
    private final RectF mouthRect = new RectF();
    private final Path standPath = new Path();

    private final ValueAnimator frameAnimator;
    private State state = State.IDLE;
    private float animationPhase = 0f;
    private float dragYaw = 0f;
    private float dragPitch = 0f;
    private float targetYaw = 0f;
    private float targetPitch = 0f;
    private float speakingIntensity = 0f;
    private float thinkingPulse = 0f;
    private boolean isDragging = false;

    public AiAvatarView(Context context) {
        this(context, null);
    }

    public AiAvatarView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AiAvatarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        detailPaint.setStyle(Paint.Style.FILL);
        mouthPaint.setStyle(Paint.Style.FILL);
        frameAnimator = ValueAnimator.ofFloat(0f, 1f);
        frameAnimator.setDuration(1800L);
        frameAnimator.setRepeatCount(ValueAnimator.INFINITE);
        frameAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        frameAnimator.addUpdateListener(animation -> {
            animationPhase = (float) animation.getAnimatedValue();
            dragYaw += (targetYaw - dragYaw) * 0.1f;
            dragPitch += (targetPitch - dragPitch) * 0.1f;
            float speakTarget = state == State.SPEAKING ? 1f : 0f;
            float thinkTarget = state == State.THINKING ? 1f : 0f;
            speakingIntensity += (speakTarget - speakingIntensity) * 0.18f;
            thinkingPulse += (thinkTarget - thinkingPulse) * 0.12f;
            invalidate();
        });
        frameAnimator.start();
    }

    public void setThinking(boolean thinking) {
        state = thinking ? State.THINKING : State.IDLE;
        invalidate();
    }

    public void setSpeaking(boolean speaking) {
        state = speaking ? State.SPEAKING : State.IDLE;
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        frameAnimator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) return;

        float cx = width / 2f;
        float cy = height * 0.45f;
        float bob = (float) Math.sin(animationPhase * Math.PI * 2f) * (8f + 6f * speakingIntensity);
        float yawShift = dragYaw * width * 0.08f;
        float pitchShift = dragPitch * height * 0.06f;
        float glowRadius = Math.min(width, height) * (0.32f + speakingIntensity * 0.08f + thinkingPulse * 0.04f);

        glowPaint.setShader(new RadialGradient(
                cx + yawShift * 0.2f,
                cy + bob * 0.2f,
                glowRadius,
                blend(0xFF7C4DFF, 0.40f + 0.25f * speakingIntensity + 0.15f * thinkingPulse),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy + bob * 0.2f, glowRadius, glowPaint);

        float shellWidth = width * 0.46f;
        float shellHeight = height * 0.50f;
        shellRect.set(
                cx - shellWidth / 2f + yawShift,
                cy - shellHeight / 2f + bob + pitchShift,
                cx + shellWidth / 2f + yawShift,
                cy + shellHeight / 2f + bob + pitchShift
        );
        shellPaint.setShader(new LinearGradient(
                shellRect.left,
                shellRect.top,
                shellRect.right,
                shellRect.bottom,
                blend(0xFFF6F0FF, 1f),
                blend(0xFFCFBEFF, 1f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(shellRect, shellWidth * 0.28f, shellWidth * 0.28f, shellPaint);

        float faceInsetX = shellWidth * 0.13f;
        float faceInsetY = shellHeight * 0.14f;
        faceRect.set(
                shellRect.left + faceInsetX,
                shellRect.top + faceInsetY,
                shellRect.right - faceInsetX,
                shellRect.bottom - faceInsetY
        );
        facePaint.setShader(new LinearGradient(
                faceRect.left,
                faceRect.top,
                faceRect.left,
                faceRect.bottom,
                blend(0xFF111827, 0.92f),
                blend(0xFF30204D, 0.96f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(faceRect, faceRect.width() * 0.18f, faceRect.width() * 0.18f, facePaint);

        drawEyes(canvas);
        drawMouth(canvas);
        drawStand(canvas, cx, shellRect.bottom + height * 0.02f);
    }

    private void drawEyes(Canvas canvas) {
        float eyeWidth = faceRect.width() * 0.18f;
        float eyeHeight = faceRect.height() * (0.10f + speakingIntensity * 0.03f);
        float eyeY = faceRect.top + faceRect.height() * 0.34f + dragPitch * 8f;
        float offsetX = faceRect.width() * 0.22f;
        float blink = 0.55f + 0.45f * Math.abs((float) Math.sin(animationPhase * Math.PI * (state == State.THINKING ? 4f : 2f)));
        if (state == State.SPEAKING) {
            blink = 0.9f;
        }

        int eyeColor = state == State.THINKING ? 0xFF7CFFEE : 0xFF9C7CFF;
        detailPaint.setColor(blend(eyeColor, 0.95f));
        canvas.drawRoundRect(
                faceRect.centerX() - offsetX - eyeWidth / 2f + dragYaw * 16f,
                eyeY,
                faceRect.centerX() - offsetX + eyeWidth / 2f + dragYaw * 16f,
                eyeY + eyeHeight * blink,
                eyeHeight,
                eyeHeight,
                detailPaint
        );
        canvas.drawRoundRect(
                faceRect.centerX() + offsetX - eyeWidth / 2f + dragYaw * 16f,
                eyeY,
                faceRect.centerX() + offsetX + eyeWidth / 2f + dragYaw * 16f,
                eyeY + eyeHeight * blink,
                eyeHeight,
                eyeHeight,
                detailPaint
        );
    }

    private void drawMouth(Canvas canvas) {
        float mouthWidth = faceRect.width() * (0.22f + speakingIntensity * 0.08f);
        float mouthHeight = faceRect.height() * (0.04f + speakingIntensity * 0.14f);
        float mouthY = faceRect.top + faceRect.height() * 0.66f;
        float wobble = state == State.SPEAKING
                ? (float) Math.abs(Math.sin(animationPhase * Math.PI * 8f)) * mouthHeight
                : 0f;
        mouthRect.set(
                faceRect.centerX() - mouthWidth / 2f + dragYaw * 10f,
                mouthY,
                faceRect.centerX() + mouthWidth / 2f + dragYaw * 10f,
                mouthY + mouthHeight + wobble
        );
        mouthPaint.setColor(state == State.THINKING ? blend(0xFF7CFFEE, 0.75f) : blend(0xFFE9DEFF, 0.85f));
        canvas.drawRoundRect(mouthRect, mouthRect.height(), mouthRect.height(), mouthPaint);
    }

    private void drawStand(Canvas canvas, float cx, float top) {
        float standWidth = getWidth() * 0.16f;
        float plateWidth = getWidth() * 0.34f;
        float plateHeight = getHeight() * 0.06f;

        standPath.reset();
        standPath.moveTo(cx - standWidth * 0.18f, top);
        standPath.lineTo(cx + standWidth * 0.18f, top);
        standPath.lineTo(cx + standWidth * 0.34f, top + getHeight() * 0.15f);
        standPath.lineTo(cx - standWidth * 0.34f, top + getHeight() * 0.15f);
        standPath.close();

        basePaint.setShader(new LinearGradient(
                cx,
                top,
                cx,
                top + getHeight() * 0.18f,
                blend(0xFFB9A8F8, 1f),
                blend(0xFF7E57C2, 1f),
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(standPath, basePaint);

        canvas.drawRoundRect(
                cx - plateWidth / 2f,
                top + getHeight() * 0.13f,
                cx + plateWidth / 2f,
                top + getHeight() * 0.13f + plateHeight,
                plateHeight,
                plateHeight,
                basePaint
        );
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                isDragging = true;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!isDragging) return false;
                targetYaw = clamp((event.getX() / Math.max(1f, getWidth()) - 0.5f) * 2f, -1f, 1f);
                targetPitch = clamp((event.getY() / Math.max(1f, getHeight()) - 0.5f) * 2f, -0.8f, 0.8f);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                targetYaw = 0f;
                targetPitch = 0f;
                performClick();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int blend(int color, float alphaFraction) {
        int alpha = Math.round(255f * alphaFraction);
        return (color & 0x00FFFFFF) | (alpha << 24);
    }
}
