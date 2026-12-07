package io.github.emberbocor.animalgearstands.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class StandBlockEntity extends BlockEntity implements Clearable {
    private static final String DISPLAY_ITEM = "DisplayItem";
    private ItemStack displayItem = ItemStack.EMPTY;

    public StandBlockEntity(BlockPos pos, BlockState state) {
        super(Stands.blockEntityType(), pos, state);
    }

    public ItemStack displayItem() {
        return this.displayItem;
    }

    ItemStack replaceItem(ServerLevel level, ItemStack replacement) {
        ItemStack previous = this.displayItem;
        this.displayItem = replacement;
        this.setChanged();
        BlockState state = this.getBlockState();
        level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        return previous;
    }

    // Clone snapshots block entity data before clearing the source and replacing the block.
    @Override
    public void clearContent() {
        this.displayItem = ItemStack.EMPTY;
        this.setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.displayItem = ItemStack.parseOptional(registries, tag.getCompound(DISPLAY_ITEM));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.displayItem.isEmpty()) {
            tag.put(DISPLAY_ITEM, this.displayItem.save(registries));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveWithoutMetadata(registries);
        if (this.displayItem.isEmpty()) {
            // Clients that skip an empty update tag still need to clear the display.
            tag.put(DISPLAY_ITEM, new CompoundTag());
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
