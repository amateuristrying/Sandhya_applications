# Sandhya release signing key — BACK THIS FOLDER UP

`sandhya-release.jks` signs every release of the Sandhya Android app; `keystore.properties` holds its password.
Both are git-ignored and exist only on this Mac.

If they are lost, people who installed Sandhya from the website cannot update to a new version without
uninstalling first, and you cannot use this key as the Play Store upload key. Keep a copy somewhere safe
(an encrypted USB drive or a password manager's file attachment), never in git or a public folder.
