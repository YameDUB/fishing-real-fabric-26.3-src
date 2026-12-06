package com.example.fishingreal.mixin;

import com.example.fishingreal.FishingRealMod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(FishingBobberEntity.class)
public abstract class FishingBobberEntityMixin {

    @WrapOperation(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"
            )
    )
    private boolean fishingreal$spawnLiveFish(World world, Entity entity, Operation<Boolean> original) {
        if (world instanceof ServerWorld serverWorld && entity instanceof ItemEntity itemEntity) {
            Optional<EntityType<?>> entityTypeOpt = FishingRealMod.getEntityForItem(itemEntity.getStack().getItem());

            if (entityTypeOpt.isPresent()) {
                Entity fish = entityTypeOpt.get().create(serverWorld, SpawnReason.TRIGGERED);
                if (fish != null) {
                    fish.refreshPositionAndAngles(
                            itemEntity.getX(),
                            itemEntity.getY(),
                            itemEntity.getZ(),
                            serverWorld.getRandom().nextFloat() * 360.0F,
                            0.0F
                    );

                    fish.setVelocity(itemEntity.getVelocity());

                    if (fish instanceof MobEntity mob) {
                        mob.initialize(
                                serverWorld,
                                serverWorld.getLocalDifficulty(mob.getBlockPos()),
                                SpawnReason.TRIGGERED,
                                null
                        );
                    }

                    return original.call(world, fish);
                }
            }
        }

        return original.call(world, entity);
    }
}
