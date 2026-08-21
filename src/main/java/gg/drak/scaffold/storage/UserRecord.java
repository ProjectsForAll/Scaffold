package gg.drak.scaffold.storage;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Per-player research and stats stored as JSON-ish strings plus parsed research ids.
 */
public final class UserRecord {
    private final UUID uuid;
    private final Set<String> research;
    private String statsJson;

    public UserRecord(UUID uuid) {
        this.uuid = uuid;
        this.research = new HashSet<>();
        this.statsJson = "{}";
    }

    public UserRecord(UUID uuid, Set<String> research, String statsJson) {
        this.uuid = uuid;
        this.research = research == null ? new HashSet<>() : new HashSet<>(research);
        this.statsJson = statsJson == null ? "{}" : statsJson;
    }

    public UUID uuid() {
        return this.uuid;
    }

    public Set<String> research() {
        return this.research;
    }

    public String statsJson() {
        return this.statsJson;
    }

    public void setStatsJson(String statsJson) {
        this.statsJson = statsJson == null ? "{}" : statsJson;
    }

    public boolean receivedGuide() {
        JsonObject root = statsObject();
        return root.has("guideGiven") && root.get("guideGiven").getAsBoolean();
    }

    public void setReceivedGuide(boolean received) {
        JsonObject root = statsObject();
        root.addProperty("guideGiven", received);
        this.statsJson = root.toString();
    }

    public String researchCsv() {
        return String.join(",", this.research);
    }

    public static Set<String> parseResearch(String csv) {
        Set<String> set = new HashSet<>();
        if (csv == null || csv.isBlank()) {
            return set;
        }
        for (String part : csv.split(",")) {
            if (!part.isBlank()) {
                set.add(part.trim());
            }
        }
        return set;
    }

    private JsonObject statsObject() {
        try {
            JsonElement element = JsonParser.parseString(this.statsJson == null || this.statsJson.isBlank() ? "{}" : this.statsJson);
            if (element.isJsonObject()) {
                return element.getAsJsonObject();
            }
        } catch (RuntimeException ignored) {
            // Replace corrupt stats with a fresh object.
        }
        return new JsonObject();
    }
}
