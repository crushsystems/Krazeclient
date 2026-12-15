package me.permaban.cc.module;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.Random;

public class AttackAuraModule extends Module {

    // === НАСТРОЙКИ ===
    public float range = 3.0f;              // до 6 (выше 3.01 Grim режет)
    public float rotationSpeed = 1.0f;       // 0.1 - 1.0, сила доводки
    public SortMode sortMode = SortMode.ALL;
    public boolean silentRotations = true;
    public boolean critsOnly = false;        // бить только критами
    public boolean smartCrits = true;        // ждать крит-условия
    public boolean tpSync = true;            // синхрон с пакетом позиции
    public boolean randomization = true;     // рандом CPS/угла
    public float minCps = 8f;
    public float maxCps = 12f;
    public boolean throughWalls = false;

    public enum SortMode { HEALTH, DISTANCE, FOV, ALL }

    private final Random random = new Random();
    private long lastAttack = 0L;
    private LivingEntity target = null;
    private int tickCounter = 0;

    public AttackAuraModule() { super("AttackAura"); }

    @Override
    public void tick() {
        if (mc.player == null || mc.world == null) return;
        tickCounter++;

        target = findTarget();

        if (target == null) return;

        if (critsOnly && !isCritCondition()) return;
        if (smartCrits && !isCritCondition()) return;

        if (!canAttack()) return;

        if (silentRotations) {
            sendSilentRotation(target);
        } else {
            faceTarget(target);
        }

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttack = System.currentTimeMillis();
    }

    private LivingEntity findTarget() {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;

        for (var e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le)) continue;
            if (le == mc.player || !le.isAlive()) continue;
            if (le instanceof PlayerEntity pe && pe.isCreative()) continue;

            double dist = mc.player.distanceTo(le);
            if (dist > range) continue;
            if (!throughWalls && !mc.player.canSee(le)) continue;

            double score;
            switch (sortMode) {
                case HEALTH -> score = le.getHealth();
                case DISTANCE -> score = dist;
                case FOV -> score = angleTo(le);
                default -> score = dist * 0.6 + le.getHealth() * 0.3 + angleTo(le) * 0.1;
            }
            if (score < bestScore) { bestScore = score; best = le; }
        }
        return best;
    }

    private double angleTo(LivingEntity e) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d t = e.getBoundingBox().getCenter();
        double dx = t.x - eye.x, dz = t.z - eye.z;
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        return Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
    }

    private boolean isCritCondition() {
        ClientPlayerEntity p = mc.player;
        return p.fallDistance > 0.0f && !p.isOnGround()
                && !p.isTouchingWater() && !p.isClimbing()
                && !p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS)
                && !p.hasVehicle();
    }

    private boolean canAttack() {
        long now = System.currentTimeMillis();
        float cps = randomization
                ? minCps + random.nextFloat() * (maxCps - minCps)
                : (minCps + maxCps) / 2f;
        long delay = (long) (1000f / cps);
        if (tpSync && tickCounter % 2 != 0) return false;
        return now - lastAttack >= delay;
    }

    private void faceTarget(LivingEntity e) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d t = e.getBoundingBox().getCenter();
        double dx = t.x - eye.x, dy = t.y - eye.y, dz = t.z - eye.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));
        mc.player.setYaw(mc.player.getYaw() + (yaw - mc.player.getYaw()) * rotationSpeed);
        mc.player.setPitch(mc.player.getPitch() + (pitch - mc.player.getPitch()) * rotationSpeed);
    }

    private void sendSilentRotation(LivingEntity e) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d t = e.getBoundingBox().getCenter();
        double dx = t.x - eye.x, dy = t.y - eye.y, dz = t.z - eye.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        float curYaw = mc.player.getYaw();
        float curPitch = mc.player.getPitch();

        float yaw = curYaw + (targetYaw - curYaw) * rotationSpeed;
        float pitch = curPitch + (targetPitch - curPitch) * rotationSpeed;

        if (randomization) {
            yaw += (random.nextFloat() - 0.5f) * 0.5f;
            pitch += (random.nextFloat() - 0.5f) * 0.3f;
        }

        // пакет ротации на цель
        mc.player.networkHandler.sendPacket(
                new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround())
        );

        // возврат реального угла после удара
        mc.player.networkHandler.sendPacket(
                new PlayerMoveC2SPacket.LookAndOnGround(curYaw, curPitch, mc.player.isOnGround())
        );
    }
}