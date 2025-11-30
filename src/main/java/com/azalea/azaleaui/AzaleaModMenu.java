package com.azalea.azaleaui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

public class AzaleaModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            // 1. 获取当前配置实例
            AzaleaConfig current = AzaleaConfig.INSTANCE;

            // 2. 构建配置界面
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.of("AzaleaUI 设置"));

            ConfigEntryBuilder entryBuilder = builder.entryBuilder();
            ConfigCategory general = builder.getOrCreateCategory(Text.of("常规设置"));

            // --- 🎨 外观设置 ---

            // 背景颜色选择器
            general.addEntry(entryBuilder.startColorField(Text.of("背景颜色"), current.backgroundColor)
                    .setDefaultValue(0x050805)
                    .setTooltip(Text.of("灵动岛的背景底色"))
                    .setSaveConsumer(newValue -> current.backgroundColor = newValue)
                    .build());

            // 透明度滑块 (0% - 100%)
            general.addEntry(entryBuilder.startIntSlider(Text.of("背景不透明度 (%)"), (int)(current.backgroundOpacity * 100), 0, 100)
                    .setDefaultValue(30) // 默认 30%
                    .setSaveConsumer(newValue -> current.backgroundOpacity = newValue / 100f) // 保存时除以100转回小数
                    .build());

            // 高亮颜色 (数量颜色)
            general.addEntry(entryBuilder.startColorField(Text.of("高亮颜色 (数量)"), current.accentColor)
                    .setDefaultValue(0xFF77A9)
                    .setSaveConsumer(newValue -> current.accentColor = newValue)
                    .build());

            // 描边颜色
            general.addEntry(entryBuilder.startColorField(Text.of("描边颜色"), current.borderColor)
                    .setDefaultValue(0xEA67A3)
                    .setSaveConsumer(newValue -> current.borderColor = newValue)
                    .build());

            // --- 📍 布局设置 ---

            // 位置选择器 (下拉菜单或按钮循环)
            general.addEntry(entryBuilder.startEnumSelector(Text.of("UI 位置"), IslandHud.Position.class, current.position)
                    .setDefaultValue(IslandHud.Position.BOTTOM_LEFT)
                    .setEnumNameProvider(pos -> Text.of(pos.name())) // 显示枚举名字
                    .setSaveConsumer(newValue -> current.position = newValue)
                    .build());

            // 是否显示杜鹃花装饰
            general.addEntry(entryBuilder.startBooleanToggle(Text.of("显示杜鹃花装饰"), current.showDecorations)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> current.showDecorations = newValue)
                    .build());

            // 3. 保存逻辑
            builder.setSavingRunnable(() -> {
                AzaleaConfig.INSTANCE.save();
            });

            return builder.build();
        };
    }
}