package com.dgr;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Portal vertical temporario. Nao e salvo no mundo. */
public class EntityPortal extends Entity {
    public static final int DURACAO = 90;

    public EntityPortal(World world) {
        super(world);
        setSize(1.6F, 3.4F);
        noClip = true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && ticksExisted > DURACAO) setDead();
    }

    @Override
    protected void entityInit() {}

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {}

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {}

    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }
}
