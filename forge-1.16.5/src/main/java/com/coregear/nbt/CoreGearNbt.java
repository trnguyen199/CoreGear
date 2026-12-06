package com.coregear.nbt;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CoreGearNbt {
    public static final String MAGNET_ACTIVE_KEY = "CoreGearMagnetActive";
    public static final String MAGNET_FILTER_KEY = "CoreGearMagnetFilter";
    public static final String SOCKETS_KEY = "CoreGearSockets";

    private CoreGearNbt() {
    }

    public static boolean isMagnetActive(ItemStack stack) {
        CompoundNBT nbt = stack.getTag();
        return nbt != null && nbt.getBoolean(MAGNET_ACTIVE_KEY);
    }

    public static boolean isMagnetFilterEnabled(ItemStack stack) {
        CompoundNBT nbt = stack.getTag();
        return nbt != null && nbt.getBoolean(MAGNET_FILTER_KEY);
    }

    public static void setMagnetState(ItemStack stack, boolean active, boolean filterEnabled) {
        CompoundNBT nbt = stack.getOrCreateTag();
        nbt.putBoolean(MAGNET_ACTIVE_KEY, active);
        nbt.putBoolean(MAGNET_FILTER_KEY, filterEnabled);
    }

    public static List<String> getSockets(ItemStack stack) {
        CompoundNBT nbt = stack.getTag();
        if (nbt == null || !nbt.contains(SOCKETS_KEY, Constants.NBT.TAG_LIST)) {
            return Collections.emptyList();
        }
        ListNBT list = nbt.getList(SOCKETS_KEY, Constants.NBT.TAG_STRING);
        List<String> cores = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            cores.add(list.getString(i));
        }
        return cores;
    }

    public static void addSocket(ItemStack stack, String coreId) {
        CompoundNBT nbt = stack.getOrCreateTag();
        ListNBT list = nbt.contains(SOCKETS_KEY, Constants.NBT.TAG_LIST)
                ? nbt.getList(SOCKETS_KEY, Constants.NBT.TAG_STRING)
                : new ListNBT();
        list.add(StringNBT.valueOf(coreId));
        nbt.put(SOCKETS_KEY, list);
    }

    public static boolean hasSocket(ItemStack stack, String coreId) {
        return getSockets(stack).contains(coreId);
    }

    public static int countSocket(ItemStack stack, String coreId) {
        int count = 0;
        for (String s : getSockets(stack)) {
            if (s.equals(coreId)) {
                count++;
            }
        }
        return count;
    }
}
