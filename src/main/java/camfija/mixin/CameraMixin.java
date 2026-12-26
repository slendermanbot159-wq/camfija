package camfija.mixin;

import camfija.CamFija;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Shadow private Entity focusedEntity;
    @Shadow private float cameraY;
    @Shadow private float lastCameraY;

    @Inject(method = "updateEyeHeight", at = @At("TAIL"))
    private void camfija$altura(CallbackInfo ci) {
        if (!(focusedEntity instanceof PlayerEntity p)) return;
        if (!p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) return;

        float altura = p.getStandingEyeHeight();
        if (CamFija.fija) {
            // 1.27 = altura al agacharse. Solo se usa si no hay un bloque ahi.
            Vec3d ojo = p.getPos().add(0, 1.27, 0);
            if (p.getWorld().isSpaceEmpty(p, Box.of(ojo, 0.2, 0.2, 0.2))) altura = 1.27f;
        }
        cameraY = altura;
        lastCameraY = altura;
    }
}
