# Party Challenges · v0.3.0

The [revised mockup](mockups/party-challenges-v2.png) adds a level selector to the [original approved design](mockups/party-challenges-v1.png). The play mode determines whether the wheel gives challenges. The level determines which prompts can appear in Party mode.

**Casual** works for family gatherings and colleagues. **Party** adds playful improvisation and cheeky humor for friends. Every prompt can be skipped, and none requires alcohol or a personal disclosure.

## Proposed watch flow

1. **Classic** opens the existing wheel. **Party** opens the category picker.
2. Each new session starts on **Casual**. Tap either level above the category list. A checkmark and mint background indicate the active level. Keep the selection for the session.
3. Scroll to pick a category or tap **Surprise Me**. Both respect the chosen level. The mockup shows a player who switched to **Party** and chose **Act It Out**.
4. Spin as usual. After the winner animation, show the player number, category and one short prompt.
5. **Skip** draws another prompt for the same player. **Done** returns to the wheel with the same settings.

## Proposed library

The examples below illustrate the intended tone. The full library and its loader are planned work.

Start with 10 prompts per level in each of seven categories, for 140 total. Surprise Me draws from all 70 prompts at the chosen level.

| Category | Casual | Party |
| --- | --- | --- |
| Just for Laughs | Name a superhero whose only power is tidying up. | Give a breakup speech to your alarm clock. |
| Act It Out | Mime walking a very stubborn dog. | Sell a spoon like it’s a luxury car. |
| Cheers | Toast the best snack in the room. | Toast the outfit you almost wore tonight. |
| Quick Thinking | Name five things that roll. | Invent three excuses for being late to your own party. |
| Spill the Beans | What small thing makes your day? | What song would blow your cool if you sang along? |
| Everyone Plays | Everyone strike a superhero pose. | Everyone freeze like an awkward album cover. |
| Spotlight | Introduce a nearby object as a special guest. | Announce your grand entrance after you’ve arrived. |

## Selection rules

Track shown prompts by ID for the session, including skipped prompts. Draw uniformly from unseen prompts in the current selection. Switching categories or using Surprise Me keeps that history. When a selection runs out, reset only its eligible prompts and avoid an immediate repeat. Player selection stays independent, so the same player can still win twice.

## Shared challenge pack

Keep one source of content so the watch and a future mobile app can read the same JSON. The proposed paths are `content/schemas/challenge-pack-v1.schema.json` for the format and `content/packs/party-essentials.en.json` for the English pack.

The schema and examples in this document use the [MIT License](../LICENSE). Original prompts in the English pack use the [pack terms](../content/packs/LICENSE). Include the applicable notices in distributed builds. A public pack is visible to anyone. Keep unreleased commercial packs in private storage.

This shortened example shows one category and one prompt.

```json
{
  "schemaVersion": 1,
  "packId": "party-essentials",
  "version": "1.0.0",
  "language": "en",
  "categories": [
    { "id": "act-it-out", "name": "Act It Out" }
  ],
  "challenges": [
    {
      "id": "act-001",
      "categoryId": "act-it-out",
      "level": "casual",
      "text": "Mime walking a very stubborn dog."
    }
  ]
}
```

- **Versioning.** Readers use `schemaVersion` to check format compatibility. Update `version` when the content changes, independently of the app release. Keep category and challenge IDs stable across wording edits.
- **Build.** Validate the schema, unique IDs, category references, nonblank prompts and allowed levels (`casual` and `party`). Check the default pack has 10 prompts per level in all seven categories. Have Gradle bundle only the validated English pack as an APK asset, a read-only file inside the app.
- **Gameplay.** Load the asset locally and pass the prompts to a pure Kotlin selector. Keep session history separate from wheel results. Test first launch in airplane mode, level filtering, Skip, category changes and pool exhaustion. Compare APK size before and after adding the pack.

## Future mobile and cloud options

The [roadmap](ROADMAP.md) introduces standalone Android phone play in v0.6.0, custom packs in v0.7.0 and optional device transfers in v0.8.0. Both apps will bundle the same default pack and share validation examples. The watch must remain playable without a phone, account or network, including on first launch.

For v0.3.0, ship content updates with the APK. If packs need independent releases later, consider hosting static JSON on Amazon S3 with optional CloudFront delivery. Download between games, validate before replacing the local copy and keep the bundled pack as a fallback. No AWS SDK or background sync is planned for the watch in v0.3.0.

Consider a .NET API on AWS when features such as shared custom packs or account sync need server-side logic. Keep proprietary service code and infrastructure in a separate private repository. Hosting, authentication and storage choices remain open.
