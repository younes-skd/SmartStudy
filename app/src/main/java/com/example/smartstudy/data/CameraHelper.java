package com.example.smartstudy.data;

import android.content.Context;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

/**
 * Helpers for routing camera output to a file inside the app's private storage,
 * exposed via FileProvider so the system camera app can write to it.
 */
public final class CameraHelper {

    private static final String SUBDIR = "quiz_photos";

    private CameraHelper() {}

    /** Allocate a unique JPEG file for a quiz. The path returned is what we persist in Room. */
    public static File newPhotoFile(Context context, long quizId) throws IOException {
        File dir = new File(context.getFilesDir(), SUBDIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Could not create photo dir: " + dir);
        }
        String name = "quiz_" + quizId + "_" + System.currentTimeMillis() + ".jpg";
        File file = new File(dir, name);
        if (!file.createNewFile()) {
            // Allow overwriting; createNewFile only false if it already exists, fine.
        }
        return file;
    }

    /** Wrap a File in a content:// URI the camera app is permitted to write to. */
    public static Uri uriForFile(Context context, File file) {
        String authority = context.getPackageName() + ".fileprovider";
        return FileProvider.getUriForFile(context, authority, file);
    }
}
