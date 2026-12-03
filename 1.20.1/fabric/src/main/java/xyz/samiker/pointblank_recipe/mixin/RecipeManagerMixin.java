package xyz.samiker.pointblank_recipe.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.samiker.pointblank_recipe.config.ModConfig;

import java.util.Map;

@Mixin(RecipeManager.class)
public class RecipeManagerMixin {
  @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
  private void onApply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager, ProfilerFiller profilerFiller, CallbackInfo ci) {
    if (!ModConfig.load().disableVPBWorkbench) return;

    map.entrySet().removeIf(entry -> {
      ResourceLocation id = entry.getKey();
      
      if (id.getNamespace().equals("pointblank") && id.getPath().equals("printer")) {
        return true;
      }
      
      if (entry.getValue().isJsonObject()) {
        JsonObject json = entry.getValue().getAsJsonObject();
        if (json.has("type") && json.get("type").getAsString().equals("pointblank:default")) {
          return true;
        }
      }
      return false;
    });
  }
}