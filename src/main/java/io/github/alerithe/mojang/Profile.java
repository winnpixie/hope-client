package io.github.alerithe.mojang;

import com.google.gson.JsonSyntaxException;
import org.apache.http.HttpResponse;

import java.io.IOException;

public class Profile {
    public String name;
    public String id;
    public boolean legacy = false;
    public boolean demo = false;

    public NameEntry[] getNameHistory() throws IOException, JsonSyntaxException {
        return MinecraftAPI.getNameHistory(id);
    }

    public boolean hasCape(CapeProvider provider) {
        switch (provider) {
            case MOJANG:
                // TODO: Implement
                return false;
            case OPTIFINE:
                try {
                    HttpResponse response = MinecraftAPI
                            .httpGet("http://s.optifine.net/capes/" + name + ".png");

                    return response.getStatusLine().getStatusCode() == 200;
                } catch (IOException ioe) {
                    // ignore throw
                    return false;
                }
            default:
                return false;
        }
    }

    public static class NameEntry {
        public String name;
        public long changedToAt = 0L;
    }
}
