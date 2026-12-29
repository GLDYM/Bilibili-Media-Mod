package dev.polaris_light.bilibili_media.util;

import dev.polaris_light.bilibili_media.BiliBiliMedia;
import dev.polaris_light.bilibili_media.auth.BiliCookieStore;
import org.watermedia.api.platform.DataQuality;
import org.watermedia.api.platform.DataSource;
import org.watermedia.api.platform.IPlatform;
import org.watermedia.api.platform.PlatformData;
import org.watermedia.api.platform.PlatformException;
import org.watermedia.api.platform.PlatformAPI;
import org.watermedia.api.util.MediaType;
import org.watermedia.api.util.Metadata;
import org.watermedia.api.util.RequestHeaders;

import java.net.URI;
import java.time.Instant;
import java.util.List;

/** WaterMedia 3.x adapter for all resolvers provided by the mod. */
public final class BilibiliPlatform implements IPlatform {
    private static final long DATA_TTL_SECONDS = 300L;
    private static final BilibiliPlatform INSTANCE = new BilibiliPlatform();

    public static void ensureRegistered() {
        PlatformAPI.unregister(INSTANCE);
        PlatformAPI.register(INSTANCE);
    }

    @Override
    public String name() {
        return "bilibili_media";
    }

    @Override
    public PlatformData getData(URI uri) throws Exception {
        if (uri == null || BiliBiliMedia.config == null) {
            return null;
        }

        LegacyPatch.Result result;
        if (new BilibiliLivePatch().isValid(uri)) {
            result = resolve(new BilibiliLivePatch(), uri);
        } else if (new BilibiliBangumiPatch().isValid(uri)) {
            result = resolve(new BilibiliBangumiPatch(), uri);
        } else if (new YhdmPatch().isValid(uri)) {
            result = resolve(new YhdmPatch(), uri);
        } else if (new BilibiliPatch().isValid(uri)) {
            result = resolve(new BilibiliPatch(), uri);
        } else {
            return null;
        }

        return toPlatformData(result.uri());
    }

    private static LegacyPatch.Result resolve(LegacyPatch resolver, URI uri)
            throws PlatformException {
        try {
            return resolver.patch(uri, LegacyPatch.Quality.HIGH);
        } catch (LegacyPatch.FixingURLException e) {
            throw new PlatformException(BilibiliPlatform.class,
                    "无法解析媒体链接 " + uri + ": " + e.getMessage(), e);
        }
    }

    private static PlatformData toPlatformData(URI mediaUri) {
        RequestHeaders headers = new RequestHeaders()
                .set("User-Agent", "Mozilla/5.0")
                .set("Referer", "https://www.bilibili.com/")
                .set("Origin", "https://www.bilibili.com");
        String cookie = BiliCookieStore.getCookie();
        if (cookie != null && !cookie.isBlank()) {
            headers.set("Cookie", cookie);
        }

        DataQuality quality = new DataQuality(mediaUri, 0, 0);
        Metadata metadata = new Metadata("Bilibili Media", null, Instant.now(), 0L, null);
        DataSource source = new DataSource(
                MediaType.VIDEO,
                null,
                metadata,
                headers,
                List.of(quality),
                List.of(),
                List.of());
        return new PlatformData(Instant.now().plusSeconds(DATA_TTL_SECONDS), source);
    }
}
