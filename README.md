![Ghost Redirect · Chrome downloads to Ghost Downloader](docs/banner.svg)

<p align="center">
  <a href="https://github.com/Anurag12shukla/ghost-redirect/raw/refs/heads/main/downloads/GhostRedirect-0.6.apk"><img alt="Download v0.6 test APK" src="https://img.shields.io/badge/Download_APK-v0.6-c6afff?style=for-the-badge&amp;logo=android&amp;logoColor=white"/></a>
  <a href="docs/technical.md"><img alt="Technical guide" src="https://img.shields.io/badge/Technical_guide-30264a?style=for-the-badge"/></a>
</p>

**Tap a file link in Chrome and review it in Ghost Downloader.** Ghost Redirect watches for new downloads in a visible Chrome tab. When a download qualifies, it opens a draft in Ghost and asks Chrome to cancel its copy. You can also paste an HTTPS link into the launcher without enabling Vector.

> [!IMPORTANT]
> **Experimental build.** Version 0.6 keeps a dedicated adapter for Chrome 159.0.8154.112 and probes other Chrome Stable builds at startup. No additional root grant is required. On-device handoff remains unconfirmed. Keep Chrome updated.

## Get started

1. Install [Ghost Downloader](https://github.com/XiaoYouChR/Ghost-Downloader-3/releases) and [GhostRedirect-0.6.apk](downloads/GhostRedirect-0.6.apk). Install the APK normally. No kernel change or flashing is needed.
2. Open **Ghost Redirect → Test Ghost Downloader → Open test draft**. Check the example address in Ghost, then cancel. This tests sharing independently of Chrome.
3. For automatic handoff, enable Ghost Redirect in [Vector](https://github.com/JingMatrix/Vector) and select **Chrome** (`com.android.chrome`) as the only app in scope.
4. Force-stop Chrome, reopen it and look for **159 bound** or **Adaptive bound**. Try a large, trusted public HTTPS file. Confirm the address in Ghost and check Chrome for a duplicate.

## After updating Chrome

Reopen Chrome and check the startup message. **Adaptive bound** means the module recognized the download layout. It waits up to five seconds for Chrome to create its own Cancel action for that same ID. If the action is missing or Chrome loses focus, the download stays in Chrome. **Manual only** means you can use Share link or paste a link in the launcher. No remapping files or superuser access are needed.

## Which links work?

| Action | Expected behavior |
| --- | --- |
| Tap a direct HTTPS file or choose **Download link** | Both use the same download callback. No extra menu entry appears. |
| Tap a link that redirects | Chrome navigates first. Ghost receives the current file URL if an eligible download starts. |
| Use Incognito, HTTP or a blob URL | The module leaves the download in Chrome. |
| Download a file behind a login | Ghost may fail because cookies, headers and POST bodies stay in Chrome. |

**Before using a private link**, remember that Ghost receives the full URL, including any embedded access tokens. A successful app launch does not guarantee that Ghost accepted the file. If you cancel the draft, you may need to restart the download. Small files can finish in Chrome first.

## Troubleshooting

| Startup message | What to do |
| --- | --- |
| **159 bound** or **Adaptive bound** | The callbacks registered. If the file stays in Chrome, try **Share link → Ghost Downloader** and check Vector logs. |
| **Manual only** | Look for `GhostRedirect` in Vector logs and report the error type with your Chrome version. Remove URLs from logs. |
| No message | Check Vector scope, then force-stop and reopen Chrome. |

To revert, disable the module in Vector and restart Chrome.

<details>
<summary><strong>Verify the test APK and build from source</strong></summary>

SHA-256 for the bundled v0.6 APK

```text
cb63cfbbd70a23166d9308f7afc0d86f3fd3b8e68353dbe155412ff357b7da14
```

The bundled APK uses a temporary test key. Builds signed with a different key require uninstalling the previous Ghost Redirect APK first. See the [build instructions and Chrome mapping](docs/technical.md).

</details>

---

Independent project by [Anurag Shukla](https://github.com/Anurag12shukla). Unaffiliated with Google, Ghost Downloader or Vector.
