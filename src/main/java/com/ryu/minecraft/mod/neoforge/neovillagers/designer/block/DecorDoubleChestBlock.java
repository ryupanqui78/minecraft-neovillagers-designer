package com.ryu.minecraft.mod.neoforge.neovillagers.designer.block;

import java.util.function.Supplier;
import java.util.stream.Stream;

import com.ryu.minecraft.mod.neoforge.neovillagers.designer.helpers.DecoratorHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DecorDoubleChestBlock extends DecorChestBlock {
    
    protected static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 14.0D, 14.0D, 14.0D);
    
    public static final VoxelShape SHAPE_NORTH = Stream.of(Shapes.box(0.9375, 0.5, 0, 1.0625, 0.6875, 0.0625),
            Shapes.box(0.0625, 0, 0.0625, 1, 0.625, 0.9375), Shapes.box(0.0625, 0.5625, 0.0625, 1, 0.875, 0.9375),
            Shapes.box(1, 0, 0.0625, 1.9375, 0.625, 0.9375), Shapes.box(1, 0.5625, 0.0625, 1.9375, 0.875, 0.9375))
            .reduce(Shapes.empty(), (a, b) -> Shapes.join(a, b, BooleanOp.OR));
    private static final VoxelShape SHAPE_SOUTH = DecoratorHelper.rotateShape(Direction.NORTH, Direction.SOUTH,
            DecorDoubleChestBlock.SHAPE_NORTH);
    private static final VoxelShape SHAPE_EAST = DecoratorHelper.rotateShape(Direction.NORTH, Direction.EAST,
            DecorDoubleChestBlock.SHAPE_NORTH);
    private static final VoxelShape SHAPE_WEST = DecoratorHelper.rotateShape(Direction.NORTH, Direction.WEST,
            DecorDoubleChestBlock.SHAPE_NORTH);
    
    /**
     * Returns the direction of the second block occupied by this double chest, relative to the block's position. The second half is always to the right of the
     * chest's front face, which is the clockwise direction of FACING.
     */
    public static Direction getNeighborDirection(BlockState state) {
        return state.getValue(DecorChestBlock.FACING).getClockWise();
    }
    
    private final Supplier<DecorDoubleChestPartBlock> partBlock;
    
    public DecorDoubleChestBlock(Supplier<DecorDoubleChestPartBlock> partBlock, Properties properties) {
        super(properties);
        this.partBlock = partBlock;
    }
    
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        final Direction neighbor = DecorDoubleChestBlock.getNeighborDirection(state);
        final BlockPos neighborPos = pos.relative(neighbor);
        final BlockState neighborState = level.getBlockState(neighborPos);
        // Once placed, the neighbor holds this chest's own part, which also counts.
        final boolean isOwnPart = (neighborState.getBlock() instanceof DecorDoubleChestPartBlock)
                && (neighborState.getValue(DecorDoubleChestPartBlock.FACING) == neighbor.getOpposite());
        return isOwnPart || neighborState.canBeReplaced();
    }
    
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getShape(state);
    }
    
    private VoxelShape getShape(BlockState state) {
        return switch (state.getValue(DecorChestBlock.FACING)) {
        case NORTH -> DecorDoubleChestBlock.SHAPE_NORTH;
        case SOUTH -> DecorDoubleChestBlock.SHAPE_SOUTH;
        case EAST -> DecorDoubleChestBlock.SHAPE_EAST;
        case WEST -> DecorDoubleChestBlock.SHAPE_WEST;
        default -> DecorDoubleChestBlock.SHAPE_NORTH;
        };
    }
    
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return this.getShape(state);
    }
    
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        final BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }
        final Direction neighbor = DecorDoubleChestBlock.getNeighborDirection(state);
        final BlockPos neighborPos = context.getClickedPos().relative(neighbor);
        final BlockState neighborState = context.getLevel().getBlockState(neighborPos);
        if (!neighborState.canBeReplaced(context)) {
            return null;
        }
        return state;
    }
    
    @Override
    protected boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return Block.isShapeFullBlock(this.getShape(state));
    }
    
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        // The part is always clockwise of FACING, so derive FACING from where the part lands. This keeps the chest
        // in one piece, at the cost of its front facing the opposite way.
        final Direction partDir = mirror.mirror(DecorDoubleChestBlock.getNeighborDirection(state));
        return state.setValue(DecorChestBlock.FACING, partDir.getCounterClockWise());
    }
    
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        final Direction neighborDir = DecorDoubleChestBlock.getNeighborDirection(state);
        final BlockPos partPos = pos.relative(neighborDir);
        // Place the part block; FACING on the part points BACK to the main block.
        final BlockState part = this.partBlock.get().defaultBlockState().setValue(DecorDoubleChestPartBlock.FACING,
                neighborDir.getOpposite());
        if (!oldState.is(this)) {
            level.setBlock(partPos, part, Block.UPDATE_ALL);
            return;
        }
        
        // The chest was turned in place, so its part has to move with it.
        final Direction oldNeighborDir = DecorDoubleChestBlock.getNeighborDirection(oldState);
        if (oldNeighborDir == neighborDir) {
            return;
        }
        final BlockState target = level.getBlockState(partPos);
        if ((target != part) && !target.canBeReplaced()) {
            // No room for the part on that side: undo the turn.
            level.setBlock(pos, oldState, Block.UPDATE_ALL);
            return;
        }
        level.setBlock(partPos, part, Block.UPDATE_ALL);
        final BlockPos oldPartPos = pos.relative(oldNeighborDir);
        final BlockState oldPart = level.getBlockState(oldPartPos);
        if ((oldPart.getBlock() instanceof DecorDoubleChestPartBlock)
                && (oldPart.getValue(DecorDoubleChestPartBlock.FACING) == oldNeighborDir.getOpposite())) {
            level.setBlock(oldPartPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }
    
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tick, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        // Without its part block the chest cannot stay: returning air breaks it and drops the item.
        if ((direction == DecorDoubleChestBlock.getNeighborDirection(state))
                && !(neighborState.getBlock() instanceof DecorDoubleChestPartBlock)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, tick, pos, direction, neighborPos, neighborState, random);
    }
    
}