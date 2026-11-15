package common.beatback.levels.info

import com.google.gson.JsonObject
import common.beatback.lib.HelperFunctions

record LevelInfo(String name, String author, String description, Long createdTimestamp, Long editedTimestamp, Integer protocolVersion) {
    static final LevelInfo EMPTY = new LevelInfo(
        "",
        "",
        "",
        0,
        0,
        0
    )
    static LevelInfo fromJSON(JsonObject json) {
        new LevelInfo(
            json.getAsJsonPrimitive("name").getAsString(),
            json.getAsJsonPrimitive("author").getAsString(),
            json.getAsJsonPrimitive("description").getAsString(),
            json.getAsJsonPrimitive("created_timestamp").getAsLong(),
            json.getAsJsonPrimitive("edited_timestamp").getAsLong(),
            json.getAsJsonPrimitive("protocol_version").getAsInt()
        )
    }
    JsonObject toJSON() {
        def obj = new JsonObject()
        obj.addProperty("name", name())
        obj.addProperty("author", author())
        obj.addProperty("description", description())
        obj.addProperty("created_timestamp", createdTimestamp())
        obj.addProperty("edited_timestamp", editedTimestamp())
        obj.addProperty("protocol_version", protocolVersion())
        return obj
    }

    Boolean isCompatible() {
        return HelperFunctions.CURRENT_PROTOCOL_VERSION >= protocolVersion()
    }
}