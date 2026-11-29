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
                    new KeyedCodec<>("Maximum", NumberProvider.CODEC),
                    (o, v) -> o.max = v,
                    o -> o.max
            )
            .documentation("Exclusive maximum. If RoundToInt is true then maxmimum can be considered inclusive.")
            .add()
            .append(
                    new KeyedCodec<>("Minimum", NumberProvider.CODEC),
                    (o, v) -> o.min = v,
                    o -> o.min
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

    NumberProvider max = null;
    NumberProvider min = null;
    boolean roundToInt = false;

    protected RandomNumberProvider() { }
    public RandomNumberProvider(String id) {
        super(id);
    }

    @Override
    public double calculate(@NonNullDecl InteractionContext context) {

        if(max == null || min == null){
            return 0;
        }

        double cMax = max.calculate(context);
        double cMin = min.calculate(context);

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
