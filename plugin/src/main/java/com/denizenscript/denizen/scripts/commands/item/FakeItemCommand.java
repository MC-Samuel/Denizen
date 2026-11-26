package com.denizenscript.denizen.scripts.commands.item;

import com.denizenscript.denizen.nms.NMSHandler;
import com.denizenscript.denizen.objects.ItemTag;
import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizen.utilities.command.TabCompleteHelper;
import com.denizenscript.denizen.utilities.inventory.InventoryViewUtil;
import com.denizenscript.denizen.utilities.inventory.SlotHelper;
import com.denizenscript.denizencore.DenizenCore;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.DurationTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.scheduling.OneTimeSchedulable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;

import java.util.List;

public class FakeItemCommand extends AbstractCommand {

    public FakeItemCommand() {
        setName("fakeitem");
        setSyntax("fakeitem [<item>|...] [slot:<slot>] (duration:<duration>) (players:<player>|...) (raw)");
        setRequiredArguments(2, 5);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name FakeItem
    // @Syntax fakeitem [<item>|...] [slot:<slot>] (duration:<duration>) (players:<player>|...) (raw)
    // @Required 2
    // @Maximum 5
    // @Short Show a fake item in a player's inventory.
    // @Group item
    //
    // @Description
    // This command allows you to display an item in an inventory that is not really there.
    //
    // To make it automatically disappear at a specific time, use the 'duration:' argument.
    // Note that the reset can be unreliable, especially if the player changes their open inventory view. Consider using "- inventory update" after a delay instead.
    //
    // By default, it will use any inventory the player currently has open.
    //
    // Slots function as follows:
    // Player inventory is slots 1-36, same as normal inventory slot indices.
    // If the player has an open inventory, to apply the item to a slot in that inventory, add 36 to the slot index.
    // If the player does not have an open inventory, slots 36-40 are equipment, 41 is offhand, 42 is recipe result, 43-46 are recipe.
    //
    // For modifying equipment, consider <@link mechanism PlayerTag.fake_equipment> instead.
    //
    // The slot argument can be any valid slot, see <@link language Slot Inputs>.
    //
    // Optionally specify 'raw' to indicate that the slow is a raw network slot ID.
    //
    // @Tags
    // None
    //
    // @Usage
    // Use to show a clientside-only pumpkin on the player's head.
    // - fakeitem pumpkin slot:head
    // -->

    @Override
    public void addCustomTabCompletions(TabCompletionsBuilder tab) {
        TabCompleteHelper.tabCompleteItems(tab);
    }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("items") @ArgLinear @ArgSubType(ItemTag.class) List<ItemTag> items,
                                   @ArgName("slot") @ArgPrefixed String stSlot,
                                   @ArgName("duration") @ArgPrefixed @ArgDefaultText("0s") DurationTag duration,
                                   @ArgName("players") @ArgPrefixed @ArgDefaultNull @ArgSubType(PlayerTag.class) List<PlayerTag> players,
                                   @ArgName("raw") boolean raw) {
        if (players == null) {
            if (Utilities.entryHasPlayer(scriptEntry)) {
                players = List.of(Utilities.getEntryPlayer(scriptEntry));
            }
            else {
                throw new InvalidArgumentsRuntimeException("Must specify a player!");
            }
        }
        int slot = SlotHelper.nameToIndex(stSlot, players.get(0).getPlayerEntity());
        if (slot == -1) {
            throw new InvalidArgumentsRuntimeException("The slot '" + stSlot +"' is not valid!");
        }
        for (ItemTag item : items) {
            if (item == null) {
                slot++;
                continue;
            }
            int slotSnapshot = slot;
            for (PlayerTag player : players) {
                final Player ent = player.getPlayerEntity();
                final int translated = raw ? slot : translateSlot(ent, slot);
                final InventoryView view = ent.getOpenInventory();
                final Inventory top = InventoryViewUtil.getTopInventory(view);
                NMSHandler.packetHelper.setSlot(ent, translated, item.getItemStack(), false);
                if (duration.getSeconds() > 0) {
                    DenizenCore.schedule(new OneTimeSchedulable(() -> {
                        if (!ent.isOnline()) {
                            return;
                        }
                        if (top == InventoryViewUtil.getTopInventory(view)) {
                            ItemStack original = InventoryViewUtil.getItem(view, translated);
                            NMSHandler.packetHelper.setSlot(ent, translated, original, false);
                        }
                        else if (slotSnapshot < 36) {
                            NMSHandler.packetHelper.setSlot(ent, translateSlot(ent, slotSnapshot), ent.getInventory().getItem(slotSnapshot), false);
                        }
                    }, (float) duration.getSeconds()));
                }
            }
            slot++;
        }
    }

    static int translateSlot(Player player, int slot) {
        // This translates Spigot slot standards to vanilla slots.
        // The slot order is different when a player is viewing an inventory vs not doing so, leading to this chaos.
        int topSize = InventoryViewUtil.getTopInventory(player.getOpenInventory()).getSize();
        if (InventoryViewUtil.getTopInventory(player.getOpenInventory()) instanceof CraftingInventory) {
            topSize = 9;
            if (slot > 35) {
                if (slot < 40) { // Armor equipment
                    return 8 - (slot - 36);
                }
                else if (slot == 40) { // Offhand
                    return 45;
                }
                else if (slot < 46) { // Recipe (Server slot IDs for this are effectively made up just to be linearly on the end)
                    return slot - 41;
                }
            }
        }
        int result;
        int total = 36 + topSize;
        int rowCount = (int) Math.ceil(total / 9.0);
        if (slot < 9) { // First row on server is last row on client
            int row = (int) Math.floor(slot / 9.0);
            int flippedRow = rowCount - row - 1;
            result = flippedRow * 9 + slot;
        }
        else if (slot < 36) { // player inv insides on client come after the top inv
            result = slot + (rowCount - 5) * 9;
        }
        else { // Top-inv slots are same server/client, but offset by the size of player inv
            result = slot - 36;
        }
        if (result < 0) {
            return 0;
        }
        if (result > total) {
            return total - 1;
        }
        return result;
    }
}
