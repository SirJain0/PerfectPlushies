package io.github.sirjain0.perfectplushies.init;

import com.nyfaria.perfectplushieapi.api.PlushieStore;
import com.nyfaria.perfectplushieapi.init.PlushieItemInit;
import com.nyfaria.perfectplushieapi.registration.RegistrationProvider;
import com.nyfaria.perfectplushieapi.registration.RegistryObject;
import io.github.sirjain0.perfectplushies.Constants;
import io.github.sirjain0.perfectplushies.registration.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Init
public class ItemInit {
    public static final RegistrationProvider<Item> ITEMS = RegistrationProvider.get(Registries.ITEM, Constants.MODID);

    public static final RegistrationProvider<CreativeModeTab> CREATIVE_MODE_TABS = RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, Constants.MODID);
    public static final RegistryObject<CreativeModeTab, CreativeModeTab> PERFECT_PLUSHIES_TAB = CREATIVE_MODE_TABS.register("perfectplushies", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .icon(() -> new ItemStack(itemOrAir(BlockInit.RED_FOX_PLUSHIE.getId())))
            .displayItems(
                    (itemDisplayParameters, output) -> {
                        // Resolve through BuiltInRegistries instead of RegistryObject#get.
                        // The creative tab can be rebuilt before every RegistryObject is
                        // bound, which used to throw "Registry Object not present" and
                        // crash the client when opening the creative inventory (issue #16).
                        PlushieStore.plushieBlocks.stream()
                                .filter(b -> b.getId().getNamespace().equals(Constants.MODID))
                                .map(b -> itemOrAir(b.getId()))
                                .filter(item -> item != Items.AIR)
                                .forEach(item -> output.accept(new ItemStack(item)));
                        PlushieStore.playerBlocks.stream()
                                .filter(b -> b.getId().getNamespace().equals(Constants.MODID))
                                .map(b -> itemOrAir(b.getId()))
                                .filter(item -> item != Items.AIR)
                                .forEach(item -> output.accept(new ItemStack(item)));
                        Item spawnEgg = itemOrAir(PlushieItemInit.WANDERING_TRADER_SPAWN_EGG.getId());
                        if (spawnEgg != Items.AIR) {
                            output.accept(new ItemStack(spawnEgg));
                        }
                    }).title(Component.translatable("itemGroup.perfectplushies.tab"))
            .build());

    /** Looks up an item without assuming its RegistryObject has been bound yet. */
    private static Item itemOrAir(ResourceLocation id) {
        return BuiltInRegistries.ITEM.get(id);
    }

    public static Item.Properties getItemProperties() {
        return new Item.Properties();
    }


}
