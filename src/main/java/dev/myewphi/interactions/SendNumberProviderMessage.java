package dev.myewphi.interactions;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.none.simple.SendMessageInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.myewphi.assettypes.numberproviders.NumberProvider;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import javax.annotation.Nonnull;

public class SendNumberProviderMessage extends SimpleInstantInteraction {
    @Nonnull
    private static final EnumCodec<SendMessageInteraction.Target> TARGET_CODEC = new EnumCodec<>(SendMessageInteraction.Target.class)
            .documentKey(SendMessageInteraction.Target.Universe, "Send the message to every player of every live world.")
            .documentKey(SendMessageInteraction.Target.World, "Send the message to every player of the world the interaction runs in.")
            .documentKey(SendMessageInteraction.Target.Owner, "Send the message to the entity that ran the interaction.");

    @Nonnull
    public static final BuilderCodec<SendNumberProviderMessage> CODEC = BuilderCodec.builder(
                    SendNumberProviderMessage.class, SendNumberProviderMessage::new, SimpleInstantInteraction.CODEC)
            .documentation("Sends a message to chat of a number from a Number Provider, useful for troubleshooting.")
            .<SendMessageInteraction.Target>appendInherited(
                    new KeyedCodec<>("Target", TARGET_CODEC), (o, v) -> o.target = v, o -> o.target, (o, p) -> o.target = p.target
            )
            .documentation("The set of players that receive the message.")
            .add()
            .appendInherited(
                    new KeyedCodec<>("NumberProvider", NumberProvider.CODEC),
                    (o, v) -> o.numberProvider = v,
                    o -> o.numberProvider,
                    (interaction, parent) -> interaction.numberProvider = parent.numberProvider
            )
            .documentation("Number to send as message")
            .add()
            .build();

    @Nonnull
    private SendMessageInteraction.Target target = SendMessageInteraction.Target.Owner;
    protected NumberProvider numberProvider = null;

    @Override
    protected void firstRun(@NonNullDecl InteractionType type, @NonNullDecl InteractionContext context, @NonNullDecl CooldownHandler cooldown) {
        CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();
        assert commandBuffer != null;

        if(numberProvider == null){
            return;
        }
        Message message = Message.raw(String.valueOf(numberProvider.calculate(context)));

        switch (this.target) {
            case Universe:
                for (World world : Universe.get().getWorlds().values()) {
                    if (world.isAlive()) {
                        for (PlayerRef playerRef : world.getPlayerRefs()) {
                            playerRef.sendMessage(message);
                        }
                    }
                }
                break;
            case World:
                for (PlayerRef playerRef : commandBuffer.getExternalData().getWorld().getPlayerRefs()) {
                    playerRef.sendMessage(message);
                }
                break;
            case Owner:
                Ref<EntityStore> ref = context.getOwningEntity();
                PlayerRef playerRefComponent = commandBuffer.getComponent(ref, PlayerRef.getComponentType());
                if (playerRefComponent != null) {
                    playerRefComponent.sendMessage(message);
                }
        }
    }
}
