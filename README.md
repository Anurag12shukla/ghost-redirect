![Ghost Redirect · Chrome downloads to Ghost Downloader](docs/banner.svg)

<p align="center">
  <a href="https://github.com/Anurag12shukla/ghost-redirect/raw/refs/heads/main/downloads/GhostRedirect-0.5.apk"><img alt="Download v0.5 test APK" src="https://img.shields.io/badge/Download_APK-v0.5-c6afff?style=for-the-badge&amp;logo=android&amp;logoColor=white"/></a>
  <a href="docs/technical.md"><img alt="Technical guide" src="https://img.shields.io/badge/Technical_guide-30264a?style=for-the-badge"/></a>
</p>

**Tap a file link in Chrome and review it in Ghost Downloader.** Ghost Redirect watches for new downloads in a visible Chrome tab. When a download qualifies, it opens a draft in Ghost and asks Chrome to cancel its copy. You can also paste an HTTPS link into the launcher without enabling Vector.

> [!IMPORTANT]
> **Experimental build.** Automatic handoff targets Chrome Stable **159.0.8154.112** (815411204) only. The APK signature and compiled Chrome field names were checked. On-device handoff is still unconfirmed. Keep Chrome updated even if an update disables the hook.

## Get started

1. Install [Ghost Downloader](https://github.com/XiaoYouChR/Ghost-Downloader-3/releases) and [GhostRedirect-0.5.apk](downloads/GhostRedirect-0.5.apk). Install the APK normally. No kernel change or flashing is needed.
2. Open **Ghost Redirect → Test Ghost Downloader → Open test draft**. Check the example address in Ghost, then cancel. This tests sharing independently of Chrome.
3. For automatic handoff, enable Ghost Redirect in [Vector](https://github.com/JingMatrix/Vector) and select **Chrome** (`com.android.chrome`) as the only app in scope.
4. Force-stop Chrome, reopen it and look for **Auto bound**. Try a large, trusted public HTTPS file. Confirm the address in Ghost and check Chrome for a duplicate.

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
| **Auto bound** | The callbacks registered. If the file stays in Chrome, try **Share link → Ghost Downloader** and check Vector logs. |
| **Auto missing** | Look for `GhostRedirect` in Vector logs and report the error type with your Chrome version. Remove URLs from logs. |
| **Chrome version mismatch** | Use the launcher or Android sharing until a matching build is available. |
| No message | Check Vector scope, then force-stop and reopen Chrome. |

To revert, disable the module in Vector and restart Chrome.

<details>
<summary><strong>Verify the test APK and build from source</strong></summary>

SHA-256 for the bundled v0.5 APK

```text
52998d92f47195ee46f681194200aa3bccb5f72730fa11e3450b52330e98e4f3
```

The bundled APK uses a temporary test key. Builds signed with a different key require uninstalling the previous Ghost Redirect APK first. See the [build instructions and Chrome mapping](docs/technical.md).

</details>

---

Independent project by [Anurag Shukla](https://github.com/Anurag12shukla). Unaffiliated with Google, Ghost Downloader or Vector.
