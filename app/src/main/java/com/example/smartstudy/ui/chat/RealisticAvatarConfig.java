package com.example.smartstudy.ui.chat;

import android.content.Context;

import java.io.IOException;

public final class RealisticAvatarConfig {
    public static final String GLB_ASSET_PATH = "avatar/realistic_human_avatar.glb";
    public static final String GLTF_ASSET_PATH = "avatar/realistic_human_avatar.gltf";

    private RealisticAvatarConfig() {
    }

    public static boolean hasLocalModel(Context context) {
        return hasAsset(context, GLB_ASSET_PATH) || hasAsset(context, GLTF_ASSET_PATH);
    }

    public static String getPreferredAssetPath(Context context) {
        if (hasAsset(context, GLB_ASSET_PATH)) {
            return GLB_ASSET_PATH;
        }
        if (hasAsset(context, GLTF_ASSET_PATH)) {
            return GLTF_ASSET_PATH;
        }
        return null;
    }

    private static boolean hasAsset(Context context, String assetPath) {
        try {
            context.getAssets().open(assetPath).close();
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }
}
