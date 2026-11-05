package common.beatback.lib

import net.minecraft.util.Util
import java.nio.file.Path

// Yoinked and modified from https://github.com/XFactHD/RedstoneControllerUnit/blob/26.3/src/main/java/io/github/xfacthd/rsctrlunit/client/util/Explorer.java
final class FileHighlighter {
    private static final Util.OS PLATFORM = Util.getPlatform()

    static boolean revealInFileExplorer(Path path) {
        URI pathUri = path.toUri()
        return switch (PLATFORM) {
            case Util.OS.LINUX, Util.OS.SOLARIS -> revealOnLinux(path, pathUri)
                // Windows Explorer is stupid and always returns exit code 1...
            case Util.OS.WINDOWS -> {
                exec("explorer", "/select," + pathUri)
                yield true
            }
            case Util.OS.OSX -> exec("open", "-R", pathUri.toString())
            case Util.OS.UNKNOWN -> throw new UnsupportedOperationException("Unknown platform")
        }
    }

    private static boolean revealOnLinux(Path path, URI pathUri) {
        String uriString = getLinuxCompatibleUri(pathUri)
        String[] gdbusParams = new String[] {
            "gdbus",
            "call",
            "--session",
            "--dest",
            "org.freedesktop.FileManager1",
            "--object-path",
            "/org/freedesktop/FileManager1",
            "--method",
            "org.freedesktop.FileManager1.ShowItems",
            "['${uriString}']",
            ""
        }
        if (exec(gdbusParams)) {
            return true
        }
        String[] dbusParams = new String[] {
            "dbus-send",
            "--session",
            "--print-reply",
            "--dest=org.freedesktop.FileManager1",
            "--type=method_call",
            "/org/freedesktop/FileManager1",
            "org.freedesktop.FileManager1.ShowItems",
            "array:string:\"" + uriString + "\"",
            "string:\"\""
        }
        if (exec(dbusParams)) {
            return true
        }

        uriString = getLinuxCompatibleUri(path.getParent().toUri())
        if (exec("xdg-open", uriString)) {
            return true
        }
        if (exec("kde-open", uriString)) {
            return true
        }
        return exec("gnome-open", uriString)
    }
    private static String getLinuxCompatibleUri(URI pathUri) {
        String uriString = pathUri.toString()
        if ("file" == pathUri.getScheme()) {
            uriString = uriString.replace("file:", "file://")
        }
        return uriString
    }
    private static boolean exec(String... params) {
        try {
            Process process = Runtime.getRuntime().exec(params)
            process.getInputStream().close()
            process.getErrorStream().close()
            process.getOutputStream().close()
            return process.waitFor() == 0
        } catch (IOException | InterruptedException e) {
            return false
        }
    }
}