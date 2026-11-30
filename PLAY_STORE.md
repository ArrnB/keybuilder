# Putting KeyBuilder on the Google Play Store

What is already done in this repository, what to paste into Play Console, and the steps that
need you (your Google account, payment, identity documents).

Policies change often. Check each step against Google's own pages before you rely on it. This
guide was written on 30 November 2026.

## Already done

| Requirement | Where |
|---|---|
| Targets Android 16 (API 36). Play has required this for new apps and updates since 31 August 2026. | `app/build.gradle.kts` |
| Keys stay clear of the navigation bar, which Android 15+ draws over keyboards that target API 35+ | `ime/KeyBuilderIme.kt` |
| Package name `app.keybuilder.keyboard`. It is not used by any app on Play (checked 30 November 2026). It can never change after the first upload. | `app/build.gradle.kts` |
| Version 1.0.0 (versionCode 11) | `app/build.gradle.kts` |
| Builds an Android App Bundle (`.aab`), signed with your upload key | `./gradlew bundleRelease` |
| Upload key at `~/keys/keybuilder-upload.jks`. Its passwords are in `keystore.properties`, which git ignores. | see "Your upload key" below |
| Shrunk with R8: about 1.9 MB per phone | release build type |
| Only two permissions: internet (GIF search) and vibration. The photo permission is gone, because Play only allows it for apps whose main purpose is photos. | `AndroidManifest.xml` |
| Clipboard history and learned words are excluded from Android's cloud backup and from phone-to-phone transfer | `res/xml/data_extraction_rules.xml`, `res/xml/backup_rules.xml` |
| Privacy policy page | `docs/privacy.html`, served at https://arrnb.github.io/keybuilder/privacy.html once GitHub Pages is on (step 1) |
| In-app credits for wordfreq (CC BY-SA 4.0 requires them) and "Powered by GIPHY", plus a link to the privacy policy | Settings > About |
| Listing graphics: icon 512×512, feature graphic 1024×500, 3 phone screenshots (1080×2160) | `store/` |

## Your upload key: back it up now

`~/keys/keybuilder-upload.jks` and the password in `keystore.properties` exist only on this
computer. Copy **both** somewhere safe (a password manager, or an encrypted USB stick). With
Play App Signing (on by default), Google keeps the real signing key, so a lost upload key can
be reset through Play support. That takes days, though, and blocks updates until then.

Never commit either file, and never share them.

## Steps for you

### 1. Turn on GitHub Pages (2 minutes)

Play needs the privacy policy URL to work before you submit.

github.com/ArrnB/keybuilder > Settings > Pages > Source: **Deploy from a branch**, Branch:
**main**, folder **/docs** > Save. After a minute, check that
https://arrnb.github.io/keybuilder/privacy.html opens.

### 2. Google Play developer account

- https://play.google.com/console/signup. One-time fee of US$25.
- **Personal** (just you) or **organization** (needs a D-U-N-S number).
- Google verifies your identity (government ID, phone number and email). Android's
  developer-verification program, which Google is rolling out country by country from late 2026,
  also runs through Play Console. Follow whatever steps it asks for.

### 3. Build the bundle

```
./gradlew bundleRelease
# -> app/build/outputs/bundle/release/app-release.aab
```

Already built once on 30 November 2026. Rebuild after any code change. For every later upload,
raise `versionCode` (and `versionName`) in `app/build.gradle.kts`.

### 4. Create the app in Play Console

Create app > name **KeyBuilder**, default language English (United Kingdom or United States),
**App**, **Free**. Free can never become paid later.

#### Store listing

- **App name** (30 max): `KeyBuilder`
  Search Play for "KeyBuilder" first, to make sure no existing keyboard has a confusingly
  similar name.
- **Short description** (80 max):
  `Design your own keyboard: move any key, pick every colour, add GIFs and shortcuts.`
- **Full description** (4000 max):

```
KeyBuilder is a keyboard you design yourself. Every key can be moved, replaced, resized or restyled, so you end up with the layout that suits the way you type, not someone else's.

BUILD YOUR LAYOUT
• Put any key anywhere: replace a key with any letter, number, symbol or special key, or swap two keys
• Add rows and layers, and choose what each key does: type text, switch layers, open a panel, move the cursor, and more
• Keep several keyboards and switch between them in one tap
• Long-press choices on every key, plus your own

MAKE IT LOOK RIGHT
• 12 ready-made looks, or set every colour yourself
• See-through, gradient and frosted backgrounds, or colours that match your wallpaper
• 12 font styles, or add your own .ttf and .otf files
• Key press animations and sounds, for the whole keyboard or one key at a time
• Keyboard height from 70% to 150%

TYPE FASTER
• Suggestions and careful autocorrect that fixes obvious slips and leaves names, slang and links alone
• Backspace straight after a fix puts your word back
• Learns your words and your own corrections, on your phone only
• Text shortcuts: type "omw", get "on my way"
• Hold the space bar and slide to move the cursor
• An edit panel with arrows, select, copy, cut, paste, undo and redo

EVERYTHING WITHIN REACH
• Clipboard history with pinning (off until you turn it on)
• GIF and sticker search powered by GIPHY, with favourites and recents (needs your own free GIPHY key)
• Emoji and symbols panels

PRIVATE BY DESIGN
• No account, no ads, no analytics
• What you type never leaves your phone
• Nothing is read in password boxes
• The only thing that goes online is a GIF or sticker search, sent to GIPHY
```

- **App icon:** `store/icon-512.png`
- **Feature graphic:** `store/feature-graphic.png`
- **Phone screenshots:** `store/screenshot-1.png` to `-3.png` (taken on an emulator). Screenshots
  from your own phone with a nicer look applied would sell it better. Play needs 2 to 8, each
  side 320 to 3840 px, and the long side at most twice the short side.
- **Category:** Tools (Productivity also fits).
- **Contact email:** required, and shown publicly. Consider a separate address rather than
  your personal one.

#### App content (Policy > App content)

- **Privacy policy:** `https://arrnb.github.io/keybuilder/privacy.html`
- **Ads:** No.
- **App access:** All functionality is available without special access. GIF search needs a
  GIPHY key, which anyone can get free; reviewers don't need one to test the keyboard.
- **Content rating:** fill in the questionnaire as a utility. The only outside content is
  GIPHY results, limited to rating G. Answer honestly about "users can share content": GIFs
  are sent by the user into other apps, but there is no chat or sharing inside KeyBuilder.
  Expect "Everyone" / PEGI 3.
- **Target audience:** 18+ (or 13+). Don't include under-13s: that brings in the Families policy.
- **News app:** No. **Government app:** No. **Financial features:** none. **Health:** none.
- **Data safety:** see the next section.

#### Data safety answers

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes** (GIF search words are sent to GIPHY) |
| Is all user data encrypted in transit? | **Yes** (HTTPS only) |
| Do you provide a way for users to request that their data be deleted? | **Yes**. Everything is on the phone: Settings erases the learned words and the clipboard, and uninstalling erases the rest. (Searches sent to GIPHY are under GIPHY's own policy.) |
| Data types collected | **App activity > In-app search history**: the GIF and sticker search words |
| ...is it shared? | **No**. Sending to a service provider at the user's request, to perform the feature they asked for, counts as an exemption from "sharing" in Google's definitions. |
| ...processed ephemerally? | **No** (GIPHY may log searches) |
| ...required or optional? | **Optional** (the GIF panel is optional, and needs the user's own key) |
| ...purpose | **App functionality** |

Not "collected" in Play's sense, because it never leaves the phone: typed text, learned words,
clipboard history, settings. Google's definition: data is collected only when it is transmitted
off the device.

Re-read Google's definitions in Play Console when you fill this in. Under-declaring is what gets
apps pulled; declaring the GIF search is the cautious choice.

### 5. Closed testing (if your developer account is personal and new)

Personal developer accounts created after 13 November 2023 must run a **closed test with at
least 12 testers who stay opted in for 14 days in a row** before Google allows production
access. **So with a new personal account, uploading today starts a closed test, not a public
release.**

- Testing > Closed testing > create a track, upload `app-release.aab`, add testers by email
  (or a Google Group). Recruit 15 or more, in case some drop out.
- Send testers the opt-in link. Each one installs from Play and keeps the app for 14 days.
- Then Dashboard > **Apply for production**. Google says the review usually takes 7 days or less.

Organization accounts, and personal accounts created before that date, can go straight to
production.

### 6. Release to production

Production > Create new release > the same (or a newer) bundle > roll out. A first review can
take several days. Keyboards ask for sensitive access (everything typed), so a reviewer may look
closely. The answers above match what the code does, which is what they check.

## After launch

- Each update: raise `versionCode`, `./gradlew bundleRelease`, upload.
- Each year Google raises the minimum target API level, usually by 31 August. Bump
  `targetSdk`/`compileSdk`, and check that the keys still sit above the navigation bar.
- The KeyBuilder on your phone now is a debug build with the old package name
  (`app.keybuilder`). The Play version (`app.keybuilder.keyboard`) installs alongside it as a
  separate app. Uninstall the old one when you switch, after moving anything you want to keep:
  the learned words and the clipboard history don't carry over.

## Sources

- Target API level: https://developer.android.com/google/play/requirements/target-sdk
- Photo and video permissions policy: https://support.google.com/googleplay/android-developer/answer/14115180
- Data safety definitions: https://support.google.com/googleplay/android-developer/answer/10787469
- Testing requirement for new personal accounts: https://support.google.com/googleplay/android-developer/answer/14151465
- Play App Signing: https://support.google.com/googleplay/android-developer/answer/9842756
