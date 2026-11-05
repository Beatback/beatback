package common.beatback.lib

import java.nio.file.Path

// Stolen and modified from some guy on lwjgl forums: https://forum.lwjgl.org/index.php?topic=7179.0
final class FileHighlighter {
    static boolean highlight(Path path) {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT)
        String stringPath = path.toString()

        if (os.contains("win")) {
            return (run("explorer", "%s", stringPath))
        }
        if (os.contains("mac")) {
            return (run("open", "%s", stringPath))
        }
        return run("kde-open", "%s", stringPath) || run("gnome-open", "%s", stringPath) || run("xdg-open", "%s", stringPath)
    }

    private static boolean run(String command, String arg, String file) {
        String[] args = arg.split(" ")
        String[] parts = new String[args.length + 1]
        parts[0] = command
        for (int i = 0; i < args.length; i++) {
            parts[i + 1] = String.format(args[0], file).trim()
        }

        try {
            Process p = Runtime.getRuntime().exec(parts)
            if (p == null)
                return false

            try {
                if (p.exitValue() == 0)
                    return true
                return false
            } catch (IllegalThreadStateException itse) {
                return true
            }
        } catch (IOException e) {
            e.printStackTrace()
            return false
        }
    }

}