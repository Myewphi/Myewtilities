package dev.myewphi.assettypes.numberproviders;

import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.server.core.entity.InteractionContext;

public class MetadataNumberProvider extends NumberProvider{
    public static final AssetBuilderCodec<String, MetadataNumberProvider> CODEC = AssetBuilderCodec.builder(
                    MetadataNumberProvider.class,
                    MetadataNumberProvider::new,
                    Codec.STRING,
                    (asset, k) -> asset.id = k,
                    asset -> asset.id,
                    (asset, data) -> asset.data = data,
                    asset -> asset.data
            )
            .documentation(
                    "Returns the number value associated with the given key in the currently held item's metadata. Will return 0 if metadata with the provided key does not exist."
            )
            .append(
                    new KeyedCodec<>("Key", Codec.STRING),
                    (o, v) -> o.metadataKey = v,
                    o -> o.metadataKey
            )
            .documentation("The metadata key. Will return 0 if metadata with the provided key does not exist.")
            .add()
            .build();

    String metadataKey = null;

    protected MetadataNumberProvider() { }
    public MetadataNumberProvider(String id) {
        super(id);
    }

    @Override
    public double calculate(InteractionContext context) {
        if(metadataKey == null){
            return 0;
        }

        if(context.getHeldItem() == null){
            return 0;
        }

        Double value = context.getHeldItem().getFromMetadataOrNull(metadataKey, Codec.DOUBLE);
        if(value == null){
            return 0;
        }

        return value;
    }
}
