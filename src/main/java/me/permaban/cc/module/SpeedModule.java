package me.permaban.cc.module;

import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;

public class SpeedModule extends Module {
    public SpeedModule() { super("Speed"); }

    @Override
    protected void onEnable() {
        if (mc.player != null) {
            EntityAttributeInstance a = mc.player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            if (a != null) a.setBaseValue(0.25);
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player != null) {
            EntityAttributeInstance a = mc.player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            if (a != null) a.setBaseValue(0.1);
        }
    }
}