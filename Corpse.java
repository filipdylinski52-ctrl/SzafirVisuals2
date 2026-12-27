package pl.szafir;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import java.util.*;

// widoczna tylko u ciebie kopia zabitego gracza, która się przewraca
public class Corpse {
    private static final Map<OtherClientPlayerEntity, Integer> list = new HashMap<>();
    private static int nextId = -424242;

    static void spawn(ClientWorld w, AbstractClientPlayerEntity t) {
        SkinTextures skin = t.getSkinTextures();
        var c = new OtherClientPlayerEntity(w, new GameProfile(UUID.randomUUID(), t.getGameProfile().getName())) {
            @Override public SkinTextures getSkinTextures() { return skin; }
            @Override public boolean canHit() { return false; }
            @Override public boolean isPushable() { return false; }
        };
        c.setId(nextId--);
        c.refreshPositionAndAngles(t.getX(), t.getY(), t.getZ(), t.getYaw(), 0);
        c.bodyYaw = c.prevBodyYaw = t.bodyYaw;
        c.headYaw = c.prevHeadYaw = t.bodyYaw;
        for (EquipmentSlot slot : EquipmentSlot.values()) c.equipStack(slot, t.getEquippedStack(slot).copy());
        w.addEntity(c);
        list.put(c, 0);
    }

    static void tick(ClientWorld w) {
        var it = list.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            var c = e.getKey();
            int age = e.getValue() + 1;
            e.setValue(age);
            c.deathTime = Math.min(age, 20);
            if (age > 40 || c.getWorld() != w) {
                if (c.getWorld() == w) w.removeEntity(c.getId(), Entity.RemovalReason.DISCARDED);
                it.remove();
            }
        }
    }
}
