package common.beatback.levels


import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.sun.net.httpserver.HttpServer
import common.beatback.levels.gui.LevelListWidget
import common.beatback.levels.gui.LevelSelectionScreen
import common.beatback.levels.gui.LevelSelectionScreen.SortType
import common.beatback.lib.HelperFunctions

import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.FileIO
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.util.Util
import net.neoforged.neoforge.client.event.ScreenEvent
import org.jspecify.annotations.Nullable
import oshi.util.tuples.Pair

import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.nio.file.Path
import java.util.function.Function

class GithubAuth implements BundleEntrypoint {
    static final String LEVELS_REPO = "Beatback/beatback-levels"

    static final String ACCESS_TOKEN_FM_VARIABLE_NAME = "github_auth_token"
    static final String GITHUB_LOGIN_FM_VARIABLE_NAME = "github_auth_login"
    static final String FM_PACK_VERSION_VARIABLE_NAME = "pack_version"

    static final int LOGIN_SERVER_PORT = 3367
    static final String OAUTH_APP_CLIENT_ID = "Ov23lixNRqbrO16Yn5qc"
    static final String OAUTH_APP_CLIENT_SECRET = "8b9d3cf2168cf7a3387589961dc344db54a56fc8"

    static final String DEFAULT_INIT_PAGE =
"""
<script>
    window.onload = () => {
        let win = window.open("https://github.com/login/oauth/select_account?client_id=${OAUTH_APP_CLIENT_ID}&scope=public_repo&prompt=select_account&redirect_uri=http%3A%2F%2Flocalhost%3A3367%2Fgithub_auth", "_blank", "")
        if (win == null) document.body.textContent = "pls allow popups, close the tab and press the log in button again"
        else setTimeout(() => {window.close()}, 1000)
    }
</script>
"""
    static final String DEFAULT_RESPONSE_PAGE = """<script>window.onload = () => {window.open(\"\", \"_self\", \"\"); window.close()}</script>"""

    static final String EXTENDED_JSON_CACHE_FILENAME = "__extended_json_generation"

    static boolean sessionInitiated = false
    static HttpServer server
    static String accessToken

    static String githubName

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Init.Post.class, {
            if (sessionInitiated || !(it.getScreen() instanceof TitleScreen)) return
            sessionInitiated = true

            VariableHandler.setVariable(
                FM_PACK_VERSION_VARIABLE_NAME,
                HelperFunctions.getPackVersion()
            )
            VariableHandler.setVariable(LevelLoader.FM_DOWNLOADING_VARIABLE_NAME, "0")

            if (!VariableHandler.variableExists(ACCESS_TOKEN_FM_VARIABLE_NAME)) VariableHandler.setVariable(ACCESS_TOKEN_FM_VARIABLE_NAME, "")
            accessToken = VariableHandler.getVariable(ACCESS_TOKEN_FM_VARIABLE_NAME).value

            new Thread({
                updateGithubData()
            }).start()
        })

        server = HttpServer.create(new InetSocketAddress(LOGIN_SERVER_PORT), 0)
        server.createContext("/init_auth", {
            it.responseHeaders.set("Content-Type", "text/html")
            it.sendResponseHeaders(200, DEFAULT_INIT_PAGE.length())
            it.responseBody.write(DEFAULT_INIT_PAGE.bytes)
            it.responseBody.close()
        })
        server.createContext("/github_auth", {
            String code
            for (final def param in it.requestURI.query.split("&")) {
                def keyValue = param.split("=")
                if (keyValue[0] == "code") {
                    code = keyValue[1]
                    break
                }
            }
            
            if (code != null) {
                HttpRequest request = HttpRequest.newBuilder(
                    new URI("https://github.com/login/oauth/access_token?client_id=${OAUTH_APP_CLIENT_ID}&client_secret=${OAUTH_APP_CLIENT_SECRET}&code=${code}")
                )
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .header("Accept", "application/json")
                    .build()
                String response = HelperFunctions.HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body()

                JsonObject json = JsonParser.parseString(response).getAsJsonObject()
                if (json.has("access_token")) {
                    accessToken = json.get("access_token").getAsString()
                    VariableHandler.setVariable(ACCESS_TOKEN_FM_VARIABLE_NAME, accessToken)
                    updateGithubData()
                }
            }

            it.responseHeaders.set("Content-Type", "text/html")
            it.sendResponseHeaders(200, DEFAULT_RESPONSE_PAGE.length())
            it.responseBody.write(DEFAULT_RESPONSE_PAGE.bytes)
            it.responseBody.close()
        })
        server.setExecutor(null)
        server.start()
    }
    @Override
    void onUnload() {
        server.stop(0)
    }
    
    static void updateGithubData() {
        if (!accessToken) return

        githubName = getGithubApiData("user").get("login").getAsString()
        VariableHandler.setVariable(GITHUB_LOGIN_FM_VARIABLE_NAME, githubName)
    }
    static JsonObject getGithubApiData(String endpoint) {
        HttpRequest request = HttpRequest.newBuilder(
            new URI("https://api.github.com/${endpoint}")
        )
            .GET()
            .header("Accept", "application/json")
            .header("Authorization", "Bearer " + accessToken)
            .build()
        String response = HelperFunctions.HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body()

        return JsonParser.parseString(response).getAsJsonObject()
    }
    static String getGithubRawFile(String endpoint) {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(
            new URI("https://raw.githubusercontent.com/${endpoint}")
        ).GET()
        if (accessToken) requestBuilder = requestBuilder.header("Authorization", "Bearer " + accessToken)

        return HelperFunctions.HTTP_CLIENT.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString()).body()
    }
    static void downloadLevelFromGithub(String levelId) {
        new Thread({
            def fName = "${levelId}.bbmap"
            def levelsPath = FileOrganizer.DEFAULT_SUBDIRS["levels"].resolve(fName)

            if (FileIO.exists(levelsPath)) FileIO.delete(levelsPath)
            FileIO.download("https://raw.githubusercontent.com/${LEVELS_REPO}/refs/heads/main/levels/${fName}", levelsPath)

            FileOrganizer.regenerateCaches()
            if (LevelSelectionScreen.levelList.selected.levelId == levelId) {
                VariableHandler.setVariable(LevelSelectionScreen.SELECTED_LEVEL_LOCAL_VARIABLE_NAME, "1")
                VariableHandler.setVariable(LevelListWidget.FM_SELECTED_LEVEL_INCOMPAT_VARIABLE_NAME, !LevelLoader.levelIdToInfo[levelId].isCompatible() ? "1" : "0")
            }
            VariableHandler.setVariable(LevelLoader.FM_DOWNLOADING_VARIABLE_NAME, "0")
        }).start()
    }
    static JsonObject getRatingsFromGithub() {
        return JsonParser.parseString(getGithubRawFile("${LEVELS_REPO}/refs/heads/main/ratings.json")).getAsJsonObject()
    }
    static JsonObject postToGithubApi(String endpoint, @Nullable String params, @Nullable String method) {
        if (params == null) params = "{}"
        if (method == null) method = "POST"

        def reqBuilder = HttpRequest.newBuilder(
            new URI("https://api.github.com/${endpoint}")
        )

        HttpRequest request = reqBuilder
            .method(method.toUpperCase(), HttpRequest.BodyPublishers.ofString(params))
            .header("Accept", "application/json")
            .header("Authorization", "Bearer " + accessToken)
            .build()
        String response = HelperFunctions.HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body()

        return JsonParser.parseString(response).getAsJsonObject()
    }
    static JsonObject postToGithubApi(String endpoint, @Nullable String params) {
        return postToGithubApi(endpoint, params, null)
    }
    static JsonObject postToGithubApi(String endpoint) {
        return postToGithubApi(endpoint, null)
    }

    static JsonObject getLevelsInfoTree() {
        def allFiles = getGithubApiData("repos/${LEVELS_REPO}/git/trees/main").get("tree").getAsJsonArray().toList()
        def levelsTreeSha = allFiles.find({it.getAsJsonObject().get("path").getAsString() == "info"})
            .getAsJsonObject().get("sha")
            .getAsString()
        return getGithubApiData("repos/${LEVELS_REPO}/git/trees/${levelsTreeSha}")
    }
    static ArrayList<Pair<String, JsonObject>> retrieveOnlineLevels(@Nullable SortType sortType, @Nullable Function<String, Boolean> filter, @Nullable Integer max) {
        ArrayList<Pair<String, JsonObject>> levels = []

        if (sortType == null) sortType = SortType.AUTHOR
        if (filter == null) filter = {String it -> true}

        def infoFiles
        switch (sortType) {
            case SortType.AUTHOR:
                infoFiles = getLevelsInfoTree().get("tree").getAsJsonArray().toList()
                break
            case SortType.RECENTLY_RATED:
                infoFiles = getRatingsFromGithub().keySet().collect({
                    def obj = new JsonObject()
                    obj.addProperty("path", "${it}.json")
                    return obj
                }).reversed()
                break
        }
        ArrayList<JsonElement> filteredInfoFiles = infoFiles.findAll {
            def fName = it.getAsJsonObject().get("path").getAsString()
            return (
                fName.endsWith(".json") &&
                filter.apply(fName.split("\\.")[0])
            )
        }

        for (def i = 0; i < Math.min(filteredInfoFiles.size(), max ?: filteredInfoFiles.size()); i++) {
            def fInfo = filteredInfoFiles.get(i).getAsJsonObject()
            def fName = fInfo.get("path").getAsString()
            def id = fName.split("\\.", 2)[0]

            def level = JsonParser.parseString(
                getGithubRawFile("${LEVELS_REPO}/refs/heads/main/info/${fName}")
            ).getAsJsonObject()
            levels.add(new Pair(id, level))
        }
        return levels
    }
    static ArrayList<Pair<String, JsonObject>> retrieveOnlineLevels(@Nullable SortType sortType, @Nullable Function<String, Boolean> filter) {
        return retrieveOnlineLevels(sortType, filter, null)
    }
    static ArrayList<Pair<String, JsonObject>> retrieveOnlineLevels(@Nullable SortType sortType) {
        return retrieveOnlineLevels(sortType, null)
    }
    static ArrayList<Pair<String, JsonObject>> retrieveOnlineLevels(@Nullable Function<String, Boolean> filter) {
        return retrieveOnlineLevels(null, filter)
    }
    static ArrayList<Pair<String, JsonObject>> retrieveOnlineLevels() {
        return retrieveOnlineLevels(null)
    }
    static boolean publishLevelToRepo(Path levelZip, boolean remove) {
        if (!accessToken) return false

        def levelId = levelZip.fileName.toString().split("\\.", 2)[0].replace('"', "'")
        def levelContents = !remove ? Base64.encoder.encodeToString(FileIO.readBytes(levelZip)) : null
        def levelPath = "levels/${levelZip.fileName.toString()}"

        def extendedInfo = HelperFunctions.UNPRETTY_GSON.toJson(getExtendedLevelInfo(levelZip))
        def encodedInfo = !remove ? Base64.encoder.encodeToString(extendedInfo.getBytes(StandardCharsets.UTF_8)) : null
        def infoPath = "info/${levelZip.fileName.toString().replace("bbmap", "json")}"

        try {
            def forkInfo = postToGithubApi("repos/${LEVELS_REPO}/forks")
            def forkRepo = forkInfo.get("full_name").getAsString()

            def forkDefaultBranch = forkInfo.get("default_branch").getAsString()
            postToGithubApi("repos/${forkRepo}/merge-upstream", "{\"branch\": \"${forkDefaultBranch}\"}")
            def mainSha = getGithubApiData("repos/${forkRepo}/branches/${forkDefaultBranch}").getAsJsonObject("commit").get("sha").getAsString()
            postToGithubApi("repos/${forkRepo}/git/refs", "{\"ref\":\"refs/heads/${levelId}\",\"sha\":\"${mainSha}\"}")
            postToGithubApi("repos/${forkRepo}/git/refs/heads/${levelId}", "{\"sha\":\"${mainSha}\", \"force\": true}")
            postToGithubApi("repos/${forkRepo}/merge-upstream", "{\"branch\": \"${levelId}\"}")

            def existingFileInfo = getGithubApiData("repos/${LEVELS_REPO}/contents/${levelPath}")
            def updating = remove || existingFileInfo.has("sha")

            if (!updating) {
                postToGithubApi("repos/${forkRepo}/contents/${levelPath}", "{\"message\": \"level: add ${levelId}\", \"branch\": \"${levelId}\", \"content\": \"${levelContents}\"}", "PUT")
                postToGithubApi("repos/${forkRepo}/contents/${infoPath}", "{\"message\": \"level: add info for ${levelId}\", \"branch\": \"${levelId}\", \"content\": \"${encodedInfo}\"}", "PUT")
            }
            else {
                def existingInfoSha = getGithubApiData("repos/${LEVELS_REPO}/contents/${infoPath}").get("sha").getAsString()

                if (!remove) {
                    postToGithubApi("repos/${forkRepo}/contents/${levelPath}", "{\"message\": \"level: update ${levelId}\", \"branch\": \"${levelId}\", \"sha\": \"${existingFileInfo.get("sha").getAsString()}\", \"content\": \"${levelContents}\"}", "PUT")
                    postToGithubApi("repos/${forkRepo}/contents/${infoPath}", "{\"message\": \"level: update info for ${levelId}\", \"branch\": \"${levelId}\", \"sha\": \"${existingInfoSha}\", \"content\": \"${encodedInfo}\"}", "PUT")
                }
                else {
                    postToGithubApi("repos/${forkRepo}/contents/${levelPath}", "{\"message\": \"level: remove ${levelId}\", \"branch\": \"${levelId}\", \"sha\": \"${existingFileInfo.get("sha").getAsString()}\"}", "DELETE")
                    postToGithubApi("repos/${forkRepo}/contents/${infoPath}", "{\"message\": \"level: remove info for ${levelId}\", \"branch\": \"${levelId}\", \"sha\": \"${existingInfoSha}\"}", "DELETE")
                }
            }

            def prBody = "" // TODO
            def prInfo = postToGithubApi("repos/${LEVELS_REPO}/pulls", "{\"title\": \"[AUTOMATED] ${!updating ? "Add" : (!remove ? "Update" : "Remove")} level: ${levelId}\", \"head\": \"${githubName}:${levelId}\", \"base\": \"${forkDefaultBranch}\", \"body\": \"${prBody}\"")
            def prUrl = prInfo.get("html_url").getAsString()

            Util.platform.openUri(prUrl)
            return true
        } catch (NullPointerException e) {
            e.printStackTrace()
            return false
        }
    }
    static JsonObject getExtendedLevelInfo(Path bbmap) {
        def info = FileOrganizer.getLevelAndTrackInfoFromBBMap(bbmap, EXTENDED_JSON_CACHE_FILENAME, false)

        def extendedInfo = info.getA().toJSON()
        extendedInfo.addProperty("track", info.getB().format())
        extendedInfo.addProperty("icon", Base64.encoder.encodeToString(FileIO.readBytes(FileOrganizer.DEFAULT_SUBDIRS["cache"].resolve("${EXTENDED_JSON_CACHE_FILENAME}.png"))))

        FileIO.list(FileOrganizer.DEFAULT_SUBDIRS["cache"]).findAll({it.fileName.toString().split("\\.", 2)[0] == EXTENDED_JSON_CACHE_FILENAME}).forEach {
            FileIO.delete(it)
        }
        return extendedInfo
    }
}
