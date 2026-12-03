package xyz.samiker.pointblank_recipe.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import xyz.samiker.pointblank_recipe.config.ModConfig;

import java.util.List;

@Mixin(RecipeManager.class)
public class RecipeManagerMixin {
  @ModifyVariable(
          method = "apply(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
          at = @At("HEAD"),
          argsOnly = true
  )
  private RecipeMap filterVpbRecipes(RecipeMap original) {
    if (!ModConfig.load().disableVPBWorkbench) return original;

    List<RecipeHolder<?>> filtered = original.values().stream()
            .filter(holder -> !shouldDisable(holder))
            .toList();

    return RecipeMap.create(filtered);
  }

  @Unique
  private static boolean shouldDisable(RecipeHolder<?> holder) {
    Identifier id = holder.id().identifier(); 
    if (id.getNamespace().equals("pointblank") && id.getPath().equals("printer")) {
      return true;
    }
    
    Identifier typeId = BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType());
    return typeId != null && typeId.toString().equals("pointblank:default");
  }
}