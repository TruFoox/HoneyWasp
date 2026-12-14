package services;
import IO.Cache;
import IO.HTTPSend;
import IO.Output;
import config.ConfigSettings;
import config.HasRefreshToken;
import main.HoneyWasp;
import utils.*;
import scraper.Fetch;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.SocketException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;

import static main.HoneyWasp.SCRAPE_TIKTOK;
import static main.HoneyWasp.USE_PROXIES;


public abstract class Services extends Thread {
    public final String shortName, name;
    public String[] requiredSettings; // Settings to be checked if empty on startup

    protected ConfigSettings settings;
    protected static final Scanner scanner = new Scanner(System.in); // Input scanner
    public static final Random rand = new Random(); // Seed for random number generation

    // Upload & Publish implementations MUST check for error 500 or equivalent api down error, and handle general non-200 errors
    // All HTTP calls not using HTTPSend must use HTTPSend.setLastResponse(response); after calls to log the last HTTP response
    // These currently do not follow traditional exit code conventions because it was initially a boolean
    protected abstract int upload() throws Exception; // 1, 0, or -1 (quit)
    protected abstract int publish() throws Exception; // 1, 0, or -1 (quit)
    protected abstract int fetchUserToken() throws Exception; // Doesn't need -1, as it always quits if failed, still int for consistency
    public abstract void refreshConfig();

    // Empty global/commonly used variables
    public java.util.List<String[]> usedURLs = new ArrayList<>();
    public String chosenSource, mediaURL, postURL, caption, fileDir, response, postID;
    public boolean tempDisableCaption, run = true, use0x0 = false, sleeping = false, tempUseReddit = false;
    public int randIndex, countAttempts, connectionDropWait, postAttempts, uploadAttemptTimeout, timesRestarted = 0, totalAttempts = 0;
    public File[] media, audio;
    public String[] proxy;

    // Config & Per-service toggles
    public String TOKEN, FALLBACK_CAPTION, CAPTION, HASHTAGS, REFRESH_TOKEN; // TOKEN can hold config API Key or fetched temp Access Token
    public List<String> MEDIA_SOURCES, CAPTION_BLACKLIST, BLACKLIST;
    public boolean AUTO_POST_MODE, VIDEO_MODE, AUDIO_ENABLED, USE_POST_CAPTION, NSFW_ALLOWED, DUPLICATES_ALLOWED, doSizeTest = true;
    public int ATTEMPTS_BEFORE_TIMEOUT, SLEEPTIME, HOURS_BEFORE_DUPLICATES_REMOVED;
    public double[] supportedAspectRatio = {}; // Format: minRatio, maxRatio (w/ Ratio = Width / Height)

    public Services(String name, String shortName) { // Constructor
        this.name = name;
        this.shortName = shortName;

        // Initialize settings
        loadConfig();

        uploadAttemptTimeout = (ATTEMPTS_BEFORE_TIMEOUT/25f < 1) ? Math.round(ATTEMPTS_BEFORE_TIMEOUT/25f) : 1; // Calculate number of upload attempts before timeout (1/25 of ATTEMPTS_BEFORE_TIMEOUT, or 1 - whichever is bigger)

    }

    // Remember:
    // Don't use return - it skips removing the service from list of running services
    // Break to quit loop - keep in mind this will loop again if restart enabled
    // Continue to re-loop
    public void run() {
        Output.debugPrint(null, "New " + name + " instance running w/ thread ID " + Thread.currentThread().threadId());
        Output.webhookPrint(null, "Starting " + name);

        restartLoop:
        do { // Loop for if restart enabled
            run = true;
            countAttempts = 0;
            try {
                if (SCRAPE_TIKTOK && AUTO_POST_MODE) {VIDEO_MODE = true;} // If TikTok scraping is enabled, only videos are returned, so override whatever video_mode is

                if (this instanceof HasRefreshToken) {  // Check if current instance contains fetchRefreshToken and run it if it does (Quit if failed)
                    Output.debugPrint(this, "Testing if refresh_token is empty");
                    if (REFRESH_TOKEN.isEmpty()) { // Only run if no refresh token
                        if (((HasRefreshToken) this).fetchRefreshToken() == 0) {break;} // Fetch token
                    } else {
                        Output.debugPrint(this, "refresh_token was found to contain data");
                    }
                }

                Output.debugPrint(this, "Reading automatic cache");
                usedURLs = Cache.readCache(this, Paths.get(".", "cache", name.toLowerCase(), "cache.txt"), ",");
                if (usedURLs == null) {
                    Output.webhookPrint(this, "Failed to read cache", Output.RED);
                }

                if (!refreshManualMedia()) {break;} // Fetch media source (Quit if failed)

                Cache.autoClear(this); // Scan cache for posts whose duplicate check has expired

                // Start bot
                mainLoop:
                while (run) {
                    totalAttempts++; // Iterate count for total attempts ever made to post
                    countAttempts++; // Iterate count for number of attempts to post that have been made since last success
                    Output.debugPrint(this, "Attempt " + countAttempts + " started");

                    if (countAttempts == 1) { // Print first attempt message
                        Output.print(this, "Attempting new post", Output.YELLOW, true, true);
                    }

                    if (countAttempts > ATTEMPTS_BEFORE_TIMEOUT && ATTEMPTS_BEFORE_TIMEOUT != 0) { // If max # of attempts have been reached
                        Output.webhookPrint(this, "Max # of attempts reached. Skipping attempt...", Output.YELLOW, true);

                        Sleep.milliseconds(this, SLEEPTIME); // Sleep (Easy way to fake a "skipped attempt")
                        countAttempts = 0;
                    }

                    // Every ATTEMPTS_BEFORE_TIMEOUT (Or 25 if ATTEMPTS_BEFORE_TIMEOUT = 0) attempts scan cache for posts whose duplicate check has expired
                    if (totalAttempts % (ATTEMPTS_BEFORE_TIMEOUT == 0 ? 25 : ATTEMPTS_BEFORE_TIMEOUT) == 0) {
                        Output.print(this, "Removing expired duplicates from cache...", Output.YELLOW, true, true);
                        Cache.autoClear(this);
                    }

                    if (USE_PROXIES) { // Pick proxy randomly if enabled
                        proxy = HoneyWasp.PROXIES.get((int) (Math.random() * HoneyWasp.PROXIES.size()));
                    }

                    /* Fetch media */
                    if (AUTO_POST_MODE) {
                        mediaURL = Fetch.fetchURL(this); // Fetch media URL from whatever service

                        switch (mediaURL) { // Handle failures
                            case "retry": // Soft fail (retry)
                                Sleep.milliseconds(this, 1000); // Sleep 1s to prevent spam
                                continue;
                            case "skip": // Skip this attempt
                                Sleep.milliseconds(this, SLEEPTIME); // Sleep to fake a skipped attempt
                                continue;
                            case "quit": // Fatal error (Two names because sometimes I write the wrong one)
                            case "fail":
                                Output.webhookPrint(this, "[NOTIFY][LOG]Bot failed to retrieve media");
                                break mainLoop;
                        }

                        if (!run) break;

                        Output.debugPrint(this, "Successfully fetched URL " + mediaURL);

                        /* If format is video & didn't scrape it from TikTok (such that it's already a video), convert image to video */
                        if (VIDEO_MODE && (!SCRAPE_TIKTOK || tempUseReddit)) {
                            BufferedImage image; // Holds image data

                            Output.debugPrint(this, "Attempting to retrieve image data");
                            try {
                                image = ImageIO.read(new File(fileDir)); // Retrieve media data

                            } catch (javax.imageio.IIOException e) { // Corrupt image (or similar)
                                Output.webhookPrint(this, "[LOG]Image appears to be in an unhandleable format. Trying again, and marking this URL as invalid..." +
                                        "\n\tError message: " + e, Output.RED);

                                // Blacklist image URL permanently, as it is likely corrupted
                                Cache.writeCache(postURL, this, true);

                                Sleep.milliseconds(this, 5000); // Sleep 5 seconds in case it is a temporary error
                                continue;
                            } catch (IOException e) {
                                Output.webhookPrint(this, "[LOG]Failed to download image from Reddit to convert to video. Skipping attempt..."
                                        + "\n\tError message: " + e, Output.RED);

                                continue;
                            }

                            if (!run) break;

                            /* Select mp4 for audio if audio enabled */
                            String audioDir = null;

                            if (AUDIO_ENABLED) {
                                Output.debugPrint(this, "Attempting to select audio file for use");

                                try {
                                    randIndex = rand.nextInt(audio.length); // Select random audio file
                                    audioDir = String.valueOf(audio[randIndex]);
                                } catch (NullPointerException _) {} // If no audio supplied, no audio gets added anyway
                            }

                            Output.print(this, "Converting image to video...", Output.YELLOW, true);

                            if (ImageToVideo.convert(String.valueOf(Paths.get(".", "cache", name.toLowerCase(), "temp")), image, audioDir)) { // Convert image to video
                                Output.print(this, "Successfully converted image to video", Output.GREEN, true);
                            } else {
                                Output.print(this, "[LOG]Failed to convert image to video for upload. Skipping attempt...", Output.RED);

                                Sleep.milliseconds(this, SLEEPTIME);
                                continue;
                            }
                            fileDir = "./cache/" + name.toLowerCase() + "/temp.mp4";
                        }
                    } else { // If not auto post mode (Long block, ik)
                        randIndex = rand.nextInt(media.length); // Select random image
                        fileDir = String.valueOf(media[randIndex]);
                    }

                    if (!run) break;

                    if (use0x0) { // If enabled for this service, upload manual media/generated video to temp file hoster (0x0.st)
                        if (!AUTO_POST_MODE || VIDEO_MODE) {
                            Output.print(this, "Uploading media to temp file hoster...", Output.YELLOW, true);

                            String response = HTTPSend.postFile(this, "https://0x0.st", Path.of(fileDir)); // Send file to 0x0

                            // Error handling
                            if (HTTPSend.HTTPCode.get() == 403) {
                                Output.webhookPrint(this, "[NOTIFY]0x0.su (temp storage provider) returned HTTP 403 - Oh no! You've likely been flagged as a bot by the temp storage site!" +
                                        "\n\tYour IP should be cycled and unblocked in a few months." +
                                        "\n\n\tIn the meantime, you should set 'video_mode' to 'false' & 'post_mode' to 'auto' under [" + name + " Settings]" +
                                        "\n\tin config.json to bypass the need for temporary storage. Quitting..." +
                                        "\n\n\tError message: " + response, Output.RED);

                                break;
                            } else if (!(HTTPSend.HTTPCode.get() == 200)) { // Misc error handling
                                Output.webhookPrint(this, "[NOTIFY]Error uploading file to 0x0.su (temp storage provider). Quitting..." +
                                        "\n\tError message: " + response, Output.RED);

                                break;
                            }

                            mediaURL = response;

                            if (mediaURL.endsWith("\n")) {mediaURL = mediaURL.substring(0, mediaURL.length() - 1);} // Remove trailing newline 0x0 adds for some reason

                            // Success message
                            Output.print(this, "Successfully uploaded to temp storage: " + mediaURL, Output.YELLOW, true);
                        }
                    }

                    /* Fetch token, upload, then publish media */

                    // Lots of if (!run) to combat /stop not working, especially on poor internet connections
                    if (!run) break;

                    if (fetchUserToken() == 0) { // Attempt to fetch access token (Quit if failed)
                        Output.webhookPrint(this, "[LOG]Failed to fetch access token. Quitting...", Output.RED);
                        break;
                    }

                    if (!run) break;

                    // Set post caption depending on settings (default is post caption)
                    if (!AUTO_POST_MODE || !USE_POST_CAPTION || tempDisableCaption) {caption = FALLBACK_CAPTION;}

                    // Generate container if relevant
                    if (HoneyWasp.GENERATE_CONTAINER) { // Inherently breaks with Instagram because it doesn't support direct image uploads but im not going to fix it just for them
                        Output.print(this, "Generating container around image...", Output.YELLOW, true);
                        try {
                            if (!OverlayGenerator.Generate(this)) {break;} // Generate overlay over video (Quit if failed)
                        } catch (Exception e) {
                            Output.webhookPrint(this, "[LOG]An error occurred while adding container around media. Skipping this attempt..." +
                                    "\n\tError message: " + e.getMessage(), Output.RED);

                            Sleep.milliseconds(this, SLEEPTIME);
                            continue;
                        }
                        Output.print(this, "Sucessfully generated container", Output.GREEN, true);
                    }

                    postAttempts = 0; // Set upload counter to 0 - handled recursively in upload()

                    Output.print(this, "Attempting to upload post", Output.YELLOW, true);

                    int postSuccess = upload(); // Attempt upload
                    if (postSuccess == -1) {
                        break;
                    } else if (postSuccess == 1) {
                        Sleep.milliseconds(this, 1500); // Sleep 1.5 sec to allow server time to process (A complete waste of time 99% of the time, but better be safe than sorry)

                        if (!run) break;

                        postAttempts = 0; // Set publish counter to 0 - handled recursively in publish()

                        Output.print(this, "Attempting to publish post", Output.YELLOW, true);

                        postSuccess = publish(); // Attempt publish
                        if (postSuccess == -1) {
                            break;
                        } else if (postSuccess == 1) {
                            if (AUTO_POST_MODE) {
                                if (SCRAPE_TIKTOK && !tempUseReddit) {
                                    Output.webhookPrint(this, postURL.replace("www.","") + " from #" + chosenSource + " posted successfully - x" + countAttempts + " attempt(s)", Output.GREEN);
                                } else {
                                    Output.webhookPrint(this, postURL + " from r/" + chosenSource + " posted successfully - x" + countAttempts + " attempt(s)", Output.GREEN);
                                }
                                Cache.writeCache(postURL, this, false); // Store image URL to prevent duplicates
                            } else if (use0x0) {
                                Output.webhookPrint(this, postURL + " posted successfully - x" + countAttempts + " attempt(s)", Output.GREEN);
                            } else {
                                Output.webhookPrint(this, fileDir + " posted successfully - x" + countAttempts + " attempt(s)", Output.GREEN);
                            }

                            System.gc(); // Suggest garbage collection

                            tempUseReddit = false; // If bot was using Reddit temporarily, revert back to TikTok scraping

                            if (run) {Sleep.milliseconds(this, SLEEPTIME);} // Sleep if /stop not used

                            countAttempts = 0; // Reset count attempt

                            continue; // Not really needed but skips the 1.5s sleep time
                        } else if (postSuccess == 0) {
                            Output.debugPrint(this, "[LOG]Failed to publish");
                        } else {break;}
                    } else if (postSuccess == 0) {
                        Output.debugPrint(this, "[LOG]Failed to upload");
                    } else {break;}

                    Sleep.milliseconds(this, 1500); // Sleep 1.5s to prevent spam
                } // Main loop end
            } catch (InterruptedException e) { // This error is thrown whenever /stop is used while sleeping, so it's hidden by default
                Output.debugPrint(this, "Bot crashed - Error during sleep: " + e.getMessage());
            } catch (SocketException e) {
                Output.webhookPrint(this, "[NOTIFY][LOG]Bot crashed - Connection likely dropped: " + e.getMessage(), Output.RED);
            } catch (IOException e) {
                Output.webhookPrint(this, "[NOTIFY][LOG]Bot crashed - IO issue occurred: " + e.getMessage(), Output.RED);
            } catch (Exception e) { // General error handling
                Output.webhookPrint(this, "[NOTIFY][LOG]Bot crashed - Unknown error: " + e +
                        "\n\tPotential Relevant Info:" +
                        "\n\tInternet connection: " + HTTPSend.testInternet(proxy) +
                        "\n\tLast HTTP response: (Code " + HTTPSend.HTTPCode.get() + ") " + HTTPSend.lastResponse.get(), Output.RED);
            } finally { // Crash/Stop handling
                Output.webhookPrint(this, "Stopped");
            }

            if (HoneyWasp.RESTART && run) {
                long restartDelay = (long) (Math.pow(2L, timesRestarted));

                Output.webhookPrint(null, name + " crashed. This is crash #" + (timesRestarted + 1) +
                        "\n\tIt will be restarted in " + (restartDelay * 20) + " seconds...", Output.RED);

                try {Sleep.milliseconds(this, restartDelay * 20000L);} catch (Exception _) {} // Sleep 5 * 2^(# of times restarted + 1) seconds (10s, 20s, 40s...)

                timesRestarted++; // Increment counter of number of times bot has restarted
            }
        } while (HoneyWasp.RESTART && run); // Loop if restart enabled & /stop not used

        HoneyWasp.runningServices.remove(name.toLowerCase()); // Remove service from list of running ones
    }

    // Get media location (based on POSTMODE & selected media format)
    public boolean refreshManualMedia() {
        try {
            // Get images/videos
            if (!AUTO_POST_MODE)  {
                String format = (VIDEO_MODE) ? "videos" : "images";
                File directory = Paths.get(".", format).toFile(); // Generate filepath "./{Format}"
                Output.debugPrint(this, "Media source set to " + directory);

                if (!directory.exists() || !directory.isDirectory()) {
                    Output.webhookPrint(this,String.format("[NOTIFY]/%s directory does not exist. Please create it or set post_mode to auto. Quitting...", format), Output.RED);
                    return false;
                }

                // Ensure there is at least 1 file in directory
                int fileCount = Objects.requireNonNull(directory.list()).length;
                if (fileCount == 0) {
                    Output.webhookPrint(this,String.format("[NOTIFY]No %s found in /%s directory. Add media or set post_mode to auto. Quitting...", format, format), Output.RED);
                    return false;
                }

                Output.debugPrint(this, "Logging media from manual directory");

                // Start logging media
                media = directory.listFiles((_, name) -> name.toLowerCase().endsWith(".mp4")); // Gets all relevant files in the directory
            }

            // Get audio
            if (AUDIO_ENABLED && VIDEO_MODE && (!SCRAPE_TIKTOK || tempUseReddit)) {
                File directory = Paths.get(".", "audio").toFile(); // Generate filepath "./audio"
                Output.debugPrint(this, "Audio source set to " + directory);

                if (!directory.exists() || !directory.isDirectory()) {
                    Output.webhookPrint(this,"[NOTIFY]/audio directory does not exist. Please create it, or set 'audio_enabled' to 'false' under [" + name + "_Settings] in config.json. Quitting...", Output.RED);
                    return false;
                }

                // Ensure there is at least 1 file in directory
                int fileCount = Objects.requireNonNull(directory.list()).length;
                if (fileCount == 0) {
                    Output.webhookPrint(this,"[NOTIFY]No audio found in /audio directory. Add audio or set 'audio_enabled' to 'false' under [" + name + "_Settings] in config.json. Quitting...", Output.RED);
                    return false;
                }

                Output.debugPrint(this, "Logging audio from manual directory");
                audio = directory.listFiles((_, name) -> name.toLowerCase().endsWith(".mp3")); // Gets all relevant files in the directory
            }
        } catch (Exception e) {
            try {
                Output.webhookPrint(this,e.getMessage(), Output.RED);
            } catch (Exception ex) {
                throw new RuntimeException(e);
            }
            return false;
        }
        return true; // Success
    }


    public void halt() {
        run = false;
        this.interrupt();
    }

    public void loadConfig() {
        settings = HoneyWasp.config.get(name.toLowerCase()); // Select config for this platform

        AUTO_POST_MODE = (boolean) settings.get("auto_post_mode");
        SLEEPTIME = ((int) settings.get("minutes_between_posts")) * 60000;
        ATTEMPTS_BEFORE_TIMEOUT = (int) settings.get("attempts_before_timeout");
        MEDIA_SOURCES = (List<String>) settings.get("media_sources");
        AUDIO_ENABLED = (boolean) settings.get("audio_enabled");
        USE_POST_CAPTION = (boolean) settings.get("use_post_caption");
        USE_POST_CAPTION = (boolean) settings.get("use_post_caption");
        FALLBACK_CAPTION = (String) settings.get("caption");
        NSFW_ALLOWED = (boolean) settings.get("nsfw_allowed");
        DUPLICATES_ALLOWED = (boolean) settings.get("duplicates_allowed");
        BLACKLIST = (List<String>) settings.get("blacklist");
        CAPTION_BLACKLIST = (List<String>) settings.get("caption_blacklist");
        HOURS_BEFORE_DUPLICATES_REMOVED = (int) settings.get("hours_before_duplicate_removed");
        CAPTION = (String) settings.get("caption");
        HASHTAGS = (String) settings.get("description");
    }

}
