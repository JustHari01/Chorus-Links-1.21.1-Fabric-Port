package pepjebs.choruslinks.block;

import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import pepjebs.choruslinks.ChorusLinksMod;

public class ChorusLinkBlock extends BlockWithEntity {

    public ChorusLinkBlock(Settings settings) {
        super(settings);
    }

    @Override
    public com.mojang.serialization.MapCodec<ChorusLinkBlock> getCodec() { return createCodec(ChorusLinkBlock::new); }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState replacement, boolean moved) {
        if (!world.isClient && !state.isOf(replacement.getBlock())) {
            world.getComponent(ChorusLinksMod.LINK_LOCATIONS_KEY).getChorusLinkPositions()
                .remove(GlobalPos.create(world.getRegistryKey(), pos));
        }
        super.onStateReplaced(state, world, pos, replacement, moved);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ChorusLinkBlockEntity(ChorusLinksMod.CHORUS_LINK_ENTITY_TYPE, pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : validateTicker(type, ChorusLinksMod.CHORUS_LINK_ENTITY_TYPE, ChorusLinkBlockEntity::tick);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
}
