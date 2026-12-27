package dev.hyperopt.client;

import dev.hyperopt.*;
import me.shedaniel.clothconfig2.api.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

/** Built by reflection so every config field is editable without a second list to maintain. */
final class ConfigScreen {
    static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create().setParentScreen(parent)
            .setTitle(Text.literal("HyperOpt")).setSavingRunnable(ConfigManager::save);
        ConfigEntryBuilder eb = builder.entryBuilder();
        ConfigManager.Root root = ConfigManager.get();
        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
        general.addEntry(eb.startEnumSelector(Text.literal("preset"), Preset.class, root.preset)
            .setDefaultValue(Preset.NORMAL).setSaveConsumer(p -> root.preset = p).build());
        addFields(general, eb, root, new ConfigManager.Root());
        for (Preset p : Preset.values()) {
            addFields(builder.getOrCreateCategory(Text.literal(p.name())), eb, root.profiles.get(p), p.defaults());
        }
        return builder.build();
    }

    @SuppressWarnings("unchecked")
    private static void addFields(ConfigCategory cat, ConfigEntryBuilder eb, Object target, Object defaults) {
        for (Field f : target.getClass().getFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                Object value = f.get(target), def = f.get(defaults);
                Text name = Text.literal(f.getName());
                if (value instanceof Boolean b) cat.addEntry(eb.startBooleanToggle(name, b)
                    .setDefaultValue((boolean) (Boolean) def).setSaveConsumer(v -> set(f, target, v)).build());
                else if (value instanceof Integer i) cat.addEntry(eb.startIntField(name, i)
                    .setDefaultValue((int) (Integer) def).setMin(0).setSaveConsumer(v -> set(f, target, v)).build());
                else if (value instanceof List<?>) cat.addEntry(eb.startStrList(name, (List<String>) value)
                    .setDefaultValue((List<String>) def).setSaveConsumer(v -> set(f, target, v)).build());
            } catch (IllegalAccessException e) { HyperOpt.LOG.error("Config field {}", f.getName(), e); }
        }
    }

    private static void set(Field f, Object target, Object value) {
        try { f.set(target, value); } catch (IllegalAccessException e) { HyperOpt.LOG.error("Config field {}", f.getName(), e); }
    }
}
