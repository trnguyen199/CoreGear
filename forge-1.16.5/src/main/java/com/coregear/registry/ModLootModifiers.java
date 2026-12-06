package com.coregear.registry;

import com.coregear.CoreGearMod;
import com.coregear.effect.AutoSmeltLootModifier;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<GlobalLootModifierSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.LOOT_MODIFIER_SERIALIZERS, CoreGearMod.MOD_ID);

    public static final RegistryObject<GlobalLootModifierSerializer<?>> AUTO_SMELT =
            SERIALIZERS.register("auto_smelt", AutoSmeltLootModifier.Serializer::new);

    private ModLootModifiers() {
    }
}
