package dev.myewphi.interactions;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.arguments.types.RelativeInteger;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.myewphi.assettypes.numberproviders.NumberProvider;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class IncrementInteraction extends SimpleInstantInteraction {

    @Nonnull
    public static final BuilderCodec<IncrementInteraction> CODEC = BuilderCodec.builder(
                    IncrementInteraction.class, IncrementInteraction::new, SimpleInstantInteraction.CODEC)
            .append(
                    new KeyedCodec<>("Value", RelativeInteger.CODEC),
                    (o, v) -> o.incrementValue = v,
                    o -> o.incrementValue
            )
            .documentation("A value that is incremented")
            .add()
            .appendInherited(
                    new KeyedCodec<>("NumberProvider", NumberProvider.CODEC),
                    (o, v) -> o.numberProvider = v,
                    o -> o.numberProvider,
                    (interaction, parent) -> interaction.numberProvider = parent.numberProvider
            )
            .documentation("WIP")
            .add()
            .build();

    protected RelativeInteger incrementValue = new RelativeInteger(0, true);
    protected NumberProvider numberProvider = null;

    @Override
    protected void firstRun(@Nonnull InteractionType type, @Nonnull InteractionContext context, @Nonnull CooldownHandler cooldownHandler) {
        CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();
        assert commandBuffer != null;

        Ref<EntityStore> ref = context.getEntity();
        PlayerRef playerRefComponent = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
        if (playerRefComponent != null) {

            @Nullable
            Integer testMetadataInt = context.getHeldItem().getFromMetadataOrNull("Increment", Codec.INTEGER);
            ItemStack stack = context.getHeldItem();

            if(testMetadataInt == null){
                playerRefComponent.sendMessage(Message.raw("Test: Null"));
                stack = stack.withMetadata("Increment", Codec.DOUBLE, numberProvider.calculate(context));
            } else {
                playerRefComponent.sendMessage(Message.raw("Test: " + testMetadataInt));
                stack = stack.withMetadata("Increment", Codec.DOUBLE, testMetadataInt + numberProvider.calculate(context));
            }

            ItemStackSlotTransaction transaction = context.getHeldItemContainer().setItemStackForSlot(
                    context.getHeldItemSlot(), stack);
        }
    }

    @Override
    public boolean needsRemoteSync() {
        return true;
    }
}
