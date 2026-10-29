package xyz.samiker.pointblank_recipe.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import xyz.samiker.pointblank_recipe.screen.ModularWorkbenchScreenHandler;

public class ModularWorkbenchBlock extends Block {
    public static final MapCodec<ModularWorkbenchBlock> CODEC = simpleCodec(ModularWorkbenchBlock::new);
    private static final Component TITLE = Component.translatable("container.pointblank_recipe.modular_workbench");

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<WorkbenchMultiblockHelper.WorkbenchPart> PART = WorkbenchMultiblockHelper.PART;

    // Каждый из 3 блоков имеет свой локальный хитбокс 1х1х1
    private static final VoxelShape SHAPE = Shapes.block();

    public ModularWorkbenchBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, WorkbenchMultiblockHelper.WorkbenchPart.CENTER));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        if (!WorkbenchMultiblockHelper.canPlace(ctx, facing)) {
            return null;
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(PART, WorkbenchMultiblockHelper.WorkbenchPart.CENTER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            WorkbenchMultiblockHelper.spawnSides(level, pos, state, FACING);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            WorkbenchMultiblockHelper.destroyOtherParts(level, pos, state, player, FACING);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockPos centerPos = WorkbenchMultiblockHelper.getCenterPos(pos, state, FACING);
            player.openMenu(level.getBlockState(centerPos).getMenuProvider(level, centerPos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        BlockPos centerPos = WorkbenchMultiblockHelper.getCenterPos(pos, state, FACING);
        return new SimpleMenuProvider(
                (syncId, inventory, player) -> new ModularWorkbenchScreenHandler(syncId, inventory, ContainerLevelAccess.create(level, centerPos)),
                TITLE
        );
    }
}