package com.coregear.recipe;

import com.coregear.CoreGearMod;
import com.coregear.component.CoreGearComponents;
import com.coregear.component.SocketData;
import com.coregear.registry.ModItems;
import com.coregear.registry.ModRecipes;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Crafting Table recipe that removes all socketed Upgrade Cores from an item using a Core Extractor.
 */
public class CoreExtractionRecipe extends SpecialCraftingRecipe {
    public CoreExtractionRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        boolean foundExtractor = false;
        boolean foundSocketed = false;

        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.isOf(ModItems.CORE_EXTRACTOR)) {
                if (foundExtractor) return false;
                foundExtractor = true;
            } else {
                SocketData data = stack.getOrDefault(CoreGearComponents.SOCKET_DATA, SocketData.EMPTY);
                if (data.cores().isEmpty() || foundSocketed) {
                    return false;
                }
                foundSocketed = true;
            }
        }
        return foundExtractor && foundSocketed;
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        for (int i = 0; i < input.getSize(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty() || stack.isOf(ModItems.CORE_EXTRACTOR)) {
                continue;
            }
            ItemStack result = stack.copyWithCount(1);
            result.remove(CoreGearComponents.SOCKET_DATA);

            AttributeModifiersComponent attrs = result.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (attrs != null) {
                List<AttributeModifiersComponent.Entry> kept = new ArrayList<>();
                for (AttributeModifiersComponent.Entry entry : attrs.modifiers()) {
                    var id = entry.modifier().id();
                    if (!(CoreGearMod.MOD_ID.equals(id.getNamespace()) && id.getPath().startsWith("socket_"))) {
                        kept.add(entry);
                    }
                }
                result.set(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        new AttributeModifiersComponent(kept, attrs.showInTooltip()));
            }
            return result;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CORE_EXTRACTION_SERIALIZER;
    }
}
