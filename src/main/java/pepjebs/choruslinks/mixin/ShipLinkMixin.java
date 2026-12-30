package pepjebs.choruslinks.mixin;

import net.minecraft.registry.Registries;
import net.minecraft.structure.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleStructurePiece.class)
public abstract class ShipLinkMixin {
    @Shadow @Final protected String templateIdString;
    @Inject(method = "generate", at = @At("RETURN"))
    private void chorusLinks$place(StructureWorldAccess world, StructureAccessor accessor,
        ChunkGenerator generator, Random random, BlockBox bounds, ChunkPos chunk,
        BlockPos pivot, CallbackInfo ci) {
        if (!((Object)this instanceof EndCityGenerator.Piece ship) || !"ship".equals(templateIdString)) return;
        BlockPos pos = ship.getPos().add(StructureTemplate.transform(ship.getPlacementData(), new BlockPos(6, 3, 13)));
        if (bounds.contains(pos) && world.isAir(pos)) {
            world.setBlockState(pos, Registries.BLOCK.get(Identifier.of("chorus_links","chorus_link")).getDefaultState(), 2);
        }
    }
}
