# Quick Notes — Standalone Android APK Project (TWA)

Completely isolated from the Next.js web app. Wraps your live Vercel deployment in a native Android Trusted Web Activity (TWA) so all React Bits animations, Framer Motion physics, Google Sign-In, and your Supabase/AI backend work identically to the web app.

## 3-Step Cloud APK Build (No Android Studio Needed)

1. **Set your live Vercel domain** in `app.config.json` (`"hostName": "your-app.vercel.app"`).
2. **Push this `quick-notes-apk/` folder to a new GitHub repo**:
   ```bash
   cd quick-notes-apk
   git init
   git add .
   git commit -m "Initial Quick Notes Android APK setup"
   git branch -M main
   git remote add origin https://github.com/<your-username>/quick-notes-apk.git
   git push -u origin main
   ```
3. **Download your APK**:
   - Open your new GitHub repo → **Actions** tab → click the latest **Build Quick Notes Android APK & AAB** run (or click **Run workflow** to pass any Vercel domain on the fly).
   - Download **`QuickNotes-Android-Release`** artifact — inside you get:
     - `QuickNotes-release.apk` (ready to install & share on Android phones)
     - `QuickNotes-release.aab` (ready for Google Play Store)
     - `assetlinks.json` (optional: host at `https://<your-domain>/.well-known/assetlinks.json` to hide the Chrome address bar completely for a 100% fullscreen native feel).

## Keeping One Signing Key for Future Updates
When you're ready to publish updates to users/Play Store, base64-encode a single `.jks` keystore and add these GitHub Repo Secrets:
- `SIGNING_KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`
