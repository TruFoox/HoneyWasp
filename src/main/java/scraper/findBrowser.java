package scraper;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;


// This class is AI generated because this is extremely tedious and I don't want to do it
// Literally all it's doing is asking "Is it this? No? What about this? No? What about..." (albeit with a lot more indexing) and that is a perfect example of when AI usage is okay

// That being said im ashamed its here. Do I regret it? No, this would take forever, and it's not even hard, it's just tedious. But still, I hate doing this.

// Also remember it only supports chromium because chromium is the only thing that supports remote debugging over CDP

public final class findBrowser {
    private findBrowser() {}

    public static Map<String, String> getBrowserPaths() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        Map<String, String> browsers = new LinkedHashMap<>();

        if (os.contains("win")) findWindows(browsers);
        else if (os.contains("linux")) findLinux(browsers);
        else if (os.contains("mac")) findMac(browsers);
        else throw new UnsupportedOperationException("Unsupported OS: " + os);

        return Collections.unmodifiableMap(browsers);
    }

    private static void findWindows(Map<String, String> out) {
        Map<String, String> registry = Map.of(
                "chrome.exe", "Chrome", "msedge.exe", "Edge",
                "brave.exe", "Brave", "opera.exe", "Opera",
                "vivaldi.exe", "Vivaldi", "chromium.exe", "Chromium"
        );

        for (var entry : registry.entrySet()) {
            for (String hive : List.of("HKCU", "HKLM")) {
                String key = hive + "\\Software\\Microsoft\\Windows\\CurrentVersion\\App Paths\\" + entry.getKey();
                try {
                    Process p = new ProcessBuilder("reg", "query", key, "/ve").redirectErrorStream(true).start();
                    String output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    p.waitFor();
                    var m = java.util.regex.Pattern.compile("(?im)^\\s*\\(Default\\)\\s+REG_SZ\\s+(.+?)\\s*$").matcher(output);
                    if (m.find()) add(out, entry.getValue(), Path.of(m.group(1).trim()));
                } catch (Exception ignored) {}
            }
        }

        for (String variable : List.of("PROGRAMFILES", "PROGRAMFILES(X86)", "PROGRAMW6432", "LOCALAPPDATA")) {
            String value = System.getenv(variable);
            if (value == null) continue;
            Path b = Path.of(value);

            add(out, "Chrome", b.resolve("Google/Chrome/Application/chrome.exe"));
            add(out, "Chrome Beta", b.resolve("Google/Chrome Beta/Application/chrome.exe"));
            add(out, "Chrome Dev", b.resolve("Google/Chrome Dev/Application/chrome.exe"));
            add(out, "Chrome Canary", b.resolve("Google/Chrome SxS/Application/chrome.exe"));

            add(out, "Edge", b.resolve("Microsoft/Edge/Application/msedge.exe"));
            add(out, "Edge Beta", b.resolve("Microsoft/Edge Beta/Application/msedge.exe"));
            add(out, "Edge Dev", b.resolve("Microsoft/Edge Dev/Application/msedge.exe"));
            add(out, "Edge Canary", b.resolve("Microsoft/Edge SxS/Application/msedge.exe"));

            add(out, "Brave", b.resolve("BraveSoftware/Brave-Browser/Application/brave.exe"));
            add(out, "Opera", b.resolve("Programs/Opera/opera.exe"));
            add(out, "Opera GX", b.resolve("Programs/Opera GX/opera.exe"));
            add(out, "Vivaldi", b.resolve("Vivaldi/Application/vivaldi.exe"));
            add(out, "Chromium", b.resolve("Chromium/Application/chrome.exe"));
        }

        searchPath(out, Map.of(
                "chrome.exe", "Chrome", "msedge.exe", "Edge",
                "brave.exe", "Brave", "opera.exe", "Opera",
                "vivaldi.exe", "Vivaldi", "chromium.exe", "Chromium"
        ));
    }

    private static void findLinux(Map<String, String> out) {
        Map<String, String> executables = Map.ofEntries(
                Map.entry("google-chrome", "Chrome"),
                Map.entry("google-chrome-stable", "Chrome"),
                Map.entry("google-chrome-beta", "Chrome Beta"),
                Map.entry("google-chrome-unstable", "Chrome Dev"),
                Map.entry("google-chrome-canary", "Chrome Canary"),
                Map.entry("microsoft-edge", "Edge"),
                Map.entry("microsoft-edge-stable", "Edge"),
                Map.entry("microsoft-edge-beta", "Edge Beta"),
                Map.entry("microsoft-edge-dev", "Edge Dev"),
                Map.entry("microsoft-edge-canary", "Edge Canary"),
                Map.entry("chromium", "Chromium"),
                Map.entry("chromium-browser", "Chromium"),
                Map.entry("brave-browser", "Brave"),
                Map.entry("brave", "Brave"),
                Map.entry("opera", "Opera"),
                Map.entry("opera-stable", "Opera"),
                Map.entry("opera-gx", "Opera GX"),
                Map.entry("vivaldi", "Vivaldi"),
                Map.entry("vivaldi-stable", "Vivaldi")
        );

        searchPath(out, executables);

        for (String dir : List.of(
                "/usr/bin", "/usr/local/bin", "/bin", "/snap/bin",
                "/opt/google/chrome", "/opt/microsoft/msedge",
                "/opt/brave.com/brave", "/opt/vivaldi", "/opt/opera",
                "/usr/lib/chromium"
        )) {
            Path base = Path.of(dir);
            executables.forEach((exe, name) -> add(out, name, base.resolve(exe)));
        }

        Path flatpak = Path.of(System.getProperty("user.home"), ".local/share/flatpak/exports/bin");
        add(out, "Chrome", flatpak.resolve("com.google.Chrome"));
        add(out, "Edge", flatpak.resolve("com.microsoft.Edge"));
        add(out, "Brave", flatpak.resolve("com.brave.Browser"));
        add(out, "Vivaldi", flatpak.resolve("com.vivaldi.Vivaldi"));
    }

    private static void findMac(Map<String, String> out) {
        Map<String, String> apps = Map.ofEntries(
                Map.entry("Chrome", "Google Chrome.app/Contents/MacOS/Google Chrome"),
                Map.entry("Chrome Beta", "Google Chrome Beta.app/Contents/MacOS/Google Chrome Beta"),
                Map.entry("Chrome Dev", "Google Chrome Dev.app/Contents/MacOS/Google Chrome Dev"),
                Map.entry("Chrome Canary", "Google Chrome Canary.app/Contents/MacOS/Google Chrome Canary"),
                Map.entry("Edge", "Microsoft Edge.app/Contents/MacOS/Microsoft Edge"),
                Map.entry("Edge Beta", "Microsoft Edge Beta.app/Contents/MacOS/Microsoft Edge Beta"),
                Map.entry("Edge Dev", "Microsoft Edge Dev.app/Contents/MacOS/Microsoft Edge Dev"),
                Map.entry("Edge Canary", "Microsoft Edge Canary.app/Contents/MacOS/Microsoft Edge Canary"),
                Map.entry("Brave", "Brave Browser.app/Contents/MacOS/Brave Browser"),
                Map.entry("Opera", "Opera.app/Contents/MacOS/Opera"),
                Map.entry("Opera GX", "Opera GX.app/Contents/MacOS/Opera GX"),
                Map.entry("Vivaldi", "Vivaldi.app/Contents/MacOS/Vivaldi"),
                Map.entry("Chromium", "Chromium.app/Contents/MacOS/Chromium")
        );

        for (Path dir : List.of(Path.of("/Applications"), Path.of(System.getProperty("user.home"), "Applications")))
            apps.forEach((name, app) -> add(out, name, dir.resolve(app)));
    }

    private static void searchPath(Map<String, String> out, Map<String, String> executables) {
        String path = System.getenv("PATH");
        if (path == null) return;

        for (String dir : path.split(Pattern.quote(System.getProperty("path.separator")))) {
            if (dir.isBlank()) continue;
            try {
                Path base = Path.of(dir);
                executables.forEach((exe, name) -> add(out, name, base.resolve(exe)));
            } catch (Exception ignored) {}
        }
    }

    private static void add(Map<String, String> out, String name, Path path) {
        try {
            if (Files.isRegularFile(path) &&
                    (System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win")
                            || Files.isExecutable(path))) {
                out.putIfAbsent(name, path.toAbsolutePath().normalize().toString());
            }
        } catch (Exception ignored) {}
    }
}
