package common.beatback.levels.info

import com.google.gson.JsonObject

record LevelInfo(String name, String author, String description, Integer protocolVersion) {
    static LevelInfo fromJSON(JsonObject json) {
        new LevelInfo(
            json.getAsJsonPrimitive("name").getAsString(),
            json.getAsJsonPrimitive("author").getAsString(),
            json.getAsJsonPrimitive("description").getAsString(),
            json.getAsJsonPrimitive("protocol_version").getAsInt()
        )
    }
    JsonObject toJSON() {
        def obj = new JsonObject()
        obj.addProperty("name", name())
        obj.addProperty("author", author())
        obj.addProperty("description", description())
        obj.addProperty("protocol_version", protocolVersion())
        return obj
    }
}