package com.dgr;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class CommandDGR extends CommandBase {
    @Override
    public String getName() {
        return "DGR";
    }

    @Override
    public List<String> getAliases() {
        return Collections.singletonList("dgr");
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/DGR comehere";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 1 || !args[0].equalsIgnoreCase("comehere")) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        Chamada.agendar(player);
        player.sendStatusMessage(new TextComponentTranslation("dgr.chegando"), true);
    }
}
