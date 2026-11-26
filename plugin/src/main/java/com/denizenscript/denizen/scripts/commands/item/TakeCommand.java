package com.denizenscript.denizen.scripts.commands.item;

import com.denizenscript.denizen.nms.NMSHandler;
import com.denizenscript.denizen.objects.InventoryTag;
import com.denizenscript.denizen.objects.ItemTag;
import com.denizenscript.denizen.objects.MaterialTag;
import com.denizenscript.denizen.scripts.containers.core.ItemScriptHelper;
import com.denizenscript.denizen.utilities.BukkitImplDeprecations;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizen.utilities.inventory.SlotHelper;
import com.denizenscript.denizen.utilities.nbt.CustomNBT;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.objects.core.ListTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.CoreUtilities;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import com.denizenscript.denizencore.utilities.debugging.Warning;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.List;
import java.util.function.Function;

public class TakeCommand extends AbstractCommand {

    public TakeCommand() {
        setName("take");
        setSyntax("take [iteminhand/cursoritem/bydisplay:<name>/bycover:<title>|<author>/slot:<slot>/flagged:<flag>/item:<matcher>] (quantity:<#>) (from:<inventory>)");
        setRequiredArguments(1, 3);
        addRemappedPrefixes("script", "scriptname");
        addRemappedPrefixes("qty", "q");
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Take
    // @Syntax take [iteminhand/cursoritem/bydisplay:<name>/bycover:<title>|<author>/slot:<slot>/flagged:<flag>/item:<matcher>] (quantity:<#>) (from:<inventory>)
    // @Required 1
    // @Maximum 3
    // @Short Takes an item from the player.
    // @Group item
    //
    // @Description
    // Takes items from a player or inventory.
    //
    // If the player or inventory does not have the item being taken, nothing happens.
    //
    // Using 'slot:' will take the items from that specific slot.
    //
    // Using 'flagged:' with a flag name will take items with the specified flag name, see <@link language flag system>.
    //
    // Using 'iteminhand' will take from the player's held item slot.
    //
    // Using 'cursoritem' will take from the player's held cursor item (as in, one that's actively being picked up and moved in an inventory screen).
    //
    // Using 'bydisplay:' will take items with the specified display name.
    //
    // Using 'bycover:' will take a written book by the specified book title + author pair.
    //
    // Using 'raw_exact:' (Intentionally undocumented) will compare all raw details of an item exactly. This is almost always a bad idea to use. DO NOT USE.
    //
    // Using 'item:' will take items that match an advanced item matcher, using the system behind <@link language Advanced Object Matching>.
    //
    // Flagged, Slot, ByDisplay, and Raw_Exact, all take a list as input to take multiple different item types at once.
    //
    // If no quantity is specified, exactly 1 item will be taken.
    //
    // Specifying a raw item without any matching method is considered unreliable and should be avoided.
    //
    // Optionally using 'from:' to specify a specific inventory to take from. If not specified, the linked player's inventory will be used.
    //
    // The options 'iteminhand' and 'cursoritem' require a linked player and will ignore the 'from:' inventory.
    //
    // To take xp from a player, use <@link command experience>.
    // To take money from a player, use <@link command money>.
    //
    // @Tags
    // <PlayerTag.item_in_hand>
    //
    // @Usage
    // Use to take an arrow from the player's enderchest
    // - take item:arrow from:<player.enderchest>
    //
    // @Usage
    // Use to take the current holding item from the player's hand
    // - take iteminhand
    //
    // @Usage
    // Use to take 5 emeralds from the player's inventory
    // - take item:emerald quantity:5
    // -->

    public enum Type {ITEMINHAND, ITEM_IN_HAND, CURSORITEM, CURSOR_ITEM, RAW_EXACT}

    public enum Action {HAND, CURSOR, DISPLAY, COVER, SLOT, FLAG, MATCHER, NBT, SCRIPT, MATERIAL, RAW, ITEMS}

    @Override
    public void addCustomTabCompletions(TabCompletionsBuilder tab) {
        tab.addWithPrefix("scriptname:", ItemScriptHelper.item_scripts.keySet());
        if (tab.arg.startsWith("material:")) {
            for (Material material : Material.values()) {
                if (material.isItem()) {
                    tab.add("material:" + material.name());
                }
            }
        }
        else if (tab.arg.startsWith("item:")) {
            for (Material material : Material.values()) {
                if (material.isItem()) {
                    tab.add("item:" + material.name());
                }
            }
            tab.addWithPrefix("item:", ItemScriptHelper.item_scripts.keySet());
        }
    }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("type") @ArgDefaultNull Type type,
                                   @ArgName("bydisplay") @ArgPrefixed @ArgDefaultNull ListTag display,
                                   @ArgName("bycover") @ArgPrefixed @ArgDefaultNull ListTag cover,
                                   @ArgName("slot") @ArgPrefixed @ArgDefaultNull ListTag slots,
                                   @ArgName("flagged") @ArgPrefixed @ArgDefaultNull ListTag flags,
                                   @ArgName("item") @ArgPrefixed @ArgDefaultNull String matcher_text,
                                   @ArgName("nbt") @ArgPrefixed @ArgDefaultNull String nbt,
                                   @ArgName("script") @ArgPrefixed @ArgDefaultNull @ArgSubType(ItemTag.class) List<ItemTag> scripts,
                                   @ArgName("material") @ArgPrefixed @ArgDefaultNull @ArgSubType(MaterialTag.class) List<MaterialTag> materials,
                                   @ArgName("raw_exact") @ArgPrefixed @ArgDefaultNull @ArgSubType(ItemTag.class) List<ItemTag> raw_list,
                                   @ArgName("items") @ArgLinear @ArgDefaultNull @ArgSubType(ItemTag.class) List<ItemTag> items,
                                   @ArgName("quantity") @ArgPrefixed @ArgDefaultNull ElementTag quantityArg,
                                   @ArgName("qty") @ArgPrefixed @ArgDefaultNull ElementTag qty,
                                   @ArgName("from") @ArgPrefixed @ArgDefaultNull InventoryTag inventory) {
        if (type == null && display == null && cover == null && slots == null && flags == null && matcher_text == null && nbt == null && scripts == null && materials == null && raw_list == null && items == null) {
            throw new InvalidArgumentsRuntimeException("Must specify something to take!");
        }
        if (quantityArg == null && qty != null) {
            BukkitImplDeprecations.qtyTags.warn(scriptEntry);
            quantityArg = qty;
        }
        ElementTag quantity = quantityArg != null ? quantityArg : new ElementTag(1);
        Action action = null;
        if (type == Type.ITEMINHAND || type == Type.ITEM_IN_HAND) {
            action = Action.HAND;
        }
        else if (type == Type.CURSORITEM || type == Type.CURSOR_ITEM) {
            action = Action.CURSOR;
        }
        if (action == null && !Utilities.entryHasPlayer(scriptEntry)) {
            throw new InvalidArgumentsRuntimeException("Must have a linked player!");
        }
        action = mapAction(action, raw_list != null, Action.RAW, BukkitImplDeprecations.takeRawItems, scriptEntry);
        action = mapAction(action, items != null, Action.ITEMS, BukkitImplDeprecations.takeRawItems, scriptEntry);
        action = mapAction(action, display != null, Action.DISPLAY, null, scriptEntry);
        action = mapAction(action, cover != null, Action.COVER, null, scriptEntry);
        action = mapAction(action, flags != null, Action.FLAG, null, scriptEntry);
        action = mapAction(action, nbt != null, Action.NBT, BukkitImplDeprecations.itemNbt, scriptEntry);
        action = mapAction(action, scripts != null, Action.SCRIPT, BukkitImplDeprecations.takeRawItems, scriptEntry);
        action = mapAction(action, materials != null, Action.MATERIAL, BukkitImplDeprecations.takeRawItems, scriptEntry);
        action = mapAction(action, matcher_text != null, Action.MATCHER, null, scriptEntry);
        action = mapAction(action, slots != null, Action.SLOT, null, scriptEntry);
        if (action == null) {
            return;
        }
        switch (action) {
            case HAND -> {
                Player player = Utilities.getEntryPlayer(scriptEntry).getPlayerEntity();
                int inHandAmt = player.getEquipment().getItemInMainHand().getAmount();
                int theAmount = (int) quantity.asDouble();
                ItemStack newHandItem = new ItemStack(Material.AIR);
                if (theAmount > inHandAmt) {
                    Debug.echoDebug(scriptEntry, "...player did not have enough of the item in hand, taking all...");
                    player.getEquipment().setItemInMainHand(newHandItem);
                }
                else {
                    // amount is just right!
                    if (theAmount == inHandAmt) {
                        player.getEquipment().setItemInMainHand(newHandItem);
                    }
                    else {
                        // amount is less than what's in hand, need to make a new itemstack of what's left...
                        newHandItem = player.getEquipment().getItemInMainHand().clone();
                        newHandItem.setAmount(inHandAmt - theAmount);
                        player.getEquipment().setItemInMainHand(newHandItem);
                        player.updateInventory();
                    }
                }
            }
            case CURSOR -> {
                Player player = Utilities.getEntryPlayer(scriptEntry).getPlayerEntity();
                int currentAmount = player.getItemOnCursor().getAmount();
                int takeAmount = (int) quantity.asDouble();
                ItemStack newItem = new ItemStack(Material.AIR);
                if (takeAmount > currentAmount) {
                    Debug.echoDebug(scriptEntry, "...player did not have enough of the item on cursor, taking all...");
                    player.setItemOnCursor(newItem);
                }
                else {
                    if (takeAmount == currentAmount) {
                        player.setItemOnCursor(newItem);
                    }
                    else {
                        newItem = player.getItemOnCursor().clone();
                        newItem.setAmount(currentAmount - takeAmount);
                        player.setItemOnCursor(newItem);
                        player.updateInventory();
                    }
                }
            }
            case RAW -> {
                for (ItemTag targetItem : items) {
                    takeByMatcher(inventory, (itemStack) -> targetItem.matchesRawExact(new ItemTag(itemStack)), quantity.asInt());
                }
            }
            case ITEMS -> {
                for (ItemTag itemTag : items) {
                    ItemStack is = itemTag.getItemStack().clone();
                    is.setAmount(quantity.asInt());
                    if (!removeItem(inventory.getInventory(), itemTag, itemTag.getAmount())) {
                        Debug.echoDebug(scriptEntry, "Inventory does not contain at least " + quantity.asInt() + " of " + itemTag.identify() + "... Taking all...");
                    }
                }
            }
            case DISPLAY -> {
                for (String name : display) {
                    takeByMatcher(inventory, (item) -> item.hasItemMeta() && item.getItemMeta().hasDisplayName() &&
                            item.getItemMeta().getDisplayName().equalsIgnoreCase(name), quantity.asInt());
                }
            }
            case COVER -> takeByMatcher(inventory, (itemStack) -> itemStack.hasItemMeta() && itemStack.getItemMeta() instanceof BookMeta bookMeta
                                && equalOrNull(cover.get(0), bookMeta.getTitle())
                                && (cover.size() == 1 || equalOrNull(cover.get(1), bookMeta.getAuthor())), quantity.asInt());
            case FLAG -> {
                for (String flag : flags) {
                    takeByMatcher(inventory, (itemStack) -> new ItemTag(itemStack).getFlagTracker().hasFlag(flag), quantity.asInt());
                }
            }
            case NBT -> takeByMatcher(inventory, (item) -> CustomNBT.hasCustomNBT(item, nbt, CustomNBT.KEY_DENIZEN), quantity.asInt());
            case SCRIPT -> {
                for (ItemTag scriptedItem : scripts) {
                    String script = scriptedItem.getScriptName();
                    if (script == null) {
                        Debug.echoError(scriptEntry, "Item '" + scriptedItem.debuggable() + "' is not a scripted item, cannot take by scriptname.");
                        continue;
                    }
                    takeByMatcher(inventory, (item) -> script.equalsIgnoreCase(new ItemTag(item).getScriptName()), quantity.asInt());
                }
            }
            case MATERIAL -> {
                for (MaterialTag material : materials) {
                    takeByMatcher(inventory, (item) -> item.getType() == material.getMaterial() && !(new ItemTag(item).isItemscript()), quantity.asInt());
                }
            }
            case MATCHER -> takeByMatcher(inventory, (item) -> new ItemTag(item).tryAdvancedMatcher(matcher_text, scriptEntry.getContext()), quantity.asInt());
            case SLOT -> {
                for (String slot : slots) {
                    int slotId = SlotHelper.nameToIndexFor(slot, inventory.getInventory().getHolder());
                    if (slotId == -1 || slotId >= inventory.getSize()) {
                        Debug.echoError(scriptEntry, "The input '" + slot + "' is not a valid slot!");
                        return;
                    }
                    ItemStack original = inventory.getInventory().getItem(slotId);
                    if (original != null && original.getType() != Material.AIR) {
                        if (original.getAmount() > quantity.asInt()) {
                            original.setAmount(original.getAmount() - quantity.asInt());
                            inventory.setSlots(slotId, original);
                        }
                        else {
                            inventory.setSlots(slotId, new ItemStack(Material.AIR));
                        }
                    }
                }
            }
        }
    }

    public static Action mapAction(Action current, boolean argument, Action to, Warning warning, ScriptEntry scriptEntry) {
        if (current != null && argument) {
            throw new InvalidArgumentsRuntimeException("Cannot specify multiple categories!");
        }
        if (argument) {
            if (warning != null) {
                warning.warn(scriptEntry);
            }
            return to;
        }
        return current;
    }

    private static boolean equalOrNull(String a, String b) {
        return b == null || a == null || a.equalsIgnoreCase(b);
    }

    public static void takeByMatcher(InventoryTag inventory, Function<ItemStack, Boolean> matcher, int quantity) {
        int itemsTaken = 0;
        ItemStack[] contents = inventory.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack it = contents[i];
            if (itemsTaken < quantity
                    && it != null
                    && matcher.apply(it)) {
                int amt = it.getAmount();
                if (itemsTaken + amt <= quantity) {
                    inventory.getInventory().setItem(i, new ItemStack(Material.AIR));
                    itemsTaken += amt;
                }
                else {
                    it.setAmount(amt - (quantity - itemsTaken));
                    inventory.getInventory().setItem(i, it);
                    break;
                }
            }
        }
    }

    public static boolean removeItem(Inventory inventory, ItemTag item, int amount) {
        if (item == null) {
            return false;
        }
        item = new ItemTag(item.getItemStack().clone());
        item.setAmount(1);
        String myItem = CoreUtilities.toLowerCase(item.identify());
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack is = inventory.getItem(i);
            if (is == null) {
                continue;
            }
            is = is.clone();
            int count = is.getAmount();
            is.setAmount(1);
            // Note: this double-parsing is intentional, as part of a hotfix for a larger issue
            String newItem = CoreUtilities.toLowerCase(ItemTag.valueOf(new ItemTag(is).identify(), false).identify());
            if (myItem.equals(newItem)) {
                if (count <= amount) {
                    NMSHandler.itemHelper.setInventoryItem(inventory, null, i);
                    amount -= count;
                    if (amount == 0) {
                        return true;
                    }
                }
                else {
                    is.setAmount(count - amount);
                    NMSHandler.itemHelper.setInventoryItem(inventory, is, i);
                    return true;
                }
            }
        }
        return false;
    }
}
