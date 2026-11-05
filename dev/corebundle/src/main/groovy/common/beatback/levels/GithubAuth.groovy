package common.beatback.levels

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.sun.net.httpserver.HttpServer
import common.beatback.lib.HelperFunctions
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.client.gui.screens.TitleScreen
import net.neoforged.neoforge.client.event.ScreenEvent
import org.jspecify.annotations.Nullable

import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Path

class GithubAuth implements BundleEntrypoint {
    static final String LEVELS_REPO = "Beatback/beatback-levels"

    static final String ACCESS_TOKEN_FM_VARIABLE_NAME = "github_auth_token"
    static final String GITHUB_LOGIN_FM_VARIABLE_NAME = "github_auth_login"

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

    static boolean sessionInitiated = false
    static HttpServer server
    static String accessToken

    static String githubName

    @Override
    void onLoad() {
        BundleEvents.custom(ScreenEvent.Init.Post.class, {
            if (sessionInitiated || !(it.getScreen() instanceof TitleScreen)) return
            sessionInitiated = true

            if (!VariableHandler.variableExists(ACCESS_TOKEN_FM_VARIABLE_NAME)) VariableHandler.setVariable(ACCESS_TOKEN_FM_VARIABLE_NAME, "")
            accessToken = VariableHandler.getVariable(ACCESS_TOKEN_FM_VARIABLE_NAME).value
            updateGithubData()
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
    static JsonObject postToGithubApi(String endpoint, @Nullable String params) {
        if (params == null) params = "{}"

        HttpRequest request = HttpRequest.newBuilder(
            new URI("https://api.github.com/${endpoint}")
        )
            .POST(HttpRequest.BodyPublishers.ofString(params))
            .header("Accept", "application/json")
            .header("Authorization", "Bearer " + accessToken)
            .build()
        String response = HelperFunctions.HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString()).body()

        return JsonParser.parseString(response).getAsJsonObject()
    }

    static void publishLevelToRepo(Path levelZip) {
        if (!accessToken) return

        println(postToGithubApi("repos/${LEVELS_REPO}/forks", null))
    }
}
