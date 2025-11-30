package com.azalea.azaleaui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class AzaleaConfig {
    public static AzaleaConfig INSTANCE = new AzaleaConfig();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("azaleaui.json").toFile();

    // --- 🎨 可配置项 ---

    // 背景颜色 (默认: 深苔藓绿)
    public int backgroundColor = 0x050805;

    // 背景透明度 (默认: 30%)
    public float backgroundOpacity = 0.3f;

    // 高亮颜色 (默认: 杜鹃花粉)
    public int accentColor = 0xFF77A9;

    // 描边颜色 (默认: 淡粉色)
    public int borderColor = 0xEA67A3;

    // 是否显示装饰 (花朵/叶子)
    public boolean showDecorations = true;

    // 📍 UI 位置 (新增!)
    public IslandHud.Position position = IslandHud.Position.BOTTOM_LEFT;

    // --- 加载与保存 ---

    public void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                INSTANCE = new Gson().fromJson(reader, AzaleaConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Helper Methods
    public int getFinalBackgroundColor() {
        int alpha = (int)(backgroundOpacity * 255);
        return (alpha << 24) | (backgroundColor & 0x00FFFFFF);
    }

    public int getFinalBorderColor() {
        return (0x40 << 24) | (borderColor & 0x00FFFFFF);
    }

    public int getFinalAccentColor() {
        return 0xFF000000 | (accentColor & 0x00FFFFFF);
    }
}