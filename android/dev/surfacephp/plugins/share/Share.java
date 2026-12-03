package dev.surfacephp.plugins.share;

import android.app.Activity;
import android.content.Intent;
import dev.surfacephp.app.SurfacePlugin;
import java.util.function.Consumer;
import org.json.JSONException;
import org.json.JSONObject;

public final class Share implements SurfacePlugin {
    @Override
    public void call(Activity activity, String operation, JSONObject payload, Consumer<JSONObject> complete) {
        JSONObject response = new JSONObject();
        try {
            if (!"text".equals(operation)) {
                throw new IllegalArgumentException("Unknown share operation");
            }
            if (!activity.hasWindowFocus()) {
                throw new IllegalStateException("Sharing requires a focused application window");
            }
            if (!(payload.opt("text") instanceof String)) {
                throw new IllegalArgumentException("text must be a string");
            }
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, payload.getString("text"));
            activity.startActivity(Intent.createChooser(send, null));
            response.put("ok", true).put("value", true);
        } catch (RuntimeException | JSONException error) {
            response = failure(error);
        }
        complete.accept(response);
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
