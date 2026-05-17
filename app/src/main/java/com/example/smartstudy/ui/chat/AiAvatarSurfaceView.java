package com.example.smartstudy.ui.chat;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

public class AiAvatarSurfaceView extends FrameLayout {
    private View activeAvatarView;
    private RealisticAvatarSurfaceView realisticAvatarView;
    private ProceduralAvatarSurfaceView fallbackAvatarView;
    private boolean thinking;
    private boolean speaking;
    private OnClickListener forwardedClickListener;

    public AiAvatarSurfaceView(Context context) {
        this(context, null);
    }

    public AiAvatarSurfaceView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AiAvatarSurfaceView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize(context);
    }

    private void initialize(Context context) {
        setClickable(true);
        setFocusable(true);

        if (RealisticAvatarConfig.hasLocalModel(context)) {
            try {
                realisticAvatarView = new RealisticAvatarSurfaceView(context);
                setActiveAvatarView(realisticAvatarView);
                return;
            } catch (Throwable ignored) {
                realisticAvatarView = null;
            }
        }

        fallbackAvatarView = new ProceduralAvatarSurfaceView(context);
        setActiveAvatarView(fallbackAvatarView);
    }

    private void setActiveAvatarView(View child) {
        removeAllViews();
        activeAvatarView = child;
        LayoutParams params = new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
        );
        addView(child, params);
        applyState();
        if (forwardedClickListener != null) {
            child.setOnClickListener(forwardedClickListener);
        }
    }

    public void setThinking(boolean thinking) {
        this.thinking = thinking;
        if (thinking) {
            this.speaking = false;
        }
        applyState();
    }

    public void setSpeaking(boolean speaking) {
        this.speaking = speaking;
        if (speaking) {
            this.thinking = false;
        }
        applyState();
    }

    private void applyState() {
        if (realisticAvatarView != null) {
            realisticAvatarView.setThinking(thinking);
            realisticAvatarView.setSpeaking(speaking);
        }
        if (fallbackAvatarView != null) {
            fallbackAvatarView.setThinking(thinking);
            fallbackAvatarView.setSpeaking(speaking);
        }
    }

    public void onResume() {
        if (realisticAvatarView != null) {
            realisticAvatarView.onResume();
        }
        if (fallbackAvatarView != null) {
            fallbackAvatarView.onResume();
        }
    }

    public void onPause() {
        if (realisticAvatarView != null) {
            realisticAvatarView.onPause();
        }
        if (fallbackAvatarView != null) {
            fallbackAvatarView.onPause();
        }
    }

    @Override
    public void setOnClickListener(@Nullable OnClickListener listener) {
        forwardedClickListener = listener;
        super.setOnClickListener(listener);
        if (activeAvatarView != null) {
            activeAvatarView.setOnClickListener(listener);
        }
    }
}
