package com.example.smartstudy.ui.chat;

import android.annotation.SuppressLint;
import android.content.Context;
import android.opengl.Matrix;
import android.util.AttributeSet;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import com.google.android.filament.Box;
import com.google.android.filament.Engine;
import com.google.android.filament.EntityManager;
import com.google.android.filament.LightManager;
import com.google.android.filament.Renderer;
import com.google.android.filament.View;
import com.google.android.filament.Viewport;
import com.google.android.filament.android.UiHelper;
import com.google.android.filament.gltfio.Animator;
import com.google.android.filament.gltfio.FilamentAsset;
import com.google.android.filament.utils.Float3;
import com.google.android.filament.utils.ModelViewer;
import com.google.android.filament.utils.Utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class RealisticAvatarSurfaceView extends SurfaceView implements Choreographer.FrameCallback {
    private static final Float3 AVATAR_CENTER = new Float3(0.0f, 0.55f, -3.0f);
    private final float touchSlop;
    private final Choreographer choreographer;
    private ModelViewer modelViewer;
    private boolean thinking;
    private boolean speaking;
    private boolean running;
    private boolean dragging;
    private float downX;
    private float downY;
    private int idleAnimationIndex = -1;
    private int speakingAnimationIndex = -1;
    private int thinkingAnimationIndex = -1;
    private int activeAnimationIndex = -1;
    private long animationStartNanos = 0L;
    private float[] baseTransform;

    public RealisticAvatarSurfaceView(Context context) {
        this(context, null);
    }

    public RealisticAvatarSurfaceView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RealisticAvatarSurfaceView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        choreographer = Choreographer.getInstance();
        initializeViewer();
    }

    private void initializeViewer() {
        Utils.init();
        modelViewer = new ModelViewer(
                this,
                Engine.create(),
                new UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK),
                null
        );
        modelViewer.getView().setBlendMode(View.BlendMode.TRANSLUCENT);
        modelViewer.getView().setViewport(new Viewport(0, 0, Math.max(1, getWidth()), Math.max(1, getHeight())));
        configurePortraitLighting();

        Renderer.ClearOptions clearOptions = modelViewer.getRenderer().getClearOptions();
        clearOptions.clear = true;
        clearOptions.clearColor[0] = 1f;
        clearOptions.clearColor[1] = 1f;
        clearOptions.clearColor[2] = 1f;
        clearOptions.clearColor[3] = 1f;
        modelViewer.getRenderer().setClearOptions(clearOptions);

        loadLocalAvatar();
        configureAssetPlacement();
        resolveAnimationIndices();
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    private void configurePortraitLighting() {
        Engine engine = modelViewer.getEngine();
        LightManager lightManager = engine.getLightManager();

        int keyLight = lightManager.getInstance(modelViewer.getLight());
        lightManager.setDirection(keyLight, 0.20f, -0.35f, -1.0f);
        lightManager.setIntensity(keyLight, 135_000.0f);
        lightManager.setShadowCaster(keyLight, false);

        int faceFillLight = EntityManager.get().create();
        new LightManager.Builder(LightManager.Type.POINT)
                .position(0.0f, 1.35f, -2.15f)
                .intensity(45_000.0f)
                .falloff(4.0f)
                .build(engine, faceFillLight);
        modelViewer.getScene().addEntity(faceFillLight);

        modelViewer.getCamera().setExposure(8.0f, 1.0f / 60.0f, 10.0f);
    }

    private void loadLocalAvatar() {
        String assetPath = RealisticAvatarConfig.getPreferredAssetPath(getContext());
        if (assetPath == null) {
            throw new IllegalStateException("No local avatar model found.");
        }
        try {
            if (assetPath.endsWith(".glb")) {
                modelViewer.loadModelGlb(readAssetBuffer(assetPath));
            } else {
                modelViewer.loadModelGltf(readAssetBuffer(assetPath), uri -> readRelativeAssetBuffer(uri));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load local avatar model.", e);
        }
    }

    private void configureAssetPlacement() {
        FilamentAsset asset = modelViewer.getAsset();
        if (asset == null) {
            return;
        }
        modelViewer.transformToUnitCube(AVATAR_CENTER);
        modelViewer.setCameraFocalLength(46.0f);
        baseTransform = createPortraitTransform(captureCurrentRootTransform(asset));
        applyBaseTransform(asset, baseTransform);
        applyRootMotion(0L);
    }

    private void resolveAnimationIndices() {
        Animator animator = modelViewer.getAnimator();
        if (animator == null) {
            return;
        }

        int animationCount = animator.getAnimationCount();
        for (int i = 0; i < animationCount; i++) {
            String name = animator.getAnimationName(i);
            String normalized = name == null ? "" : name.toLowerCase(Locale.US);
            if (idleAnimationIndex == -1 && containsAny(normalized, "idle", "breath", "relax")) {
                idleAnimationIndex = i;
            }
            if (speakingAnimationIndex == -1 && containsAny(normalized, "talk", "speak", "conversation", "chat")) {
                speakingAnimationIndex = i;
            }
            if (thinkingAnimationIndex == -1 && containsAny(normalized, "think", "listen", "ponder")) {
                thinkingAnimationIndex = i;
            }
        }

        if (animationCount > 0 && idleAnimationIndex == -1) {
            idleAnimationIndex = 0;
        }
        if (speakingAnimationIndex == -1) {
            speakingAnimationIndex = idleAnimationIndex;
        }
        if (thinkingAnimationIndex == -1) {
            thinkingAnimationIndex = idleAnimationIndex;
        }
    }

    public void setThinking(boolean thinking) {
        this.thinking = thinking;
        if (thinking) {
            this.speaking = false;
        }
    }

    public void setSpeaking(boolean speaking) {
        this.speaking = speaking;
        if (speaking) {
            this.thinking = false;
        }
    }

    public void onResume() {
        if (running) {
            return;
        }
        running = true;
        choreographer.postFrameCallback(this);
    }

    public void onPause() {
        if (!running) {
            return;
        }
        running = false;
        choreographer.removeFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!running || modelViewer == null) {
            return;
        }
        applyAnimation(frameTimeNanos);
        applyRootMotion(frameTimeNanos);
        modelViewer.render(frameTimeNanos);
        choreographer.postFrameCallback(this);
    }

    private void applyAnimation(long frameTimeNanos) {
        Animator animator = modelViewer.getAnimator();
        if (animator == null || animator.getAnimationCount() == 0) {
            return;
        }

        int desiredAnimation = thinking ? thinkingAnimationIndex
                : speaking ? speakingAnimationIndex
                : idleAnimationIndex;
        if (desiredAnimation < 0) {
            return;
        }
        if (desiredAnimation != activeAnimationIndex) {
            activeAnimationIndex = desiredAnimation;
            animationStartNanos = frameTimeNanos;
        }

        float duration = animator.getAnimationDuration(activeAnimationIndex);
        float elapsedSeconds = (frameTimeNanos - animationStartNanos) / 1_000_000_000f;
        if (duration > 0f) {
            elapsedSeconds = elapsedSeconds % duration;
        }
        animator.applyAnimation(activeAnimationIndex, elapsedSeconds);
        animator.updateBoneMatrices();
    }

    private void applyRootMotion(long frameTimeNanos) {
        FilamentAsset asset = modelViewer.getAsset();
        if (asset == null || baseTransform == null) {
            return;
        }

        float seconds = frameTimeNanos == 0L ? 0f : frameTimeNanos / 1_000_000_000f;
        float bob = (float) Math.sin(seconds * (speaking ? 2.6f : 1.6f)) * (speaking ? 0.035f : 0.02f);
        float sway = thinking ? (float) Math.sin(seconds * 1.1f) * 4.5f : 0f;

        float[] animated = baseTransform.clone();
        float[] translation = new float[16];
        float[] rotation = new float[16];
        float[] scratch = new float[16];
        Matrix.setIdentityM(translation, 0);
        Matrix.translateM(translation, 0, 0f, bob, 0f);
        Matrix.setRotateM(rotation, 0, sway, 0f, 1f, 0f);
        Matrix.multiplyMM(scratch, 0, translation, 0, rotation, 0);
        Matrix.multiplyMM(animated, 0, scratch, 0, baseTransform, 0);

        Engine engine = modelViewer.getEngine();
        int instance = engine.getTransformManager().getInstance(asset.getRoot());
        engine.getTransformManager().setTransform(instance, animated);
    }

    private void applyBaseTransform(FilamentAsset asset, float[] transform) {
        Engine engine = modelViewer.getEngine();
        int instance = engine.getTransformManager().getInstance(asset.getRoot());
        engine.getTransformManager().setTransform(instance, transform);
    }

    private float[] createPortraitTransform(float[] sourceTransform) {
        float[] translation = new float[16];
        float[] scale = new float[16];
        float[] portraitAdjustment = new float[16];
        float[] result = new float[16];

        Matrix.setIdentityM(translation, 0);
        Matrix.translateM(translation, 0, 0f, -2.5f, 0.08f);

        Matrix.setIdentityM(scale, 0);
        Matrix.scaleM(scale, 0, 2.15f, 2.15f, 2.15f);

        Matrix.multiplyMM(portraitAdjustment, 0, translation, 0, scale, 0);
        Matrix.multiplyMM(result, 0, portraitAdjustment, 0, sourceTransform, 0);
        return result;
    }

    private float[] captureCurrentRootTransform(FilamentAsset asset) {
        float[] transform = new float[16];
        Engine engine = modelViewer.getEngine();
        int instance = engine.getTransformManager().getInstance(asset.getRoot());
        engine.getTransformManager().getTransform(instance, transform);
        return transform;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (modelViewer == null) {
            return super.onTouchEvent(event);
        }

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                dragging = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.hypot(event.getX() - downX, event.getY() - downY) > touchSlop) {
                    dragging = true;
                }
                break;
            case MotionEvent.ACTION_UP:
                if (!dragging) {
                    performClick();
                }
                dragging = false;
                break;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                break;
            default:
                break;
        }
        modelViewer.onTouchEvent(event);
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDetachedFromWindow() {
        onPause();
        super.onDetachedFromWindow();
    }

    private ByteBuffer readAssetBuffer(String assetPath) throws IOException {
        try (InputStream inputStream = getContext().getAssets().open(assetPath)) {
            byte[] bytes = readAllBytes(inputStream);
            ByteBuffer buffer = ByteBuffer.allocateDirect(bytes.length);
            buffer.put(bytes);
            buffer.flip();
            return buffer;
        }
    }

    private ByteBuffer readRelativeAssetBuffer(String relativePath) {
        String assetPath = "avatar/" + relativePath;
        try {
            return readAssetBuffer(assetPath);
        } catch (IOException e) {
            throw new IllegalStateException("Missing avatar resource: " + assetPath, e);
        }
    }

    private static byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        return outputStream.toByteArray();
    }

    private static boolean containsAny(String source, String... probes) {
        for (String probe : probes) {
            if (source.contains(probe)) {
                return true;
            }
        }
        return false;
    }
}
