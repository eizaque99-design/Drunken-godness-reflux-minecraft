package com.dgr;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Conta os 15 segundos, abre o portal e faz ela sair. */
@Mod.EventBusSubscriber(modid = DGR.ID)
public class Chamada {
    private static final int ESPERA = 300;
    private static final Map<UUID, Pedido> PEDIDOS = new HashMap<>();

    private static class Pedido {
        int ticks = ESPERA;
        /** preenchidos quando o portal abre */
        EntityPortal portal;
        EntityBartender ela;
    }

    public static void agendar(EntityPlayerMP player) {
        // chamar de novo durante a espera nao reinicia a contagem
        PEDIDOS.putIfAbsent(player.getUniqueID(), new Pedido());
    }

    public static void limpar() {
        PEDIDOS.clear();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || PEDIDOS.isEmpty()) return;
        Iterator<Map.Entry<UUID, Pedido>> it = PEDIDOS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Pedido> item = it.next();
            Pedido p = item.getValue();
            EntityPlayerMP player = FMLCommonHandler.instance().getMinecraftServerInstance()
                    .getPlayerList().getPlayerByUUID(item.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            p.ticks--;
            if (p.ticks == 0) {
                if (!abrirPortal(player, p)) {
                    player.sendStatusMessage(new TextComponentTranslation("dgr.semlugar"), true);
                    it.remove();
                }
            } else if (p.ticks == -20) {
                // portal ja aberto: ela atravessa (se o jogador nao mudou de dimensao)
                if (p.portal.world == player.world) p.portal.world.spawnEntity(p.ela);
                it.remove();
            }
        }
    }

    private static boolean abrirPortal(EntityPlayerMP player, Pedido p) {
        World w = player.world;
        for (int tentativa = 0; tentativa < 200; tentativa++) {
            double ang = w.rand.nextDouble() * Math.PI * 2;
            double dist = 8 + w.rand.nextDouble() * 22;
            int bx = MathHelper.floor(player.posX + Math.cos(ang) * dist);
            int bz = MathHelper.floor(player.posZ + Math.sin(ang) * dist);
            for (int dy = 6; dy >= -6; dy--) {
                BlockPos pos = new BlockPos(bx, MathHelper.floor(player.posY) + dy, bz);
                if (!w.isBlockLoaded(pos) || !w.getBlockState(pos.down()).isSideSolid(w, pos.down(), EnumFacing.UP)) continue;
                double x = bx + 0.5, y = pos.getY(), z = bz + 0.5;
                double dx = player.posX - x, dz = player.posZ - z;
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len < 1) continue;
                dx /= len;
                dz /= len;
                // ela nasce um pouco atras do portal e sai andando pra frente
                double ax = x - dx * 0.4, az = z - dz * 0.4;
                if (!livre(w, x, y, z) || !livre(w, ax, y, az) || !livre(w, x + dx, y, z + dz)) continue;
                float yaw = (float) (MathHelper.atan2(dz, dx) * 180 / Math.PI) - 90F;

                EntityBartender ela = new EntityBartender(w);
                ela.setLocationAndAngles(ax, y, az, yaw, 0);
                ela.rotationYawHead = yaw;
                ela.renderYawOffset = yaw;
                ela.onGround = true;
                // so aceita se existir caminho ate perto do jogador
                Path caminho = ela.getNavigator().getPathToEntityLiving(player);
                PathPoint fim = caminho == null ? null : caminho.getFinalPathPoint();
                if (fim == null || player.getDistanceSq(fim.x + 0.5, fim.y, fim.z + 0.5) > 9) continue;
                ela.getNavigator().clearPath();
                ela.chamar(player.getUniqueID(), x + dx * 1.5, z + dz * 1.5);

                // remove a Vesna anterior deste jogador
                for (EntityBartender antiga : w.getEntities(EntityBartender.class,
                        v -> player.getUniqueID().equals(v.getDono()))) {
                    antiga.setDead();
                }

                EntityPortal portal = new EntityPortal(w);
                portal.setLocationAndAngles(x, y, z, yaw, 0);
                w.spawnEntity(portal);
                w.playSound(null, x, y, z, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.NEUTRAL, 1F, 0.6F);
                p.portal = portal;
                p.ela = ela;
                return true;
            }
        }
        return false;
    }

    private static boolean livre(World w, double x, double y, double z) {
        AxisAlignedBB caixa = new AxisAlignedBB(x - 0.3, y, z - 0.3, x + 0.3, y + 2.9, z + 0.3);
        return w.getCollisionBoxes(null, caixa).isEmpty() && !w.containsAnyLiquid(caixa);
    }
}
