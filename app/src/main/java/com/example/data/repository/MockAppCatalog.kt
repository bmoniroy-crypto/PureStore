package com.example.data.repository

import com.example.data.model.AiVerificationAudit
import com.example.data.model.AppCategory
import com.example.data.model.AppIconGlyph
import com.example.data.model.AppReview
import com.example.data.model.PureApp
import com.example.data.model.ScreenshotPreview
import com.example.data.model.ScreenshotStyle
import com.example.data.model.VerificationBadge
import com.example.ui.theme.OchreTint
import com.example.ui.theme.Parchment
import com.example.ui.theme.SageMist
import com.example.ui.theme.TileEspresso
import com.example.ui.theme.TileForest
import com.example.ui.theme.TileMoss
import com.example.ui.theme.TileOchre
import com.example.ui.theme.TileOlive
import com.example.ui.theme.TilePlum
import com.example.ui.theme.TileSlateBlue
import com.example.ui.theme.TileTerracotta
import com.example.ui.theme.WarmCream

object MockAppCatalog {
    fun seedApps(): List<PureApp> = listOf(
        PureApp(
            id = "leafnote",
            name = "LeafNote",
            tagline = "Calm plain-text Markdown notebook built like archival stationery",
            developerName = "Maren Lindholm",
            developerLocation = "Gothenburg, Sweden",
            developerBio = "Independent Android engineer and bookbinder who maintains quiet offline tools for writers.",
            developerStory = "I started LeafNote on a winter train ride after growing tired of blinking cursors and pushy writing assistants. Every interaction—from the paper-grain reading margin to the hand-tuned Kotlin syntax parser—was sketched in a dot-grid notebook and tested on a five-year-old phone.",
            category = AppCategory.PRODUCTIVITY,
            version = "2.4.1",
            apkSizeMb = "6.8 MB",
            rating = 4.9,
            description = "LeafNote stores your journals, research notes, and outlines as durable local Markdown files inside any folder you choose. There are no accounts, no cloud lock-in, and zero automated rewriting popups. Enjoy crisp typographic focus mode, backlinks, daily paper templates, and instant full-text search that respects your attention.",
            isFeatured = true,
            isOpenSource = true,
            repoOrApkUrl = "https://codeberg.org/maren/leafnote",
            iconGlyph = AppIconGlyph.NOTEBOOK,
            iconTileColor = TileForest,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & Compose (Git log reviewed back to 2021)",
                artProvenance = "Hand-crafted vector icons by Maren Lindholm; zero raster gen-AI assets",
                audioProvenance = "No bundled audio; uses system haptics only",
                auditorName = "Clara Benítez",
                lastAuditedDate = "2026-11-18",
                checksumPrefix = "sha256:9f4c…e821",
                auditNote = "Full commit history, dependency tree, and resource bundle verified with reproducible F-Droid-style build."
            ),
            screenshots = listOf(
                ScreenshotPreview("Quiet Editor", "Distraction-free Markdown", ScreenshotStyle.JOURNAL, WarmCream, TileForest),
                ScreenshotPreview("Daily Index", "Linked field notes & tags", ScreenshotStyle.TIMELINE, SageMist, TileMoss),
                ScreenshotPreview("Print Export", "Clean PDF page layout", ScreenshotStyle.MINIMAL_GRID, Parchment, TileOchre)
            ),
            reviews = listOf(
                AppReview(author = "Tomas R.", rating = 5, comment = "Finally a notebook that lets me think in my own voice. Fast, calm, and completely offline.", relativeDate = "3 days ago"),
                AppReview(author = "Nadia K.", rating = 5, comment = "The backlinks and warm typography feel like writing on cotton rag paper.", relativeDate = "2 weeks ago"),
                AppReview(author = "Owen H.", rating = 5, comment = "Audited the repo myself—super clean Kotlin with zero telemetry SDKs.", relativeDate = "1 month ago")
            )
        ),
        PureApp(
            id = "mosskeep",
            name = "Mosskeep",
            tagline = "Hand-pixeled cozy dungeon puzzle game with acoustic lute score",
            developerName = "Kenji Takahashi",
            developerLocation = "Sapporo, Japan",
            developerBio = "Solo pixel artist and puzzle designer crafting tactile miniature worlds.",
            developerStory = "Every brick, fern frond, and lantern flicker in Mosskeep was plotted pixel-by-pixel over two years on an old drawing tablet. My cousin recorded the lute and rain sounds in a cedar shed after a summer storm.",
            category = AppCategory.GAMES,
            version = "1.8.0",
            apkSizeMb = "28.4 MB",
            rating = 4.8,
            description = "Guide a curious lantern-bearer through 72 hand-designed mossy chambers where shifting stone pillars redirect beams of daylight. Designed for thoughtful one-handed play with undo history, zero ads, zero loot boxes, and a soothing original soundtrack recorded on acoustic instruments.",
            isOpenSource = false,
            repoOrApkUrl = "https://mosskeep.studio/releases/mosskeep-1.8.0.apk",
            iconGlyph = AppIconGlyph.GAMEPAD,
            iconTileColor = TileMoss,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.HAND_DRAWN,
                VerificationBadge.LIVE_RECORDED
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written C# & custom tile engine (devlog archived)",
                artProvenance = "Original Aseprite sheets verified with layer histories",
                audioProvenance = "Live acoustic nylon guitar, wooden flute, and field rain recordings",
                auditorName = "Samir Patel",
                lastAuditedDate = "2026-10-29",
                checksumPrefix = "sha256:4a1b…3c90",
                auditNote = "Developer shared raw Aseprite source timelines and studio multitrack audio stems during onboarding review."
            ),
            screenshots = listOf(
                ScreenshotPreview("Mossy Ruins", "72 handcrafted puzzle rooms", ScreenshotStyle.PIXEL_WORLD, SageMist, TileForest),
                ScreenshotPreview("Lantern Light", "Beam-bounce mechanics", ScreenshotStyle.MINIMAL_GRID, Parchment, TileOchre),
                ScreenshotPreview("Cedar Audio", "Acoustic ambient tracks", ScreenshotStyle.WAVEFORM, OchreTint, TileMoss)
            ),
            reviews = listOf(
                AppReview(author = "Hana M.", rating = 5, comment = "Every single level has a clever aha moment, and the live flute soundtrack is pure magic.", relativeDate = "5 days ago"),
                AppReview(author = "Liam D.", rating = 5, comment = "Gorgeous handcrafted pixel art with zero dark patterns.", relativeDate = "3 weeks ago")
            )
        ),
        PureApp(
            id = "gouachepad",
            name = "GouachePad",
            tagline = "Tactile raster sketchbook simulating real paper tooth and pigment",
            developerName = "Sofia Almeida",
            developerLocation = "Porto, Portugal",
            developerBio = "Printmaker turned graphics programmer building digital tools that behave like ink and paper.",
            developerStory = "I scanned twelve sheets of cold-pressed watercolor paper from my local stationery shop and modeled pigment opacity directly in GLSL shaders—no neural style filters, no one-tap image generators.",
            category = AppCategory.ART_DESIGN,
            version = "3.1.2",
            apkSizeMb = "19.2 MB",
            rating = 4.9,
            description = "Paint with responsive bristles calibrated from real studio swatches. GouachePad keeps tools intentional: 18 physical brushes, 6 scanned paper textures, simple layers, and honest color mixing that rewards your own hand.",
            isOpenSource = false,
            repoOrApkUrl = "https://gouachepad.pt/downloads/gouachepad-3.1.2.apk",
            iconGlyph = AppIconGlyph.BRUSH,
            iconTileColor = TileTerracotta,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & OpenGL ES shaders",
                artProvenance = "Scanned physical paper sheets and hand-drawn brush tips",
                audioProvenance = "No audio assets bundled",
                auditorName = "Clara Benítez",
                lastAuditedDate = "2026-11-02",
                checksumPrefix = "sha256:88de…0f42",
                auditNote = "Binary inspected for ML runtime dependencies; none present."
            ),
            screenshots = listOf(
                ScreenshotPreview("Wet Mixing", "Physical pigment shaders", ScreenshotStyle.CANVAS_STUDIO, OchreTint, TileTerracotta),
                ScreenshotPreview("Paper Grain", "6 real scanned textures", ScreenshotStyle.JOURNAL, WarmCream, TileOchre)
            ),
            reviews = listOf(
                AppReview(author = "Freya B.", rating = 5, comment = "Best pigment blending on Android without bloated menus or gen-AI gimmicks.", relativeDate = "1 week ago"),
                AppReview(author = "Diego C.", rating = 5, comment = "Feels wonderfully predictable under a stylus.", relativeDate = "1 month ago")
            )
        ),
        PureApp(
            id = "barometer",
            name = "Almanac Weather",
            tagline = "Calm hyper-local forecasts with hand-drawn botanical sky icons",
            developerName = "Henrik & Maja Studio",
            developerLocation = "Bergen, Norway",
            developerBio = "Two-person coastal studio building calm utilities for outdoor travelers.",
            developerStory = "Living in Bergen means checking rain radar five times a day. We wanted a forecast grounded in public meteorological data and classic woodcut cloud illustrations instead of breathless chat summaries.",
            category = AppCategory.UTILITIES,
            version = "1.5.4",
            apkSizeMb = "5.4 MB",
            rating = 4.7,
            description = "Almanac Weather presents hourly rainfall, barometric pressure trends, wind direction, and sunrise charts pulled directly from open national weather services. Crisp editorial typography puts the sky at a glance with zero ads or tracking.",
            isOpenSource = true,
            repoOrApkUrl = "https://git.sr.ht/~henrikmaja/almanac-weather",
            iconGlyph = AppIconGlyph.CLOUD,
            iconTileColor = TileSlateBlue,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.HAND_DRAWN,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin; open MIT repository",
                artProvenance = "24 woodblock-inspired SVG sky glyphs hand-inked by Maja",
                audioProvenance = "No audio assets bundled",
                auditorName = "Jonas Meyer",
                lastAuditedDate = "2026-11-11",
                checksumPrefix = "sha256:71aa…b509",
                auditNote = "API endpoints audited; connects solely to open MET Norway feeds."
            ),
            screenshots = listOf(
                ScreenshotPreview("Hourly Sky", "Clean precipitation curve", ScreenshotStyle.WEATHER_CARD, SageMist, TileSlateBlue),
                ScreenshotPreview("Pressure Log", "Barometer trend view", ScreenshotStyle.TIMELINE, WarmCream, TileForest)
            ),
            reviews = listOf(
                AppReview(author = "Callum P.", rating = 5, comment = "Love the calm pressure graph and hand-drawn cloud icons.", relativeDate = "6 days ago"),
                AppReview(author = "Mei L.", rating = 4, comment = "Accurate in the Pacific Northwest and super lightweight.", relativeDate = "2 weeks ago")
            )
        ),
        PureApp(
            id = "envelope",
            name = "Ledger & Jar",
            tagline = "Zero-based envelope budgeting that stays strictly on your phone",
            developerName = "Amina Okafor",
            developerLocation = "Bristol, UK",
            developerBio = "Former cooperative accountant writing transparent personal finance tools.",
            developerStory = "Good money habits come from seeing your own numbers clearly. I built Ledger & Jar in plain SQLite so households can plan groceries, rent, and rainy-day jars without handing bank credentials to cloud models.",
            category = AppCategory.UTILITIES,
            version = "2.2.0",
            apkSizeMb = "7.1 MB",
            rating = 4.9,
            description = "Organize your monthly paycheck into calm digital envelopes, track recurring bills, and export clean CSV statements anytime. Built around privacy: no bank scraping, no ads, and zero cloud subscriptions.",
            isOpenSource = true,
            repoOrApkUrl = "https://codeberg.org/amina/ledger-and-jar",
            iconGlyph = AppIconGlyph.WALLET,
            iconTileColor = TileOlive,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & Room SQLite",
                artProvenance = "Standard Material symbols and custom geometric jar SVGs",
                audioProvenance = "Subtle mechanical click recorded on desktop desk",
                auditorName = "Samir Patel",
                lastAuditedDate = "2026-10-19",
                checksumPrefix = "sha256:c05f…912a",
                auditNote = "Zero network permissions declared in AndroidManifest."
            ),
            screenshots = listOf(
                ScreenshotPreview("Monthly Jars", "Clear envelope balances", ScreenshotStyle.LEDGER, WarmCream, TileOlive),
                ScreenshotPreview("Bill Calendar", "Recurring due reminders", ScreenshotStyle.TIMELINE, Parchment, TileForest)
            ),
            reviews = listOf(
                AppReview(author = "Rachel S.", rating = 5, comment = "Zero internet permission gave me immediate peace of mind.", relativeDate = "4 days ago"),
                AppReview(author = "Ben W.", rating = 5, comment = "Simple, honest budgeting that finally clicked for our family.", relativeDate = "3 weeks ago")
            )
        ),
        PureApp(
            id = "tapebox",
            name = "Tapebox 4-Track",
            tagline = "Pocket four-track cassette recorder for songwriters and field tapers",
            developerName = "Mateo Morales",
            developerLocation = "Valparaíso, Chile",
            developerBio = "Audio DSP engineer and DIY indie-folk musician.",
            developerStory = "Tapebox captures the creative limitation of my battered 1994 four-track recorder—just four warm faders, a real varispeed slider, and physical spring reverb impulse responses sampled inside a tiled hallway.",
            category = AppCategory.AUDIO,
            version = "1.6.3",
            apkSizeMb = "11.6 MB",
            rating = 4.8,
            description = "Sketch guitar demos, vocal harmonies, and street ambiences with ultra-low-latency audio routing. Bounce lossless WAV stems straight to storage with tactile analog VU meters and zero automated mastering gimmicks.",
            isOpenSource = false,
            repoOrApkUrl = "https://tapebox.audio/apk/tapebox-1.6.3.apk",
            iconGlyph = AppIconGlyph.MUSIC,
            iconTileColor = TileEspresso,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.LIVE_RECORDED
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written C++ Oboe DSP & Kotlin UI",
                artProvenance = "Custom vector reel graphics drafted in Inkscape",
                audioProvenance = "Real spring-tank & room impulse responses recorded in Valparaíso",
                auditorName = "Jonas Meyer",
                lastAuditedDate = "2026-11-05",
                checksumPrefix = "sha256:d312…7e4c",
                auditNote = "DSP kernels manually verified; pure biquad saturation math."
            ),
            screenshots = listOf(
                ScreenshotPreview("4-Track Deck", "Warm analog faders & meters", ScreenshotStyle.WAVEFORM, Parchment, TileEspresso),
                ScreenshotPreview("Reverb Room", "Real sampled impulses", ScreenshotStyle.MINIMAL_GRID, OchreTint, TileOchre)
            ),
            reviews = listOf(
                AppReview(author = "Eleanor G.", rating = 5, comment = "Wrote half my EP on the bus with this app. Warmest saturation ever.", relativeDate = "2 days ago"),
                AppReview(author = "Ivo N.", rating = 5, comment = "No cloud upsells, just solid rock-steady four-track recording.", relativeDate = "2 weeks ago")
            )
        ),
        PureApp(
            id = "hearthlog",
            name = "Hearthlog",
            tagline = "Private recipe box & kitchen timer built for messy floury hands",
            developerName = "Claire Dupont",
            developerLocation = "Lyon, France",
            developerBio = "Pastry enthusiast and mobile developer making heirloom digital tools.",
            developerStory = "Hearthlog began as a way to keep my grandmother's handwritten index cards readable while baking sourdough. Keep the screen awake, scale gram ratios cleanly, and run stacked oven timers in one tap.",
            category = AppCategory.PRODUCTIVITY,
            version = "1.9.2",
            apkSizeMb = "6.2 MB",
            rating = 4.8,
            description = "Save family recipes with crisp baker's percentage scaling, ingredient checklists, and multi-stage proofing timers. Zero video ads, zero life-story fluff, and full Markdown backup exports.",
            isOpenSource = true,
            repoOrApkUrl = "https://codeberg.org/claire/hearthlog",
            iconGlyph = AppIconGlyph.BOOK,
            iconTileColor = TileOchre,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin; full open history",
                artProvenance = "Hand-inked botanical spice dividers",
                audioProvenance = "Recorded brass kitchen bell timer chime",
                auditorName = "Clara Benítez",
                lastAuditedDate = "2026-10-12",
                checksumPrefix = "sha256:6b89…a103",
                auditNote = "Audio chime waveform inspected; clean recording from kitchen bell."
            ),
            screenshots = listOf(
                ScreenshotPreview("Recipe Card", "Large step-by-step ink", ScreenshotStyle.JOURNAL, OchreTint, TileOchre),
                ScreenshotPreview("Proof Timers", "Stacked bake countdowns", ScreenshotStyle.TIMELINE, WarmCream, TileForest)
            ),
            reviews = listOf(
                AppReview(author = "Marco V.", rating = 5, comment = "Scaling sourdough loaves in grams is effortless.", relativeDate = "1 week ago")
            )
        ),
        PureApp(
            id = "tilebird",
            name = "Tilebird",
            tagline = "Relaxing birdwatching word & pattern puzzle with watercolor cards",
            developerName = "Priya Nair",
            developerLocation = "Kochi, India",
            developerBio = "Ornithology hobbyist and tabletop designer building calm single-player games.",
            developerStory = "I painted 45 regional birds with real watercolors and scanned them at 600 DPI before writing a single line of gameplay code. Each daily puzzle teaches one real field mark.",
            category = AppCategory.GAMES,
            version = "1.3.0",
            apkSizeMb = "34.5 MB",
            rating = 4.9,
            description = "Arrange hand-painted migration cards by habitat, feather pattern, and song cadence to complete tranquil regional decks. Play offline at your own pace with zero energy timers or ad banners.",
            isOpenSource = false,
            repoOrApkUrl = "https://tilebird.in/releases/tilebird-1.3.0.apk",
            iconGlyph = AppIconGlyph.LEAF,
            iconTileColor = TileForest,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.HAND_DRAWN,
                VerificationBadge.LIVE_RECORDED
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & custom Canvas renderer",
                artProvenance = "45 scanned physical watercolor bird paintings",
                audioProvenance = "CC-BY field bird calls recorded by local naturalists",
                auditorName = "Samir Patel",
                lastAuditedDate = "2026-11-14",
                checksumPrefix = "sha256:2f71…d880",
                auditNote = "Photos of original painted watercolor sheets archived with audit record."
            ),
            screenshots = listOf(
                ScreenshotPreview("Field Deck", "45 watercolor species cards", ScreenshotStyle.PIXEL_WORLD, SageMist, TileForest),
                ScreenshotPreview("Bird Log", "Habitat notes & field marks", ScreenshotStyle.JOURNAL, WarmCream, TileOchre)
            ),
            reviews = listOf(
                AppReview(author = "Tessa K.", rating = 5, comment = "You can literally see the watercolor brushstrokes on every card!", relativeDate = "3 days ago"),
                AppReview(author = "Arjun S.", rating = 5, comment = "A lovely morning coffee puzzle.", relativeDate = "10 days ago")
            )
        ),
        PureApp(
            id = "grainroom",
            name = "Grainroom",
            tagline = "Analog film darkroom photo editor with authentic emulsion curves",
            developerName = "Lukas Weber",
            developerLocation = "Graz, Austria",
            developerBio = "Black-and-white film photographer and C++ color scientist.",
            developerStory = "Rather than guessing filters with diffusion models, I densitometer-tested real film stocks in my basement darkroom and translated their true toe-and-shoulder curves into fast lookup tables.",
            category = AppCategory.ART_DESIGN,
            version = "2.0.5",
            apkSizeMb = "14.8 MB",
            rating = 4.7,
            description = "Develop RAW and JPEG photos using honest exposure, dodging, burning, split-toning, and calibrated analog film curves. Non-destructive local editing with crisp metadata export.",
            isOpenSource = true,
            repoOrApkUrl = "https://codeberg.org/lukas/grainroom",
            iconGlyph = AppIconGlyph.CAMERA,
            iconTileColor = TilePlum,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written C++ & Kotlin",
                artProvenance = "No generative art; pure mathematical film LUT tables",
                audioProvenance = "No bundled audio",
                auditorName = "Jonas Meyer",
                lastAuditedDate = "2026-10-25",
                checksumPrefix = "sha256:f19c…24a1",
                auditNote = "No generative fill or upscaling models bundled."
            ),
            screenshots = listOf(
                ScreenshotPreview("Curve Lab", "True film shoulder response", ScreenshotStyle.CANVAS_STUDIO, Parchment, TilePlum),
                ScreenshotPreview("Contact Sheet", "Clean archival album grid", ScreenshotStyle.MINIMAL_GRID, WarmCream, TileEspresso)
            ),
            reviews = listOf(
                AppReview(author = "Hannah O.", rating = 5, comment = "Finally a photo editor without creepy object-replacement buttons.", relativeDate = "1 week ago")
            )
        ),
        PureApp(
            id = "cadence",
            name = "Cadence Metronome",
            tagline = "Precision musician's metronome with real woodblock & rimshot samples",
            developerName = "Daniela Novak",
            developerLocation = "Brno, Czechia",
            developerBio = "Orchestral percussionist and embedded software engineer.",
            developerStory = "Sample-accurate timing matters more than flashy skins. I recorded my studio maple woodblock at 96 kHz and engineered a rock-solid AudioTrack scheduler with zero jitter.",
            category = AppCategory.AUDIO,
            version = "3.0.1",
            apkSizeMb = "4.9 MB",
            rating = 4.9,
            description = "Practice complex polyrhythms, odd meters, and gradual tempo ramps with visual pendulum feedback and crisp studio-recorded acoustic percussion samples.",
            isOpenSource = true,
            repoOrApkUrl = "https://git.sr.ht/~dnovak/cadence",
            iconGlyph = AppIconGlyph.TIMER,
            iconTileColor = TileForest,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.LIVE_RECORDED,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & native audio clock",
                artProvenance = "Minimal geometric pendulum drawn in Compose Canvas",
                audioProvenance = "Studio-recorded maple woodblock, claves, and cowbell",
                auditorName = "Clara Benítez",
                lastAuditedDate = "2026-11-08",
                checksumPrefix = "sha256:5e04…66b7",
                auditNote = "Audio samples verified against studio mic metadata."
            ),
            screenshots = listOf(
                ScreenshotPreview("Pendulum View", "High-contrast stage readout", ScreenshotStyle.WAVEFORM, SageMist, TileForest),
                ScreenshotPreview("Polyrhythm Grid", "Custom beat subdivisions", ScreenshotStyle.MINIMAL_GRID, Parchment, TileOchre)
            ),
            reviews = listOf(
                AppReview(author = "Gabriel T.", rating = 5, comment = "Rock solid at 3/4 against 5/4. My daily conservatory companion.", relativeDate = "4 days ago")
            )
        ),
        PureApp(
            id = "papertrail",
            name = "Papertrail Calendar",
            tagline = "Year-at-a-glance wall calendar inspired by mid-century print almanacs",
            developerName = "Elias & Co.",
            developerLocation = "Toronto, Canada",
            developerBio = "Independent design workshop crafting durable productivity tools.",
            developerStory = "Scrolling endless weekly grids makes time feel anxious. We designed Papertrail around a single calm year scroll so seasons, trips, and long-term projects stay legible.",
            category = AppCategory.PRODUCTIVITY,
            version = "1.4.0",
            apkSizeMb = "5.8 MB",
            rating = 4.6,
            description = "Syncs cleanly with local Android calendars and CalDAV servers. Features lunar phases, seasonal dividers, color-blocked multi-day spans, and printable PDF wall sheets.",
            isOpenSource = false,
            repoOrApkUrl = "https://eliasandco.ca/papertrail/latest.apk",
            iconGlyph = AppIconGlyph.CALENDAR,
            iconTileColor = TileSlateBlue,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & Jetpack Compose",
                artProvenance = "Typographic layout crafted manually; no raster AI images",
                audioProvenance = "Uses system notification tones only",
                auditorName = "Samir Patel",
                lastAuditedDate = "2026-10-03",
                checksumPrefix = "sha256:1c7a…402e",
                auditNote = "Clean CalDAV client with zero third-party analytics."
            ),
            screenshots = listOf(
                ScreenshotPreview("Year Scroll", "Calm big-picture planning", ScreenshotStyle.TIMELINE, WarmCream, TileSlateBlue),
                ScreenshotPreview("Season Notes", "Quarterly goals margin", ScreenshotStyle.JOURNAL, SageMist, TileForest)
            ),
            reviews = listOf(
                AppReview(author = "Sonia P.", rating = 5, comment = "Seeing the whole year at once completely changed how I plan sabbaticals.", relativeDate = "2 weeks ago")
            )
        ),
        PureApp(
            id = "shortwave",
            name = "Shortwave Index",
            tagline = "Curated indie community radio tuner with zero algorithmic playlists",
            developerName = "Benoît Laurent",
            developerLocation = "Nantes, France",
            developerBio = "Amateur radio operator and open-web archivist.",
            developerStory = "Every station in Shortwave Index is hosted by real humans—college DJs, jazz archivists, and maritime weather broadcasters. Spin the tactile brass dial and discover something unexpected.",
            category = AppCategory.AUDIO,
            version = "2.1.0",
            apkSizeMb = "8.3 MB",
            rating = 4.8,
            description = "Listen to over 180 community-run radio streams across continents with a sleep timer, favorites ledger, and zero recommendation feeds or ad insertion.",
            isOpenSource = true,
            repoOrApkUrl = "https://codeberg.org/benoit/shortwave-index",
            iconGlyph = AppIconGlyph.RADIO,
            iconTileColor = TileTerracotta,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & Media3 ExoPlayer",
                artProvenance = "Hand-tuned vector tuning dial and station pennants",
                audioProvenance = "Live human-hosted community radio streams only",
                auditorName = "Jonas Meyer",
                lastAuditedDate = "2026-11-16",
                checksumPrefix = "sha256:9a32…118f",
                auditNote = "Station directory curated manually by 6 volunteer listeners."
            ),
            screenshots = listOf(
                ScreenshotPreview("Brass Dial", "Smooth tactile frequency scan", ScreenshotStyle.WAVEFORM, OchreTint, TileTerracotta),
                ScreenshotPreview("Station Log", "Bookmark late-night broadcasts", ScreenshotStyle.TIMELINE, Parchment, TileEspresso)
            ),
            reviews = listOf(
                AppReview(author = "Callum R.", rating = 5, comment = "Discovered a wonderful late-night vinyl station from Osaka!", relativeDate = "5 days ago")
            )
        ),
        PureApp(
            id = "loomgrid",
            name = "LoomGrid",
            tagline = "Cross-stitch, weaving draft, and knitting chart maker for fiber artists",
            developerName = "Ingrid Solberg",
            developerLocation = "Trondheim, Norway",
            developerBio = "Hand-weaver and software architect preserving textile patterns.",
            developerStory = "I built LoomGrid for my neighborhood weaving guild so makers can chart warp threads, track row progress, and share printable PDF patterns without losing their place.",
            category = AppCategory.ART_DESIGN,
            version = "1.7.1",
            apkSizeMb = "9.4 MB",
            rating = 4.9,
            description = "Design crisp thread drafts with real yarn dye palettes, automatic row counters, symbol legends, and high-resolution print exports tailored for tablets and phones.",
            isOpenSource = true,
            repoOrApkUrl = "https://codeberg.org/ingrid/loomgrid",
            iconGlyph = AppIconGlyph.GRID,
            iconTileColor = TileOlive,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.NO_GEN_AI_ASSETS,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & Compose",
                artProvenance = "Handmade stitch legend glyphs",
                audioProvenance = "No bundled audio",
                auditorName = "Clara Benítez",
                lastAuditedDate = "2026-10-31",
                checksumPrefix = "sha256:0e55…c312",
                auditNote = "Open-source GPLv3 repo reviewed; zero external AI APIs."
            ),
            screenshots = listOf(
                ScreenshotPreview("Draft Editor", "Tap-to-weave symbol grid", ScreenshotStyle.MINIMAL_GRID, WarmCream, TileOlive),
                ScreenshotPreview("Dye Palette", "Natural yarn hex swatches", ScreenshotStyle.CANVAS_STUDIO, SageMist, TileForest)
            ),
            reviews = listOf(
                AppReview(author = "Martha E.", rating = 5, comment = "Replaced three clunky spreadsheets in my knitting bag.", relativeDate = "1 week ago")
            )
        ),
        PureApp(
            id = "compassrose",
            name = "Compass Rose",
            tagline = "Offline GPX trail companion with topographic contour clarity",
            developerName = "Rafael Silva",
            developerLocation = "Coimbra, Portugal",
            developerBio = "Mountain trail volunteer and open-mapping contributor.",
            developerStory = "Cell service vanishes fast in the Serra da Estrela. Compass Rose reads open offline map packs, tracks your hike elevation cleanly, and draws a crisp magnetic needle modeled on vintage brass compasses.",
            category = AppCategory.UTILITIES,
            version = "2.5.0",
            apkSizeMb = "15.1 MB",
            rating = 4.8,
            description = "Navigate backcountry hikes with battery-sipping GPS logging, elevation profiles, waypoint field notes, and clean GPX import/export. Powered solely by OpenStreetMap community data.",
            isOpenSource = true,
            repoOrApkUrl = "https://git.sr.ht/~rsilva/compass-rose",
            iconGlyph = AppIconGlyph.COMPASS,
            iconTileColor = TileMoss,
            badges = listOf(
                VerificationBadge.HUMAN_CODE,
                VerificationBadge.HAND_DRAWN,
                VerificationBadge.OPEN_SOURCE
            ),
            audit = AiVerificationAudit(
                codeProvenance = "100% human-written Kotlin & MapLibre bindings",
                artProvenance = "Hand-drafted rose dial & contour map style",
                audioProvenance = "No bundled audio",
                auditorName = "Jonas Meyer",
                lastAuditedDate = "2026-11-09",
                checksumPrefix = "sha256:41fb…90da",
                auditNote = "Offline-first storage verified; zero telemetry beacons."
            ),
            screenshots = listOf(
                ScreenshotPreview("Trail Compass", "True & magnetic bearing", ScreenshotStyle.WEATHER_CARD, SageMist, TileMoss),
                ScreenshotPreview("Elevation Log", "Clean climb profile", ScreenshotStyle.TIMELINE, Parchment, TileForest)
            ),
            reviews = listOf(
                AppReview(author = "Niko B.", rating = 5, comment = "Used on a 4-day ridge traverse with amazing battery life.", relativeDate = "6 days ago")
            )
        )
    )
}
