package dev.surfacephp.plugins.share;

import android.app.Activity;
import android.content.Intent;
import android.content.ClipData;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import org.json.JSONArray;
import dev.surfacephp.app.SurfacePlugin;
import java.util.function.Consumer;
import org.json.JSONException;
import org.json.JSONObject;

public final class Share implements SurfacePlugin {
    @Override
    public void call(Activity activity, String operation, JSONObject payload, Consumer<JSONObject> complete) {
        JSONObject response = new JSONObject();
        try {
            if (!activity.hasWindowFocus()) {
                throw new IllegalStateException("Sharing requires a focused application window");
            }
            Intent send;
            if ("files".equals(operation)) {
                send = files(activity, payload.getJSONArray("paths"));
            } else if ("text".equals(operation) && payload.opt("text") instanceof String) {
                send = new Intent(Intent.ACTION_SEND).setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT, payload.getString("text"));
            } else {
                throw new IllegalArgumentException("Invalid share operation or payload");
            }
            activity.startActivity(Intent.createChooser(send, null));
            response.put("ok", true).put("value", true);
        } catch (RuntimeException | JSONException | IOException error) {
            response = failure(error);
        }
        complete.accept(response);
    }

    private Intent files(Activity activity, JSONArray paths) throws JSONException, IOException {
        if (paths.length() < 1 || paths.length() > 32) throw new IllegalArgumentException("Invalid file count");
        String root = activity.getFilesDir().getCanonicalPath() + "/";
        String cache = activity.getCacheDir().getCanonicalPath() + "/";
        ArrayList<Uri> uris = new ArrayList<>();
        String type = null;
        for (int i = 0; i < paths.length(); i++) {
            File file = new File(paths.getString(i)).getCanonicalFile();
            String path = file.getPath();
            if ((!path.startsWith(root) && !path.startsWith(cache)) || !file.isFile()) {
                throw new IllegalArgumentException("Expected a private application file");
            }
            Uri uri = new Uri.Builder().scheme("content").authority(activity.getPackageName() + ".files")
                .appendPath(path).build();
            uris.add(uri);
            String name = file.getName();
            String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(java.util.Locale.ROOT);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
            if (mime == null) mime = "application/octet-stream";
            if (type == null) type = mime;
            else if (!type.equals(mime)) type = type.startsWith("image/") && mime.startsWith("image/") ? "image/*" : "*/*";
        }
        Intent send = new Intent(uris.size() == 1 ? Intent.ACTION_SEND : Intent.ACTION_SEND_MULTIPLE);
        send.setType(type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        ClipData clip = ClipData.newRawUri("attachment", uris.get(0));
        for (int i = 1; i < uris.size(); i++) clip.addItem(new ClipData.Item(uris.get(i)));
        send.setClipData(clip);
        if (uris.size() == 1) send.putExtra(Intent.EXTRA_STREAM, uris.get(0));
        else send.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
        return send;
    }

    private JSONObject failure(Exception error) {
        try {
            return new JSONObject().put("ok", false).put("error",
                error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage());
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
