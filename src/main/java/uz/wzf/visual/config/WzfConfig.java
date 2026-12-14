package uz.wzf.visual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class WzfConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("wzf_visual.json");

    public String modTitle = "WZF VISUAL";
    public boolean customTitleScreen = true;
    public boolean winterSnowParticles = true;
    public int snowDensity = 90;
    public String winterGuiTheme = "frost_aurora";

    // Kosmetika (2-rasmdagi toj, olovli qanot, arvoh pet + qishki to'plam)
    public String hat = "crown"; // crown | santa | none
    public String wings = "fire_dragon"; // fire_dragon | frost_wings | none
    public String pet = "ghost"; // ghost | snow_wolf | none
    public float wingFlapSpeed = 1f;
    public float wingScale = 1.05f;

    // Qishki HUD (2-rasm + CPS & Keystrokes)
    public boolean showTopInfoBar = true;
    public boolean showArmorHud = true;
    public boolean showPotionsHud = true;
    public boolean showGlassHotbar = true;
    public boolean showCoords = true;
    public boolean showCpsHud = true;
    public boolean showKeystrokesHud = true;

    // FPS Boost
    public boolean fpsBoostEnabled = true;
    public boolean limitParticles = true;
    public boolean disableEntityShadows = true;
    public boolean fastWeatherAndFog = true;
    public int entityDistancePercent = 75;

    private static WzfConfig INSTANCE = new WzfConfig();

    public static WzfConfig get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                WzfConfig loaded = GSON.fromJson(Files.readString(FILE), WzfConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } else {
                save();
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (Exception ignored) {
        }
    }
}
