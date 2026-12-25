package com.example.randomevents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

public final class BuiltinEvents {
    private BuiltinEvents() {
    }

    public static void registerAll() {
        EventManager.register(new RandomEvent(
                "treasure_drop", "宝藏空投", "附近落下了装满物资的宝箱",
                10, BuiltinEvents::treasureDrop));

        EventManager.register(new RandomEvent(
                "diamond_rain", "天降横财", "钻石与金锭从天而降",
                8, BuiltinEvents::itemRain));

        EventManager.register(new RandomEvent(
                "slime_rain", "史莱姆雨", "一大群软萌史莱姆蹦了出来",
                10, BuiltinEvents::slimeRain));

        EventManager.register(new RandomEvent(
                "chicken_storm", "鸡群风暴", "天空中下起了咯咯哒的鸡",
                10, BuiltinEvents::chickenStorm));

        EventManager.register(new RandomEvent(
                "gravity_party", "失重派对", "重力暂时失效，尽情蹦跳吧",
                8, BuiltinEvents::gravityParty));

        EventManager.register(new RandomEvent(
                "zombie_siege", "尸潮来袭", "亡灵怪物包围了过来，准备战斗",
                9, BuiltinEvents::zombieSiege));

        EventManager.register(new RandomEvent(
                "lucky_blessing", "幸运祝福", "生命恢复、伤害吸收与好运降临",
                9, BuiltinEvents::luckyBlessing));

        EventManager.register(new RandomEvent(
                "animal_carnival", "动物狂欢", "一大群可爱动物聚集了过来",
                8, BuiltinEvents::animalCarnival));

        EventManager.register(new RandomEvent(
                "speed_festival", "疾风狂奔", "速度与挖掘速度大幅提升",
                8, BuiltinEvents::speedFestival));

        EventManager.register(new RandomEvent(
                "thunder_spectacle", "雷霆万钧", "雷暴降临，闪电在四周炸裂",
                7, BuiltinEvents::thunderSpectacle));

        EventManager.register(new RandomEvent(
                "xp_fountain", "经验喷泉", "经验值如泉水般喷涌而出",
                9, BuiltinEvents::xpFountain));

        EventManager.register(new RandomEvent(
                "pillager_raid", "掠夺者来袭", "装备弩箭的掠夺者小队出现了",
                6, BuiltinEvents::pillagerRaid));
    }

    private static void treasureDrop(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        int count = 1 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius);
            if (!world.getBlockState(pos).isAir()) {
                pos = pos.up();
            }
            world.setBlockState(pos, Blocks.CHEST.getDefaultState());
            if (world.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                List<ItemStack> loot = new ArrayList<>();
                loot.add(new ItemStack(Items.DIAMOND, 2 + random.nextInt(4)));
                loot.add(new ItemStack(Items.IRON_INGOT, 6 + random.nextInt(10)));
                loot.add(new ItemStack(Items.GOLD_INGOT, 4 + random.nextInt(8)));
                loot.add(new ItemStack(Items.EMERALD, 2 + random.nextInt(4)));
                loot.add(new ItemStack(Items.ENDER_PEARL, 2 + random.nextInt(3)));
                loot.add(new ItemStack(Items.GOLDEN_APPLE, 1 + random.nextInt(2)));
                loot.add(new ItemStack(Items.BREAD, 4 + random.nextInt(5)));
                loot.add(new ItemStack(Items.OBSIDIAN, 4 + random.nextInt(5)));
                for (int slot = 0; slot < loot.size() && slot < chest.size(); slot++) {
                    chest.setStack(slot, loot.get(slot));
                }
            }
            world.spawnParticles(ParticleTypes.FIREWORK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 40, 0.6, 0.8, 0.6, 0.05);
        }
    }

    private static void itemRain(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        Item[] pool = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.REDSTONE, Items.AMETHYST_SHARD};
        for (int i = 0; i < 32; i++) {
            double x = player.getX() + (random.nextDouble() - 0.5) * 20.0;
            double z = player.getZ() + (random.nextDouble() - 0.5) * 20.0;
            double y = player.getY() + 16.0 + random.nextInt(8);
            ItemStack stack = new ItemStack(pool[random.nextInt(pool.length)], 1);
            ItemEntity item = new ItemEntity(world, x, y, z, stack);
            item.setVelocity(0.0, -0.1, 0.0);
            world.spawnEntity(item);
        }
    }

    private static void slimeRain(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        for (int i = 0; i < 12; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius);
            SlimeEntity slime = spawn(EntityType.SLIME, world, pos, random);
            if (slime != null) {
                slime.setSize(1 + random.nextInt(2), true);
                slime.setVelocity((random.nextDouble() - 0.5) * 0.4, 0.6, (random.nextDouble() - 0.5) * 0.4);
            }
        }
    }

    private static void chickenStorm(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        for (int i = 0; i < 24; i++) {
            double x = player.getX() + (random.nextDouble() - 0.5) * 24.0;
            double z = player.getZ() + (random.nextDouble() - 0.5) * 24.0;
            double y = player.getY() + 8.0 + random.nextInt(8);
            BlockPos pos = new BlockPos((int) x, (int) y, (int) z);
            spawn(ChickenEntity.class, EntityType.CHICKEN, world, pos, random);
        }
    }

    private static void gravityParty(ServerPlayerEntity player, Random random) {
        for (ServerPlayerEntity p : nearbyPlayers(player)) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 20, 3));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 20 * 20, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 20, 1));
            p.setVelocity(p.getVelocity().add(0.0, 0.9, 0.0));
            p.velocityModified = true;
            ServerWorld world = p.getServerWorld();
            world.spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.5, p.getZ(), 30, 0.5, 0.5, 0.5, 0.05);
        }
    }

    private static void zombieSiege(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        for (int i = 0; i < 8; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius);
            ZombieEntity zombie = spawn(ZombieEntity.class, EntityType.ZOMBIE, world, pos, random);
            if (zombie != null) {
                if (i % 3 == 0) {
                    zombie.setBaby(true);
                }
                if (random.nextFloat() < 0.4f) {
                    zombie.equipStack(EquipmentSlot.MAINHAND, new ItemStack(random.nextBoolean() ? Items.IRON_SWORD : Items.IRON_SHOVEL));
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius);
            SkeletonEntity skeleton = spawn(SkeletonEntity.class, EntityType.SKELETON, world, pos, random);
            if (skeleton != null) {
                skeleton.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            }
        }
    }

    private static void luckyBlessing(ServerPlayerEntity player, Random random) {
        for (ServerPlayerEntity p : nearbyPlayers(player)) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 30 * 20, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 90 * 20, 2));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 120 * 20, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 6 * 20, 0));
            p.getInventory().offerOrDrop(new ItemStack(Items.GOLDEN_APPLE, 2));
            p.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.0, p.getZ(), 40, 0.6, 0.8, 0.6, 0.02);
        }
    }

    private static void animalCarnival(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        EntityType<?>[] types = {
                EntityType.SHEEP, EntityType.COW, EntityType.PIG, EntityType.RABBIT,
                EntityType.CAT, EntityType.HORSE, EntityType.FOX, EntityType.PANDA
        };
        for (int i = 0; i < 18; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius);
            EntityType<?> type = types[random.nextInt(types.length)];
            spawn(AnimalEntity.class, type, world, pos, random);
        }
    }

    private static void speedFestival(ServerPlayerEntity player, Random random) {
        for (ServerPlayerEntity p : nearbyPlayers(player)) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 45 * 20, 2));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 45 * 20, 1));
        }
    }

    private static void thunderSpectacle(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        RandomEventScheduler.runCommand(world.getServer(), "weather thunder 6000");
        RandomEventScheduler.scheduleWeatherRestore(world.getServer(), 20 * 240L);

        for (int i = 0; i < 14; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius + 8);
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
            if (bolt != null) {
                bolt.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
                bolt.setCosmetic(true);
                world.spawnEntity(bolt);
            }
        }
        for (ServerPlayerEntity p : nearbyPlayers(player)) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 60 * 20, 0));
        }
    }

    private static void xpFountain(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        for (ServerPlayerEntity p : nearbyPlayers(player)) {
            p.addExperience(80 + random.nextInt(80));
        }
        for (int i = 0; i < 36; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double speed = 0.15 + random.nextDouble() * 0.35;
            Vec3d center = player.getPos();
            ExperienceOrbEntity orb = new ExperienceOrbEntity(world, center.x, center.y + 1.0, center.z, 5 + random.nextInt(10));
            orb.setVelocity(Math.cos(angle) * speed, 0.4 + random.nextDouble() * 0.3, Math.sin(angle) * speed);
            world.spawnEntity(orb);
        }
    }

    private static void pillagerRaid(ServerPlayerEntity player, Random random) {
        ServerWorld world = player.getServerWorld();
        for (int i = 0; i < 5; i++) {
            BlockPos pos = groundNear(world, player.getBlockPos(), random, ModConfig.data.radius + 4);
            PillagerEntity pillager = spawn(PillagerEntity.class, EntityType.PILLAGER, world, pos, random);
            if (pillager != null) {
                pillager.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
            }
        }
    }

    private static List<ServerPlayerEntity> nearbyPlayers(ServerPlayerEntity center) {
        List<ServerPlayerEntity> result = new ArrayList<>();
        double maxSq = ModConfig.data.radius * ModConfig.data.radius * 2.25;
        for (ServerPlayerEntity other : center.getServerWorld().getPlayers()) {
            if (other.squaredDistanceTo(center) <= maxSq) {
                result.add(other);
            }
        }
        if (result.isEmpty()) {
            result.add(center);
        }
        return result;
    }

    private static BlockPos groundNear(ServerWorld world, BlockPos center, Random random, int radius) {
        int r = Math.max(4, radius);
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = center.getX() + random.nextInt(r * 2 + 1) - r;
            int z = center.getZ() + random.nextInt(r * 2 + 1) - r;
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y > world.getBottomY() + 1 && y < world.getTopY() - 1) {
                return new BlockPos(x, y, z);
            }
        }
        return center.up();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> T spawn(EntityType<?> rawType, ServerWorld world, BlockPos pos, Random random) {
        return spawn((Class<T>) Entity.class, rawType, world, pos, random);
    }

    private static <T extends Entity> T spawn(Class<T> expected, EntityType<?> type, ServerWorld world, BlockPos pos, Random random) {
        Entity entity = type.create(world);
        if (entity == null) {
            return null;
        }
        entity.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
        if (entity instanceof MobEntity mob) {
            mob.initialize(world, world.getLocalDifficulty(entity.getBlockPos()), SpawnReason.EVENT, null, null);
        }
        world.spawnEntity(entity);
        if (expected.isInstance(entity)) {
            return expected.cast(entity);
        }
        return null;
    }
}
