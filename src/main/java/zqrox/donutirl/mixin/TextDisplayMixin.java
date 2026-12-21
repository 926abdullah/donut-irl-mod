package zqrox.donutirl.mixin;

import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zqrox.donutirl.MoneyConverter;

@Mixin(DisplayEntity.TextDisplayEntity.class)
public abstract class TextDisplayMixin {
    @Inject(method = "getText", at = @At("RETURN"), cancellable = true)
    private void donutirl$addIrl(CallbackInfoReturnable<Text> cir) {
        cir.setReturnValue(MoneyConverter.convert(cir.getReturnValue()));
    }
}
