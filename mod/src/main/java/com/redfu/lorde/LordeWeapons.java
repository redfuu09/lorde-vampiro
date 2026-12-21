package com.redfu.lorde;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/**
 * Armas de Sangue aprovadas (pixel art v006 + fluido v001): itens reais
 * na mão, conjurados pela rodinha do X / comando, sem durabilidade.
 * Números de dano/custo são primeira versão pra teste do Davi.
 */
public final class LordeWeapons {
    private LordeWeapons() {}

    /**
     * fabric.4 (crash do Davi ao atacar, 2026-12-21): forca o <clinit>
     * (registro dos itens) durante o onInitialize. Sem isto a classe so
     * carregava no primeiro ataque/conjuracao, com o registro ja
     * congelado -> "This registry can't create intrusive holders".
     */
    public static void init() {}

    public static final Item BLOOD_SWORD = register("blood_sword",
            new Item(props("blood_sword").attributes(attrs("blood_sword", 8.0, -2.4))));
    public static final Item BLOOD_PAXEL = register("blood_paxel",
            new Item(props("blood_paxel").attributes(attrs("blood_paxel", 7.0, -3.0))
                    .delayedComponent(DataComponents.TOOL, provider -> new Tool(List.of(
                            Tool.Rule.deniesDrops(provider.getOrThrow(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)),
                            Tool.Rule.minesAndDrops(provider.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), 9.0f),
                            Tool.Rule.minesAndDrops(provider.getOrThrow(BlockTags.MINEABLE_WITH_AXE), 9.0f),
                            Tool.Rule.minesAndDrops(provider.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), 9.0f),
                            Tool.Rule.minesAndDrops(provider.getOrThrow(BlockTags.MINEABLE_WITH_HOE), 9.0f)),
                            1.0f, 0, true))));
    public static final Item BLOOD_MACE = register("blood_mace",
            new MaceItem(props("blood_mace")
                    .attributes(MaceItem.createAttributes())
                    .component(DataComponents.TOOL, MaceItem.createToolProperties())));
    public static final Item BLOOD_BOW = register("blood_bow", new BloodBow(props("blood_bow")));

    public static final Map<String, Item> BY_NAME = Map.of(
            "espada", BLOOD_SWORD, "paxel", BLOOD_PAXEL,
            "maca", BLOOD_MACE, "arco", BLOOD_BOW);
    public static final Map<Item, String> NAME = Map.of(
            BLOOD_SWORD, "Espada de Sangue", BLOOD_PAXEL, "Paxel de Sangue",
            BLOOD_MACE, "Maça de Sangue", BLOOD_BOW, "Arco de Sangue");

    private static ResourceKey<Item> key(String path) {
        return ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, path));
    }

    private static Item.Properties props(String path) {
        return new Item.Properties().setId(key(path)).stacksTo(1)
                .rarity(Rarity.EPIC).fireResistant();
    }

    private static Item register(String path, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, key(path), item);
    }

    private static ItemAttributeModifiers attrs(String id, double damage, double speed) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, id + "_damage"),
                                damage, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Identifier.fromNamespaceAndPath(LordeMod.MOD_ID, id + "_speed"),
                                speed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public static boolean isBloodWeapon(ItemStack stack) {
        return !stack.isEmpty() && NAME.containsKey(stack.getItem());
    }

    /** Remove cópias conjuradas do inventário (troca de arma / guardar). */
    public static void removeAll(ServerPlayer p) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (isBloodWeapon(inv.getItem(i))) inv.setItem(i, ItemStack.EMPTY);
    }

    /** Arco de sangue: flecha de sangue infinita, sem consumir flecha. */
    static final class BloodBow extends BowItem {
        BloodBow(Properties properties) { super(properties); }
        @Override public boolean canFitInsideContainerItems() { return false; }
        @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        @Override public boolean releaseUsing(ItemStack stack, Level level,
                                              LivingEntity entity, int timeLeft) {
            if (!(entity instanceof Player player)) return false;
            int draw = getUseDuration(stack, entity) - timeLeft;
            float power = getPowerForTime(draw);
            if (power < 0.1f) return false;
            if (!level.isClientSide()) {
                Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), stack);
                arrow.shootFromRotation(player, player.getXRot(), player.getYRot(),
                        0.0f, power * 3.0f, 1.0f);
                if (power == 1.0f) arrow.setCritArrow(true);
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                level.addFreshEntity(arrow);
            }
            return true;
        }
    }
}
