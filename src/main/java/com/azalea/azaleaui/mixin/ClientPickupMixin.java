package com.azalea.azaleaui.mixin;

import com.azalea.azaleaui.IslandHud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPickupMixin {

    // 🔒 防抖锁：记录上一次捡起的实体ID和时间
    @Unique private int lastEntityId = -1;
    @Unique private long lastPickupTime = 0;

    @Inject(method = "onItemPickupAnimation", at = @At("HEAD"))
    private void onPickup(ItemPickupAnimationS2CPacket packet, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        int entityId = packet.getEntityId();
        int collectorId = packet.getCollectorEntityId();

        // 只处理玩家自己的拾取
        if (collectorId == client.player.getId()) {
            long now = System.currentTimeMillis();

            // 🛡️ 严格防抖：如果同一个物品实体在 200ms 内再次触发，直接忽略
            // 这完美解决了 "扔出64个捡回来变128个" 的问题
            if (entityId == lastEntityId && (now - lastPickupTime) < 200) {
                return;
            }

            lastEntityId = entityId;
            lastPickupTime = now;

            Entity entity = client.world.getEntityById(entityId);
            if (entity instanceof ItemEntity itemEntity) {
                ItemStack stack = itemEntity.getStack().copy();

                // 优先信任服务器数据包的数量
                int amount = packet.getStackAmount();
                if (amount > 0) {
                    stack.setCount(amount);
                } else {
                    // 回退方案
                    stack.setCount(stack.getCount());
                }

                IslandHud.INSTANCE.onPickup(stack);
            }
        }
    }
}