
package net;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BundleContents;
import org.jspecify.annotations.NonNull;

import static net.minecraft.core.component.DataComponents.*;
import static net.minecraft.world.item.component.BundleContents.*;

public class example extends Item {

    public example(Properties properties) {
        super(properties.component(BUNDLE_CONTENTS, EMPTY));

    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack itemStack, @NonNull ItemStack itemStack2, @NonNull Slot slot, @NonNull ClickAction clickAction, @NonNull Player player, @NonNull SlotAccess slotAccess) {
        BundleContents bundleContents = itemStack.get(BUNDLE_CONTENTS);
        DataComponentMap baseItemComponents = itemStack.getItem().getDefaultInstance().getComponents();
        DataComponentMap copiedItemComponents = itemStack2.getComponents();
        if (clickAction == ClickAction.PRIMARY && itemStack2.isEmpty() && (bundleContents == null)) {
            toggleSelectedItem(itemStack, -1);
            return false;
        } else {
            if (bundleContents == null) {
                return false;
            } else {
                BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
                if (clickAction == ClickAction.PRIMARY) {
                    if (slot.allowModification(player) && mutable.tryInsert(itemStack2) > 0 ) {
                        itemStack.applyComponents(copiedItemComponents);
                        itemStack.set(BUNDLE_CONTENTS, bundleContents);
                        playInsertSound(player);
                    } else {
                        playInsertFailSound(player);
                    }
                    itemStack.set(BUNDLE_CONTENTS, mutable.toImmutable());
                    this.broadcastChangesOnContainerMenu(player);
                    return true;
                } else
                if (clickAction == ClickAction.SECONDARY && itemStack2.isEmpty()) {
                    if (slot.allowModification(player)) {
                        ItemStack itemStack3 = mutable.removeOne();
                        if (itemStack3 != null) {
                            playRemoveOneSound(player);
                            slotAccess.set(itemStack3);
                            itemStack.applyComponents(baseItemComponents);
                            itemStack.set(BUNDLE_CONTENTS, mutable.toImmutable());
                            this.broadcastChangesOnContainerMenu(player);
                            return true;
                        } else {
                            toggleSelectedItem(itemStack, -1);
                            return false;
                        }
                    }
                }
            }
        }
        return false;
    }


    public static void toggleSelectedItem(ItemStack itemStack, int i) {
        BundleContents bundleContents = itemStack.get(BUNDLE_CONTENTS);
        if (bundleContents != null) {
            BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
            mutable.toggleSelectedItem(i);
            itemStack.set(BUNDLE_CONTENTS, mutable.toImmutable());
        }
    }


    private static void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);

    }

    private static void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertFailSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
    }

    private void broadcastChangesOnContainerMenu(Player player) {
        AbstractContainerMenu abstractContainerMenu = player.containerMenu;
        if (abstractContainerMenu != null) {
            abstractContainerMenu.slotsChanged(player.getInventory());
        }
    }
}

