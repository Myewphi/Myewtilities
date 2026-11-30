package dev.myewphi.assettypes.numberproviders;

import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class ConstantNumberProvider extends NumberProvider {

    public static final AssetBuilderCodec<String, ConstantNumberProvider> CODEC = AssetBuilderCodec.builder(
                    ConstantNumberProvider.class,
                    ConstantNumberProvider::new,
                    Codec.STRING,
                    (asset, k) -> asset.id = k,
                    asset -> asset.id,
                    (asset, data) -> asset.data = data,
                    asset -> asset.data
            )
            .documentation(
                    "Returns a constant number."
            )
            .append(
                    new KeyedCodec<>("Value", Codec.DOUBLE),
                    (o, v) -> o.value = v,
                    o -> o.value
            )
            .documentation("The value this NumberProvider will return.")
            .add()
            .build();

    double value = 0;

    protected ConstantNumberProvider() { }
    public ConstantNumberProvider(double value) {
        this.value = value;
    }
    public ConstantNumberProvider(String id) {
        super(id);
    }

    @Override
    public double calculate(InteractionContext context) {
        return value;
    }
}
