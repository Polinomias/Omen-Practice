:gem: Omen
A premium, feature-packed Practice plugin built for HCF environments on **1.7 & 1.8**.

:moneybag: Pricing
- Source Code — `<price>`
- Full Ownership (Exclusive) — `<price>`

> Edit these values before publishing.

:blue_book: Information
- Ranked & Unranked 1v1 queues with ELO
- Multi-queue system (single / multi-queue menu)
- Unranked & Ranked fighting/queuing counters
- Custom per-kit item name & lore (fully configurable)
- Left-Click to join a kit's queue, Right-Click to switch queue type
- Daily Streak system (per kit, resets every 24 hours)
- Daily Top 3 per kit, colored by each player's Nightmare rank
- Kits with per-kit stats, ELO, wins/losses and winstreaks
- Kit editor (create, edit, icon, rules, display name, categories, set/get inventory)
- Arena management (create, wand/selection, spawns, void level, icons, authors, generator)
- Bridge arena tools (base, middle, min/max height, spawner cages, void)
- Match system with rounds (Bridge, Ranked Sumo, Boxing) & configurable void death
- Duel requests, map selection, rematches and spectating
- Parties with FFA, Split & Redrover modes
- Party menu, announce, privacy, chat, kick, ban/unban and invite-clan
- Tournaments (Solo, Teams, Clans)
- Clans (create, invite, join, kick, leave, chat, color, points, list, info, rename)
- HCF classes (Bard, Archer, Rogue) & a full abilities framework
- FFA arenas
- Events: Sumo, Spleef, TNTRun, TNTTag, Gulag & Brackets (+ map voting)
- Cosmetics: Kill Effects, Tags & Death Effects
- Coin shop (ranks, tags and kill effects, purchasable with coins)
- Leaderboards (Top 10 Global ELO + Top 10 per kit)
- Statistics menu with per-kit data
- Scoreboard with animated title and full placeholder support
- Tablist (Simple / Detailed modes) with per-state layouts
- Nametags with rank color, party, event, clan & staff prefixes
- Chat system (Global / Clan formats, mute, slow, clear and chat filter)
- Private messages with reply, plus toggles for PM, public chat, sounds, etc.
- Staff mode (vanish, freeze, inspect, online staff, random teleport, teleport world)
- Multi-language support (English / Spanish)
- Storage backend: MongoDB (modern sync driver 5.x) or Flat-File
- Per-software knockback support (CarbonSpigot, cSpigot, FoxSpigot, gSpigot, GxSpigot, InsanePaper, Default)
- PlaceholderAPI support and Nightmare rank integration

:crossed_swords: Events
- Sumo — knock your opponent off the platform
- Spleef — break blocks under your opponents
- TNTRun — the floor disappears, be the last one standing
- TNTTag — don't be the last player holding the bomb
- Gulag — survive last on the 1v1 platform
- Brackets — tournament-style 1v1 elimination
- Event map voting

:zap: Abilities
- Switcher · Guardian Angel · Ninja Star · Tank Ingot
- Strength · Pocket Bard · Swapper Axe · Scrambler
- Combo · Effect Disabler · Lucky Ingot · Waypoint
- Exotic Bone (Anti Trapper) · Cookie · Rocket · Time Warp

:sparkles: Kill Effects
- Angry · Blood · Chess · Cloud · Coal · Cookie · Diamond
- Emerald · TNT · Firework · Flame · Gold · Halloween
- Happy · Heart · Iron · Lava · Lightning · Note · Thunder · None

:keyboard: Commands

Player
- `/spawn`, `/reset`, `/ping`, `/lang`, `/stats`, `/elo`, `/topelo`
- `/options`, `/togglescoreboard`, `/togglespectators`, `/toggleduels`
- `/togglepm`, `/toggleglobalchat`, `/togglesounds`, `/togglefps`, `/blockhit`
- `/message`, `/reply`
- `/duel`, `/accept`, `/duelround`, `/rematch`, `/ranked`, `/unranked`
- `/spectate`, `/stopspectating`, `/matchlist`, `/viewmatch`, `/viewinv`
- `/hcfclass`, `/killeffect`, `/cosmetics`, `/shop`, `/botfight`
- `/party` (`/p`), `/clan`, `/tournament`, `/event`, `/events`, `/eventvote`

Staff & Administration
- `/omen` (`/practice`) — reload configs and view admin help
- `/arena` — addkit, create, delete, generate, genhelper, manage, removekit, rename, save, wand, setauthor, seticon, setspawn, setvoid, status, teleport
- `/bridge` — setbase, setmiddle, setminimumhigh, setmaximumhigh, setspawnercages, setvoid
- `/kit` — category, create, delete, setrule, setloadout, getloadout, rules, setdisplayname, seticon, setslot, status, toggle
- `/kit setrule <kit> cages <true|false>` — enable or disable spawn cages for Bridge/BattleRush kits
- `/event` — admin, addmap, removemap, setlobby, cancel, clearcooldown, forcestart
- `/event.map` — create, delete, maps, setspawn, status
- `/gamemode`, `/heal`, `/clearinv`, `/day`, `/night`, `/sunset`, `/more`
- `/sudo`, `/sudoall`, `/tpworld`, `/location`, `/createvoidworld`
- `/setslots`, `/setspawn`, `/cancelmatch`, `/cancelallmatches`
- `/staffmode`, `/coinsmanager` (give/set/take), `/setelo`, `/resetelo`
- `/ability`, `/troll`, `/stream`, `/rename`, `/fly`

:closed_lock_with_key: Permissions
- `hypractice.owner` — Admin command
- `hypractice.command.*` — Player & staff utility commands
- `hypractice.arena.admin` — Arena management
- `hypractice.kit.admin` — Kit management
- `hypractice.event.admin` — Event management
- `hypractice.event.host` — Host events
- `hypractice.event.host.<event>` — Host a specific event
- `hypractice.staffmode` — Staff mode
- `hypractice.command.coinsmanager` — Coin management
- `hypractice.setelo` / `hypractice.resetelo` — ELO management
- `hypractice.clan.disband` — Disband other clans
- `hypractice.party.vip` — Party size bonus
- `hypractice.fly`, `hypractice.troll`, `hypractice.stream`, `hypractice.chat.color`
- `cosmetics.killeffect.*` / `cosmetics.killeffect.<effect>` — Kill effects

:gear: Configuration
```
config.yml
database.yml
perms.yml
features/ability.yml
features/events.yml
features/hotbar.yml
settings/menu.yml
settings/scoreboard.yml
settings/leaderboard.yml
settings/kiteditor.yml
settings/colored-ranks.yml
tablist/lobby.yml
tablist/event.yml
tablist/ffa.yml
tablist/SingleFFAFight.yml
tablist/SingleTeamFight.yml
tablist/PartyFFAFight.yml
tablist/PartyTeamFight.yml
lang/lang_en.yml
lang/lang_es.yml
lang/global-lang.yml
```

:link: Requirements
- Spigot / Paper 1.7.10 & 1.8.8 (Java 8+)
- **ProtocolLib** (required)
- **Nightmare** (required)
- Optional: HolographicDisplays, PlaceholderAPI, WorldEdit, Citizens, ViaVersion

:warning: Notes
- Server configs are **not** overwritten on plugin update. Copy new keys (e.g. `QUEUE.*.LORE`, `NAME_COLOR`) into your existing files manually.
- The default cosmetics purchase command grants `cosmetics.killeffects.<effect>` (plural) while Omen checks `cosmetics.killeffect.<effect>` (singular) — adjust the command in `config.yml` if needed.

[@everyone]
