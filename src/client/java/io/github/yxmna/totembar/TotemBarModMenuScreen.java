package io.github.yxmna.totembar;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

class TotemBarModMenuScreen {

    static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Totem Bar Settings"));

        ConfigCategory category = builder.getOrCreateCategory(Component.literal("Settings"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        // Enabled toggle
        category.addEntry(entryBuilder.startBooleanToggle(Component.literal("Enabled"), TotemBarConfig.enabled)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Enable or disable the totem bar rendering entirely."))
                .setSaveConsumer(value -> TotemBarConfig.enabled = value)
                .build());

        // Display mode
        category.addEntry(entryBuilder.startEnumSelector(
                        Component.literal("Display Mode"),
                        TotemBarConfig.RenderMode.class,
                        TotemBarConfig.renderMode)
                .setDefaultValue(TotemBarConfig.RenderMode.COMBINED)
                .setEnumNameProvider(mode -> switch (mode) {
                    case TotemBarConfig.RenderMode.COMBINED -> Component.literal("Full");
                    case TotemBarConfig.RenderMode.INVENTORY_ONLY -> Component.literal("In stock only");
                    default -> Component.literal("");
                })
                .setTooltip(
                        Component.literal("Choose how the totems are displayed:"),
                        Component.literal("- Full: hand totems use full icons,"),
                        Component.literal("  inventory totems use empty icons."),
                        Component.literal("- In stock only: only inventory totems are shown as full icons."),
                        Component.literal("  hand totems are ignored.")
                )
                .setSaveConsumer(value -> TotemBarConfig.renderMode = value)
                .build());

        // Y Offset
        category.addEntry(entryBuilder.startIntField(Component.literal("Vertical Offset (Y)"), TotemBarConfig.yOffset)
                .setDefaultValue(0)
                .setTooltip(Component.literal("Adjust the vertical position of the totem bar."),
                        Component.literal("Positive values move it upward, negative downward."))
                .setSaveConsumer(value -> TotemBarConfig.yOffset = value)
                .build());

        builder.setSavingRunnable(TotemBarConfig::save);
        return builder.build();
    }
}
