package com.nythicalnorm.swiftstone.blocks.wires;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SwiftstoneWireBlock extends Block {
    public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
    public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;

    private static final VoxelShape SHAPE_DEFAULT = Block.box(4.0, 0.0, 4.0, 12.0, 1.0, 12.0);
    private static final Map<Direction, VoxelShape> SHAPES_FLOOR = Maps.newEnumMap(
            ImmutableMap.of(
                    Direction.NORTH,
                    Block.box(4.0, 0.0, 0.0, 12.0, 1.0, 12.0),
                    Direction.SOUTH,
                    Block.box(4.0, 0.0, 4.0, 12.0, 1.0, 16.0),
                    Direction.EAST,
                    Block.box(4.0, 0.0, 4.0, 16.0, 1.0, 12.0),
                    Direction.WEST,
                    Block.box(0.0, 0.0, 4.0, 12.0, 1.0, 12.0)
            )
    );
    private static final Map<Direction, VoxelShape> SHAPES_UP = Maps.newEnumMap(
            ImmutableMap.of(
                    Direction.NORTH,
                    Shapes.or(SHAPES_FLOOR.get(Direction.NORTH), Block.box(4.0, 0.0, 0.0, 12.0, 16.0, 1.0)),
                    Direction.SOUTH,
                    Shapes.or(SHAPES_FLOOR.get(Direction.SOUTH), Block.box(4.0, 0.0, 14.0, 12.0, 16.0, 16.0)),
                    Direction.EAST,
                    Shapes.or(SHAPES_FLOOR.get(Direction.EAST), Block.box(14.0, 0.0, 4.0, 16.0, 16.0, 12.0)),
                    Direction.WEST,
                    Shapes.or(SHAPES_FLOOR.get(Direction.WEST), Block.box(0.0, 0.0, 4.0, 1.0, 16.0, 12.0))
            )
    );
    private static final Map<BlockState, VoxelShape> SHAPES_CACHE = Maps.newHashMap();

    public SwiftstoneWireBlock(Properties properties) {
        super(properties);

        this.registerDefaultState(this.defaultBlockState()
                .setValue(NORTH, RedstoneSide.NONE)
                .setValue(EAST, RedstoneSide.NONE)
                .setValue(SOUTH, RedstoneSide.NONE)
                .setValue(WEST, RedstoneSide.NONE)
        );

        for (BlockState blockstate : this.getStateDefinition().getPossibleStates()) {
            SHAPES_CACHE.put(blockstate, this.calculateShape(blockstate));
        }
    }

    @Override
    public void onBlockStateChange(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState oldState, @NotNull BlockState newState) {
        super.onBlockStateChange(level, pos, oldState, newState);
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPES_CACHE.get(state);
    }

    @Override
    protected @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction facing, @NotNull BlockState facingState, @NotNull LevelAccessor level,
                                              @NotNull BlockPos currentPos, @NotNull BlockPos facingPos) {
        if (facing == Direction.DOWN) {
            return !this.canSurvive(facingState, level, currentPos) ? Blocks.AIR.defaultBlockState() : state;
        } else {
            return getConnectionState(level, state, currentPos);
        }
    }

    @Override
    protected void updateIndirectNeighbourShapes(@NotNull BlockState state, @NotNull LevelAccessor level, @NotNull BlockPos pos, int flags, int recursionLeft) {
        BlockPos.MutableBlockPos mutBlockPos = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            RedstoneSide redstoneside = state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneside != RedstoneSide.NONE && !this.canConnect(level.getBlockState(mutBlockPos.setWithOffset(pos, direction)))) {
                mutBlockPos.move(Direction.DOWN);
                if (this.canConnect(level.getBlockState(mutBlockPos))) {
                    BlockPos blockpos = mutBlockPos.relative(direction.getOpposite());
                    level.neighborShapeChanged(
                            direction.getOpposite(), level.getBlockState(blockpos), mutBlockPos, blockpos, flags, recursionLeft
                    );
                }

                mutBlockPos.setWithOffset(pos, direction).move(Direction.UP);
                if (this.canConnect(level.getBlockState(mutBlockPos))) {
                    BlockPos blockpos = mutBlockPos.relative(direction.getOpposite());
                    level.neighborShapeChanged(
                            direction.getOpposite(), level.getBlockState(blockpos), mutBlockPos, blockpos, flags, recursionLeft
                    );
                }
            }
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.getConnectionState(context.getLevel(), this.defaultBlockState(), context.getClickedPos());
    }

    private BlockState getConnectionState(BlockGetter level, BlockState state, BlockPos pos) {
        BlockPos.MutableBlockPos mutBlockPos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            mutBlockPos.setWithOffset(pos, direction);
            RedstoneSide redstoneSide = RedstoneSide.NONE;

            if (this.canConnect(level.getBlockState(mutBlockPos))) {
                redstoneSide = RedstoneSide.SIDE;
            }
            if (!level.getBlockState(mutBlockPos).isRedstoneConductor(level, pos)) {
                mutBlockPos.move(Direction.DOWN);
                if (this.canConnect(level.getBlockState(mutBlockPos))) {
                    redstoneSide = RedstoneSide.SIDE;
                }
            }

            mutBlockPos.setWithOffset(pos, Direction.UP);
            if (!level.getBlockState(mutBlockPos).isRedstoneConductor(level, pos)) {
                mutBlockPos.move(direction);
                if (this.canConnect(level.getBlockState(mutBlockPos))) {
                    redstoneSide = RedstoneSide.UP;
                }
            }

            state = state.setValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction), redstoneSide);
        }

        return state;
    }

    public boolean canConnect(BlockState state) {
        return state.is(this);
    }

    private VoxelShape calculateShape(BlockState state) {
        VoxelShape voxelshape = SHAPE_DEFAULT;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            RedstoneSide redstoneside = state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneside == RedstoneSide.SIDE) {
                voxelshape = Shapes.or(voxelshape, SHAPES_FLOOR.get(direction));
            } else if (redstoneside == RedstoneSide.UP) {
                voxelshape = Shapes.or(voxelshape, SHAPES_UP.get(direction));
            } else if (state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite())).isConnected()) {
                if (!state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction.getClockWise())).isConnected() &&
                        !state.getValue(RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction.getCounterClockWise())).isConnected()) {
                    voxelshape = Shapes.or(voxelshape, SHAPES_FLOOR.get(direction));
                }
            }
        }

        return voxelshape;
    }

    @Override
    protected @NotNull BlockState rotate(@NotNull BlockState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_180 -> state.setValue(NORTH, state.getValue(SOUTH))
                    .setValue(EAST, state.getValue(WEST))
                    .setValue(SOUTH, state.getValue(NORTH))
                    .setValue(WEST, state.getValue(EAST));
            case COUNTERCLOCKWISE_90 -> state.setValue(NORTH, state.getValue(EAST))
                    .setValue(EAST, state.getValue(SOUTH))
                    .setValue(SOUTH, state.getValue(WEST))
                    .setValue(WEST, state.getValue(NORTH));
            case CLOCKWISE_90 -> state.setValue(NORTH, state.getValue(WEST))
                    .setValue(EAST, state.getValue(NORTH))
                    .setValue(SOUTH, state.getValue(EAST))
                    .setValue(WEST, state.getValue(SOUTH));
            default -> state;
        };
    }

    @Override
    protected @NotNull BlockState mirror(@NotNull BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
            case FRONT_BACK -> state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
            default -> super.mirror(state, mirror);
        };
    }

    @Override
    protected boolean canSurvive(@NotNull BlockState state, LevelReader level, BlockPos pos) {
        BlockPos blockpos = pos.below();
        BlockState blockstate = level.getBlockState(blockpos);
        return this.canSurviveOn(level, blockpos, blockstate);
    }

    private boolean canSurviveOn(BlockGetter level, BlockPos pos, BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP) || state.is(Blocks.HOPPER);
    }
}
