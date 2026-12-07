package io.github.emberbocor.animalgearstands.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class StandBlockEntity extends BlockEntity implements Clearable {
    private static final String DISPLAY_ITEM = "DisplayItem";
    private static final String DISPLAY_ITEM_VERSION = "DisplayItemDataVersion";
    private static final int MINECRAFT_1_21_1_DATA_VERSION = 3955;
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

    @Override
    public void clearContent() {
        this.displayItem = ItemStack.EMPTY;
        this.setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        // Clone move snapshots the item and sets UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS on the source.
        if (this.level instanceof ServerLevel server && !this.displayItem.isEmpty()) {
            ItemStack displayed = this.displayItem;
            this.clearContent();
            Block.popResource(server, pos, displayed);
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int sourceVersion = input.getIntOr(DISPLAY_ITEM_VERSION, MINECRAFT_1_21_1_DATA_VERSION);
        int targetVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        // The chunk fixer cannot see DisplayItem. Use the version stored beside the stack when upgrading it.
        Codec<ItemStack> codec = sourceVersion < targetVersion ? Codec.PASSTHROUGH.flatXmap(
                item -> upgradeItem(item, sourceVersion, targetVersion),
                stack -> DataResult.error(() -> "Use the current item codec to save a stand")) : ItemStack.OPTIONAL_CODEC;
        this.displayItem = input.read(DISPLAY_ITEM, codec).orElse(ItemStack.EMPTY);
    }

    private static <T> DataResult<ItemStack> upgradeItem(Dynamic<T> item, int sourceVersion, int targetVersion) {
        Dynamic<?> upgraded = DataFixers.getDataFixer().update(References.ITEM_STACK, item.convert(NbtOps.INSTANCE),
                sourceVersion, targetVersion);
        return ItemStack.OPTIONAL_CODEC.parse(upgraded.convert(item.getOps()));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.displayItem.isEmpty()) {
            output.store(DISPLAY_ITEM, ItemStack.CODEC, this.displayItem);
            output.putInt(DISPLAY_ITEM_VERSION, SharedConstants.getCurrentVersion().dataVersion().version());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveWithoutMetadata(registries);
        if (this.displayItem.isEmpty()) {
            // Clients that skip an empty update tag still need to clear the display.
            tag.put(DISPLAY_ITEM, new CompoundTag());
            tag.putInt(DISPLAY_ITEM_VERSION, SharedConstants.getCurrentVersion().dataVersion().version());
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
