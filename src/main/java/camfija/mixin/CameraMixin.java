package camfija.mixin;

import camfija.CamFija;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Instant sneak: la camara cambia de altura sin animacion
@Mixin(Camera.class)
public class CameraMixin {
    @Shadow private Entity focusedEntity;
    @Shadow private float cameraY;
    @Shadow private float lastCameraY;
    @Unique private int camfija$planeo;

    @Inject(method = "updateEyeHeight", at = @At("TAIL"))
    private void camfija$instantSneak(CallbackInfo ci) {
        if (!CamFija.fija || !(focusedEntity instanceof PlayerEntity p)) return;

        camfija$planeo = p.isFallFlying() ? camfija$planeo + 1 : 0;

        float altura = p.getStandingEyeHeight();
        float anterior = lastCameraY;

        // Un planeo muy corto (menos de 8 ticks) no hunde la vista
        if (p.isFallFlying() && camfija$planeo < 8 && anterior > altura) {
            Vec3d ojo = p.getPos().add(0, anterior, 0);
            // La telarana no tiene colision, por eso se revisa aparte
            boolean tela = p.getWorld().getBlockState(BlockPos.ofFloored(ojo)).isOf(Blocks.COBWEB);
            if (!tela && p.getWorld().isSpaceEmpty(p, Box.of(ojo, 0.2, 0.2, 0.2))) altura = anterior;
        }

        cameraY = altura;
        lastCameraY = altura;
    }
}
