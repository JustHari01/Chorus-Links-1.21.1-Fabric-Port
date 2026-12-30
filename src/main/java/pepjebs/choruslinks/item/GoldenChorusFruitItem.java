package pepjebs.choruslinks.item;

import net.minecraft.block.BlockState;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;
import pepjebs.choruslinks.block.ChorusLinkBlock;
import pepjebs.choruslinks.utils.ChorusLinksUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GoldenChorusFruitItem extends Item {

    public static String GOLDEN_CHORUS_BIND_POS_TAG = "BoundPos";
    public static String GOLDEN_CHORUS_BIND_DIM_TAG = "BoundDim";

    public GoldenChorusFruitItem(Settings settings) {
        super(settings.food(new FoodComponent.Builder().nutrition(4).saturationModifier(1.2F).alwaysEdible().build()));
    }

    public static NbtCompound binding(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }

    private static void unbind(ItemStack stack) {
        NbtCompound tag = binding(stack);
        tag.remove(GOLDEN_CHORUS_BIND_POS_TAG);
        tag.remove(GOLDEN_CHORUS_BIND_DIM_TAG);
        if (tag.isEmpty()) stack.remove(DataComponentTypes.CUSTOM_DATA);
        else stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        // user.eatFood always decrements ItemStack by 1, but Enchanted Golden Chorus Fruits
        // should be damaged instead
        if (world.isClient) return stack;
        if (!(user instanceof ServerPlayerEntity)) return stack;
        ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity) user;
        Pair<BlockPos, ServerWorld> targetChorusLink =
                ChorusLinksUtils.doChorusFruitConsume(stack, world, serverPlayerEntity);
        if (targetChorusLink.getLeft() != null) {
            if (!ChorusLinksUtils.doesBoundPosEqualBlockPos(stack, targetChorusLink.getLeft())) {
                unbind(stack);
            }
            ChorusLinksUtils.doChorusLinkTeleport(stack, targetChorusLink.getRight(), serverPlayerEntity, targetChorusLink.getLeft());
        } else {
            unbind(stack);
            ChorusLinksUtils.doVanillaChorusFruitConsumption(stack, world, serverPlayerEntity);
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), getEatSound(), SoundCategory.NEUTRAL, 1.0F, 1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.4F);
        user.emitGameEvent(GameEvent.EAT);
        ((ServerPlayerEntity) user).getHungerManager().eat(stack.get(DataComponentTypes.FOOD));
        if (!serverPlayerEntity.isCreative()) {
            if (stack.isDamageable()) {
                stack.damage(1, user, LivingEntity.getSlotForHand(user.getActiveHand()));
            } else {
                stack.decrement(1);
            }
        }
        return stack;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        if (hasGlint(stack)) {
            if (GoldenChorusFruitItem.binding(stack).contains(GOLDEN_CHORUS_BIND_POS_TAG)) {
                int[] blockPos = GoldenChorusFruitItem.binding(stack).getIntArray(GOLDEN_CHORUS_BIND_POS_TAG);
                if (blockPos.length == 3) {
                    tooltip.add(Text.translatable(
                            "item.chorus_links.tooltip.golden_chorus_fruit.bound_1",
                            blockPos[0],
                            blockPos[1],
                            blockPos[2]
                    ).formatted(Formatting.GRAY));
                }
                String boundDim = GoldenChorusFruitItem.binding(stack).getString(GOLDEN_CHORUS_BIND_DIM_TAG);
                if (boundDim != null && !boundDim.isEmpty()) {
                    String[] parts = boundDim.split(":");
                    if (parts.length >= 2) {
                        String path = parts[1];
                        tooltip.add(Text.translatable(
                                "item.chorus_links.tooltip.golden_chorus_fruit.bound_2",
                                Arrays.stream(path.split("_"))
                                        .map(str -> str.substring(0, 1).toUpperCase() + str.substring(1))
                                        .collect(Collectors.joining(" "))
                        ).formatted(Formatting.GRAY));
                    }
                }
            } else {
                tooltip.add(
                    Text.translatable("item.chorus_links.tooltip.golden_chorus_fruit.unbound")
                        .formatted(Formatting.GRAY));
            }
        }
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return stack.getItem().getTranslationKey().contains("enchanted");
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (hasGlint(context.getStack())) {
            BlockPos pos = context.getBlockPos();
            BlockState state = context.getWorld().getBlockState(pos);
            if (state.getBlock() instanceof ChorusLinkBlock) {
                NbtCompound tag = binding(context.getStack());
                tag.putIntArray(GOLDEN_CHORUS_BIND_POS_TAG, Arrays.asList(pos.getX(), pos.getY(), pos.getZ()));
                tag.putString(GOLDEN_CHORUS_BIND_DIM_TAG, context.getWorld().getRegistryKey().getValue().toString());
                context.getStack().set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
                return ActionResult.SUCCESS;
            }
        }
        return super.useOnBlock(context);
    }
}
