package common.beatback.levels

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import de.keksuccino.fancymenu.customization.variables.VariableHandler
import de.luckymcdev.foundryengine.common.script.BundleEntrypoint
import de.luckymcdev.foundryengine.common.util.FileIO
import de.luckymcdev.foundryengine.common.util.ReflectionHelper

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class GithubAuth implements BundleEntrypoint {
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

    static def server
    static String accessToken

    @Override
    void onLoad() {
        if (!VariableHandler.variableExists(ACCESS_TOKEN_FM_VARIABLE_NAME)) VariableHandler.setVariable(ACCESS_TOKEN_FM_VARIABLE_NAME, "")
        accessToken = VariableHandler.getVariable(ACCESS_TOKEN_FM_VARIABLE_NAME).value
        updateGithubData() // TODO: put in an event after variable load

        server = ReflectionHelper.classForName("com.sun.net.httpserver.HttpServer").getMethod("create",
            ReflectionHelper.classForName("java.net.InetSocketAddress"),
            int.class
        ).invoke(null,
            ReflectionHelper.classForName("java.net.InetSocketAddress").newInstance(LOGIN_SERVER_PORT),
            0
        ) // TODO: un-curse implementation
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
            
            if (code != null) { // TODO: definitely un-curse impl
                String response = ReflectionHelper.classForName("java.net.http.HttpClient").getMethod("newHttpClient").invoke(null).send(
                    ReflectionHelper.classForName("java.net.http.HttpRequest").getMethod("newBuilder", ReflectionHelper.classForName("java.net.URI")).invoke(null,
                        ReflectionHelper.classForName("java.net.URI").getMethod("create", String.class).invoke(null, (String)("https://github.com/login/oauth/access_token?client_id=${OAUTH_APP_CLIENT_ID}&client_secret=${OAUTH_APP_CLIENT_SECRET}&code=${code}"))
                    )
                        .POST(ReflectionHelper.classForName("java.net.http.HttpRequest\$BodyPublishers").getMethod("noBody").invoke(null))
                        .header("Accept", "application/json")
                        .build(),
                    ReflectionHelper.classForName("java.net.http.HttpResponse\$BodyHandlers").getMethod("ofString").invoke(null)
                ).body()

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
        VariableHandler.setVariable(GITHUB_LOGIN_FM_VARIABLE_NAME, getGithubApiData("user").get("login").getAsString())
    }
    static JsonObject getGithubApiData(String endpoint) { // TODO: VERY definitely un-curse impl (+ combine with auth?)
        String response = ReflectionHelper.classForName("java.net.http.HttpClient").getMethod("newHttpClient").invoke(null).send(
                ReflectionHelper.classForName("java.net.http.HttpRequest").getMethod("newBuilder", ReflectionHelper.classForName("java.net.URI")).invoke(null,
                    ReflectionHelper.classForName("java.net.URI").getMethod("create", String.class).invoke(null, "https://api.github.com/" + endpoint)
                )
                    .GET()
                    .header("Accept", "application/json")
                    .header("Authorization", "Bearer " + accessToken)
                    .build(),
                ReflectionHelper.classForName("java.net.http.HttpResponse\$BodyHandlers").getMethod("ofString").invoke(null)
        ).body()

        return JsonParser.parseString(response).getAsJsonObject()
    }
}
