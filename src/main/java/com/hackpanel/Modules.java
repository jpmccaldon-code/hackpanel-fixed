package com.hackpanel;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

import java.util.List;

public final class Modules {
    public static final Xray XRAY = new Xray();

    public static final List<Module> ALL = List.of(
        new KillAura(), new TriggerBot(),
        new Fly(), new Speed(), new Step(), new Spider(), new AutoSprint(),
        new NoFall(), new AutoRespawn(), new AutoTotem(),
        XRAY, new Fullbright(), new ESP(), new Zoom()
    );

    private Modules() {}

    static boolean valid(Entity e, ClientPlayerEntity p, boolean players, boolean mobs) {
        if (e == p || !(e instanceof LivingEntity le) || !le.isAlive()) return false;
        if (e instanceof ArmorStandEntity) return false;
        if (e instanceof PlayerEntity) return players;
        return mobs;
    }

    // ---------------- Combat ----------------

    static class KillAura extends Module {
        final Setting.Num range = num("Range", 4.0, 1.0, 6.0);
        final Setting.Bool players = bool("Players", true);
        final Setting.Bool mobs = bool("Mobs", true);
        KillAura() { super("KillAura", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null || mc.world == null || mc.interactionManager == null) return;
            if (p.getAttackCooldownProgress(0.5f) < 1f) return;
            for (Entity e : mc.world.getEntities()) {
                if (!valid(e, p, players.get(), mobs.get())) continue;
                if (p.distanceTo(e) <= range.get()) {
                    mc.interactionManager.attackEntity(p, e);
                    p.swingHand(Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }

    static class TriggerBot extends Module {
        final Setting.Bool players = bool("Players", true);
        final Setting.Bool mobs = bool("Mobs", true);
        TriggerBot() { super("TriggerBot", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null || mc.interactionManager == null) return;
            if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
            Entity e = hit.getEntity();
            if (!valid(e, p, players.get(), mobs.get())) return;
            if (p.getAttackCooldownProgress(0.5f) < 1f) return;
            mc.interactionManager.attackEntity(p, e);
            p.swingHand(Hand.MAIN_HAND);
        }
    }

    // ---------------- Movement ----------------

    static class Fly extends Module {
        final Setting.Num speed = num("Fly speed", 0.1, 0.05, 0.5);
        Fly() { super("Fly", "Movement"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.player == null) return;
            mc.player.getAbilities().allowFlying = true;
            mc.player.getAbilities().setFlySpeed((float) speed.get());
        }
        @Override public void onDisable(MinecraftClient mc) {
            if (mc.player == null) return;
            mc.player.getAbilities().setFlySpeed(0.05f);
            if (mc.player.isCreative() || mc.player.isSpectator()) return;
            mc.player.getAbilities().allowFlying = false;
            mc.player.getAbilities().flying = false;
        }
    }

    static class Speed extends Module {
        final Setting.Num speed = num("Speed", 0.45, 0.1, 1.5);
        Speed() { super("Speed", "Movement"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null) return;
            float f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
            float s = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
            if (f == 0 && s == 0) return;
            double yaw = Math.toRadians(p.getYaw());
            double dx = -Math.sin(yaw) * f + Math.cos(yaw) * s;
            double dz = Math.cos(yaw) * f + Math.sin(yaw) * s;
            double len = Math.sqrt(dx * dx + dz * dz);
            p.setVelocity(dx / len * speed.get(), p.getVelocity().y, dz / len * speed.get());
        }
    }

    static class Step extends Module {
        final Setting.Num height = num("Step height", 1.0, 0.6, 2.5);
        Step() { super("Step", "Movement"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.player == null) return;
            var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
            if (attr != null) attr.setBaseValue(height.get());
        }
        @Override public void onDisable(MinecraftClient mc) {
            if (mc.player == null) return;
            var attr = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
            if (attr != null) attr.setBaseValue(0.6);
        }
    }

    static class Spider extends Module {
        final Setting.Num climb = num("Climb speed", 0.2, 0.1, 0.5);
        Spider() { super("Spider", "Movement"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null) return;
            if (p.horizontalCollision) p.setVelocity(p.getVelocity().x, climb.get(), p.getVelocity().z);
        }
    }

    static class AutoSprint extends Module {
        AutoSprint() { super("AutoSprint", "Movement"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null) return;
            if (mc.options.forwardKey.isPressed() && !p.horizontalCollision && !p.isSneaking()) p.setSprinting(true);
        }
    }

    // ---------------- Player ----------------

    static class NoFall extends Module {
        NoFall() { super("NoFall", "Player"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null || mc.getNetworkHandler() == null) return;
            if (p.fallDistance > 2f) {
                mc.getNetworkHandler().sendPacket(
                    new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
            }
        }
    }

    static class AutoRespawn extends Module {
        AutoRespawn() { super("AutoRespawn", "Player"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.player != null && mc.currentScreen instanceof DeathScreen) mc.player.requestRespawn();
        }
    }

    static class AutoTotem extends Module {
        private int ticks;
        AutoTotem() { super("AutoTotem", "Player"); }
        @Override public void onTick(MinecraftClient mc) {
            ClientPlayerEntity p = mc.player;
            if (p == null || mc.interactionManager == null || mc.currentScreen != null) return;
            if (++ticks < 5) return;
            ticks = 0;
            if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
            for (int i = 0; i < 36; i++) {
                if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    int slot = i < 9 ? 36 + i : i;
                    mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
                    return;
                }
            }
        }
    }

    // ---------------- Render ----------------

    public static class Xray extends Module {
        final Setting.Bool ores = bool("Ores", true);
        final Setting.Bool storage = bool("Chests & spawners", true);
        final Setting.Bool fluids = bool("Water & lava", true);
        Xray() { super("Xray", "Render"); }

        // Chunks are re-meshed when toggled. After changing a setting, toggle Xray off and on.
        @Override public void onEnable(MinecraftClient mc) { if (mc.world != null) mc.reloadResources(); }
        @Override public void onDisable(MinecraftClient mc) { if (mc.world != null) mc.reloadResources(); }

        public boolean isTarget(BlockState s) {
            if (fluids.get() && !s.getFluidState().isEmpty()) return true;
            if (ores.get()) {
                String path = Registries.BLOCK.getId(s.getBlock()).getPath();
                if (path.endsWith("_ore") || s.isOf(Blocks.ANCIENT_DEBRIS)) return true;
            }
            if (storage.get() && (s.isOf(Blocks.SPAWNER) || s.isOf(Blocks.CHEST) || s.isOf(Blocks.TRAPPED_CHEST)
                || s.isOf(Blocks.ENDER_CHEST) || s.isOf(Blocks.BARREL))) return true;
            return false;
        }
    }

    static class Fullbright extends Module {
        Fullbright() { super("Fullbright", "Render"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.player == null) return;
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        }
        @Override public void onDisable(MinecraftClient mc) {
            if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    static class ESP extends Module {
        final Setting.Bool players = bool("Players", true);
        final Setting.Bool mobs = bool("Mobs", true);
        final Setting.Bool items = bool("Items", false);
        ESP() { super("ESP", "Render"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.world == null) return;
            for (Entity e : mc.world.getEntities()) {
                if (e == mc.player) continue;
                boolean on = (e instanceof PlayerEntity && players.get())
                    || (e instanceof LivingEntity && !(e instanceof PlayerEntity) && mobs.get())
                    || (e instanceof ItemEntity && items.get());
                e.setGlowing(on);
            }
        }
        @Override public void onDisable(MinecraftClient mc) {
            if (mc.world == null) return;
            for (Entity e : mc.world.getEntities()) if (e != mc.player) e.setGlowing(false);
        }
    }

    static class Zoom extends Module {
        final Setting.Num fov = num("Zoom FOV", 30, 30, 110);
        private Integer saved;
        Zoom() { super("Zoom", "Render"); }
        @Override public void onEnable(MinecraftClient mc) { saved = mc.options.getFov().getValue(); }
        @Override public void onTick(MinecraftClient mc) { mc.options.getFov().setValue((int) fov.get()); }
        @Override public void onDisable(MinecraftClient mc) {
            if (saved != null) mc.options.getFov().setValue(saved);
            saved = null;
        }
    }
}
