package camfija.mixin;

import camfija.CamFija;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Shadow private Entity focusedEntity;
    @Shadow private float cameraY;
    @Shadow private float lastCameraY;

    @Unique private float camfija$alto;
    @Unique private int camfija$combate;

    @Inject(method = "updateEyeHeight", at = @At("TAIL"))
    private void camfija$altura(CallbackInfo ci) {
        if (!(focusedEntity instanceof PlayerEntity p)
                || !p.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            camfija$combate = 0;
            return;
        }
        // Sigue activo 15 ticks despues de tocar el piso, asi los toques cortos no hunden la vista
        if (p.isFallFlying() || !p.isOnGround()) {
            if (camfija$combate == 0) camfija$alto = lastCameraY;
            camfija$combate = 15;
        } else if (camfija$combate > 0) {
            camfija$combate--;
        }
        if (camfija$combate == 0) return;

        float real = p.getStandingEyeHeight();
        if (!CamFija.fija) {
            cameraY = real;
            lastCameraY = real;
            return;
        }

        float antes = camfija$alto;
        // Se acerca a 1.27 poco a poco, sin saltos
        camfija$alto += MathHelper.clamp(1.27f - camfija$alto, -0.08f, 0.08f);

        // Si hay telarana o bloque, la camara baja justo por debajo (nunca bajo el ojo real)
        float tope = camfija$alto;
        for (double h = real; h <= camfija$alto + 0.11; h += 0.05) {
            BlockPos pos = BlockPos.ofFloored(p.getX(), p.getY() + h, p.getZ());
            BlockState estado = p.getWorld().getBlockState(pos);
            if (estado.isOf(Blocks.COBWEB) || !estado.getCollisionShape(p.getWorld(), pos).isEmpty()
                    && !p.getWorld().isSpaceEmpty(p, Box.of(new Vec3d(p.getX(), p.getY() + h, p.getZ()), 0.1, 0.1, 0.1))) {
                tope = (float) Math.max(real, h - 0.15);
                break;
            }
        }
        if (tope < camfija$alto) {
            camfija$alto = tope;
            antes = Math.min(antes, tope);
        }
        lastCameraY = antes;
        cameraY = camfija$alto;
    }
}
