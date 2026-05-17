package com.example.smartstudy.ui.chat;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class ProceduralAvatarSurfaceView extends GLSurfaceView {
    private final AvatarRenderer renderer;
    private final float touchSlop;
    private float downX;
    private float downY;
    private boolean dragging = false;

    public ProceduralAvatarSurfaceView(Context context) {
        this(context, null);
    }

    public ProceduralAvatarSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setEGLContextClientVersion(2);
        renderer = new AvatarRenderer();
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setThinking(boolean thinking) {
        renderer.setThinking(thinking);
    }

    public void setSpeaking(boolean speaking) {
        renderer.setSpeaking(speaking);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - downX;
                float dy = event.getY() - downY;
                if (!dragging && Math.hypot(dx, dy) > touchSlop) {
                    dragging = true;
                }
                renderer.setLookTarget(
                        clamp(dx / Math.max(1f, getWidth() * 0.35f), -1f, 1f),
                        clamp(dy / Math.max(1f, getHeight() * 0.35f), -1f, 1f)
                );
                return true;
            case MotionEvent.ACTION_UP:
                renderer.setLookTarget(0f, 0f);
                if (!dragging) {
                    performClick();
                }
                dragging = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                renderer.setLookTarget(0f, 0f);
                dragging = false;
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

    private static class AvatarRenderer implements Renderer {
        private final float[] projectionMatrix = new float[16];
        private final float[] viewMatrix = new float[16];
        private final float[] modelMatrix = new float[16];
        private final float[] mvpMatrix = new float[16];
        private final float[] scratchMatrix = new float[16];

        private CubeMesh cubeMesh;
        private int program;
        private int positionHandle;
        private int colorHandle;
        private int mvpHandle;

        private volatile boolean thinking;
        private volatile boolean speaking;
        private volatile float targetYaw;
        private volatile float targetPitch;
        private float currentYaw;
        private float currentPitch;
        private long startTime;

        void setThinking(boolean thinking) {
            this.thinking = thinking;
            if (thinking) {
                this.speaking = false;
            }
        }

        void setSpeaking(boolean speaking) {
            this.speaking = speaking;
            if (speaking) {
                this.thinking = false;
            }
        }

        void setLookTarget(float yaw, float pitch) {
            targetYaw = yaw;
            targetPitch = pitch;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            GLES20.glClearColor(1f, 1f, 1f, 1f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_CULL_FACE);

            program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            positionHandle = GLES20.glGetAttribLocation(program, "aPosition");
            colorHandle = GLES20.glGetUniformLocation(program, "uColor");
            mvpHandle = GLES20.glGetUniformLocation(program, "uMvpMatrix");
            cubeMesh = new CubeMesh();
            startTime = System.currentTimeMillis();
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            float ratio = width / Math.max(1f, (float) height);
            Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 3f, 14f);
            Matrix.setLookAtM(viewMatrix, 0, 0f, 1.35f, 3.15f, 0f, 1.0f, 0f, 0f, 1f, 0f);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            GLES20.glUseProgram(program);

            float elapsed = (System.currentTimeMillis() - startTime) / 1000f;
            currentYaw += (targetYaw - currentYaw) * 0.10f;
            currentPitch += (targetPitch - currentPitch) * 0.10f;

            float idleBob = (float) Math.sin(elapsed * 1.8f) * 0.08f;
            float thinkLift = thinking ? (float) Math.sin(elapsed * 4.6f) * 0.05f : 0f;
            float talkPulse = speaking ? Math.abs((float) Math.sin(elapsed * 9f)) : 0f;
            float baseY = -1.25f + idleBob + thinkLift;
            float headYaw = currentYaw * 28f + (thinking ? (float) Math.sin(elapsed * 2.2f) * 6f : 0f);
            float headPitch = currentPitch * 18f;

            float[] skin = color(0.83f, 0.67f, 0.56f);
            float[] skinShadow = color(0.76f, 0.60f, 0.50f);
            float[] hair = color(0.18f, 0.12f, 0.08f);
            float[] top = color(0.16f, 0.36f, 0.68f);
            float[] topDark = color(0.10f, 0.22f, 0.42f);
            float[] eyeWhite = color(0.95f, 0.97f, 1.00f);
            float[] iris = thinking ? color(0.18f, 0.62f, 0.56f) : color(0.28f, 0.39f, 0.22f);
            float[] lip = speaking ? color(0.73f, 0.36f, 0.42f) : color(0.64f, 0.38f, 0.38f);

            drawCube(0f, -1.33f, 0f, 2.3f, 0.16f, 1.8f, color(0.79f, 0.73f, 0.92f));
            drawCube(0f, -0.92f, 0f, 1.10f, 0.86f, 0.62f, top);
            drawCube(0f, -0.74f, 0.08f, 0.92f, 0.42f, 0.58f, topDark);
            drawCube(-0.76f, -0.86f, 0f, 0.22f, 0.74f, 0.22f, skin);
            drawCube(0.76f, -0.86f, 0f, 0.22f, 0.74f, 0.22f, skin);
            drawCube(0f, -0.26f, 0f, 0.32f, 0.44f, 0.26f, skinShadow);

            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.translateM(modelMatrix, 0, 0f, baseY, 0f);
            Matrix.rotateM(modelMatrix, 0, headYaw, 0f, 1f, 0f);
            Matrix.rotateM(modelMatrix, 0, headPitch, 1f, 0f, 0f);

            drawModelCube(modelMatrix, 0f, 0.04f, 0f, 1.16f, 1.34f, 1.02f, skin);
            drawModelCube(modelMatrix, 0f, 0.46f, -0.02f, 1.22f, 0.62f, 1.08f, hair);
            drawModelCube(modelMatrix, 0f, 0.18f, -0.42f, 1.08f, 0.94f, 0.20f, hair);
            drawModelCube(modelMatrix, -0.57f, 0.00f, -0.10f, 0.18f, 0.82f, 0.48f, hair);
            drawModelCube(modelMatrix, 0.57f, 0.00f, -0.10f, 0.18f, 0.82f, 0.48f, hair);

            float eyeHeight = speaking ? 0.11f : (thinking ? 0.12f + 0.03f * talkPulse : 0.10f);
            drawModelCube(modelMatrix, -0.26f, 0.12f, 0.48f, 0.18f, eyeHeight, 0.05f, eyeWhite);
            drawModelCube(modelMatrix, 0.26f, 0.12f, 0.48f, 0.18f, eyeHeight, 0.05f, eyeWhite);
            drawModelCube(modelMatrix, -0.26f, 0.12f, 0.53f, 0.07f, 0.10f, 0.03f, iris);
            drawModelCube(modelMatrix, 0.26f, 0.12f, 0.53f, 0.07f, 0.10f, 0.03f, iris);
            drawModelCube(modelMatrix, -0.27f, 0.31f, 0.50f, 0.24f, 0.04f, 0.05f, hair);
            drawModelCube(modelMatrix, 0.27f, 0.31f, 0.50f, 0.24f, 0.04f, 0.05f, hair);

            drawModelCube(modelMatrix, 0f, -0.04f, 0.50f, 0.08f, 0.20f, 0.05f, skinShadow);
            float mouthHeight = 0.05f + talkPulse * 0.15f;
            float mouthWidth = speaking ? 0.28f : 0.22f;
            drawModelCube(modelMatrix, 0f, -0.28f, 0.50f, mouthWidth, mouthHeight, 0.05f, lip);
            drawModelCube(modelMatrix, 0f, -0.18f, 0.52f, 0.22f, 0.03f, 0.04f, skinShadow);

            float shoulderPulse = speaking ? 0.03f + talkPulse * 0.08f : 0.03f;
            drawModelCube(modelMatrix, -0.62f, -0.58f, 0.06f, 0.18f, 0.34f + shoulderPulse, 0.18f, top);
            drawModelCube(modelMatrix, 0.62f, -0.58f, 0.06f, 0.18f, 0.34f + shoulderPulse, 0.18f, top);
        }

        private void drawCube(float x, float y, float z, float sx, float sy, float sz, float[] color) {
            Matrix.setIdentityM(modelMatrix, 0);
            drawModelCube(modelMatrix, x, y, z, sx, sy, sz, color);
        }

        private void drawModelCube(float[] baseMatrix, float x, float y, float z,
                                   float sx, float sy, float sz, float[] color) {
            System.arraycopy(baseMatrix, 0, scratchMatrix, 0, baseMatrix.length);
            Matrix.translateM(scratchMatrix, 0, x, y, z);
            Matrix.scaleM(scratchMatrix, 0, sx, sy, sz);
            Matrix.multiplyMM(mvpMatrix, 0, viewMatrix, 0, scratchMatrix, 0);
            Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, mvpMatrix, 0);

            GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvpMatrix, 0);
            GLES20.glUniform4fv(colorHandle, 1, color, 0);
            cubeMesh.draw(positionHandle);
        }

        private static float[] color(float r, float g, float b) {
            return new float[]{r, g, b, 1f};
        }

        private static int createProgram(String vertexShaderCode, String fragmentShaderCode) {
            int vertexShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode);
            int fragmentShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode);
            int shaderProgram = GLES20.glCreateProgram();
            GLES20.glAttachShader(shaderProgram, vertexShader);
            GLES20.glAttachShader(shaderProgram, fragmentShader);
            GLES20.glLinkProgram(shaderProgram);
            return shaderProgram;
        }

        private static int compileShader(int type, String shaderCode) {
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, shaderCode);
            GLES20.glCompileShader(shader);
            return shader;
        }

        private static final String VERTEX_SHADER =
                "uniform mat4 uMvpMatrix;\n" +
                "attribute vec4 aPosition;\n" +
                "void main() {\n" +
                "  gl_Position = uMvpMatrix * aPosition;\n" +
                "}";

        private static final String FRAGMENT_SHADER =
                "precision mediump float;\n" +
                "uniform vec4 uColor;\n" +
                "void main() {\n" +
                "  gl_FragColor = uColor;\n" +
                "}";
    }

    private static class CubeMesh {
        private static final float[] VERTICES = {
                -0.5f,  0.5f,  0.5f,   -0.5f, -0.5f,  0.5f,    0.5f, -0.5f,  0.5f,
                -0.5f,  0.5f,  0.5f,    0.5f, -0.5f,  0.5f,    0.5f,  0.5f,  0.5f,
                -0.5f,  0.5f, -0.5f,    0.5f, -0.5f, -0.5f,   -0.5f, -0.5f, -0.5f,
                -0.5f,  0.5f, -0.5f,    0.5f,  0.5f, -0.5f,    0.5f, -0.5f, -0.5f,
                -0.5f,  0.5f, -0.5f,   -0.5f, -0.5f, -0.5f,   -0.5f, -0.5f,  0.5f,
                -0.5f,  0.5f, -0.5f,   -0.5f, -0.5f,  0.5f,   -0.5f,  0.5f,  0.5f,
                 0.5f,  0.5f, -0.5f,    0.5f, -0.5f,  0.5f,    0.5f, -0.5f, -0.5f,
                 0.5f,  0.5f, -0.5f,    0.5f,  0.5f,  0.5f,    0.5f, -0.5f,  0.5f,
                -0.5f,  0.5f, -0.5f,   -0.5f,  0.5f,  0.5f,    0.5f,  0.5f,  0.5f,
                -0.5f,  0.5f, -0.5f,    0.5f,  0.5f,  0.5f,    0.5f,  0.5f, -0.5f,
                -0.5f, -0.5f, -0.5f,    0.5f, -0.5f,  0.5f,   -0.5f, -0.5f,  0.5f,
                -0.5f, -0.5f, -0.5f,    0.5f, -0.5f, -0.5f,    0.5f, -0.5f,  0.5f
        };

        private final FloatBuffer vertexBuffer;

        CubeMesh() {
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(VERTICES.length * 4);
            byteBuffer.order(ByteOrder.nativeOrder());
            vertexBuffer = byteBuffer.asFloatBuffer();
            vertexBuffer.put(VERTICES);
            vertexBuffer.position(0);
        }

        void draw(int positionHandle) {
            vertexBuffer.position(0);
            GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer);
            GLES20.glEnableVertexAttribArray(positionHandle);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, VERTICES.length / 3);
        }
    }
}
