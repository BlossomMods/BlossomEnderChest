package dev.codedsakura.blossom.echest;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.codedsakura.blossom.lib.BlossomLib;
import dev.codedsakura.blossom.lib.config.ConfigManager;
import dev.codedsakura.blossom.lib.text.TextUtils;
import dev.codedsakura.blossom.lib.utils.CustomLogger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import org.apache.logging.log4j.core.Logger;

import java.util.Arrays;

import static net.minecraft.commands.Commands.literal;

public class BlossomEnderChest implements ModInitializer {
    static BlossomEnderChestConfig CONFIG = ConfigManager.register(BlossomEnderChestConfig.class, "BlossomEnderChest.json", newConfig -> CONFIG = newConfig);
    public static final Logger LOGGER = CustomLogger.createLogger("BlossomEnderChest");

    @Override
    public void onInitialize() {
        LOGGER.debug("loaded commands: {}", String.join(", ", CONFIG.commands));
        Arrays.stream(CONFIG.commands)
                .forEach(cmdName -> BlossomLib.addCommand(literal(cmdName)
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("blossom-ender-chest", "ender-chest"), true))
                        .executes(this::run)));
    }

    private int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();

        var title = Component.translatable(CONFIG.nameTranslationKey);
        if (!"default".equalsIgnoreCase(CONFIG.nameColor)) {
            title.withStyle(s -> s.withColor(TextUtils.parseColor(CONFIG.nameColor)));
        }

        // see EnderChestBlock#onUse
        player.openMenu(new SimpleMenuProvider(
                (syncId, inventory, playerEntity) -> ChestMenu.threeRows(
                        syncId, inventory, playerEntity.getEnderChestInventory()
                ),
                title
        ));
        player.awardStat(Stats.OPEN_ENDERCHEST);

        return Command.SINGLE_SUCCESS;
    }
}
