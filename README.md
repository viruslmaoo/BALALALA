# CrackTier mod (Fabric, Minecraft 1.21.11)

Shows `[kit icon] HT5 | Name` above players' heads and in the tab list (optionally `#3 [kit icon] HT5 | Name` with the overall rank number).
Data comes from https://cracktier.onrender.com/api. Every 30 seconds the mod asks `/api/version` (a tiny request)
and only downloads the leaderboard again when it has changed, so rank/tier updates show up within about 30 seconds.
This needs the upgraded `server.js` from `cracktier-site/` deployed on Render first.

## Get the jar (no installs needed)
1. Put this whole folder in a GitHub repo (keep the `.github` folder).
2. Open the repo -> **Actions** tab -> **Build mod jar** -> wait for the green check.
3. Open that run -> **Artifacts** -> download `cracktier-mod` -> unzip -> `cracktier-1.0.0.jar`.
4. Put the jar in `.minecraft/mods` together with **Fabric API** for 1.21.11.

## In game
- `/cracktier` opens the settings screen (pick the kit, toggle above-head / tab list / icon / overall rank number).
- `/cracktier mode sword` quick-switch the kit (tab-complete lists them, `best` = highest tier).
- `/cracktier top` shows the overall top 10 with rank numbers. `/cracktier top sword` (or axe, spear...) shows that kit's top 10.
- `/cracktier player Steve` shows a player's overall rank, points and tier + position in every kit.
- `/cracktier refresh` reloads the tiers now.
- Settings are saved in `.minecraft/config/cracktier.json`.

## If the build fails
Open the failed run, copy the red error lines and send them over. The most likely cause is a version
number in `gradle.properties` that does not exist; get the exact current ones from https://fabricmc.net/develop
