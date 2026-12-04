package dev.myewphi.assettypes.numberproviders;

import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.math.util.FastRandom;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class RandomNumberProvider extends NumberProvider{
    public static final AssetBuilderCodec<String, RandomNumberProvider> CODEC = AssetBuilderCodec.builder(
                    RandomNumberProvider.class,
                    RandomNumberProvider::new,
                    Codec.STRING,
                    (asset, k) -> asset.id = k,
                    asset -> asset.id,
                    (asset, data) -> asset.data = data,
                    asset -> asset.data
            )
            .documentation(
                    "Returns a random number between two numbers. Minimum and maximum MUST be provided or result will always be zero."
            )
            .append(
                    new KeyedCodec<>("Maximum", NumberProvider.CHILD_ASSET_CODEC),
                    (o, v) -> o.maxId = v,
                    o -> o.maxId
            )
            .documentation("Exclusive maximum. If RoundToInt is true then maxmimum can be considered inclusive.")
            .add()
            .append(
                    new KeyedCodec<>("Minimum", NumberProvider.CHILD_ASSET_CODEC),
                    (o, v) -> o.minId = v,
                    o -> o.minId
            )
            .documentation("Inclusive minimum. Must be less than maximum or result will always be maximum.")
            .add()
            .append(
                    new KeyedCodec<>("RoundToInt", Codec.BOOLEAN),
                    (o, v) -> o.roundToInt = v,
                    o -> o.roundToInt
            )
            .documentation("Should the result be rounded to an integer. Maxmimum is only considered exclusive when this value is false.")
            .add()
            .build();

    String maxId;
    NumberProvider max = null;
    String minId;
    NumberProvider min = null;
    boolean roundToInt = false;

    protected RandomNumberProvider() { }
    public RandomNumberProvider(String id) {
        super(id);
    }

    @Override
    public double calculate(InteractionContext context) {

        if(maxId == null || minId == null){
            return 0;
        }

        double cMax = NumberProvider.getAssetMap().getAsset(maxId).calculate(context);
        double cMin = NumberProvider.getAssetMap().getAsset(minId).calculate(context);

        if(cMin >= cMax){
            return cMax;
        }

        FastRandom random = new FastRandom();
        if(roundToInt){
            return Math.round(random.nextDouble(cMin, cMax));
        }
        return random.nextDouble(cMin, cMax);
    }
}
