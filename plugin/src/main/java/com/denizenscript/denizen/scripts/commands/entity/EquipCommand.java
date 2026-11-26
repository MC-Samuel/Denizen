package com.denizenscript.denizen.scripts.commands.entity;

import com.denizenscript.denizen.nms.NMSHandler;
import com.denizenscript.denizen.nms.NMSVersion;
import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.objects.ItemTag;
import com.denizenscript.denizen.objects.NPCTag;
import com.denizenscript.denizen.utilities.BukkitImplDeprecations;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.trait.HorseModifiers;
import org.bukkit.Material;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Steerable;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.HorseInventory;

import java.util.List;

public class EquipCommand extends AbstractCommand {

    public EquipCommand() {
        setName("equip");
        setSyntax("equip (<entity>|...) (hand:<item>) (offhand:<item>) (head:<item>) (chest:<item>) (legs:<item>) (boots:<item>) (saddle:<item>) (body:<item>)");
        setRequiredArguments(1, 9);
        isProcedural = false;
        addRemappedPrefixes("head", "helmet");
        addRemappedPrefixes("chest", "chestplate");
        addRemappedPrefixes("legs", "leggings");
        addRemappedPrefixes("boots", "feet");
        addRemappedPrefixes("horse_armor", "horse_armour");
        autoCompile();
    }

    // <--[command]
    // @Name Equip
    // @Syntax equip (<entity>|...) (hand:<item>) (offhand:<item>) (head:<item>) (chest:<item>) (legs:<item>) (boots:<item>) (saddle:<item>) (body:<item>)
    // @Required 1
    // @Maximum 9
    // @Short Equips items and armor on a list of entities.
    // @Group entity
    //
    // @Description
    // This command equips an item or armor to an entity or list of entities to the specified slot(s).
    // Set the item to 'air' to unequip any slot.
    //
    // @Tags
    // <EntityTag.equipment>
    // <InventoryTag.equipment>
    //
    // @Usage
    // Use to equip a stone block on the player's head.
    // - equip <player> head:stone
    //
    // @Usage
    // Use to equip an iron helmet on two defined players.
    // - equip <[player]>|<[someplayer]> head:iron_helmet
    //
    // @Usage
    // Use to unequip all armor off the player.
    // - equip <player> head:air chest:air legs:air boots:air
    //
    // @Usage
    // Use to equip a saddle on the horse the player is riding.
    // - equip <player.vehicle> saddle:saddle
    //
    // @Usage
    // Use to equip a saddle on all nearby pigs.
    // - equip <player.location.find_entities[pig].within[10]> saddle:saddle
    //
    // @Usage
    // Use to equip a horse with iron horse armor.
    // - equip <[horse]> body:iron_horse_armor
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("entities") @ArgLinear @ArgDefaultNull @ArgSubType(EntityTag.class) List<EntityTag> entities,
                                   @ArgName("hand") @ArgPrefixed @ArgDefaultNull ItemTag hand,
                                   @ArgName("offhand") @ArgPrefixed @ArgDefaultNull ItemTag offhand,
                                   @ArgName("head") @ArgPrefixed @ArgDefaultNull ItemTag head,
                                   @ArgName("chest") @ArgPrefixed @ArgDefaultNull ItemTag chest,
                                   @ArgName("legs") @ArgPrefixed @ArgDefaultNull ItemTag legs,
                                   @ArgName("boots") @ArgPrefixed @ArgDefaultNull ItemTag boots,
                                   @ArgName("horse_armor") @ArgPrefixed @ArgDefaultNull ItemTag horse_armor,
                                   @ArgName("saddle") @ArgPrefixed @ArgDefaultNull ItemTag saddle,
                                   @ArgName("body") @ArgPrefixed @ArgDefaultNull ItemTag body,
                                   @ArgName("player") boolean player) {
        if (entities == null) {
            if (player && Utilities.entryHasPlayer(scriptEntry)) {
                entities = List.of(Utilities.getEntryPlayer(scriptEntry).getDenizenEntity());
            }
            else {
                entities = Utilities.entryDefaultEntityList(scriptEntry, false);
                if (entities == null) {
                    throw new InvalidArgumentsRuntimeException("Missing entity target input!");
                }
            }
        }
        if (horse_armor != null && NMSHandler.getVersion().isAtLeast(NMSVersion.v1_20)) {
            BukkitImplDeprecations.horseArmorEquipCommand.warn(scriptEntry);
        }
        for (EntityTag entity : entities) {
            if (entity.isGeneric()) {
                Debug.echoError(scriptEntry, "Cannot equip generic entity " + entity.identify() + "!");
            }
            else if (entity.isCitizensNPC()) {
                NPCTag npc = entity.getDenizenNPC();
                if (npc == null) {
                    continue;
                }
                Equipment trait = npc.getEquipmentTrait();
                if (hand != null) {
                    trait.set(Equipment.EquipmentSlot.HAND, hand.getItemStack());
                }
                if (head != null) {
                    trait.set(Equipment.EquipmentSlot.HELMET, head.getItemStack());
                }
                if (chest != null) {
                    trait.set(Equipment.EquipmentSlot.CHESTPLATE, chest.getItemStack());
                }
                if (legs != null) {
                    trait.set(Equipment.EquipmentSlot.LEGGINGS, legs.getItemStack());
                }
                if (boots != null) {
                    trait.set(Equipment.EquipmentSlot.BOOTS, boots.getItemStack());
                }
                if (offhand != null) {
                    trait.set(Equipment.EquipmentSlot.OFF_HAND, offhand.getItemStack());
                }
                if (NMSHandler.getVersion().isAtLeast(NMSVersion.v1_21) && body != null) {
                    trait.set(Equipment.EquipmentSlot.BODY, body.getItemStack());
                }
                if (npc.isSpawned()) {
                    LivingEntity livingEntity = npc.getLivingEntity();
                    if (livingEntity instanceof AbstractHorse) {
                        if (saddle != null) {
                            npc.getCitizen().getOrAddTrait(HorseModifiers.class).setSaddle(saddle.getItemStack());
                        }
                        if (horse_armor != null) {
                            npc.getCitizen().getOrAddTrait(HorseModifiers.class).setArmor(horse_armor.getItemStack());
                        }
                    }
                    else if (livingEntity instanceof Steerable steerable) {
                        if (saddle != null) {
                            steerable.setSaddle(saddle.getBukkitMaterial() == Material.SADDLE);
                        }
                    }
                }
            }
            else {
                LivingEntity livingEntity = entity.getLivingEntity();
                if (livingEntity == null) {
                    continue;
                }
                if (NMSHandler.getVersion().isAtLeast(NMSVersion.v1_21) && body != null) {
                    livingEntity.getEquipment().setItem(EquipmentSlot.BODY, body.getItemStack());
                }
                else if (livingEntity instanceof AbstractHorse abstractHorse) {
                    if (saddle != null) {
                        abstractHorse.getInventory().setSaddle(saddle.getItemStack());
                    }
                    if (horse_armor != null) {
                        if (abstractHorse.getInventory() instanceof HorseInventory horseInventory) {
                            horseInventory.setArmor(horse_armor.getItemStack());
                        }
                    }
                }
                else if (livingEntity instanceof Steerable steerable) {
                    if (saddle != null) {
                        steerable.setSaddle(saddle.getBukkitMaterial() == Material.SADDLE);
                    }
                }
                else {
                    if (hand != null) {
                        livingEntity.getEquipment().setItemInMainHand(hand.getItemStack());
                    }
                    if (head != null) {
                        livingEntity.getEquipment().setHelmet(head.getItemStack());
                    }
                    if (chest != null) {
                        livingEntity.getEquipment().setChestplate(chest.getItemStack());
                    }
                    if (legs != null) {
                        livingEntity.getEquipment().setLeggings(legs.getItemStack());
                    }
                    if (boots != null) {
                        livingEntity.getEquipment().setBoots(boots.getItemStack());
                    }
                    if (offhand != null) {
                        livingEntity.getEquipment().setItemInOffHand(offhand.getItemStack());
                    }
                }
            }
        }
    }
}
