package io.github.vitarecomps.frontend;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

import java.io.File;

/**
 * Shared storage root for the game: /storage/emulated/0/Games/<game_storage_folder>
 * (e.g. /sdcard/Games/SoulSacrificeDelta), matching the handheld's /sdcard/Games layout.
 */
final class StoragePaths {
    private StoragePaths() {}

    static String storageFolderName(Context context) {
        String name = context.getString(R.string.game_storage_folder);
        return (name != null && !name.isEmpty()) ? name : "SoulSacrificeDelta";
    }

    static boolean hasStorageAccess(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
            return Environment.isExternalStorageManager();
        return context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    static Intent manageStorageIntent(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:" + context.getPackageName()));
            if (intent.resolveActivity(context.getPackageManager()) != null)
                return intent;
            return new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
        }
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:" + context.getPackageName()));
    }

    static File gameDir(Context context) {
        File extRoot = Environment.getExternalStorageDirectory();
        if (extRoot != null) {
            File dir = new File(new File(extRoot, "Games"), storageFolderName(context));
            if (hasStorageAccess(context)) {
                dir.mkdirs();
                return dir;
            }
            if (dir.isDirectory() && dir.canWrite())
                return dir;
        }
        File fallback = context.getExternalFilesDir(null);
        return fallback != null ? fallback : context.getFilesDir();
    }
}
