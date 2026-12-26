# Ghost Redirect 0.6

Experimental Android companion for sending HTTPS links to Ghost Downloader. The launcher works independently of Vector. The optional legacy Xposed module targets Chrome Stable only.

## Install and test

1. Install Ghost Downloader, then the Ghost Redirect APK as an ordinary Android app. If you downloaded the install ZIP, extract it first. Never flash either ZIP.
2. Open Ghost Redirect → Test Ghost Downloader → Open test draft. Verify the URL and cancel. This tests Android sharing only.
3. In Vector → Modules, enable Ghost Redirect for Chrome (com.android.chrome) only. Force-stop Chrome and reopen it.
4. In a regular tab, long-press a trusted direct HTTPS file link and choose **Download link**. Expect one Ghost draft and no duplicate Chrome download. Confirm the URL before starting.
5. Tap a large public HTTPS file in a normal tab. Look for a Ghost draft and check Chrome for duplicates. Repeat in Incognito where the file should stay in Chrome.

## Scope and limitations

| Path | Expected behavior |
| --- | --- |
| Launcher → Paste a link | Opens Ghost's draft activity without root |
| Long press → Download link | Uses the same download callbacks as normal taps |
| Normal tap | Attempts handoff for newly active HTTPS downloads in focused Chrome |
| HTTP, Incognito | Original Chrome behavior |
| Missing Ghost or launch exception | Chrome continues |
| Ghost opens but rejects the URL or you cancel | Retry manually. Chrome does not resume automatically |

The source targets Chrome 159.0.8154.112 and Ghost 4.7.1. Vector 2.2 with Android 17 is the intended test environment. No physical-device compatibility claim. Chrome can rename or inline methods, or load classes after module initialization.

## Troubleshooting

- **Sharing unavailable** — check that Ghost Downloader is enabled in the same Android profile. Test Chrome → Share link → Ghost Downloader.
- **Chrome downloads normally** — look for GhostRedirect in Vector logs. “159 bound” or “Adaptive bound” indicates registration only. “Manual only” indicates lookup failed. Use the launcher or Share link instead.
- **Signature conflict** — test APKs and CI builds may use different signing keys. Disable and uninstall only Ghost Redirect before reinstalling, then re-enable its scope.
- **Remove** — disable in Vector, restart Chrome and uninstall Ghost Redirect.

## Privacy

The full URL, including query tokens, goes to Ghost. Cookies and request headers are not forwarded. Some signed-in downloads will fail. Chrome's later download checks may not run after handoff. Use trusted files. The launcher requests no Internet permission. Module code runs within Chrome. Never include private URLs in bug reports.

## Build

Push the project root including .github/workflows to GitHub. Open Actions → Build Ghost Redirect → successful run → Artifacts → GhostRedirect-debug. Extract the APK.

For local builds use JDK 17, Gradle 8.9, Android SDK platform 35 and Build Tools 35. Set ANDROID_HOME and run:

~~~sh
gradle assembleDebug
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose build/outputs/apk/debug/*.apk
~~~

The separately supplied test APK was compiled with Eclipse ECJ 3.39 and Android Build Tools 35, signed with a temporary test key. CI produces its own debug signature. Keep signing keys out of Git.

## Code map

- Home.java hosts the offline UI in assets/home.html and sends explicit ACTION_SEND intents.
- Redirect.java checks the Chrome version and attaches Auto.java to the resumed activity.
- assets/xposed_init names the entry class. The Xposed API is compile-only.

Independent experiment. See [Ghost Downloader](https://github.com/XiaoYouChR/Ghost-Downloader-3) and [Vector](https://github.com/JingMatrix/Vector).

## Automatic mode

Auto.java listens for added and updated offline items during the first 30 seconds of a user-initiated download. It requires a visible Chrome activity, regular download namespace, non-transient item, in-progress state and a zero danger code. After asking Android to launch Ghost with the current URL, it requests cancellation by Chrome content ID. Launch does not prove that Ghost accepted the file. Canceling a draft or a failed import can require restarting the download. Very short transfers can finish before cancellation.

A landing page can still open before a download starts. Blob URLs, POST bodies, authenticated sessions and background downloads are unsupported. Vector logs with “auto unavailable” indicate a method or class lookup failure. If callbacks install but nothing happens, capture only GhostRedirect log lines and the Chrome version. No URLs required.
On the first Chrome activity resume, look for Ghost Redirect 0.6. Bound means the hook registered, not that a transfer succeeded. Missing indicates unavailable class, method or field. No new menu row is added.

## Chrome 159 mapping

The dedicated adapter runs only on 159.0.8154.112 code 815411204. Both tap and Download link depend on OfflineContentAggregatorBridge.onItemsAdded or onItemUpdated. Direct menu interception was removed because the delegate call is inlined. ContentId is se6 with namespace a and ID b. OfflineItem fields U, g0, s0, o0, Y, z0, y0, r0 and m0 represent ID, creation time, state, off-record, transient, dangerous, danger type, user gesture and URL. GURL.a holds the string. The notification cancel branch calls bridge.b(se6). Recheck all mappings before supporting another version. Never downgrade Chrome for this test.

## Adaptive adapter in 0.6

Redirect selects Auto for the exact verified layout above. Other builds, or a failed binding, use Adaptive. The adapter discovers one static factory by its 39 argument types and return type in OfflineItemBridge. DownloadContract reads the current URL through the sole instance String in GURL. It rejects unknown or ambiguous layouts. No mapping is reused across Chrome restarts.

In the Chrome process, Adaptive observes PendingIntent.getService and matches only Chrome's explicit DOWNLOAD_CANCEL action for the same regular download ID. The link and action can arrive in either order. Unmatched entries expire after five seconds. The module sends the action only after Android accepts the draft launch. Keep Chrome focused. Notification behavior, a changed JNI signature, or changes to the meaning of same-typed arguments can break compatibility. Manual sharing is the fallback.

To add a layout, verify Chromium's argument semantics and compiled signature first. Add a separate decoder and extend tests/ContractTest.java before enabling it. Never infer cancellation from method order. Run the workflow checks and test on device with a large public HTTPS link, a private tab, an interrupted transfer and two concurrent downloads. Verify the original cancellation affects only the matching ID.
