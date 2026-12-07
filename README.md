<p align="center">
  <img src="src/main/resources/assets/dapiculib/icon.png" width="160" alt="DaPiCuLib icon">
</p>

<h1 align="center">DaPiCuLib</h1>

<p align="center">
  <b>Liquid-glass config library and UI toolkit for Fabric mods</b><br>
  Minecraft 26.2 · 26.3 · Fabric · Java 25
</p>

<p align="center">
  <a href="#english">English</a> · <a href="#deutsch">Deutsch</a>
</p>

---

<a name="english"></a>

## 🇬🇧 English

DaPiCuLib is the shared library behind DaPiCu's Fabric mods (AutoSlot+, SchematicHub and more).
It gives every mod the same modern **liquid-glass settings panel**. A mod only describes its options
in a few lines of Java, and the library draws the UI, saves the config and adds the Mod Menu entry.

### Features

- **Liquid-glass rendering**: real refraction, blur, chromatic fringing, glare and shadows,
  rendered in a single shader pass for every glass surface on screen
- **Customizable glass**: presets (Clear, Frosted, Light, Dark …) and around 30 fine-tuning
  parameters per UI area (background, side panels, tab bar, popovers, controls, notifications)
- **Smooth animations**: liquid morphing between shapes, press feedback, glide scrolling
- **Sharp text**: MSDF font rendering with the Inter typeface, including German umlauts
- **Config API**: toggles, sliders, enums, strings, lists, colors, keybinds, inventories, textures,
  pages, page lists, previews, buttons and more
- **Automatic saving** to JSON in the config folder
- **Mod Menu integration**: every mod that uses the library opens its page in the panel
- **HUD editor and toast notifications**
- **Works alongside WalksyLib**: both libraries can be installed at the same time

### Installation (players)

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.2 or 26.3
2. Put **Fabric API** and the matching **DaPiCuLib** jar into your `mods` folder
3. Optional: **Mod Menu** to open the panel from the mod list

### Usage (developers)

**1. Build and publish the library locally**

```bat
gradlew build
gradlew publishToMavenLocal
```

**2. `build.gradle` of your mod**

```groovy
repositories {
    mavenLocal()
}

// Minecraft 26.x references Mojang-patched LWJGL builds that are not on public Maven.
configurations.configureEach {
    resolutionStrategy.eachDependency { details ->
        def version = details.requested.version
        if (details.requested.group == 'org.lwjgl' && version != null && version.contains('-mojang-')) {
            details.useVersion(version.substring(0, version.indexOf('-mojang-')))
        }
    }
}

dependencies {
    implementation("net.dapicu:dapiculib-26.2:1.0.0+26.2") { transitive = false }
}
```

**3. `fabric.mod.json`**

```json
"entrypoints": {
  "dapiculib": ["com.example.mymod.MyModConfig"]
},
"depends": {
  "dapiculib": ">=1.0.0"
}
```

**4. Config class**

```java
public class MyModConfig implements DaPiCuLibApi {
    public static boolean enabled = true;
    public static int delay = 2;

    @Override
    public Config define() {
        return Config.builder()
            .path(PathUtils.ofConfigDir("mymod.json"))
            .category(Category.builder("General")
                .group(OptionGroup.builder("Main")
                    .option(Options.ofBoolean("Enabled", () -> enabled, true, v -> enabled = v)
                        .description("Turns the mod on or off")
                        .build())
                    .option(Options.ofNumber("Delay", () -> delay, 2, v -> delay = v)
                        .range(0, 20, 1)
                        .build())
                    .build())
                .build())
            .build();
    }
}
```

**5. Open the panel from a key binding**

```java
minecraft.gui.setScreen(DaPiCuLibScreens.forMod(null, "mymod"));
```

### Building

```bat
gradlew build
```

The jars are written to `versions/26.2/build/libs/` and `versions/26.3/build/libs/`.
To build a single version, use `gradlew build -Pdapiculib.versions=26.2`.

### Credits

- **[WalksyLib](https://github.com/Walksy/WalksyLib)** by Walksy (MIT), the original code this library is based on
- **[ReGlass](https://github.com/RedxAx/ReGlass)** by RedxAx (MIT), the foundation of the liquid-glass rendering
- **[Minecraft Render Enhancer 2D](https://github.com/sxmurxy0/Minecraft-Render-Enhancer-2D-1.21)** by sxmurxy0 (MIT), the foundation of the MSDF text rendering
- **[Inter](https://rsms.me/inter/)** by Rasmus Andersson (SIL Open Font License 1.1)

### License

MIT, see [LICENSE](LICENSE). The bundled Inter font is licensed under the SIL OFL 1.1.

---

<a name="deutsch"></a>

## 🇩🇪 Deutsch

DaPiCuLib ist die gemeinsame Bibliothek hinter DaPiCus Fabric-Mods (AutoSlot+, SchematicHub und weitere).
Sie gibt jeder Mod dasselbe moderne **Liquid-Glass-Einstellungsmenü**. Eine Mod beschreibt ihre
Optionen in wenigen Zeilen Java, und die Bibliothek zeichnet das Menü, speichert die Config und
fügt den Eintrag in Mod Menu hinzu.

### Funktionen

- **Liquid-Glass-Rendering**: echte Lichtbrechung, Blur, Farbsäume, Glanzlichter und Schatten,
  für alle Glasflächen auf dem Bildschirm in einem einzigen Shader-Durchlauf
- **Anpassbares Glas**: Presets (Clear, Frosted, Light, Dark …) und rund 30 Feineinstellungen
  pro UI-Bereich (Hintergrund, Seitenleisten, Tab-Leiste, Popups, Bedienelemente, Benachrichtigungen)
- **Flüssige Animationen**: Formen verschmelzen ineinander, Drück-Feedback, weiches Scrollen
- **Scharfer Text**: MSDF-Schriftrendering mit der Schrift Inter, inklusive deutscher Umlaute
- **Config-API**: Schalter, Slider, Enums, Texte, Listen, Farben, Tastenbelegungen, Inventare,
  Texturen, Seiten, Seitenlisten, Vorschauen, Buttons und mehr
- **Automatisches Speichern** als JSON im Config-Ordner
- **Mod-Menu-Anbindung**: Jede Mod, die die Bibliothek nutzt, öffnet ihre Seite im Menü
- **HUD-Editor und Toast-Benachrichtigungen**
- **Läuft parallel zu WalksyLib**: Beide Bibliotheken können gleichzeitig installiert sein

### Installation (Spieler)

1. [Fabric Loader](https://fabricmc.net/use/) für Minecraft 26.2 oder 26.3 installieren
2. **Fabric API** und die passende **DaPiCuLib**-JAR in den `mods`-Ordner legen
3. Optional: **Mod Menu**, um das Menü aus der Mod-Liste zu öffnen

### Nutzung (Entwickler)

**1. Bibliothek bauen und lokal veröffentlichen**

```bat
gradlew build
gradlew publishToMavenLocal
```

**2. `build.gradle` deiner Mod**

```groovy
repositories {
    mavenLocal()
}

// Minecraft 26.x verweist auf von Mojang angepasste LWJGL-Builds, die es auf keinem öffentlichen Maven gibt.
configurations.configureEach {
    resolutionStrategy.eachDependency { details ->
        def version = details.requested.version
        if (details.requested.group == 'org.lwjgl' && version != null && version.contains('-mojang-')) {
            details.useVersion(version.substring(0, version.indexOf('-mojang-')))
        }
    }
}

dependencies {
    implementation("net.dapicu:dapiculib-26.2:1.0.0+26.2") { transitive = false }
}
```

**3. `fabric.mod.json`**

```json
"entrypoints": {
  "dapiculib": ["com.example.mymod.MyModConfig"]
},
"depends": {
  "dapiculib": ">=1.0.0"
}
```

**4. Config-Klasse**

Siehe Beispiel im englischen Teil oben. Der Code ist identisch.

**5. Menü per Taste öffnen**

```java
minecraft.gui.setScreen(DaPiCuLibScreens.forMod(null, "mymod"));
```

### Bauen

```bat
gradlew build
```

Die JARs landen in `versions/26.2/build/libs/` und `versions/26.3/build/libs/`.
Nur eine Version bauen: `gradlew build -Pdapiculib.versions=26.2`

### Credits

- **[WalksyLib](https://github.com/Walksy/WalksyLib)** von Walksy (MIT), der Original-Code, auf dem diese Bibliothek basiert
- **[ReGlass](https://github.com/RedxAx/ReGlass)** von RedxAx (MIT), Grundlage des Liquid-Glass-Renderings
- **[Minecraft Render Enhancer 2D](https://github.com/sxmurxy0/Minecraft-Render-Enhancer-2D-1.21)** von sxmurxy0 (MIT), Grundlage des MSDF-Textrenderings
- **[Inter](https://rsms.me/inter/)** von Rasmus Andersson (SIL Open Font License 1.1)

### Lizenz

MIT, siehe [LICENSE](LICENSE). Die enthaltene Schrift Inter steht unter der SIL OFL 1.1.
