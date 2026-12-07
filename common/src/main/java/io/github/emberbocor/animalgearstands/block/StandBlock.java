package io.github.emberbocor.animalgearstands.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class StandBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final float WOLF_FORWARD_PIXELS = 1.5F;

    private static final MapCodec<StandBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StandKind.CODEC.fieldOf("kind").forGetter(StandBlock::kind), propertiesCodec()
    ).apply(instance, StandBlock::new));

    private static final VoxelShape WOLF_MANNEQUIN_SHAPE = Shapes.or(
            Block.box(5, 2, 3, 11, 10, 16),
            Block.box(3, 9, 1, 13, 16, 19),
            Block.box(4, 9, -4, 12, 18, 5)).move(0, 0, -WOLF_FORWARD_PIXELS / 16.0);
    private static final Map<Direction, VoxelShape> WOLF_SHAPES = directionalShapes(Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16), WOLF_MANNEQUIN_SHAPE));
    private static final Map<Direction, VoxelShape> HORSE_SHAPES = directionalShapes(Shapes.or(
            Block.box(0, 0, 0, 16, 2, 32),
            Block.box(2.5, 2, 5, 13.5, 26, 31),
            Block.box(4.5, 17, -7, 11.5, 40, 12)));
    private static final Map<Direction, VoxelShape> SADDLE_SHAPES = directionalShapes(Shapes.or(
            Block.box(1.5, 0, 1, 14.5, 1.5, 15),
            Block.box(3, 1.5, 2.25, 13, 8.5, 13.75),
            Block.box(1.95, 8.5, 1.75, 14.05, 14.45, 14.25),
            Block.box(2, 11.75, 1, 14, 14.4, 15)));

    private final StandKind kind;

    public StandBlock(StandKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public StandKind kind() {
        return this.kind;
    }

    @Override
    protected MapCodec<StandBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return this.rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (this.kind) {
            case WOLF_ARMOR -> WOLF_SHAPES.get(state.getValue(FACING));
            case HORSE_ARMOR -> HORSE_SHAPES.get(state.getValue(FACING));
            case SADDLE -> SADDLE_SHAPES.get(state.getValue(FACING));
        };
    }

    private static Map<Direction, VoxelShape> directionalShapes(VoxelShape north) {
        VoxelShape east = rotateClockwise(north);
        VoxelShape south = rotateClockwise(east);
        return Map.of(Direction.NORTH, north, Direction.EAST, east, Direction.SOUTH, south,
                Direction.WEST, rotateClockwise(south));
    }

    private static VoxelShape rotateClockwise(VoxelShape shape) {
        VoxelShape result = Shapes.empty();
        for (var box : shape.toAabbs()) {
            result = Shapes.or(result, Shapes.box(1.0 - box.maxZ, box.minY, box.minX,
                    1.0 - box.minZ, box.maxY, box.maxX));
        }
        return result;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StandBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!this.kind.accepts(held)) {
            // Let vanilla try the off-hand before treating an empty main hand as a request to remove the item.
            if (hand == InteractionHand.MAIN_HAND && held.isEmpty() && !this.kind.accepts(player.getOffhandItem())) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof StandBlockEntity stand)) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            ItemStack previous = stand.replaceItem(server, held.consumeAndReturn(1, player));
            returnItem(player, hand, previous);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof StandBlockEntity stand) || stand.displayItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            returnItem(player, InteractionHand.MAIN_HAND, stand.replaceItem(server, ItemStack.EMPTY));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void returnItem(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (player.getItemInHand(hand).isEmpty()) {
            player.setItemInHand(hand, stack);
        } else {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && level instanceof ServerLevel
                && level.getBlockEntity(pos) instanceof StandBlockEntity stand && !stand.displayItem().isEmpty()) {
            ItemStack displayed = stand.displayItem();
            stand.clearContent();
            Block.popResource(level, pos, displayed);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
