package app.xfilter.extension;

import android.util.Log;

import java.net.URI;

/** Temporary: logs outgoing API request URLs, to find which parameters the app sends for topics. */
@SuppressWarnings("unused")
public final class RequestLog {
    /** Called at the start of X's client header builder, once per API request. */
    public static void log(URI uri) {
        if (uri == null) return;
        String line = uri.getHost() + uri.getPath() + (uri.getQuery() == null ? "" : "?" + uri.getQuery());
        // Logcat truncates an entry at ~4 KB and GraphQL GET URLs are often longer.
        for (int i = 0; i < line.length(); i += 3000) {
            Log.d(PostFilter.TAG, "request " + line.substring(i, Math.min(line.length(), i + 3000)));
        }
    }
}
