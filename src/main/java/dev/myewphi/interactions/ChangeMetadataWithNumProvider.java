package dev.myewphi.interactions;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import dev.myewphi.assettypes.numberproviders.NumberProvider;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import javax.annotation.Nonnull;

public class ChangeMetadataWithNumProvider extends SimpleInstantInteraction {
    @Nonnull
    public static final BuilderCodec<ChangeMetadataWithNumProvider> CODEC = BuilderCodec.builder(
                    ChangeMetadataWithNumProvider.class, ChangeMetadataWithNumProvider::new, SimpleInstantInteraction.CODEC)
            .append(
                    new KeyedCodec<>("Key", Codec.STRING),
                    (o, v) -> o.metadataKey = v,
                    o -> o.metadataKey
            )
            .documentation("The metadata key.")
            .addValidator(Validators.nonEmptyString())
            .add()
            .append(
                    new KeyedCodec<>("NumberProvider", NumberProvider.CHILD_ASSET_CODEC),
                    (o, v) -> o.numberProviderId = v,
                    o -> o.numberProviderId
            )
            .documentation("The value to set the metadata too.")
            .add()
            .append(
                    new KeyedCodec<>("AddIfNotPresent", Codec.BOOLEAN),
                    (o, v) -> o.addIfNotPresent = v,
                    o -> o.addIfNotPresent
            )
            .documentation("If the given metadata key does not yet exist or isn't associated with a number, should new metadata be added/overwritten on the item?")
            .add()
            .build();

    String metadataKey = null;
    String numberProviderId = null;
    Boolean addIfNotPresent = false;


    @Override
    protected void firstRun(@NonNullDecl InteractionType type, @NonNullDecl InteractionContext context, @NonNullDecl CooldownHandler cooldown) {
        if(metadataKey == null || numberProviderId == null || context.getHeldItem() == null){
            context.getState().state = InteractionState.Failed;
            return;
        }

        System.out.println("TEST ONE");

        NumberProvider numberProvider = NumberProvider.getAssetMap().getAsset(numberProviderId);
        Double value = context.getHeldItem().getFromMetadataOrNull(metadataKey, Codec.DOUBLE);
        ItemStack stack = context.getHeldItem();

        if(value == null && !addIfNotPresent || numberProvider == null){
            context.getState().state = InteractionState.Failed;
            return;
        }

        System.out.println("TEST TWO");

        context.getHeldItemContainer().setItemStackForSlot(
                context.getHeldItemSlot(),
                stack.withMetadata(metadataKey, Codec.DOUBLE, numberProvider.calculate(context) + 1));

        System.out.println("TEST THREE");

        Interaction.getAssetMap().getAsset(next).;

        System.out.println(context.getEntry());

        System.out.println("TEST THREE and a half");
    }
}
