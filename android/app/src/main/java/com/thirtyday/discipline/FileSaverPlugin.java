package com.thirtyday.discipline;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.OutputStream;

@CapacitorPlugin(name = "FileSaver")
public class FileSaverPlugin extends Plugin {
    @PluginMethod
    public void saveBase64(PluginCall call) {
        String filename = call.getString("filename", "30-day-file");
        String mimeType = call.getString("mimeType", "application/octet-stream");
        String base64 = call.getString("data", "");
        if (base64.isEmpty()) {
            call.reject("File data is empty");
            return;
        }

        Uri uri = null;
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                call.reject("Direct Downloads are supported on Android 10 and newer");
                return;
            }

            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            ContentResolver resolver = getContext().getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/30 DAY");
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            // Downloads is the correct permission-free public collection on Android 10+.
            Uri collection = MediaStore.Downloads.getContentUri(
                    MediaStore.VOLUME_EXTERNAL_PRIMARY);
            uri = resolver.insert(collection, values);
            if (uri == null) {
                // A few vendor Android builds expose the same collection through Files.
                uri = resolver.insert(
                        MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                        values);
            }
            if (uri == null) {
                throw new IllegalStateException("Could not create Downloads file");
            }

            try (OutputStream output = resolver.openOutputStream(uri, "w")) {
                if (output == null) {
                    throw new IllegalStateException("Could not open Downloads file");
                }
                output.write(bytes);
                output.flush();
            }

            ContentValues ready = new ContentValues();
            ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (resolver.update(uri, ready, null, null) <= 0) {
                throw new IllegalStateException("Could not finalize Downloads file");
            }

            JSObject result = new JSObject();
            result.put("uri", uri.toString());
            result.put("filename", filename);
            call.resolve(result);
        } catch (Exception error) {
            if (uri != null) {
                try {
                    getContext().getContentResolver().delete(uri, null, null);
                } catch (Exception ignored) {
                    // Best effort cleanup of an incomplete pending item.
                }
            }
            call.reject("Could not save file to Downloads", error);
        }
    }
}
