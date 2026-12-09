package io.github.alerithe.mojang;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.RequestBuilder;
import org.apache.http.impl.client.HttpClients;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;

public class MinecraftAPI {
    private static final HttpClient HTTP = HttpClients.createDefault();
    private static final Gson GSON = new GsonBuilder().create();
    private static final Comparator<Profile.NameEntry> entryComparator = Comparator.comparingLong(entry -> entry.changedToAt);

    public static final String API_BASE = "https://api.mojang.com";

    private MinecraftAPI() {
    }

    public static Profile getProfile(String username) throws IOException {
        String body = httpGetToString(API_BASE + "/users/profiles/minecraft/" + username);

        return GSON.fromJson(body, Profile.class);
    }

    public static Profile.NameEntry[] getNameHistory(String uuid) throws IOException {
        String body = httpGetToString(API_BASE + "/user/profiles/" + uuid + "/names");

        JsonArray entries = GSON.fromJson(body, JsonArray.class);
        Profile.NameEntry[] history = new Profile.NameEntry[entries.size()];

        for (int i = 0; i < history.length; i++) {
            history[i] = GSON.fromJson(entries.get(i),
                    Profile.NameEntry.class);
        }

        Arrays.sort(history, entryComparator);
        return history;
    }

    static HttpResponse httpGet(String uri) throws IOException {
        return HTTP.execute(RequestBuilder.get()
                .setUri(uri)
                .setHeader("User-Agent", "mojank")
                .build());
    }

    static String httpGetToString(String uri) throws IOException {
        HttpResponse response = httpGet(uri);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()))) {
            return reader.lines().collect(Collectors.joining());
        }
    }
}
