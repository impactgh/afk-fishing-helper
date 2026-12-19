package com.afkfishinghelper;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Slf4j
@Singleton
final class DiscordWebhook {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final Pattern WEBHOOK_URL =
            Pattern.compile("^https://(?:(?:canary|ptb)\\.)?(?:discord|discordapp)\\.com/api/webhooks/\\d+/[\\w-]+$");
    private static final Pattern USER_ID = Pattern.compile("^\\d{5,25}$");

    static final int COLOR_ALERT = 0xE74C3C;
    static final int COLOR_WARN = 0xF39C12;
    static final int COLOR_INFO = 0x3498DB;

    private final OkHttpClient httpClient;
    private final Gson gson;

    @Inject
    DiscordWebhook(OkHttpClient httpClient, Gson gson) {
        this.httpClient = httpClient;
        this.gson = gson;
    }

    static boolean isValidWebhookUrl(String url) {
        return url != null && WEBHOOK_URL.matcher(url.trim()).matches();
    }

    static final class Field {
        final String name;
        final String value;

        Field(String name, String value) {
            this.name = name;
            this.value = value;
        }
    }

    /** Sends asynchronously. The URL is never logged because it acts as a credential. */
    void send(String webhookUrl, String mentionUserId, String title, String description, int color, List<Field> fields) {
        if (!isValidWebhookUrl(webhookUrl)) {
            log.warn("Discord webhook URL is missing or not a valid Discord webhook URL");
            return;
        }

        JsonObject embed = new JsonObject();
        embed.addProperty("title", title);
        embed.addProperty("description", description);
        embed.addProperty("color", color);
        embed.addProperty("timestamp", Instant.now().toString());
        JsonArray fieldArray = new JsonArray();
        for (Field field : fields) {
            JsonObject f = new JsonObject();
            f.addProperty("name", field.name);
            f.addProperty("value", field.value);
            f.addProperty("inline", true);
            fieldArray.add(f);
        }
        embed.add("fields", fieldArray);

        JsonObject body = new JsonObject();
        JsonArray embeds = new JsonArray();
        embeds.add(embed);
        body.add("embeds", embeds);
        body.addProperty("username", "AFK Fishing Helper");

        String mention = mentionUserId == null ? "" : mentionUserId.trim();
        if (USER_ID.matcher(mention).matches()) {
            // The ping is what makes the phone buzz even when the channel is muted/mentions-only.
            body.addProperty("content", "<@" + mention + ">");
            JsonObject allowed = new JsonObject();
            JsonArray users = new JsonArray();
            users.add(mention);
            allowed.add("users", users);
            body.add("allowed_mentions", allowed);
        }

        Request request = new Request.Builder()
                .url(webhookUrl.trim())
                .post(RequestBody.create(JSON, gson.toJson(body)))
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                log.warn("Discord webhook request failed: {}", e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) {
                try (Response r = response) {
                    if (r.isSuccessful()) {
                        log.debug("Discord webhook delivered: \"{}\" (HTTP {})", title, r.code());
                    } else {
                        log.warn("Discord webhook returned HTTP {} for \"{}\"", r.code(), title);
                    }
                }
            }
        });
    }
}
