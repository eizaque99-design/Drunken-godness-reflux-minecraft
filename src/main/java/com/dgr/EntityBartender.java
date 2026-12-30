package com.dgr;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import java.util.UUID;

public class EntityBartender extends EntityLiving {
    /** Jogador que a chamou (null se veio de ovo/summon). */
    private UUID dono;
    /** Ticks andando reto para sair do portal. */
    private int saindo;
    private double saidaX, saidaZ;

    public EntityBartender(World world) {
        super(world);
        setSize(0.6F, 2.9F);
        enablePersistence();
    }

    public void chamar(UUID jogador, double x, double z) {
        dono = jogador;
        saidaX = x;
        saidaZ = z;
        saindo = 30;
    }

    public UUID getDono() {
        return dono;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new Marchar());
    }

    @Override
    public float getEyeHeight() {
        return 2.5F;
    }

    private class Marchar extends EntityAIBase {
        private int espera;

        Marchar() {
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            return true;
        }

        @Override
        public void updateTask() {
            if (saindo > 0) {
                saindo--;
                getMoveHelper().setMoveTo(saidaX, posY, saidaZ, 0.6D);
                return;
            }
            EntityPlayer alvo = dono != null ? world.getPlayerEntityByUUID(dono)
                    : world.getClosestPlayerToEntity(EntityBartender.this, 8.0D);
            if (alvo == null) return;
            getLookHelper().setLookPositionWithEntity(alvo, 30F, 30F);
            if (dono == null) return;
            if (getDistanceSq(alvo) > 9.0D) {
                if (--espera <= 0) {
                    espera = 10;
                    getNavigator().tryMoveToEntityLiving(alvo, 0.6D);
                }
            } else {
                getNavigator().clearPath();
                faceEntity(alvo, 15F, 30F);
                renderYawOffset = rotationYaw;
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (dono != null) tag.setUniqueId("Dono", dono);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasUniqueId("Dono")) dono = tag.getUniqueId("Dono");
    }
    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND) return false;
        if (!world.isRemote) {
            int fala = 1 + rand.nextInt(3);
            player.sendMessage(new TextComponentTranslation("dgr.vesna.fala" + fala));
        }
        return true;
    }

    /** So morre com /kill ou no void; no criativo da pra remover batendo. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean criativo = source.getTrueSource() instanceof EntityPlayer
                && ((EntityPlayer) source.getTrueSource()).isCreative();
        if (source == DamageSource.OUT_OF_WORLD || criativo) {
            return super.attackEntityFrom(source, Float.MAX_VALUE);
        }
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }
}
