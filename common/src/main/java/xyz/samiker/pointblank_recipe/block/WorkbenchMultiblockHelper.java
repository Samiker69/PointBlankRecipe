package xyz.samiker.pointblank_recipe.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class WorkbenchMultiblockHelper {
    public enum WorkbenchPart implements StringRepresentable {
        LEFT("left"),
        CENTER("center"),
        RIGHT("right");

        private final String name;

        WorkbenchPart(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final EnumProperty<WorkbenchPart> PART = EnumProperty.create("part", WorkbenchPart.class);

    public static Direction getLeftDir(Direction facing) {
        return facing.getCounterClockWise();
    }

    public static Direction getRightDir(Direction facing) {
        return facing.getClockWise();
    }

    /** Получает позицию центрального блока независимо от того, на какую часть кликнули */
    public static BlockPos getCenterPos(BlockPos pos, BlockState state, EnumProperty<Direction> facingProp) {
        if (!state.hasProperty(PART)) return pos;
        WorkbenchPart part = state.getValue(PART);
        Direction facing = state.getValue(facingProp);

        if (part == WorkbenchPart.LEFT) {
            return pos.relative(getRightDir(facing));
        } else if (part == WorkbenchPart.RIGHT) {
            return pos.relative(getLeftDir(facing));
        }
        return pos;
    }

    /** Проверяет, свободно ли место для 3 блоков */
    public static boolean canPlace(BlockPlaceContext ctx, Direction facing) {
        Level level = ctx.getLevel();
        BlockPos center = ctx.getClickedPos();
        BlockPos left = center.relative(getLeftDir(facing));
        BlockPos right = center.relative(getRightDir(facing));

        return level.getBlockState(left).canBeReplaced(ctx) && level.getBlockState(right).canBeReplaced(ctx);
    }

    /** Спавнит левую и правую части при установке центра */
    public static void spawnSides(Level level, BlockPos centerPos, BlockState state, EnumProperty<Direction> facingProp) {
        Direction facing = state.getValue(facingProp);
        BlockPos leftPos = centerPos.relative(getLeftDir(facing));
        BlockPos rightPos = centerPos.relative(getRightDir(facing));

        level.setBlock(leftPos, state.setValue(PART, WorkbenchPart.LEFT), Block.UPDATE_ALL);
        level.setBlock(rightPos, state.setValue(PART, WorkbenchPart.RIGHT), Block.UPDATE_ALL);
    }

    /** Разрушает остальные части при поломке любой из трёх (ровно 1 дроп) */
    public static void destroyOtherParts(Level level, BlockPos pos, BlockState state, Player player, EnumProperty<Direction> facingProp) {
        BlockPos centerPos = getCenterPos(pos, state, facingProp);
        Direction facing = state.getValue(facingProp);
        BlockPos leftPos = centerPos.relative(getLeftDir(facing));
        BlockPos rightPos = centerPos.relative(getRightDir(facing));

        Block block = state.getBlock();
        BlockPos[] allParts = new BlockPos[]{centerPos, leftPos, rightPos};

        for (BlockPos p : allParts) {
            if (!p.equals(pos)) {
                BlockState s = level.getBlockState(p);
                if (s.is(block)) {
                    // Удаляем без дропа (так как разрушаемый игроком блок уже даст дроп сам)
                    level.destroyBlock(p, false);
                }
            }
        }
    }
}