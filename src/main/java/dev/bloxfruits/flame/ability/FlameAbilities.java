package dev.bloxfruits.flame.ability;

import dev.bloxfruits.flame.FlameMod;
import dev.bloxfruits.flame.entity.*;
import dev.bloxfruits.systems.Config;
import dev.bloxfruits.systems.ability.Combat;
import dev.bloxfruits.systems.ability.Motions;
import dev.bloxfruits.systems.ability.TempBlocks;
import dev.bloxfruits.systems.api.FruitKit;
import dev.bloxfruits.systems.api.Move;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public class FlameAbilities implements FruitKit {
    private static final Move[] MOVES = {
            new Move("Fire Bullets", 80, 15), new Move("Fire Column", 160, 25), new Move("Flame Emperor", 300, 40),
            new Move("Fire Flight", 240, 30), new Move("Heat Dash", 80, 15)};

    @Override public Move[] moves() { return MOVES; }
    @Override public int color() { return 0xFFFF7A1A; }

    @Override
    public void cast(ServerPlayer p, int slot) {
        switch (slot) {
            case 0 -> bullets(p);
            case 1 -> column(p);
            case 2 -> new FlameEmperorEntity(FlameMod.EMPEROR.get(), p.level())
                    .launch(p, p.getEyePosition().add(0, 2.5, 0), Vec3.ZERO, 55);
            case 3 -> flight(p);
            case 4 -> dash(p);
        }
    }

    public static void ignite(LivingEntity e, int ticks) {
        e.addEffect(new MobEffectInstance(FlameMod.IGNITED.get(), ticks, 0));
    }

    private void bullets(ServerPlayer p) {
        Motions.schedule(p, 13, age -> {
            if (age % 3 != 0) return;
            Vec3 look = p.getLookAngle();
            new FireBulletEntity(FlameMod.BULLET.get(), p.level())
                    .launch(p, p.getEyePosition().add(look).add(0, -0.25, 0), look.scale(2.2), 20);
            Combat.sound(p, p.position(), SoundEvents.FIRECHARGE_USE, 0.6f, 1.5f);
        });
    }

    private void column(ServerPlayer p) {
        Vec3 aim = p.pick(16, 1f, false).getLocation();
        BlockPos pos = BlockPos.containing(aim.x, aim.y + 0.1, aim.z);
        for (int i = 0; i < 6 && p.level().getBlockState(pos.below()).getCollisionShape(p.level(), pos.below()).isEmpty(); i++)
            pos = pos.below();
        new FireColumnEntity(FlameMod.COLUMN.get(), p.level())
                .launch(p, new Vec3(aim.x, pos.getY(), aim.z), Vec3.ZERO, 24);
    }

    private void flight(ServerPlayer p) {
        Set<UUID> hit = new HashSet<>();
        Combat.sound(p, p.position(), SoundEvents.BLAZE_SHOOT, 1f, 0.7f);
        Motions.mobility(p, 40, age -> {
            // Sneak to brake and drop
            if (p.isShiftKeyDown()) return;
            Combat.push(p, p.getLookAngle().scale(0.9));
            Combat.particles(p, ParticleTypes.FLAME, p.position().add(0, 0.8, 0), 14, 0.3, 0.04);
            for (LivingEntity e : Combat.targets(p, p.getBoundingBox().inflate(2))) {
                if (!hit.add(e.getUUID())) continue;
                Combat.hurt(p, e, 7);
                ignite(e, 60);
            }
        });
    }

    private void dash(ServerPlayer p) {
        Vec3 dir = Combat.flatLook(p);
        Set<UUID> hit = new HashSet<>();
        if (Config.DASH_IFRAMES.get()) Motions.iframes(p, 8);
        Combat.sound(p, p.position(), SoundEvents.BLAZE_SHOOT, 1f, 1.4f);
        Motions.mobility(p, 6, age -> {
            Combat.push(p, dir.scale(age == 5 ? 0.3 : 1.5).add(0, 0.05, 0));
            Combat.particles(p, ParticleTypes.FLAME, p.position().add(0, 0.6, 0), 20, 0.4, 0.02);
            for (LivingEntity e : Combat.targets(p, p.getBoundingBox().inflate(1.5))) {
                if (!hit.add(e.getUUID())) continue;
                Combat.hurt(p, e, 5);
                ignite(e, 40);
            }
        });
    }

    public static void scorch(ServerPlayer p, Vec3 center, int radius) {
        ServerLevel level = p.serverLevel();
        BlockPos c = BlockPos.containing(center);
        BlockState burnt = FlameMod.SCORCHED.get().defaultBlockState();
        for (int x = -radius; x <= radius; x++)
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;
                for (int y = 1; y >= -2; y--) {
                    BlockPos pos = c.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isSolidRender(level, pos) || !level.getBlockState(pos.above()).isAir()) continue;
                    if (state.getDestroySpeed(level, pos) >= 0)
                        TempBlocks.place(level, pos, burnt, 100, p.getUUID());
                    break;
                }
            }
    }
}
