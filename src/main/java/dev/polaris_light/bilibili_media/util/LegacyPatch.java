package dev.polaris_light.bilibili_media.util;

import java.net.URI;

/**
 * Internal adapter for the resolver code that predates WaterMedia's platform API.
 */
public abstract class LegacyPatch {
    public enum Quality {
        LOWEST, LOW, MIDDLE, HIGH, HIGHEST
    }

    public record Result(URI uri, boolean remote, boolean cacheHit) {
    }

    public static class FixingURLException extends Exception {
        private final URI source;

        public FixingURLException(URI source, Throwable cause) {
            super(cause == null ? null : cause.getMessage(), cause);
            this.source = source;
        }

        public FixingURLException(String source, Throwable cause) {
            this(URI.create(source), cause);
        }

        public URI source() {
            return source;
        }
    }

    public abstract String platform();

    public abstract boolean isValid(URI uri);

    public Result patch(URI uri, Quality prefQuality) throws FixingURLException {
        return null;
    }
}
