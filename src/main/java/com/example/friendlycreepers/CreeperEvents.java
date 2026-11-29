package com.example.friendlycreepers;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.UUID;

public class CreeperEvents {
    private static final String LOVE = "FcLoveTicks";
    private static final String FEEDER = "FcFeeder";
    private static final String COOLDOWN = "FcCooldown";

    private static final int LOVE_TICKS = 600;      // 30 s para encontrar pareja
    private static final int COOLDOWN_TICKS = 6000; // 5 min entre crías
    private static final int BABY_AGE = -24000;     // 20 min hasta ser adulto

    private static boolean holdsApple(Player p) {
        return p.getMainHandItem().is(Items.APPLE) || p.getOffhandItem().is(Items.APPLE);
    }

    /** Un creeper no puede fijar como objetivo a un jugador con manzana en la mano. */
    @SubscribeEvent
    public void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Creeper && event.getNewTarget() instanceof Player p && holdsApple(p)) {
            event.setNewTarget(null);
        }
    }

    /** Dar una manzana a un creeper salvaje lo pone "en celo". */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Creeper creeper) || !event.getItemStack().is(Items.APPLE)) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (!(event.getLevel() instanceof ServerLevel sl)) return;

        CompoundTag data = creeper.getPersistentData();
        if (data.getInt(LOVE) > 0 || data.getInt(COOLDOWN) > 0) return;

        Player player = event.getEntity();
        data.putInt(LOVE, LOVE_TICKS);
        data.putUUID(FEEDER, player.getUUID());
        if (!player.getAbilities().instabuild) event.getItemStack().shrink(1);
        hearts(sl, creeper);
    }

    @SubscribeEvent
    public void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Creeper creeper)) return;
        if (!(creeper.level() instanceof ServerLevel sl)) return;

        CompoundTag data = creeper.getPersistentData();
        int love = data.getInt(LOVE);
        boolean calm = love > 0;

        if (creeper.getTarget() instanceof Player p && holdsApple(p)) {
            creeper.setTarget(null);
            calm = true;
        }
        if (calm) creeper.setSwellDir(-1); // cancela la mecha

        int cd = data.getInt(COOLDOWN);
        if (cd > 0) data.putInt(COOLDOWN, cd - 1);

        if (love <= 0) return;
        data.putInt(LOVE, love - 1);

        List<Creeper> mates = sl.getEntitiesOfClass(Creeper.class, creeper.getBoundingBox().inflate(8.0D),
                c -> c != creeper && c.isAlive() && c.getPersistentData().getInt(LOVE) > 0);
        if (mates.isEmpty()) return;
        Creeper mate = mates.get(0);

        if (creeper.distanceToSqr(mate) > 4.0D) {
            if (creeper.tickCount % 10 == 0) creeper.getNavigation().moveTo(mate, 1.0D);
            return;
        }

        // ¡Cría!
        UUID owner = data.hasUUID(FEEDER) ? data.getUUID(FEEDER) : null;
        data.putInt(LOVE, 0);
        data.putInt(COOLDOWN, COOLDOWN_TICKS);
        mate.getPersistentData().putInt(LOVE, 0);
        mate.getPersistentData().putInt(COOLDOWN, COOLDOWN_TICKS);

        TamedCreeper baby = ModEntities.TAMED_CREEPER.get().create(sl);
        if (baby != null) {
            baby.setAge(BABY_AGE);
            baby.setTame(true);
            if (owner != null) baby.setOwnerUUID(owner);
            baby.moveTo(creeper.getX(), creeper.getY(), creeper.getZ(), 0.0F, 0.0F);
            sl.addFreshEntity(baby);
            sl.addFreshEntity(new ExperienceOrb(sl, creeper.getX(), creeper.getY(), creeper.getZ(),
                    1 + creeper.getRandom().nextInt(7)));
            hearts(sl, baby);
        }
    }

    private static void hearts(ServerLevel sl, net.minecraft.world.entity.Entity e) {
        sl.sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + 1.0D, e.getZ(), 7, 0.5D, 0.5D, 0.5D, 0.02D);
    }
}
