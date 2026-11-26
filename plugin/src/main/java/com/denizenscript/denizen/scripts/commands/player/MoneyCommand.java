package com.denizenscript.denizen.scripts.commands.player;

import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizen.utilities.depends.Depends;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import net.milkbowl.vault.economy.Economy;

import java.util.List;

public class MoneyCommand extends AbstractCommand {

    public MoneyCommand() {
        setName("money");
        setSyntax("money [give/take/set] (quantity:<#.#>) (players:<player>|...)");
        setRequiredArguments(1, 3);
        isProcedural = false;
        addRemappedPrefixes("players", "player", "from", "to");
        autoCompile();
    }

    // <--[command]
    // @Name Money
    // @Syntax money [give/take/set] (quantity:<#.#>) (players:<player>|...)
    // @Required 1
    // @Maximum 3
    // @Short Manage a player's money.
    // @Group player
    // @Plugin Vault
    //
    // @Description
    // Give money to, take money from, and set the balance of a player.
    // If no quantity is specified it defaults to '1'.
    // You can specify a list of players to give to or take from. If no player(s) are specified, defaults to the attached player.
    // NOTE: This requires an economy plugin or script, and Vault. May work for offline players depending on economy plugin.
    //
    // @Tags
    // <PlayerTag.money>
    //
    // @Usage
    // Use to give 1 money to the player.
    // - money give
    //
    // @Usage
    // Use to take 10 money from a player.
    // - money take quantity:10 players:<[player]>
    //
    // @Usage
    // Use to give all players on the server 100 money.
    // - money give quantity:100 players:<server.players>
    //
    // @Usage
    // Use to set the money of all online players to 250.
    // - money set quantity:250 players:<server.online_players>
    // -->

    public enum Action { GIVE, TAKE, SET }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("action") @ArgLinear Action action,
                                   @ArgName("quantity") @ArgPrefixed @ArgDefaultText("1") double amount,
                                   @ArgName("players") @ArgPrefixed @ArgSubType(PlayerTag.class) List<PlayerTag> players) {
        if (Depends.economy == null) {
            throw new InvalidArgumentsRuntimeException("No economy loaded! Have you installed Vault and a compatible economy plugin?");
        }
        if (players == null) {
            if (!Utilities.entryHasPlayer(scriptEntry)) {
                throw new InvalidArgumentsRuntimeException("This command must have a player attached!");
            }
            players = List.of(Utilities.getEntryPlayer(scriptEntry));
        }
        Economy eco = Depends.economy;
        switch (action) {
            case GIVE -> {
                for (PlayerTag player : players) {
                    eco.depositPlayer(player.getOfflinePlayer(), amount);
                }
            }
            case TAKE -> {
                for (PlayerTag player : players) {
                    eco.withdrawPlayer(player.getOfflinePlayer(), amount);
                }
            }
            case SET -> {
                for (PlayerTag player : players) {
                    double balance = eco.getBalance(player.getOfflinePlayer());
                    if (amount > balance) {
                        eco.depositPlayer(player.getOfflinePlayer(), amount - balance);
                    }
                    else {
                        eco.withdrawPlayer(player.getOfflinePlayer(), balance - amount);
                    }
                }
            }
        }
    }
}
