package meteor.addon.automacing;

import meteor.addon.automacing.modules.AutoChestplateSwap;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutomacingAddon extends MeteorAddon {
    public static final Logger LOG = LoggerFactory.getLogger("Automacing");
    
    // Создаем уникальную вкладку "Automacing" с иконкой незеритового нагрудника
    public static final Category CATEGORY = new Category("Automacing", Items.NETHERITE_CHESTPLATE.getDefaultStack());

    @Override
    public void onInitialize() {
        LOG.info("Аддон Automacing успешно инициализирован для 1.21.1!");

        // Безопасная регистрация модуля в общую систему Meteor
        Modules.get().add(new AutoChestplateSwap());
    }

    @Override
    public String getPackage() {
        return "meteor.addon.automacing";
    }
}
