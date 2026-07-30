package meteor.addon.automacing.modules;

import meteor.addon.automacing.AutomacingAddon;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AutoChestplateSwap extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    // Настройка высоты (расстояние по вертикали)
    private final Setting<Double> triggerHeight = sgGeneral.add(new DoubleSetting.Builder()
            .name("высота-смены")
            .description("Высота над игроком, при которой элитра сменится на нагрудник.")
            .defaultValue(5.0)
            .min(1.0)
            .sliderMax(30.0)
            .build()
    );

    // Настройка ширины (радиус по горизонтали от 5 до 15 блоков)
    private final Setting<Double> triggerRadius = sgGeneral.add(new DoubleSetting.Builder()
            .name("радиус-ширина")
            .description("Максимальное горизонтальное расстояние (ширина) до цели.")
            .defaultValue(10.0)
            .min(5.0)
            .max(15.0)
            .sliderMin(5.0)
            .sliderMax(15.0)
            .build()
    );

    public AutoChestplateSwap() {
        super(AutomacingAddon.CATEGORY, "AutoChestSwap", "Автоматически меняет элитру на нагрудник при пикировании на врага.");
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        // Защита от проверок в главном меню
        if (mc.player == null || mc.world == null) return;

        // Проверяем, летит ли игрок на элитрах в данный момент
        if (!mc.player.isFallFlying()) return;

        // Проверяем, надета ли элитра в слоте тела
        ItemStack chestSlotItem = mc.player.getEquippedStack(EquipmentSlot.CHEST); 
        if (chestSlotItem.getItem() != Items.ELYTRA) return;

        // Поиск игроков в мире
        for (PlayerEntity player : mc.world.getPlayers()) {
            // Игнорируем себя, мертвых игроков и наблюдателей (карантин ошибок)
            if (player == mc.player || player.isDead() || player.isSpectator()) continue;

            // Расчет горизонтальной дистанции (X и Z)
            double deltaX = mc.player.getX() - player.getX();
            double deltaZ = mc.player.getZ() - player.getZ();
            double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

            // Расчет вертикальной дистанции (мы должны быть выше цели)
            double verticalDistance = mc.player.getY() - player.getY();

            // Проверка попадания в заданные в настройках радиусы
            if (horizontalDistance <= triggerRadius.get() && verticalDistance > 0 && verticalDistance <= triggerHeight.get()) {
                swapElytraToChestplate();
                break;
            }
        }
    }

    private void swapElytraToChestplate() {
        // Поиск любого нагрудника в инвентаре с помощью встроенного поисковика Meteor
        int chestplateSlot = InvUtils.find(itemStack -> 
            itemStack.getItem() instanceof ArmorItem && 
            ((ArmorItem) itemStack.getItem()).getSlotType() == EquipmentSlot.CHEST
        ).slot();

        // Если нагрудник найден, производим стабильный обмен слотов
        if (chestplateSlot != -1) {
            // Используем стандартный метод swap, который корректно поддерживается мобильными лаунчерами
            InvUtils.swap(chestplateSlot, false);
            info("Элитра успешно заменена на нагрудник!");
        }
    }
}
