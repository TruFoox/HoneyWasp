package scraper;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import main.HoneyWasp;
import services.Services;
import IO.Cache;
import IO.Output;


public class TikTok { // Heavily used https://github.com/n-ochs/tt-proxy as an example (Though im pretty sure that repo is 100% vibecoded lol)
    static List<Map<String, String>> allVideos = new ArrayList<>(), usableTikTokVideos = new ArrayList<>();
    static String chromium_path = null;
    static Set<String> collectedURLs = new HashSet<>(); // prevents scraper from collecting same video multiple times
    static String currentHashtag = "";

    protected static synchronized String fetch(Services service, String chosenHashtag) throws Exception {
        if (!currentHashtag.equalsIgnoreCase(chosenHashtag)) { // Logic breaks whenever the hashtag changes so wipe the lists so they recollect
            Output.debugPrint(service, "New hashtag detected, clearing previous internal cache");
            allVideos.clear();
            collectedURLs.clear();
            usableTikTokVideos.clear();
            currentHashtag = chosenHashtag;
        }

        try {
            if (usableTikTokVideos.isEmpty()) {
                Playwright playwright = null;
                Process chrome = null;
                Browser browser = null;
                Page page = null;
                List<String> browserLocations = null;
                try {
                    browserLocationLoop:
                    do { // Loops through all located browsers until one is found if it hasn't already
                        if (playwright != null) {playwright.close();}
                        playwright = Playwright.create();

                        if (browserLocations == null || browserLocations.isEmpty()) { // Run if we don't know any browsers

                            Map<String, String> browsers = findBrowser.getBrowserPaths();
                            browserLocations = new ArrayList<>(browsers.values());

                            if (browserLocations.isEmpty()) {
                                throw new Exception("You dont have a known chromium browser installed");
                            }

                            String listOfBrowsers = "";
                            for (String browserName : browsers.keySet()) {
                                listOfBrowsers = listOfBrowsers.concat(browserName + "\n");
                            }


                            Output.debugPrint(service, browsers.size() + " compatible browser(s) found. A list of them can be found below:" +
                                    "\n" + listOfBrowsers);
                        }

                        if (chromium_path == null) {
                            chromium_path = browserLocations.getFirst();
                            Output.debugPrint(service, "Trying w/ browser: " + chromium_path);
                        }

                        try {
                            chrome = new ProcessBuilder(chromium_path, // Open chrome such that i can remotely control it with playwright (The bundled browsers seem to be flagged easily by tiktok, probably because it's stripped down)
                                    "--remote-debugging-port=9222",
                                    "--user-data-dir=" + Paths.get("cache/tiktok-scraper-data").toAbsolutePath(), // Tiktok NEEDS user data
                                    "--no-first-run",
                                    "--no-default-browser-check",
                                    "https://www.tiktok.com/tag/" + chosenHashtag
                            ).start();
                        } catch (Exception e) {
                            Output.webhookPrint(service, "[LOG]Failed to open browser" +
                                    "\n\tReason: " + e.getMessage(), Output.RED);

                            browserLocations.removeFirst();
                            chromium_path = null; // Force it to attempt to relocate browser next time

                            if (browserLocations.isEmpty()) {
                                return "fail";
                            } else {
                                continue;
                            }
                        }

                        try {

                            for (int i = 0; i < 30; i++) {
                                try {
                                    if (!chrome.isAlive()) {
                                        Output.webhookPrint(service, "[LOG]Browser exited with code: " + chrome.exitValue(), Output.RED);
                                        browserLocations.removeFirst();
                                        chromium_path = null;

                                        if (browserLocations.isEmpty()) {
                                            return "fail";
                                        } else {
                                            continue browserLocationLoop;
                                        }
                                    }

                                    browser = playwright.chromium().connectOverCDP("http://127.0.0.1:9222");
                                    break;

                                } catch (Exception _) {
                                    Thread.sleep(1000);
                                }
                            }

                            if (browser == null) {
                                Output.webhookPrint(service, "[LOG]Browser failed to open in time");
                                browserLocations.removeFirst();
                                chromium_path = null; // Force it to attempt to relocate chrome next time

                                if (browserLocations.isEmpty()) {
                                    return "fail";
                                } else {
                                    continue;
                                }
                            }

                            page = browser.contexts().get(0).pages().get(0);
                        } catch (Exception e) {
                            Output.webhookPrint(service, "[LOG]Browser to manage chrome" +
                                    "\n\tReason: " + e.getMessage(), Output.RED);
                            browserLocations.removeFirst();
                            chromium_path = null; // Force it to attempt to relocate chrome next time

                            if (browserLocations.isEmpty()) {
                                return "fail";
                            }
                        }
                    } while (chromium_path == null);

                    // Wait up to 30 seconds for at least one video link to appear
                    try {
                        page.locator("a[href*='/video/']").first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(30000));
                    } catch (PlaywrightException e) {
                        if (page.getByText("Couldn't find this hashtag").isVisible()) {
                            Output.webhookPrint(service, "The TikTok hashtag #" + chosenHashtag + " doesnt exist. Remove it from your config. Quitting...", Output.RED);

                            return "fatal";
                        } else {
                            Output.webhookPrint(service, "[LOG]TikTok page loaded, but no videos appeared. Skipping this attempt...", Output.RED);

                            return "skip";
                        }
                    }

                    List<Map<String, String>> allVideosFound = new ArrayList<>(), videosFound; // All videos ever scraped while scrolling this attempt and all videos found during this immediate scroll down
                    while (usableTikTokVideos.isEmpty()) { // Keep scrolling down until we find something new

                        // Extract all currently loaded video URLs and captions. Gonna be real this json is AI generated
                        String json = (String) page.locator("a[href]").evaluateAll("""
                                elements => JSON.stringify(
                                    elements
                                        .map(a => ({
                                            url: a.href,
                                            text: a.innerText.trim().slice(0, 100)
                                        }))
                                        .filter(x => x.url.includes('/video/'))
                                )
                                """);

                        Type type = new TypeToken<List<Map<String, String>>>() {
                        }.getType();

                        videosFound = new Gson().fromJson(json, type);

                        if (videosFound == null) {
                            Output.webhookPrint(service, "[LOG]Something went wrong when attempting to locate videos while scraping #" + chosenHashtag + ". Quitting...", Output.RED);

                            return "fatal";
                        }

                        int previousAllVideosFoundSize = allVideosFound.size(); // A mouthful

                        for (Map<String, String> video : videosFound) { // Only adds videos to list of all collected during this attempt if it isn't already there
                            if (!allVideosFound.contains(video)) {
                                allVideosFound.add(video);
                            }
                        }

                        if (allVideosFound.size() == previousAllVideosFoundSize) { // Check if anything new appeared, if not there's nothing more to find and we must wait (Prevents infinite loop of scrolling)
                            Output.webhookPrint(service, "[LOG]All videos in #" + chosenHashtag + " has already been used, or additional videos failed to load. Skipping attempt...", Output.RED);
                            return "skip";
                        }

                        // Add newly discovered videos
                        for (Map<String, String> video : videosFound) { // Hypothetically this and the earlier check to see if anything new appeared could be combined but im too lazy to do that rn
                            String videoURL = video.get("url");

                            if (videoURL == null || !collectedURLs.add(videoURL)) {
                                continue;
                            }

                            allVideos.add(video);

                            boolean throwOutThisPost = false;

                            // Ensure post is not duplicate
                            if (!service.DUPLICATES_ALLOWED) {
                                long currentTime = System.currentTimeMillis();
                                long expirationTime = service.HOURS_BEFORE_DUPLICATES_REMOVED * 3600000L;

                                for (String[] row : service.usedURLs) {
                                    if (row[0].equalsIgnoreCase(videoURL)) {
                                        long savedTime = Long.parseLong(row[1]);

                                        if (service.HOURS_BEFORE_DUPLICATES_REMOVED == 0 || savedTime == 0 || savedTime + expirationTime > currentTime) {
                                            throwOutThisPost = true;
                                            break;
                                        }
                                    }
                                }
                            }

                            if (!throwOutThisPost) {
                                usableTikTokVideos.add(video);
                            }
                        }

                        Output.debugPrint(service, "Videos collected: " + usableTikTokVideos.size() + " (" + (allVideosFound.size() - usableTikTokVideos.size()) + " duplicates ignored)");


                        // Scroll to the bottom
                        page.evaluate("window.scrollBy(0, window.innerHeight)");

                        // Give TikTok time to load more videos
                        page.waitForTimeout(4000);
                    }

                    Output.debugPrint(service, "Finished collecting " + usableTikTokVideos.size() + " videos.");

                } finally { // Close browser when finished irregardless of why it finished
                    // Close if it exists, ignore it if it doesn't
                    try {page.close();} catch (Exception _) {} // Close tab
                    try {browser.close();} catch (Exception _) {} // Close browser
                    try {playwright.close();} catch (Exception _) {} // Stop playwright
                    try {chrome.destroy();} catch (Exception _) {} // If for some reason it's still running, again force browser to close
                }
            }

            if (usableTikTokVideos.isEmpty()) { // All collected videos have already been used, clear the collection so the next fetch recollects videos.
                allVideos.clear();
                collectedURLs.clear();

                return fetch(service, chosenHashtag);
            }

            usableTikTokVideosIterator: // Creative name, I know
            while (!usableTikTokVideos.isEmpty() && service.countAttempts < service.ATTEMPTS_BEFORE_TIMEOUT) {
                Map<String, String> video = usableTikTokVideos.removeFirst(); // Gets first video in list and remove it from the list at the same time
                service.postURL = video.get("url");

                // Makes normal HTTP GET request because we don't need Playwright for ripping data
                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(service.postURL))
                        .GET()
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " // Fake-ass user agent to fool tiktok
                                + "AppleWebKit/537.36 (KHTML, like Gecko) "
                                + "Chrome/118.0.0.0 Safari/537.36"
                        ).build();
                ;

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                String responseBody = response.body();


                Matcher captionMatcher = Pattern.compile("\"desc\":\"(.*?)\",\"createTime\"").matcher(responseBody);

                service.caption = captionMatcher.find() ? captionMatcher.group(1).replaceAll("#\\S+\\s*", "").trim() : ""; // Gonna be real I had to ask an AI for this line. I wanted it inline and idk how

                // Ensure no blacklisted string in post caption
                Output.debugPrint(service, "Testing if image caption contains blacklisted string");
                for (String word : service.BLACKLIST) {
                    if (service.caption.toLowerCase().contains(word.toLowerCase())) {
                        Output.print(service, "Caption contains blacklisted string (\"" + word.toLowerCase() + "\") - x" + service.countAttempts + " attempts", Output.RED, true);

                        // Mark as invalid to prevent a hypothetical loop where all scraped posts aren't a duplicate but nonetheless cannot be posted so it just keeps scraping the same set of posts it cant use
                        // This is obv not ideal because it means a changing countAttempts will not take effect on already cached posts for a long time
                        // This also doesnt help at all if duplicates_allowed is false but that would only be in extreme circumstances
                        Cache.writeCache(service.postURL, service, false);

                        service.countAttempts++;
                        continue usableTikTokVideosIterator;
                    }
                }

                // Decide whether to use fallback or post caption (If relevant)
                if (service.USE_POST_CAPTION) {
                    Output.debugPrint(service, "Testing whether to use default caption");
                    List<String> foundWords = new ArrayList<>(); // Found blacklisted words
                    for (String word : service.CAPTION_BLACKLIST) { // Ensure no caption-blacklisted string in post caption. If found, discard caption but still post
                        if (service.caption.toLowerCase().contains(word.toLowerCase())) {
                            foundWords.add(word);
                            service.caption = service.FALLBACK_CAPTION;
                        }
                    }
                    if (!foundWords.isEmpty()) {
                        Output.print(service, "Using default (Non-TikTok) caption (\"" + String.join(", ", foundWords) + "\" found) - x" + service.countAttempts + " attempts", Output.RED, true);
                    }
                }

                if (service.caption.isBlank()) { // If caption is just hashtags (which get removed so the caption is blank), use default caption
                    Output.print(service, "Using default caption, as the TikTok caption consists of nothing but hashtags", Output.RED, true);
                    service.caption = service.FALLBACK_CAPTION;

                }

                String cookies = response.headers() // TikTok dumps a cookie to make sure you're a real browser. Obviously, we aren't one, so we need to rip that shit
                        .allValues("Set-Cookie")
                        .stream()
                        .map(c -> c.split(";", 2)[0])
                        .collect(java.util.stream.Collectors.joining("; "));

                // Fetches the url of the video (could use downloadAddr but i think it has a watermark)
                Matcher matcher = Pattern.compile("\"playAddr\":\"(.*?)\"").matcher(responseBody); // Matcher is apparently an easy way to fetch part of the data

                if (responseBody.contains("RPCError")) { // Just a common error ive seen
                    Output.webhookPrint(service, "[LOG]TikTok encountered an RPC error while retrieving the video data. Retrying...");

                    service.countAttempts++;
                    continue;
                }

                if (responseBody.contains("status_deleted")) { // Video is deleted but for some reason still showed in the list (Strangely common)
                    Output.webhookPrint(service, "This post has been deleted. Marking as invalid & retrying...", Output.RED);
                    Cache.writeCache(service.postURL, service, true);

                    service.countAttempts++;
                    continue;
                }

                if (!matcher.find()) { // Kinda screwed if it ain't there. Change to continue loop before production
                    throw new Exception("No playAddr found: " + responseBody);
                }

                // Prob a better way to clean the URL but idfc
                String mediaUrl = matcher.group(1).replaceAll("\\\\u002F", "/").replaceAll("\\\\u002f", "/").replaceAll("\\\\u0026", "&"); // needs "\\\\" instead of "\\" cuz both regex and java itself replaces \\ with \

                Output.debugPrint(service, "Media URL: " + mediaUrl);

                request = HttpRequest.newBuilder() // Essentially ripped directly from that other repo
                        .uri(URI.create(mediaUrl))
                        .header("User-Agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                        "Chrome/118.0.0.0 Safari/537.36")
                        .header("Referer", "https://www.tiktok.com/")
                        .header("Accept", "*/*")
                        .header("Cookie", cookies)
                        .GET()
                        .build();

                HttpResponse<byte[]> videoResponse = client.send(request, HttpResponse.BodyHandlers.ofByteArray()); // byte cuz we want the raw data

                Output.debugPrint(service, "Video status: " + videoResponse.statusCode());

                Output.print(service, "Downloading video from TikTok...", Output.YELLOW, true);
                if (videoResponse.statusCode() == 200 || videoResponse.statusCode() == 201) {
                    service.fileDir = "./cache/" + service.name.toLowerCase() + "/temp.mp4";
                    Files.write(Path.of("cache", service.name.toLowerCase(), "temp.mp4"), videoResponse.body());
                    Output.print(service, "Successfully downloaded video from TikTok", Output.YELLOW, true);


                    return mediaUrl; // Finish
                } else {
                    Output.webhookPrint(service, "[LOG]Failed to download video from TikTok (Error code " + videoResponse.statusCode() + "). Retrying with different post..." +
                            "\n\tResponse: " + new String(videoResponse.body(), StandardCharsets.UTF_8));
                    service.countAttempts++;
                }
            }
            Output.webhookPrint(service, "Ran out of logged media");

            return "retry"; // If it reached here, it ran out of posts
        } catch (Exception e) {
            Output.webhookPrint(service, "[LOG]Failed to scrape from TikTok" +
                    "\n\tReason: " + e.getMessage(), Output.RED);
            return "fail"; // Fat failure
        }
    }
}