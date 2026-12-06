<p align="center">
  <a href="https://github.com/TruFoox/HoneyWasp">
    <img src="https://i.postimg.cc/Nj0gNW45/IMG-1599.png" alt="HoneyWasp Logo" width="200" height="200" /> 
  </a>
  <br />
  <strong style="font-size: 25px;">HoneyWasp</strong>
  <br />
  A Java-based bot for automating uploads to various social media services
  <br /><br />
  <a href="https://github.com/TruFoox/HoneyWasp/issues/new">Report Bug</a> · 
  <a href="https://github.com/TruFoox/HoneyWasp/issues/new">Request Feature</a>
  <br /><br />
  <img src="https://img.shields.io/github/downloads/TruFoox/HoneyWasp/total" alt="Downloads" />
  <img src="https://img.shields.io/github/stars/TruFoox/HoneyWasp" alt="Stars" />
  <img src="https://img.shields.io/github/issues/TruFoox/HoneyWasp" alt="Issues" />
</p>


# Table Of Contents

* [About the Project](#about-the-project)
* [Getting Started](#getting-started)
    * [Discord Bot Setup](#discord-bot-setup)
    * [Instagram Setup](#instagram-setup)
    * [YouTube Setup](#youtube-setup)
    * [TikTok Setup](#tiktok-setup)
* [Usage](#usage)
    * [The Config](#the-config)
        * [General Settings](#general-settings)
        * [Instagram Settings](#instagram-settings)
        * [YouTube Settings](#youtube-settings)
        * [TikTok Settings](#tiktok-settings)
    * [Running the Bot](#starting-and-interacting-with-the-bot)
* [Help](#help)
    * [Windows Defender](#windows-defender-note)
* [Built With](#built-with)
* [Contributing](#contributing)
* [Author](#author)
* [Acknowledgements](#acknowledgements)

# About The Project

**First of all, this project is not vibecoded, unlike other similar programs. I have a love for designing automation, and I take great pride in my work. I strive to continuously improve this program, and it will be done without vibecoding.**

This is a simple, lightweight, yet powerful bot for Instagram, YouTube, TikTok, and soon, more! You can automatically post media of your choice, or you can have the bot automatically take an image off reddit to post using D3vd's [Meme API](https://github.com/D3vd/Meme_Api)!

The bot also has a [WebUI](https://trufoox.github.io/HoneyWasp-WebUI/), accessible from any browser on computers running HoneyWasp locally, which is currently a work in progress. All versions, starting at v5.2, will support the WebUI when it fully releases.

All data handling, keys, tokens, and processing is handled **client side** - Your information is **YOURS** and is never seen by a 3rd party

It is programmed with a polymorphic implementation to allow for easier contributions, so if you want to propose an edit, feel free to [make a pull request!](#creating-a-pull-request)
<p align="center">
  <img src="https://i.postimg.cc/PfZrWD5R/image.png" alt="HoneyWasp" width="720" height="476" /> 
</p>

# Getting Started
Before you can run the bot, you’ll need **Java 23 or higher** installed:

- You can download the latest version of Java from [Oracle’s official site](https://www.oracle.com/java/technologies/downloads/) or use [Adoptium](https://adoptium.net/) for an open-source build. 
  - On Linux, you can run `sudo apt install openjdk-23-jdk`
  - On Mac, you can install [Homebrew](https://brew.sh/) and run `brew install openjdk@23`, or use the links above to install manually
- After installing, verify it’s working by running `java -version` in the console - It should show version 23 or higher.

Next, you will need FFmpeg:
- If you are running the bot on Mac or Linux, video support requires FFmpeg installed to your system PATH.
  - You can do this on Linux with `sudo apt install ffmpeg`
  - On Mac w/ [Homebrew](https://brew.sh/): `brew install ffmpeg`
  - After installing, verify it’s working by running `ffmpeg -version` in the console
- If you are on Windows, you are already provided with a copy of FFmpeg in the .zip and no further action is needed

After you have successfully confirmed you have Java 23+ and FFmpeg installed, download the latest HoneyWasp .zip from [here](https://github.com/TruFoox/HoneyWasp/releases/latest).

You must follow the instructions in [Instagram Setup](#instagram-setup), [YouTube Setup](#youtube-setup), or [TikTok Setup](#tiktok-setup) to set up the bot to be able to use it in any capacity
- It is recommended that you first follow the instructions in [Discord Bot Setup](#discord-bot-setup), but the bot is still fully usable without Discord
  - If you decide not to use Discord, leave `discord_bot_token` under `[General_Settings]` blank, and interact with the bot using commands directly in the console

Once you are finished setting up the bot, you can launch it by opening Launch.bat on Windows, or Launch.sh on Linux/Mac.
- Alternatively, you can run the bot by running the command `java -jar HoneyWasp.jar` on any platform, though the terminal will not allow you to input commands.
- `java -jar HoneyWasp.jar` also works, but you will be unable to type commands directly into the console.

Help regarding the config can be [found here](#the-config), and more information on how to interact with the bot can be [found here](#starting-and-interacting-with-the-bot). If you are having issues with Windows defender wrongly flagging the bot as malicious, [you can find a fix here](#windows-defender-note).

## Discord Setup
Reminder: HoneyWasp works without Discord at all, and you are free to skip ahead to the service setups ([Instagram Setup](#instagram-setup), [YouTube Setup](#youtube-setup), or [TikTok Setup](#tiktok-setup))

There are two methods for using HoneyWasp with Discord:
1. Webhook (Allows remote viewing of console output & logging)
2. Discord bot (Allows remote command usage)

HoneyWasp works best when you do both at the same time, but a Webhook is recommended at the bare minimum for remote viewing of console outputs.
### Prerequisites

- A Discord account
- A Discord server (with permission to add bots)

### How To: Get Webhook URL

1. Open the Discord server where you want the bot to send messages. **You must have admin privileges**
    - It's recommended you create a separate Discord server specifically for private bots like this.
    - You can learn [how to create a Discord server here](https://support.discord.com/hc/en-us/articles/204849977-How-do-I-create-a-server)
2. Go to **Server Settings → Integrations → Webhooks**.
3. Click **New Webhook**.
4. Select the channel you want the bot to post in.
5. Click **Copy Webhook URL**.
6. Paste the URL into `webhook_url` under `[General_Settings]`

### How To: Set Up Discord Bot

### Step 1: Create Your Application

1. Go to the [Discord Developer Portal](https://discord.com/developers/applications)
2. Click **"New Application"**
3. Name it, then click **Create**
4. Click your new bot to open its settings
5. In the **Bot** tab in the left panel, → click **Reset Token**, follow the instructions to get your bot's API token
6. Finally, copy the new token it gives you into `discord_bot_token` under `[General_Settings]` in config.json

### Step 2: Set OAuth2 Permissions

1. Go to **OAuth2 → URL Generator**:

**Scopes** (ADD BOTH OF THESE):

- `bot`
- `applications.commands`

**Bot Permissions** (ADD BOTH OF THESE):

- `Use Slash Commands`
- `Send Messages`

2. Copy the generated **invite URL**, paste it into your browser, and invite the bot to your server. You can now use the bot in its most basic form.

## Instagram Setup

### Prerequisites

- A Facebook (Meta) account
- A **Facebook Developer** account: https://developers.facebook.com
- An **Instagram Business Account** linked to your Facebook Account

### Step 1: Set Up Facebook App

1. Go to the Facebook Developer Portal: https://developers.facebook.com/apps/
2. Click **Create App**
3. Choose an app name (this doesn't matter) → click **Next**
4. For your **Use Case**, choose **Other**
5. When asked for the app type, choose **Business**
6. Press **Create app**
7. Open your app settings, and in the left panel, go to **Add Product**, find **Instagram**, and click **Set Up**

### Step 2: Link Accounts Properly

1. Make sure your **Instagram account is a Business or Creator account**
2. Link your Instagram account to a **Facebook Page** if it isn't already
    - IG App → Settings → Account → Switch to Professional
    - Facebook Page → Settings → Link Instagram Account

### Step 3: Get Temporary Access Token

1. Go to https://developers.facebook.com/tools/explorer/
2. Select your app, and under **User or Page** select **Get User Access Token**
3. Under **Permissions**, add:
    - `instagram_basic`
    - `pages_show_list`
    - `publish_video`
    - `instagram_content_publish`
4. Click Generate Access Token, then log in with your Facebook account and authorize access
5. Copy the access token it gives you

### Step 4: Convert Temporary Token into Long Lived Access Token

1. Go to https://developers.facebook.com/tools/debug/accesstoken
2. Paste your access token into the box and press **Debug**
3. Scroll down to the bottom and press "Extend Access Token"
4. It will give you a different access token, which will expire in 2 months instead of 1 hour.
5. Place the result inside `api_key` under `[Instagram_Settings]` of config.json
    - Approximately every 2 months you will need to repeat Steps 3 & 4 when the token expires


## YouTube Setup

### Prerequisites

- A **Google Account**
- A **YouTube Channel** linked to your Google Account

### Step 1: Create a Project in Google Cloud

1. Go to the Google Cloud Console: https://console.cloud.google.com/
2. Click the project dropdown at the top → **New Project**
3. Name it and click **Create**
4. After it's created, click the project dropdown again → select your new project

### Step 2: Enable YouTube Data API

1. Search for **YouTube Data API** or go [here](https://console.cloud.google.com/marketplace/product/google/youtube.googleapis.com?q=search&referrer=search&inv=1&invt=Ab2WDA&project=agile-falcon-356204)
2. Click on it, then press **Enable**

### Step 3: Set Up OAuth Credentials

1. Go to **APIs & services → Credentials**
2. Click **Create Credentials → OAuth client ID**
   - Set the **Application Type** as ``Desktop App``
3. If prompted, set up the OAuth consent screen:
    - Go to [this link](https://console.cloud.google.com/auth/audience) (Auth → Audience), and under **Publishing status**, press **Publish App**
    - Go to **APIs & services → OAuth consent screen**
    - Fill in required fields (app name, support email. These do not matter)
    - Choose **External**, then press **Create**
    - Click **Save and Continue** until you can hit **Back to Dashboard**
4. Under **Create OAuth client ID**, choose **Desktop App**
5. Name it anything → click **Create**
6. Copy the **Client ID** and **Client Secret**
7. Place the Client ID in `client_id` and Client Secret in `client_secret` under `[Youtube_Settings]` of Config.json

### Step 4: Generate a Refresh Token (One-Time)
1. Run the bot by opening Launch.bat on Windows, or Launch.sh on Linux/Mac, and run YouTube
2. Assuming `refresh_token` is empty in the config, the bot will attempt to open your web browser to allow you to link the bot with your account
3. In this page, first select your Google account, then when prompted about the app being unverified → click **Show Advanced** → click **Go to [YOUR APP'S NAME] (unsafe)**
4. When prompted to allow access to your YouTube account, press **Continue**
5. You can now close the page and return to the console

## TikTok Setup

### Prerequisites

- A **TikTok Account**

### Step 1: Create a TikTok Developer App

1. Go to the TikTok for Developers portal: https://developers.tiktok.com/
2. Sign in with your TikTok account
3. Go to **Manage apps**: https://developers.tiktok.com/apps
4. Click **Connect an app**, choose an app name, and press **Create App**
5. Open the app you just created

### Step 2: Switch the App to Sandbox & Configure App Details

1. In the top left, next to your app's name → press **Sandbox** (Next to **Production**)
2. Open **App Details** in the side panel
3. Choose an app name, Category, and all other required fields
4. For **Platforms** → choose **Desktop**

### Step 3: Configure the Redirect URL and posting permissions

1. Open **Products** in the side panel
2. Under **Products** → press **Add Products**
3. Select **Login Kit** → select **Content Posting API**
4. Under the new **Login Kit** menu of Products → select **Desktop**
5. Add `http://localhost:8000/callback` as a Redirect URI
6. Under the new **Content Posting API** menu → enable **Direct Post**

### Step 4: Get the Client Key and Client Secret

1. Open your app’s App Details page
2. Find the **Client Key** and **Client Secret**
3. Copy both values
4. Place them in `client_key` and `client_secret` under `[TikTok_Settings]` of Config.json

### Step 5: Generate a Refresh Token (One-Time)
1. Run the bot by opening Launch.bat on Windows, or Launch.sh on Linux/Mac, and run YouTube
2. Assuming `refresh_token` is empty in the config, the bot will attempt to open your web browser to allow you to link the bot with your account
3. When prompted to allow access to your TikTok account, press **Continue**
4. You can now close the page and return to the console

# Usage
There are a few specific details about the bot you need to know before you use it.
* It only officially supports .mp3s for audio, .mp4s for video, and .jpg/png for images
	* Some other file types may work, but they are not accounted for and will not receive guaranteed continued support
* Only one instance of each type of service can run at one time
    * This is likely to change in the future, with multiple bot tokens being allowed
* Enabling `restart` may cause issues, and the option only exists for servers where crashes are few and far between
* If you are having issues, you should try enabling `debug_mode` under `General_Settings` in config.json to help pinpoint the issue
* Proxies in proxies.txt **MUST** be in **IP-Authentication** format, **NOT User:Pass**

Knowing all this, you can now begin [customizing the config](#the-config), then [using the bot](#starting-and-interacting-with-the-bot)


## The Config
Before launching the bot, make sure `Config.json` is set up correctly.  
All necessary fields (Credentials, API keys, etc.) should already be filled, assuming you followed the instructions for at least one service in [Getting Started](#getting-started).  
You can tweak the remaining settings, such as `post_mode`, `caption`, `autostart`, `media_sources`, and more to your preferences. Some may already be filled, but you can delete them, as they are placeholders.

[An example config has been provided here](https://github.com/TruFoox/HoneyWasp/blob/master/example_config.json). If you are having issues, make sure your config has identical formatting to the example.

Below you can find documentation on every configuration option

### Tips
- The config file is **not** forgiving of typos - what you input is taken literally, so check your spelling
- Boolean values (`true` or `false`) need to be lowercase (e.g., `debug_mode: true`)
- There MUST be a comma delimiter after every config value, except for the last one
- ALWAYS surround string (non-numeric, non-boolean) values with quotes (e.g., `caption: "Enjoy this meme"`)
- List config values can be disabled by leaving them blank (e.g, `blacklist: [""]` to disable the blacklist)
- Do not put anything in any of the `refresh_token"`. The bot will automatically do so.


### General Settings
| Key                          | Description                                                                                                                                                                                                                                                                              |
|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `discord_bot_token`          | Your bot's token for logging in to Discord (Optional, set to `""` to disable)                                                                                                                                                                                                            |
| `webhook_url`                | Discord webhook URL for notifications (Optional, does not require `discord_bot_token`)                                                                                                                                                                                                   |
| `account_name`               | The name of your social media account shown on the generated twitter container around media (`generate_twitter_container: true` only)                                                                                                                                                    |
| `scrape_tiktok`              | Enables scraping TikTok for videos instead of scraping subreddits (Requires either [Chrome](https://www.google.com/chrome/) or [Edge](https://explore.microsoft.com/en-us/edge/download) installed)                                                                                      |
| `generate_twitter_container` | Generates a fake twitter post (with verified checkmark & caption) as a container around the media before posting, which appears to have been posted by your account (NOT RECOMMENDED, `true` or `false`, requires `account_name` & an image of your profile picture in `/assets` folder) |
| `ping_on_error`              | Allows the bot to ping the user when an error occurs that requires the user's attention (Requires `webhook_url`)                                                                                                                                                                         |
| `proxies`                    | Enables use of proxies from `proxies.txt` (Do not enable if you do not know what this is)                                                                                                                                                                                                |
| `restart`                    | An EXPERIMENTAL setting to enable bot to automatically restart bot on crash (`true` or `false`)                                                                                                                                                                                          |
| `debug_mode`                 | Enables verbose logging (`true` or `false`)                                                                                                                                                                                                                                              |

### Instagram Settings
| Key                              | Description                                                                                                                                                 |
|----------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `api_key`                        | Instagram API key                                                                                                                                           |
| `autostart`                      | Whether to automatically start Instagram when HoneyWasp starts (`true` or `false`)                                                                          |
| `autopost_mode`                  | Whether to automatically fetch images from Tiktok/Reddit. Set to `false` to post from `/images` or `/videos` based on `video_mode` (`true` or `false`)      |
| `video_mode`                     | Determines how content is posted. Set to `true` to post media as video, with optional audio (`true` or `false`)                                             |
| `audio_enabled`                  | Whether to include audio when converting images to videos (`scrape_tiktok: false` & `autopost_mode: true` & `video_mode: true` only, add .MP3s to `/audio`) |
| `minutes_between_posts`          | Time, in minutes, between posts  (Instagram rate limits 25/day, per API key)                                                                                |
| `attempts_before_timeout`        | The number of failed post attempts before giving up. Set to 0 for infinite                                                                                  |
| `hours_before_duplicate_removed` | Time, in hours, before a post is allowed to be used again. Set to 0 for never (`autopost_mode: true` only)                                                  |
| `media_sources`                  | TikTok hashtag or subreddit to pull content from. (**Exclude `r/`**, `autopost_mode: true` only)                                                            |
| `blacklist`                      | Words that, if found,  trigger this post to be discarded entirely (`autopost_mode: true` only)                                                              |
| `duplicates_allowed`             | Whether to allow duplicate posts (`autopost_mode: true` only, `true` or `false`)                                                                            |
| `nsfw_allowed`                   | Whether to allow NSFW content (**FALSE HIGHLY RECOMMENDED**, `autopost_mode: true` only, `true` or `false`)                                                 |
| `use_post_caption`               | Whether to use scraped post's title as the caption (`autopost_mode: true` only,`true` or `false`)                                                           |
| `caption_blacklist`              | Words that, if found, trigger the bot to use `caption` instead of scraped post's (`autopost_mode: true` & `use_post_caption: true` only)                    |
| `caption`                        | Default post caption                                                                                                                                        |
| `description`                    | Hashtags to be appended to post after caption (Seperated by several lines from caption)                                                                     |

### YouTube Settings
| Key                              | Description                                                                                                                                    |
|----------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| `refresh_token`                  | Refresh token for OAuth (**DON'T TOUCH - BOT PUTS AUTOMATICALLY**)                                                                             |
| `client_secret`                  | YouTube API key for posting                                                                                                                    |
| `client_id`                      | YouTube User ID for API access (ends with "apps.googleusercontent.com")                                                                        |
| `autostart`                      | Whether to automatically start YouTube when HoneyWasp starts (`true` or `false`)                                                               |
| `autopost_mode`                  | Whether to automatically fetch images from Tiktok/Reddit before converting them to videos. Set to `false` to post from `/videos`               |
| `audio_enabled`                  | Whether to include audio when converting images to videos (`scrape_tiktok: false` & `autopost_mode: true` only, add .MP3s to `/audio`)         |  
| `minutes_between_posts`          | Time, in minutes, between posts (YouTube rate limits ~6/day, per API key)                                                                      |
| `attempts_before_timeout`        | The number of failed post attempts before giving up. Set to 0 for infinite                                                                     |
| `hours_before_duplicate_removed` | Time, in hours, before a post is allowed to be used again. Set to 0 for never (`autopost_mode: true` only)                                     |
| `media_sources`                  | TikTok hashtag or subreddit to pull content from (**Exclude `r/`**, `autopost_mode: true` only)                                                |
| `blacklist`                      | Words that trigger this post to be discarded entirely (`autopost_mode: true` only)                                                             |
| `duplicates_allowed`             | Whether to allow duplicate posts (`autopost_mode: true` only,`true` or `false`)                                                                |
| `nsfw_allowed`                   | Whether to allow NSFW content (**FALSE HIGHLY RECOMMENDED**, `autopost_mode: true` only, `true` or `false`)                                    |
| `use_post_caption`               | Whether to use scraped post's title as the caption (`autopost_mode: true` only, `true` or `false`)                                             |
| `caption_blacklist`              | Words that, if found, trigger the bot to use default caption instead of scraped post's (`autopost_mode: true` & `use_post_caption: true` only) |
| `caption`                        | Default post title                                                                                                                             |
| `description`                    | Post description                                                                                                                               |

### TikTok Settings
| Key                              | Description                                                                                                                                    |
|----------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| `refresh_token`                  | Refresh token for OAuth (**DON'T TOUCH - BOT PUTS AUTOMATICALLY**)                                                                             |
| `client_secret`                  | TikTok Client Secret for API access                                                                                                            |
| `client_id`                      | TikTok User ID for API access                                                                                                                  |
| `autostart`                      | Whether to automatically start TikTok when HoneyWasp starts (`true` or `false`)                                                                |
| `autopost_mode`                  | Whether to automatically fetch images from Tiktok/Reddit before converting them to videos. Set to `false` to post from `/videos`               |
| `audio_enabled`                  | Whether to include audio when converting images to videos (`scrape_tiktok: false` & `autopost_mode: true` only, add .MP3s to `/audio`)         |
| `minutes_between_posts`          | Time, in minutes, between posts (TikTok rate limits ~15/day, per API key)                                                                      |
| `attempts_before_timeout`        | The number of failed post attempts before giving up. Set to 0 for infinite                                                                     |
| `hours_before_duplicate_removed` | Time, in hours, before a post is allowed to be used again. Set to 0 for never (`autopost_mode: true` only)                                     |
| `media_sources`                  | TikTok hashtag or subreddit to pull content from (**Exclude `r/`**, `autopost_mode: true` only)                                                |
| `blacklist`                      | Words that trigger this post to be discarded entirely (`autopost_mode: true` only)                                                             |
| `duplicates_allowed`             | Whether to allow duplicate posts (`autopost_mode: true` only,`true` or `false`)                                                                |
| `nsfw_allowed`                   | Whether to allow NSFW content (**FALSE HIGHLY RECOMMENDED**, `autopost_mode: true` only, `true` or `false`)                                    |
| `use_post_caption`               | Whether to use scraped post's title as the caption (`autopost_mode: true` only, `true` or `false`)                                             |
| `caption_blacklist`              | Words that, if found, trigger the bot to use default caption instead of scraped post's (`autopost_mode: true` & `use_post_caption: true` only) |
| `caption`                        | Default post title                                                                                                                             |
| `description`                    | Post description                                                                                                                               |


## Starting and Interacting with the bot
To use the bot, open `Launch.bat` on Windows, or `Launch.sh` on Linux/Mac.
- Alternatively, you can run the bot by running the command `java -jar HoneyWasp.jar` on any platform (The .bat/sh file just does it automatically).


There are two supported methods of running a service:
- Enabling `autostart` in the service you want to start
  - This will automatically start the service when HoneyWasp first starts
- Starting via `/start`
  - This can be done either directly in the console, or remotely in Discord (assuming you followed the directions in [Discord Bot Setup](#discord-bot-setup))

Both the console and Discord use identical command formatting, though some commands are only supported on either the console or Discord. A list of all commands can be found below:
- `/start [SERVICE/ALL]` - Start the bot on the specified service
- `/clear [SERVICE/ALL]` - Clear the automatic media cache for the specified service (Cache is used to prevent duplicate posts when posting from Reddit)
- `/stop [SERVICE/ALL]` - Stop the bot on the specified service
- `/quit` - Exits HoneyWasp entirely
- `/refresh` - Refresh the config values in memory to match the current config file

The following commands are only supported on either Discord or directly in the console, not both:
- `/status [SERVICE/ALL]` - **(DISCORD ONLY)** Gets whether the specified service is running or not
- `/update` - **(CONSOLE ONLY)** Update HoneyWasp to the latest version, if there is a newer version

# Help

Please [Open an issue](https://github.com/TruFoox/HoneyWasp/issues/new) or DM me on Discord (@TruFoox) for questions

## Windows Defender Note
This app might get flagged by Windows Defender because automated programs that call apis can resemble certain types of malware, despite being safe.
If this happens, to use the bot you must allow it through Windows Defender (Or your specific antivirus, but below are instructions for Defender)

### How to Allow It Through Defender:
- Open Windows Security

- Go to Virus & threat protection

- Click "Protection history"

- Find the blocked app and click "Actions" → "Allow"

## Built With

Programmed with Java 23 in [IntelliJ IDEA](https://www.jetbrains.com/idea/), see [Acknowledgements](#acknowledgements)

## Contributing

If you have suggestions, feel free to [open an issue](https://github.com/TruFoox/HoneyWasp/issues/new) to discuss it, or directly create a pull request after you edit the README.md with necessary changes.
* Please make sure you check your spelling and grammar.
* [Create individual pull request](#creating-a-pull-request) for each suggestion.

### Creating A Pull Request

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

**If I suspect you are vibecoding, your request will be rejected. I may implement your change myself manually, but vibecoding will not be tolerated. AI-assisted coding is fine, but simply feeding the codebase to an AI and asking for a change is not programming.**


## Author

* [TruFoox](https://github.com/TruFoox/)

## Acknowledgements

* **[JDA](https://github.com/DV8FromTheWorld/JDA)** - Java Discord API used to communicate with Discord
* **[Discord Webhooks](https://github.com/MinnDevelopment/Discord-Webhooks)** - For sending messages via Discord webhooks
* **[org.json](https://github.com/stleary/JSON-java)** - JSON library used for general JSON handling
* **[Jackson](https://github.com/FasterXML/jackson-databind)** - Used for config handling
* **[0x0](https://0x0.st)** - Used to temporarily store media for upload to Instagram when `auto_post_mode` disabled
* **[JLine](https://github.com/jline/jline3)** - Used to allow command inputs directly into the console
* **[Playwright](https://github.com/microsoft/playwright-java)** - Used to interface with browser over CDP for scraping TikTok 
* **[MemeAPI](https://github.com/D3vd/Meme_Api)** - Used to scrape Reddit, so it doesn't need to be done on-device, unlike TikTok